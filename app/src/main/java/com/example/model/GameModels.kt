package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(val code: String, val labelBn: String, val labelEn: String) {
    BANGLA("bn", "বাংলা", "Bangla"),
    ENGLISH("en", "English", "English");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: BANGLA
    }
}

enum class ThemePreference {
    SYSTEM, LIGHT, DARK;

    companion object {
        fun fromString(raw: String?): ThemePreference =
            entries.firstOrNull { it.name == raw } ?: DARK
    }
}

enum class GameMode {
    LOCAL_PASS_AND_PLAY,
    ONLINE_MULTIPLAYER
}

enum class RegionFilter(val wireValue: String) {
    ALL("All"),
    BANGLADESH("Bangladesh"),
    INTERNATIONAL("International");

    companion object {
        fun fromWire(raw: String?): RegionFilter =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: ALL
    }
}

enum class DifficultyFilter(val wireValue: String) {
    MIXED("Mixed"),
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    companion object {
        fun fromWire(raw: String?): DifficultyFilter =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: MIXED
    }
}

enum class GamePhase(val wireValue: String) {
    LOBBY("lobby"),
    REVEAL("reveal"),
    CLUES("clues"),
    DISCUSSION("discussion"),
    VOTING("voting"),
    VOTE_RESULTS("vote_results"),
    IMPOSTER_GUESS("imposter_guess"),
    ROUND_RESULTS("round_results"),
    FINISHED("finished");

    companion object {
        fun fromWire(raw: String?): GamePhase =
            entries.firstOrNull { it.wireValue == raw } ?: LOBBY
    }
}

enum class PlayerRole(val wireValue: String) {
    CITIZEN("citizen"),
    IMPOSTER("imposter");

    companion object {
        fun fromWire(raw: String?): PlayerRole =
            entries.firstOrNull { it.wireValue == raw } ?: CITIZEN
    }
}

enum class RoundWinner(val wireValue: String) {
    CITIZENS("citizens"),
    IMPOSTER("imposter");

    companion object {
        fun fromWire(raw: String?): RoundWinner? =
            entries.firstOrNull { it.wireValue == raw }
    }
}

data class WordPair(
    val id: String,
    val region: String,
    val topic: String,
    val playerWord: String,
    val imposterWord: String,
    val difficulty: String,
    val custom: Boolean = false
)

data class KnowledgeFact(
    val topic: String,
    val region: String,
    val explanationEn: String,
    val explanationBn: String,
    val verifiedFactEn: String,
    val verifiedFactBn: String
)

data class PlayerAvatar(
    val id: Int,
    val emoji: String,
    val nameBn: String,
    val nameEn: String
)

val GAME_AVATARS = listOf(
    PlayerAvatar(0, "🐯", "রয়েল টাইগার", "Bengal Tiger"),
    PlayerAvatar(1, "🦅", "বাজপাখি", "Falcon"),
    PlayerAvatar(2, "🦊", "চতুর শিয়াল", "Clever Fox"),
    PlayerAvatar(3, "🦁", "সিংহ", "Lion"),
    PlayerAvatar(4, "🦉", "নিশাচর পেঁচা", "Night Owl"),
    PlayerAvatar(5, "🐬", "শুশুক", "River Dolphin"),
    PlayerAvatar(6, "🦚", "ময়ূর", "Peacock"),
    PlayerAvatar(7, "🕵️", "গোয়েন্দা", "Detective"),
    PlayerAvatar(8, "🧭", "অভিযাত্রী", "Explorer"),
    PlayerAvatar(9, "🌟", "ধ্রুবতারা", "North Star")
)

data class GameSettings(
    val minPlayers: Int = 3,
    val maxPlayers: Int = 10,
    val imposterCount: Int = 1,
    val totalRounds: Int = 5,
    val difficulty: DifficultyFilter = DifficultyFilter.MIXED,
    val region: RegionFilter = RegionFilter.ALL,
    val selectedTopics: Set<String> = emptySet(), // emptySet() means All Categories
    val clueTimerSeconds: Int = 45,
    val discussionTimerEnabled: Boolean = true,
    val discussionTimerSeconds: Int = 90,
    val votingTimerEnabled: Boolean = false,
    val votingTimerSeconds: Int = 45,
    val soundEnabled: Boolean = true
) {
    companion object {
        val ALLOWED_ROUND_COUNTS = listOf(3, 5, 7, 10)
        val ALLOWED_CLUE_TIMERS = listOf(30, 45, 60)

        fun maxAllowedImposters(playerCount: Int): Int = when {
            playerCount >= 9 -> 3
            playerCount >= 6 -> 2
            else -> 1
        }

        fun clampImposterCount(requested: Int, playerCount: Int): Int {
            val maxAllowed = maxAllowedImposters(playerCount.coerceAtLeast(3))
            return requested.coerceIn(1, maxAllowed)
        }
    }
}

data class GamePlayer(
    val id: String,
    val name: String,
    val avatarId: Int = 0,
    val score: Int = 0,
    val roundsWon: Int = 0,
    val connected: Boolean = true,
    val host: Boolean = false,
    val wordRevealed: Boolean = false,
    val clueCompleted: Boolean = false,
    val hasVoted: Boolean = false
)

data class RoundAssignment(
    val wordPair: WordPair,
    val imposterIds: Set<String>,
    val roles: Map<String, PlayerRole>,
    val assignedWords: Map<String, String>,
    val turnOrder: List<String>
)

