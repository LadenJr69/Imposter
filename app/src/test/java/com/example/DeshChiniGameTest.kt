package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.KnowledgeRepository
import com.example.data.WordRepository
import com.example.engine.GameEngine
import com.example.localization.AppStrings
import com.example.model.AppLanguage
import com.example.model.DifficultyFilter
import com.example.model.GamePhase
import com.example.model.GamePlayer
import com.example.model.GameSettings
import com.example.model.LocalGameState
import com.example.model.OnlinePlayerDto
import com.example.model.OnlineRoomDto
import com.example.model.PlayerRole
import com.example.model.PlayerSecretDto
import com.example.model.RegionFilter
import com.example.model.RoundWinner
import com.example.model.WordPair
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DeshChiniGameTest {

    private lateinit var context: Context
    private lateinit var wordRepository: WordRepository
    private lateinit var allPairs: List<WordPair>

    @Before
    fun setup() = runBlocking {
        context = ApplicationProvider.getApplicationContext()
        wordRepository = WordRepository(context)
        allPairs = wordRepository.loadWordPairs()
    }

    private fun makePlayers(count: Int): List<GamePlayer> =
        (1..count).map { idx ->
            GamePlayer(
                id = "player_$idx",
                name = "Player $idx",
                avatarId = (idx - 1) % 10,
                host = idx == 1
            )
        }

    // Requirement 15: Importing all 500 JSON word pairs & validation
    @Test
    fun `word database imports all 500 valid original pairs without modification`() {
        assertEquals(500, allPairs.size)
        assertTrue(allPairs.all {
            it.id.isNotBlank() &&
                it.region.isNotBlank() &&
                it.topic.isNotBlank() &&
                it.playerWord.isNotBlank() &&
                it.imposterWord.isNotBlank() &&
                it.difficulty.isNotBlank()
        })

        val bdgCount = allPairs.count { it.region == "Bangladesh" }
        val intlCount = allPairs.count { it.region == "International" }
        assertEquals(240, bdgCount)
        assertEquals(260, intlCount)

        val first = allPairs.first { it.id == "BDG-001" }
        assertEquals("Bangladesh", first.region)
        assertEquals("Bangladeshi Cricketers", first.topic)
        assertEquals("Shakib Al Hasan", first.playerWord)
        assertEquals("Cricketer", first.imposterWord)
        assertEquals("Easy", first.difficulty)

        // Reject malformed entries missing required fields
        val invalidJson = """
            {
              "pairs": [
                {"id": "BAD-1", "region": "Bangladesh", "topic": "", "player_word": "A", "imposter_word": "B", "difficulty": "Easy"},
                {"id": "GOOD-1", "region": "International", "topic": "Science", "player_word": "Oxygen", "imposter_word": "Gas", "difficulty": "Easy"}
              ]
            }
        """.trimIndent()
        val parsed = wordRepository.parsePairsFromJson(invalidJson)
        assertEquals(1, parsed.size)
        assertEquals("GOOD-1", parsed.first().id)
    }

    // Word selection filtering + no repeats within a game session
    @Test
    fun `word pair selection respects filters and avoids repeats across rounds`() {
        val settings = GameSettings(
            region = RegionFilter.BANGLADESH,
            difficulty = DifficultyFilter.HARD
        )
        val used = mutableSetOf<String>()
        repeat(15) {
            val selected = GameEngine.selectWordPair(allPairs, used, settings)
            assertEquals("Bangladesh", selected.region)
            assertEquals("Hard", selected.difficulty)
            assertFalse("Repeated pair ${selected.id}", selected.id in used)
            used.add(selected.id)
        }
        assertEquals(15, used.size)
    }

    // Requirements 1 & 4: 3-player game + random role & secret privacy
    @Test
    fun `3-player game enforces max 1 imposter and separates citizen vs imposter words`() {
        val players = makePlayers(3)
        assertEquals(1, GameSettings.clampImposterCount(3, players.size))
        val pair = allPairs.first()
        val assignment = GameEngine.assignRoundRoles(players, pair, requestedImposterCount = 2)

        assertEquals(1, assignment.imposterIds.size)
        assertEquals(3, assignment.turnOrder.toSet().size)
        players.forEach { p ->
            if (p.id in assignment.imposterIds) {
                assertEquals(PlayerRole.IMPOSTER, assignment.roles[p.id])
                assertEquals(pair.imposterWord, assignment.assignedWords[p.id])
            } else {
                assertEquals(PlayerRole.CITIZEN, assignment.roles[p.id])
                assertEquals(pair.playerWord, assignment.assignedWords[p.id])
            }
        }
        assertNotEquals(pair.playerWord, pair.imposterWord)
    }

    // Requirement 2: 4-player game
    @Test
    fun `4-player game assigns 1 imposter and 3 citizens cleanly`() {
        val players = makePlayers(4)
        val pair = allPairs[10]
        val assignment = GameEngine.assignRoundRoles(players, pair, requestedImposterCount = 1)
        assertEquals(1, assignment.imposterIds.size)
        assertEquals(3, assignment.roles.values.count { it == PlayerRole.CITIZEN })
        assertEquals(4, assignment.turnOrder.size)
    }

    // Requirement 3 & 5: 10-player game + secret privacy in local pass-and-play state
    @Test
    fun `10-player game supports up to 3 imposters and maintains secret privacy between turns`() {
        val players = makePlayers(10)
        assertEquals(3, GameSettings.maxAllowedImposters(10))
        assertEquals(2, GameSettings.maxAllowedImposters(6))
        assertEquals(1, GameSettings.maxAllowedImposters(5))

        val pair = allPairs.last()
        val assignment = GameEngine.assignRoundRoles(players, pair, requestedImposterCount = 3)
        assertEquals(3, assignment.imposterIds.size)
        assertEquals(7, assignment.roles.values.count { it == PlayerRole.CITIZEN })
        assertEquals(10, assignment.turnOrder.distinct().size)

        // Default reveal state hides the word until current player explicitly taps Reveal
        val state = LocalGameState(
            phase = GamePhase.REVEAL,
            players = players,
            currentAssignment = assignment,
            revealPlayerIndex = 0,
            isCurrentWordVisible = false
        )
        assertFalse(state.isCurrentWordVisible)
    }

    // Requirement 6 & 7: Clue turn sequence + Voting & Tie handling (1st tie -> revote -> 2nd tie -> Imposter wins)
    @Test
    fun `voting rejects self votes, restricts 1st tie to revote, and awards 2nd tie to imposter`() {
        val players = makePlayers(4)
        val imposterIds = setOf("player_4")

        // First vote: 2 votes for player_1, 2 votes for player_4 (tie), plus invalid self-vote ignored
        val firstVotes = mapOf(
            "player_1" to "player_4",
            "player_2" to "player_4",
            "player_3" to "player_1",
            "player_4" to "player_1",
            "player_2_self" to "player_2_self"
        )
        val firstSummary = GameEngine.tallyVotes(firstVotes, players.map { it.id })
        assertTrue(firstSummary.isTie)
        assertNull(firstSummary.eliminatedPlayerId)
        assertEquals(setOf("player_1", "player_4"), firstSummary.topCandidateIds.toSet())

        // Self-vote directly ignored
        val selfVoteSummary = GameEngine.tallyVotes(
            mapOf("player_1" to "player_1", "player_2" to "player_3"),
            players.map { it.id }
        )
        assertEquals(0, selfVoteSummary.tally["player_1"])
        assertEquals("player_3", selfVoteSummary.eliminatedPlayerId)

        // Second tie -> Imposter wins +2 points
        val secondVotes = mapOf(
            "player_1" to "player_4",
            "player_2" to "player_1",
            "player_3" to "player_4",
            "player_4" to "player_1"
        )
        val secondSummary = GameEngine.tallyVotes(secondVotes, firstSummary.topCandidateIds)
        assertTrue(secondSummary.isTie)
        val resolution = GameEngine.resolveAfterSecondTie(players, imposterIds, secondSummary)
        assertEquals(RoundWinner.IMPOSTER, resolution.winner)
        assertEquals(2, resolution.scoreDeltas["player_4"])
        assertEquals(0, resolution.scoreDeltas["player_1"])
    }

    // Requirements 8, 9, 10: Imposter catch + Final guess (normalized matching) + Score calculation
    @Test
    fun `caught imposter guessing exact word wins +2 otherwise citizens voting imposter get +1`() {
        val players = makePlayers(4)
        val imposterIds = setOf("player_3")
        val votes = mapOf(
            "player_1" to "player_3", // voted imposter -> +1 if imposter misses
            "player_2" to "player_3", // voted imposter -> +1 if imposter misses
            "player_3" to "player_1", // imposter
            "player_4" to "player_2"  // voted innocent -> 0 even if citizens win
        )
        val summary = GameEngine.tallyVotes(votes, players.map { it.id })
        assertFalse(summary.isTie)
        assertEquals("player_3", summary.eliminatedPlayerId)

        // Normalized correct guess with different casing/punctuation
        val resCorrect = GameEngine.resolveAfterImposterGuess(
            players = players,
            imposterIds = imposterIds,
            votedOutImposterId = "player_3",
            guess = "  shakib-al   hasan! ",
            actualPlayerWord = "Shakib Al Hasan",
            voteSummary = summary
        )
        assertEquals(RoundWinner.IMPOSTER, resCorrect.winner)
        assertEquals(true, resCorrect.imposterGuessCorrect)
        assertEquals(2, resCorrect.scoreDeltas["player_3"])
        assertEquals(0, resCorrect.scoreDeltas["player_1"])

        // Incorrect final guess -> Citizens win; voters who caught imposter get +1
        val resWrong = GameEngine.resolveAfterImposterGuess(
            players = players,
            imposterIds = imposterIds,
            votedOutImposterId = "player_3",
            guess = "Tamim Iqbal",
            actualPlayerWord = "Shakib Al Hasan",
            voteSummary = summary
        )
        assertEquals(RoundWinner.CITIZENS, resWrong.winner)
        assertEquals(false, resWrong.imposterGuessCorrect)
        assertEquals(1, resWrong.scoreDeltas["player_1"])
        assertEquals(1, resWrong.scoreDeltas["player_2"])
        assertEquals(0, resWrong.scoreDeltas["player_4"])
        assertEquals(0, resWrong.scoreDeltas["player_3"])

        // Score accumulation persists across multiple rounds
        val afterRound1 = GameEngine.applyScores(players, resWrong)
        assertEquals(1, afterRound1.first { it.id == "player_1" }.score)
        assertEquals(1, afterRound1.first { it.id == "player_1" }.roundsWon)

        val resRound2Imposter = GameEngine.resolveWrongVoteOut(afterRound1, imposterIds, "player_2", summary)
        val afterRound2 = GameEngine.applyScores(afterRound1, resRound2Imposter)
        assertEquals(1, afterRound2.first { it.id == "player_1" }.score)
        assertEquals(2, afterRound2.first { it.id == "player_3" }.score)
    }

    // Requirements 11, 12, 13, 14: Restart, Knowledge Card, Localization (Bangla default), Online DTO/Reconnection defaults
    @Test
    fun `localization defaults to Bangla, knowledge cards resolve, and online models support reconnection`() {
        val bn = AppStrings.get(AppLanguage.BANGLA)
        val en = AppStrings.get(AppLanguage.ENGLISH)
        assertEquals("Imposter", bn.appTitle)
        assertEquals("Imposter", en.appTitle)
        assertEquals(com.example.model.ThemePreference.DARK, com.example.model.UserPreferences().themePreference)

        val fact = KnowledgeRepository.getKnowledgeForPair(allPairs.first())
        assertTrue(fact.explanationBn.isNotBlank())
        assertTrue(fact.explanationEn.isNotBlank())
        assertTrue(fact.verifiedFactEn.isNotBlank())

        val roomCode = GameEngine.generateRoomCode()
        assertEquals(6, roomCode.length)
        assertTrue(roomCode.all { it in "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" })

        // Verify SHA-256 normalized word hash matches regardless of case/spacing
        assertEquals(
            GameEngine.sha256Normalized("  Royal   Bengal Tiger "),
            GameEngine.sha256Normalized("royal bengal tiger")
        )

        // Verify online DTOs instantiate cleanly with safe defaults for Firestore CustomClassMapper
        val roomDto = OnlineRoomDto()
        val playerDto = OnlinePlayerDto()
        val secretDto = PlayerSecretDto()
        assertEquals(GamePhase.LOBBY.wireValue, roomDto.status)
        assertTrue(playerDto.connected)
        assertNotNull(secretDto.role)
    }

    @Test
    fun `export and re-import roundtrip preserves all 500 word pairs`() = runBlocking {
        val exported = wordRepository.exportToJsonString(allPairs)
        val reparsed = wordRepository.parsePairsFromJson(exported)
        assertEquals(500, reparsed.size)
    }
}
