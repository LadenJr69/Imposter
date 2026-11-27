package com.example.engine

import com.example.model.DifficultyFilter
import com.example.model.GamePlayer
import com.example.model.GameSettings
import com.example.model.PlayerRole
import com.example.model.RegionFilter
import com.example.model.RoundAssignment
import com.example.model.RoundResolution
import com.example.model.RoundWinner
import com.example.model.VoteSummary
import com.example.model.WordPair
import java.security.MessageDigest
import java.security.SecureRandom

object GameEngine {
    private val secureRandom = SecureRandom()

    fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(6) {
            repeat(6) {
                append(chars[secureRandom.nextInt(chars.length)])
            }
        }
    }

    fun selectWordPair(
        allPairs: List<WordPair>,
        usedPairIds: Set<String>,
        settings: GameSettings
    ): WordPair {
        val filtered = allPairs.filter { pair ->
            val regionOk = settings.region == RegionFilter.ALL ||
                pair.region.equals(settings.region.wireValue, ignoreCase = true)
            val difficultyOk = settings.difficulty == DifficultyFilter.MIXED ||
                pair.difficulty.equals(settings.difficulty.wireValue, ignoreCase = true)
            val topicOk = settings.selectedTopics.isEmpty() ||
                settings.selectedTopics.any { it.equals(pair.topic, ignoreCase = true) }
            regionOk && difficultyOk && topicOk
        }

        val pool = filtered.ifEmpty { allPairs }
        val unused = pool.filter { it.id !in usedPairIds }
        val candidates = unused.ifEmpty { pool }
        require(candidates.isNotEmpty()) { "Word pair database is empty." }
        return candidates[secureRandom.nextInt(candidates.size)]
    }

    fun assignRoundRoles(
        players: List<GamePlayer>,
        wordPair: WordPair,
        requestedImposterCount: Int
    ): RoundAssignment {
        require(players.size >= 3) { "At least 3 players are required." }
        require(players.size <= 10) { "Maximum 10 players allowed." }

        val imposterCount = GameSettings.clampImposterCount(requestedImposterCount, players.size)
        val shuffledPlayers = players.toMutableList().apply {
            for (i in lastIndex downTo 1) {
                val j = secureRandom.nextInt(i + 1)
                val tmp = this[i]
                this[i] = this[j]
                this[j] = tmp
            }
        }

        val imposterIds = shuffledPlayers.take(imposterCount).map { it.id }.toSet()
        val roles = players.associate { player ->
            val role = if (player.id in imposterIds) PlayerRole.IMPOSTER else PlayerRole.CITIZEN
            player.id to role
        }
        val assignedWords = players.associate { player ->
            val word = if (player.id in imposterIds) wordPair.imposterWord else wordPair.playerWord
            player.id to word
        }

        val turnOrder = players.map { it.id }.toMutableList().apply {
            for (i in lastIndex downTo 1) {
                val j = secureRandom.nextInt(i + 1)
                val tmp = this[i]
                this[i] = this[j]
                this[j] = tmp
            }
        }

        return RoundAssignment(
            wordPair = wordPair,
            imposterIds = imposterIds,
            roles = roles,
            assignedWords = assignedWords,
            turnOrder = turnOrder
        )
    }

    fun tallyVotes(
        votesByVoter: Map<String, String>,
        eligibleCandidateIds: List<String>
    ): VoteSummary {
        val counts = mutableMapOf<String, Int>()
        eligibleCandidateIds.forEach { counts[it] = 0 }
        votesByVoter.forEach { (voterId, targetId) ->
            if (voterId != targetId && targetId in counts) {
                counts[targetId] = (counts[targetId] ?: 0) + 1
            }
        }

        val maxVotes = counts.values.maxOrNull() ?: 0
        val topCandidates = if (maxVotes > 0) {
            counts.filterValues { it == maxVotes }.keys.toList()
        } else {
            eligibleCandidateIds
        }

        val isTie = topCandidates.size > 1 || maxVotes == 0
        val eliminatedId = if (!isTie) topCandidates.firstOrNull() else null

        return VoteSummary(
            tally = counts,
            votesByVoter = votesByVoter,
            topCandidateIds = topCandidates,
            isTie = isTie,
            eliminatedPlayerId = eliminatedId
        )
    }

    fun resolveAfterSecondTie(
        players: List<GamePlayer>,
        imposterIds: Set<String>,
        voteSummary: VoteSummary
    ): RoundResolution {
        val deltas = players.associate { p ->
            p.id to if (p.id in imposterIds) 2 else 0
        }
        return RoundResolution(
            winner = RoundWinner.IMPOSTER,
            imposterIds = imposterIds,
            votedOutPlayerId = null,
            imposterFinalGuess = null,
            imposterGuessCorrect = null,
            scoreDeltas = deltas,
            voteSummary = voteSummary
        )
    }

    fun resolveWrongVoteOut(
        players: List<GamePlayer>,
        imposterIds: Set<String>,
        votedOutPlayerId: String,
        voteSummary: VoteSummary
    ): RoundResolution {
        val deltas = players.associate { p ->
            p.id to if (p.id in imposterIds) 2 else 0
        }
        return RoundResolution(
            winner = RoundWinner.IMPOSTER,
            imposterIds = imposterIds,
            votedOutPlayerId = votedOutPlayerId,
            imposterFinalGuess = null,
            imposterGuessCorrect = null,
            scoreDeltas = deltas,
            voteSummary = voteSummary
        )
    }

    fun isFinalGuessCorrect(guess: String, actualPlayerWord: String): Boolean {
        val normalizedGuess = normalizeWord(guess)
        val normalizedActual = normalizeWord(actualPlayerWord)
        if (normalizedGuess.isEmpty() || normalizedActual.isEmpty()) return false
        return normalizedGuess == normalizedActual
    }

    fun normalizeWord(input: String): String {
        return input.trim()
            .lowercase()
            .replace(Regex("['’`\".,:;!?\\-_]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun sha256Normalized(word: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(normalizeWord(word).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun resolveAfterImposterGuess(
        players: List<GamePlayer>,
        imposterIds: Set<String>,
        votedOutImposterId: String,
        guess: String,
        actualPlayerWord: String,
        voteSummary: VoteSummary
    ): RoundResolution {
        val correct = isFinalGuessCorrect(guess, actualPlayerWord)
        val winner = if (correct) RoundWinner.IMPOSTER else RoundWinner.CITIZENS

        val deltas = players.associate { player ->
            val delta = when {
                correct && player.id in imposterIds -> 2
                !correct && player.id !in imposterIds -> {
                    val votedTarget = voteSummary.votesByVoter[player.id]
                    if (votedTarget != null && votedTarget in imposterIds) 1 else 0
                }
                else -> 0
            }
            player.id to delta
        }

        return RoundResolution(
            winner = winner,
            imposterIds = imposterIds,
            votedOutPlayerId = votedOutImposterId,
            imposterFinalGuess = guess.trim(),
            imposterGuessCorrect = correct,
            scoreDeltas = deltas,
            voteSummary = voteSummary
        )
    }

    fun applyScores(
        players: List<GamePlayer>,
        resolution: RoundResolution
    ): List<GamePlayer> {
        return players.map { player ->
            val delta = resolution.scoreDeltas[player.id] ?: 0
            val wonRound = when (resolution.winner) {
                RoundWinner.CITIZENS -> player.id !in resolution.imposterIds
                RoundWinner.IMPOSTER -> player.id in resolution.imposterIds
            }
            player.copy(
                score = player.score + delta,
                roundsWon = player.roundsWon + if (wonRound) 1 else 0,
                wordRevealed = false,
                clueCompleted = false,
                hasVoted = false
            )
        }
    }
}