data class VoteSummary(
    val tally: Map<String, Int>,
    val votesByVoter: Map<String, String>,
    val topCandidateIds: List<String>,
    val isTie: Boolean,
    val eliminatedPlayerId: String?
)

data class RoundResolution(
    val winner: RoundWinner,
    val imposterIds: Set<String>,
    val votedOutPlayerId: String?,
    val imposterFinalGuess: String?,
    val imposterGuessCorrect: Boolean?,
    val scoreDeltas: Map<String, Int>,
    val voteSummary: VoteSummary?
)

data class LocalGameState(
    val phase: GamePhase = GamePhase.LOBBY,
    val settings: GameSettings = GameSettings(),
    val players: List<GamePlayer> = listOf(
        GamePlayer(id = "p1", name = "Player 1", avatarId = 0, host = true),
        GamePlayer(id = "p2", name = "Player 2", avatarId = 1),
        GamePlayer(id = "p3", name = "Player 3", avatarId = 2)
    ),
    val currentRound: Int = 0,
    val usedPairIds: Set<String> = emptySet(),
    val currentAssignment: RoundAssignment? = null,
    val revealPlayerIndex: Int = 0,
    val isCurrentWordVisible: Boolean = false,
    val currentTurnIndex: Int = 0,
    val clueNotes: Map<String, String> = emptyMap(),
    val revoteRound: Int = 0, // 0 = first vote, 1 = revote
    val eligibleVoteCandidateIds: List<String> = emptyList(),
    val currentVoterIndex: Int = 0,
    val isBallotVisible: Boolean = false,
    val castVotes: Map<String, String> = emptyMap(),
    val latestVoteSummary: VoteSummary? = null,
    val latestResolution: RoundResolution? = null
)

data class UserPreferences(
    val language: AppLanguage = AppLanguage.BANGLA,
    val themePreference: ThemePreference = ThemePreference.DARK,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val defaultPlayerName: String = "",
    val defaultAvatarId: Int = 0
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

// --- Firestore Online Multiplayer DTOs (Zero-Trust Compliant) ---

@Keep
@IgnoreExtraProperties
data class OnlineRoomDto(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val roomName: String = "",
    val hostUid: String = "",
    val status: String = GamePhase.LOBBY.wireValue,
    val currentRound: Long = 0L,
    val totalRounds: Long = 5L,
    val maxPlayers: Long = 10L,
    val imposterCount: Long = 1L,
    val difficulty: String = DifficultyFilter.MIXED.wireValue,
    val region: String = RegionFilter.ALL.wireValue,
    val selectedTopics: List<String> = emptyList(),
    val clueTimerSeconds: Long = 45L,
    val discussionTimerEnabled: Boolean = true,
    val discussionTimerSeconds: Long = 90L,
    val votingTimerEnabled: Boolean = false,
    val votingTimerSeconds: Long = 45L,
    val memberUids: List<String> = emptyList(),
    val turnOrder: List<String> = emptyList(),
    val currentTurnIndex: Long = 0L,
    val revoteCount: Long = 0L,
    val eligibleCandidateUids: List<String> = emptyList(),
    val usedPairIds: List<String> = emptyList(),
    val playerWordHash: String = "",
    val votedOutUid: String? = null,
    val voteTally: Map<String, Long> = emptyMap(),
    val roundWinner: String? = null,
    val imposterFinalGuess: String? = null,
    val imposterGuessCorrect: Boolean? = null,
    val revealedPlayerWord: String? = null,
    val revealedImposterWord: String? = null,
    val revealedPairId: String? = null,
    val revealedTopic: String? = null,
    val revealedRegion: String? = null,
    val revealedDifficulty: String? = null,
    val revealedImposterUids: List<String> = emptyList(),
    @ServerTimestamp val phaseStartedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlinePlayerDto(
    @DocumentId val id: String = "",
    val uid: String = "",
    val roomCode: String = "",
    val memberUids: List<String> = emptyList(),
    val displayName: String = "",
    val avatarId: Long = 0L,
    val score: Long = 0L,
    val roundsWon: Long = 0L,
    val connected: Boolean = true,
    val host: Boolean = false,
    val wordRevealed: Boolean = false,
    val clueCompleted: Boolean = false,
    val hasVoted: Boolean = false,
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlayerSecretDto(
    @DocumentId val id: String = "",
    val uid: String = "",
    val roomCode: String = "",
    val round: Long = 0L,
    val assignedWord: String = "",
    val role: String = PlayerRole.CITIZEN.wireValue,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoundMetaDto(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostUid: String = "",
    val round: Long = 0L,
    val pairId: String = "",
    val topic: String = "",
    val region: String = "",
    val difficulty: String = "",
    val playerWord: String = "",
    val imposterWord: String = "",
    val imposterUids: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VoteRecordDto(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val hostUid: String = "",
    val memberUids: List<String> = emptyList(),
    val voterUid: String = "",
    val targetUid: String = "",
    val round: Long = 0L,
    val revote: Long = 0L,
    val revealed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineWordPairDto(
    @DocumentId val id: String = "",
    val pairId: String = "",
    val region: String = "",
    val topic: String = "",
    val playerWord: String = "",
    val imposterWord: String = "",
    val difficulty: String = "",
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
