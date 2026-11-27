package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.AuthRepository
import com.example.data.GameSound
import com.example.data.KnowledgeRepository
import com.example.data.OnlineGameRepository
import com.example.data.PreferencesRepository
import com.example.data.SoundEffectsPlayer
import com.example.data.WordRepository
import com.example.engine.GameEngine
import com.example.model.AppLanguage
import com.example.model.DifficultyFilter
import com.example.model.GameMode
import com.example.model.GamePhase
import com.example.model.GamePlayer
import com.example.model.GameSettings
import com.example.model.KnowledgeFact
import com.example.model.LocalGameState
import com.example.model.OnlinePlayerDto
import com.example.model.OnlineRoomDto
import com.example.model.PlayerRole
import com.example.model.PlayerSecretDto
import com.example.model.RegionFilter
import com.example.model.RoundWinner
import com.example.model.ThemePreference
import com.example.model.UiState
import com.example.model.UserPreferences
import com.example.model.VoteRecordDto
import com.example.model.VoteSummary
import com.example.model.WordPair
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnlineSessionSnapshot(
    val room: OnlineRoomDto? = null,
    val players: List<OnlinePlayerDto> = emptyList(),
    val mySecret: PlayerSecretDto? = null,
    val votes: List<VoteRecordDto> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModel(
    private val db: FirebaseFirestore,
    private val wordRepository: WordRepository,
    private val preferencesRepository: PreferencesRepository,
    private val onlineRepository: OnlineGameRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val wordPairs: StateFlow<List<WordPair>> = wordRepository.wordPairs
    val allTopics: StateFlow<List<String>> = wordRepository.allTopics

    private val _activeMode = MutableStateFlow(GameMode.LOCAL_PASS_AND_PLAY)
    val activeMode: StateFlow<GameMode> = _activeMode.asStateFlow()

    private val _localState = MutableStateFlow(LocalGameState())
    val localState: StateFlow<LocalGameState> = _localState.asStateFlow()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(Firebase.auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _activeRoomCode = MutableStateFlow<String?>(null)
    val activeRoomCode: StateFlow<String?> = _activeRoomCode.asStateFlow()

    private val _onlineSecretVisible = MutableStateFlow(false)
    val onlineSecretVisible: StateFlow<Boolean> = _onlineSecretVisible.asStateFlow()

    private val _actionLoading = MutableStateFlow(false)
    val actionLoading: StateFlow<Boolean> = _actionLoading.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _actionSuccess = MutableStateFlow<String?>(null)
    val actionSuccess: StateFlow<String?> = _actionSuccess.asStateFlow()

    // Countdown timer state
    private val _timerSeconds = MutableStateFlow(0)
    val timerSeconds: StateFlow<Int> = _timerSeconds.asStateFlow()

    private val _timerTotalSeconds = MutableStateFlow(45)
    val timerTotalSeconds: StateFlow<Int> = _timerTotalSeconds.asStateFlow()

    private val _timerPaused = MutableStateFlow(false)
    val timerPaused: StateFlow<Boolean> = _timerPaused.asStateFlow()

    private var timerJob: Job? = null

    val onlineSessionState: StateFlow<UiState<OnlineSessionSnapshot>> = combine(
        _currentUser,
        _activeRoomCode
    ) { user, roomCode -> user to roomCode }
        .flatMapLatest { (user, roomCode) ->
            if (user == null || user.uid.isBlank() || roomCode.isNullOrBlank()) {
                flowOf<UiState<OnlineSessionSnapshot>>(UiState.Success(OnlineSessionSnapshot()))
            } else {
                combine(
                    onlineRepository.observeRoom(roomCode),
                    onlineRepository.observePlayers(roomCode),
                    onlineRepository.observeMySecret(roomCode)
                ) { room, players, secret ->
                    Triple(room, players.sortedBy { it.joinedAt?.seconds ?: Long.MAX_VALUE }, secret)
                }.flatMapLatest { (room, players, secret) ->
                    val round = room?.currentRound?.toInt() ?: 0
                    val revote = room?.revoteCount?.toInt() ?: 0
                    val isHost = room?.hostUid == user.uid
                    if (room == null || round <= 0) {
                        flowOf(UiState.Success(OnlineSessionSnapshot(room, players, secret, emptyList())))
                    } else {
                        onlineRepository.observeVotesForRound(roomCode, round, revote, isHost)
                            .map<List<VoteRecordDto>, UiState<OnlineSessionSnapshot>> { votes ->
                                UiState.Success(OnlineSessionSnapshot(room, players, secret, votes))
                            }
                    }
                }.catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing online room", rootError)
                    emit(UiState.Error(rootError.message ?: "Failed to sync room"))
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _currentUser.value = user
        if (user == null) {
            _isAdmin.value = false
            _activeRoomCode.value = null
        } else {
            viewModelScope.launch {
                _isAdmin.value = AuthRepository.checkIsAdmin(db, user)
            }
        }
    }

    init {
        Firebase.auth.addAuthStateListener(authListener)
        viewModelScope.launch {
            wordRepository.loadWordPairs()
        }
        viewModelScope.launch {
            val user = Firebase.auth.currentUser
            if (user != null) {
                _isAdmin.value = AuthRepository.checkIsAdmin(db, user)
            }
        }
        // Automatically sync memberUids on host & finalize imposter final guess when non-host imposter submits
        viewModelScope.launch {
            onlineSessionState.collectLatest { state ->
                val snap = (state as? UiState.Success)?.data ?: return@collectLatest
                val room = snap.room ?: return@collectLatest
                val uid = _currentUser.value?.uid ?: return@collectLatest
                if (room.hostUid == uid) {
                    val roomMembers = room.memberUids.toSet()
                    if (roomMembers.isNotEmpty() &&
                        snap.players.any { it.memberUids.toSet() != roomMembers }
                    ) {
                        onlineRepository.syncMemberUidsAcrossPlayers(room.roomCode, room.memberUids)
                    }
                    if (room.status == GamePhase.IMPOSTER_GUESS.wireValue &&
                        !room.imposterFinalGuess.isNullOrBlank()
                    ) {
                        onlineRepository.finalizeImposterGuessAsHost(room, snap.players)
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        Firebase.auth.removeAuthStateListener(authListener)
        timerJob?.cancel()
    }

    // --- Sound & Preferences ---

    fun playSound(sound: GameSound) {
        val enabled = preferences.value.soundEnabled && _localState.value.settings.soundEnabled
        SoundEffectsPlayer.play(sound, enabled)
    }

    fun toggleLanguage() {
        val next = if (preferences.value.language == AppLanguage.BANGLA) {
            AppLanguage.ENGLISH
        } else {
            AppLanguage.BANGLA
        }
        viewModelScope.launch { preferencesRepository.setLanguage(next) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesRepository.setLanguage(language) }
    }

    fun setTheme(theme: ThemePreference) {
        viewModelScope.launch { preferencesRepository.setTheme(theme) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEnabled(enabled) }
        _localState.update { it.copy(settings = it.settings.copy(soundEnabled = enabled)) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun savePlayerProfile(name: String, avatarId: Int) {
        viewModelScope.launch { preferencesRepository.setPlayerProfile(name.trim(), avatarId) }
    }

    fun clearMessages() {
        _actionError.value = null
        _actionSuccess.value = null
    }

    fun setActiveMode(mode: GameMode) {
        _activeMode.value = mode
    }

    // --- Countdown Timer ---

    fun startTimer(seconds: Int) {
        timerJob?.cancel()
        _timerPaused.value = false
        _timerTotalSeconds.value = seconds.coerceAtLeast(1)
        _timerSeconds.value = seconds.coerceAtLeast(0)
        if (seconds <= 0) return
        timerJob = viewModelScope.launch {
            while (_timerSeconds.value > 0) {
                delay(1000L)
                if (!_timerPaused.value && _timerSeconds.value > 0) {
                    _timerSeconds.value = _timerSeconds.value - 1
                    if (_timerSeconds.value == 5 || _timerSeconds.value == 0) {
                        playSound(GameSound.ALERT)
                    }
                }
            }
        }
    }

    fun toggleTimerPause() {
        _timerPaused.value = !_timerPaused.value
    }

    fun stopTimer() {
        timerJob?.cancel()
        _timerSeconds.value = 0
    }

    // --- Local Pass & Play Lobby Management ---

    fun addLocalPlayer(name: String, avatarId: Int) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        _localState.update { state ->
            if (state.players.size >= 10) return@update state
            val nextId = "p${System.currentTimeMillis()}_${state.players.size + 1}"
            val updatedPlayers = state.players + GamePlayer(
                id = nextId,
                name = clean.take(24),
                avatarId = avatarId.coerceIn(0, 9),
                host = state.players.isEmpty()
            )
            state.copy(players = updatedPlayers)
        }
        playSound(GameSound.TAP)
    }

    fun removeLocalPlayer(playerId: String) {
        _localState.update { state ->
            if (state.players.size <= 3) return@update state
            val remaining = state.players.filterNot { it.id == playerId }
            val fixedHost = if (remaining.none { it.host } && remaining.isNotEmpty()) {
                remaining.mapIndexed { idx, p -> p.copy(host = idx == 0) }
            } else remaining
            val clampedImposters = GameSettings.clampImposterCount(state.settings.imposterCount, fixedHost.size)
            state.copy(
                players = fixedHost,
                settings = state.settings.copy(imposterCount = clampedImposters)
            )
        }
    }

    fun updateLocalPlayer(playerId: String, name: String, avatarId: Int) {
        val clean = name.trim().take(24)
        if (clean.isEmpty()) return
        _localState.update { state ->
            state.copy(
                players = state.players.map {
                    if (it.id == playerId) it.copy(name = clean, avatarId = avatarId.coerceIn(0, 9)) else it
                }
            )
        }
    }

    fun updateLocalSettings(newSettings: GameSettings) {
        _localState.update { state ->
            val clampedImposters = GameSettings.clampImposterCount(newSettings.imposterCount, state.players.size)
            state.copy(settings = newSettings.copy(imposterCount = clampedImposters))
        }
    }

    // --- Local Pass & Play Round Lifecycle ---

    fun startLocalMatchOrNextRound(resetMatchProgress: Boolean = false) {
        val pairs = wordPairs.value
        if (pairs.isEmpty()) {
            _actionError.value = "Word pairs are still loading."
            return
        }
        _localState.update { state ->
            if (state.players.size < 3) return@update state
            val basePlayers = if (resetMatchProgress) {
                state.players.map { it.copy(score = 0, roundsWon = 0, wordRevealed = false, clueCompleted = false, hasVoted = false) }
            } else {
                state.players.map { it.copy(wordRevealed = false, clueCompleted = false, hasVoted = false) }
            }
            val baseRound = if (resetMatchProgress || state.phase == GamePhase.FINISHED) 0 else state.currentRound
            val usedIds = if (resetMatchProgress || state.phase == GamePhase.FINISHED) emptySet() else state.usedPairIds

            val chosenPair = GameEngine.selectWordPair(pairs, usedIds, state.settings)
            val assignment = GameEngine.assignRoundRoles(basePlayers, chosenPair, state.settings.imposterCount)

            state.copy(
                phase = GamePhase.REVEAL,
                players = basePlayers,
                currentRound = baseRound + 1,
                usedPairIds = usedIds + chosenPair.id,
                currentAssignment = assignment,
                revealPlayerIndex = 0,
                isCurrentWordVisible = false,
                currentTurnIndex = 0,
                clueNotes = emptyMap(),
                revoteRound = 0,
                eligibleVoteCandidateIds = basePlayers.map { it.id },
                currentVoterIndex = 0,
                isBallotVisible = false,
                castVotes = emptyMap(),
                latestVoteSummary = null,
                latestResolution = null
            )
        }
        playSound(GameSound.TAP)
    }

    fun revealCurrentLocalPlayerWord() {
        _localState.update { it.copy(isCurrentWordVisible = true) }
        playSound(GameSound.REVEAL)
    }

    fun hideAndAdvanceLocalReveal() {
        var movedToClues = false
        var clueTimer = 45
        _localState.update { state ->
            val currentPlayer = state.players.getOrNull(state.revealPlayerIndex)
            val updatedPlayers = state.players.map {
                if (it.id == currentPlayer?.id) it.copy(wordRevealed = true) else it
            }
            val nextIdx = state.revealPlayerIndex + 1
            if (nextIdx >= updatedPlayers.size) {
                movedToClues = true
                clueTimer = state.settings.clueTimerSeconds
                state.copy(
                    players = updatedPlayers,
                    isCurrentWordVisible = false,
                    phase = GamePhase.CLUES,
                    currentTurnIndex = 0
                )
            } else {
                state.copy(
                    players = updatedPlayers,
                    revealPlayerIndex = nextIdx,
                    isCurrentWordVisible = false
                )
            }
        }
        playSound(GameSound.HIDE)
        if (movedToClues) {
            startTimer(clueTimer)
        }
    }

    fun completeLocalClueTurn(note: String = "") {
        var nextPhaseIsDiscussion = false
        var discussionTimer = 0
        var clueTimer = 45
        _localState.update { state ->
            val turnOrder = state.currentAssignment?.turnOrder ?: state.players.map { it.id }
            val currentSpeakerId = turnOrder.getOrNull(state.currentTurnIndex) ?: return@update state
            val updatedNotes = if (note.isNotBlank()) {
                state.clueNotes + (currentSpeakerId to note.trim())
            } else state.clueNotes
            val updatedPlayers = state.players.map {
                if (it.id == currentSpeakerId) it.copy(clueCompleted = true) else it
            }
            val nextTurn = state.currentTurnIndex + 1
            if (nextTurn >= turnOrder.size) {
                nextPhaseIsDiscussion = true
                discussionTimer = if (state.settings.discussionTimerEnabled) state.settings.discussionTimerSeconds else 0
                state.copy(
                    players = updatedPlayers,
                    clueNotes = updatedNotes,
                    currentTurnIndex = nextTurn,
                    phase = GamePhase.DISCUSSION
                )
            } else {
                clueTimer = state.settings.clueTimerSeconds
                state.copy(
                    players = updatedPlayers,
                    clueNotes = updatedNotes,
                    currentTurnIndex = nextTurn
                )
            }
        }
        playSound(GameSound.TAP)
        if (nextPhaseIsDiscussion) {
            if (discussionTimer > 0) startTimer(discussionTimer) else stopTimer()
        } else {
            startTimer(clueTimer)
        }
    }

    fun proceedLocalToVoting() {
        stopTimer()
        val votingTimer = _localState.value.settings.let {
            if (it.votingTimerEnabled) it.votingTimerSeconds else 0
        }
        _localState.update { state ->
            state.copy(
                phase = GamePhase.VOTING,
                revoteRound = 0,
                eligibleVoteCandidateIds = state.players.map { it.id },
                currentVoterIndex = 0,
                isBallotVisible = false,
                castVotes = emptyMap(),
                latestVoteSummary = null
            )
        }
        if (votingTimer > 0) startTimer(votingTimer)
        playSound(GameSound.TAP)
    }

    fun openLocalBallot() {
        _localState.update { it.copy(isBallotVisible = true) }
        playSound(GameSound.TAP)
    }

    fun submitLocalVote(targetPlayerId: String) {
        var votingComplete = false
        _localState.update { state ->
            val voter = state.players.getOrNull(state.currentVoterIndex) ?: return@update state
            if (voter.id == targetPlayerId) return@update state
            val updatedVotes = state.castVotes + (voter.id to targetPlayerId)
            val updatedPlayers = state.players.map {
                if (it.id == voter.id) it.copy(hasVoted = true) else it
            }
            val nextVoter = state.currentVoterIndex + 1
            if (nextVoter >= updatedPlayers.size) {
                votingComplete = true
                val summary = GameEngine.tallyVotes(updatedVotes, state.eligibleVoteCandidateIds)
                val assignment = state.currentAssignment!!
                if (summary.isTie && state.revoteRound == 0) {
                    // First tie -> show tie result & revote button
                    state.copy(
                        players = updatedPlayers,
                        castVotes = updatedVotes,
                        isBallotVisible = false,
                        latestVoteSummary = summary,
                        phase = GamePhase.VOTE_RESULTS
                    )
                } else if (summary.isTie) {
                    // Second tie -> Imposter wins immediately
                    val res = GameEngine.resolveAfterSecondTie(updatedPlayers, assignment.imposterIds, summary)
                    val scoredPlayers = GameEngine.applyScores(updatedPlayers, res)
                    state.copy(
                        players = scoredPlayers,
                        castVotes = updatedVotes,
                        isBallotVisible = false,
                        latestVoteSummary = summary,
                        latestResolution = res,
                        phase = GamePhase.VOTE_RESULTS
                    )
                } else {
                    val votedOut = summary.eliminatedPlayerId!!
                    if (votedOut in assignment.imposterIds) {
                        // Imposter caught -> Vote Results then Final Guess
                        state.copy(
                            players = updatedPlayers,
                            castVotes = updatedVotes,
                            isBallotVisible = false,
                            latestVoteSummary = summary,
                            phase = GamePhase.VOTE_RESULTS
                        )
                    } else {
                        // Wrong player voted out -> Imposter wins immediately
                        val res = GameEngine.resolveWrongVoteOut(updatedPlayers, assignment.imposterIds, votedOut, summary)
                        val scoredPlayers = GameEngine.applyScores(updatedPlayers, res)
                        state.copy(
                            players = scoredPlayers,
                            castVotes = updatedVotes,
                            isBallotVisible = false,
                            latestVoteSummary = summary,
                            latestResolution = res,
                            phase = GamePhase.VOTE_RESULTS
                        )
                    }
                }
            } else {
                state.copy(
                    players = updatedPlayers,
                    castVotes = updatedVotes,
                    currentVoterIndex = nextVoter,
                    isBallotVisible = false
                )
            }
        }
        playSound(GameSound.VOTE_CAST)
        if (votingComplete) stopTimer()
    }

    fun startLocalRevote() {
        val votingTimer = _localState.value.settings.let {
            if (it.votingTimerEnabled) it.votingTimerSeconds else 0
        }
        _localState.update { state ->
            val tiedCandidates = state.latestVoteSummary?.topCandidateIds ?: state.players.map { it.id }
            state.copy(
                phase = GamePhase.VOTING,
                revoteRound = 1,
                eligibleVoteCandidateIds = tiedCandidates,
                currentVoterIndex = 0,
                isBallotVisible = false,
                castVotes = emptyMap(),
                players = state.players.map { it.copy(hasVoted = false) }
            )
        }
        if (votingTimer > 0) startTimer(votingTimer)
        playSound(GameSound.TAP)
    }

    fun proceedLocalAfterVoteResults() {
        _localState.update { state ->
            val res = state.latestResolution
            if (res != null) {
                val targetPhase = if (state.currentRound >= state.settings.totalRounds) {
                    GamePhase.FINISHED
                } else {
                    GamePhase.ROUND_RESULTS
                }
                state.copy(phase = targetPhase)
            } else {
                state.copy(phase = GamePhase.IMPOSTER_GUESS)
            }
        }
        val phase = _localState.value.phase
        if (phase == GamePhase.ROUND_RESULTS || phase == GamePhase.FINISHED) {
            playSound(GameSound.VICTORY)
        }
    }

    fun submitLocalImposterGuess(guess: String) {
        _localState.update { state ->
            val assignment = state.currentAssignment ?: return@update state
            val summary = state.latestVoteSummary ?: return@update state
            val votedOutId = summary.eliminatedPlayerId ?: assignment.imposterIds.first()
            val res = GameEngine.resolveAfterImposterGuess(
                players = state.players,
                imposterIds = assignment.imposterIds,
                votedOutImposterId = votedOutId,
                guess = guess,
                actualPlayerWord = assignment.wordPair.playerWord,
                voteSummary = summary
            )
            val scoredPlayers = GameEngine.applyScores(state.players, res)
            val targetPhase = if (state.currentRound >= state.settings.totalRounds) {
                GamePhase.FINISHED
            } else {
                GamePhase.ROUND_RESULTS
            }
            state.copy(
                players = scoredPlayers,
                latestResolution = res,
                phase = targetPhase
            )
        }
        playSound(GameSound.VICTORY)
    }

    fun returnLocalToLobby(resetScores: Boolean = false) {
        stopTimer()
        _localState.update { state ->
            state.copy(
                phase = GamePhase.LOBBY,
                currentRound = if (resetScores) 0 else state.currentRound,
                usedPairIds = if (resetScores) emptySet() else state.usedPairIds,
                players = state.players.map {
                    it.copy(
                        score = if (resetScores) 0 else it.score,
                        roundsWon = if (resetScores) 0 else it.roundsWon,
                        wordRevealed = false,
                        clueCompleted = false,
                        hasVoted = false
                    )
                },
                currentAssignment = null,
                latestVoteSummary = null,
                latestResolution = null
            )
        }
    }

    // --- Online Multiplayer Actions ---

    fun createOnlineRoom(
        roomName: String,
        hostNickname: String,
        avatarId: Int,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            _actionLoading.value = true
            _actionError.value = null
            val settings = _localState.value.settings
            val res = onlineRepository.createRoom(roomName, hostNickname, avatarId, settings)
            _actionLoading.value = false
            res.onSuccess { code ->
                _activeMode.value = GameMode.ONLINE_MULTIPLAYER
                _activeRoomCode.value = code
                _onlineSecretVisible.value = false
                savePlayerProfile(hostNickname, avatarId)
                onCreated(code)
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to create room"
            }
        }
    }

    fun joinOnlineRoom(
        roomCode: String,
        nickname: String,
        avatarId: Int,
        onJoined: (String) -> Unit
    ) {
        viewModelScope.launch {
            _actionLoading.value = true
            _actionError.value = null
            val res = onlineRepository.joinRoom(roomCode, nickname, avatarId)
            _actionLoading.value = false
            res.onSuccess { code ->
                _activeMode.value = GameMode.ONLINE_MULTIPLAYER
                _activeRoomCode.value = code
                _onlineSecretVisible.value = false
                savePlayerProfile(nickname, avatarId)
                onJoined(code)
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to join room"
            }
        }
    }

    fun updateOnlineSettings(roomCode: String, settings: GameSettings, playerCount: Int) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = onlineRepository.updateSettings(roomCode, settings, playerCount)
            _actionLoading.value = false
            res.onFailure { _actionError.value = it.localizedMessage ?: "Failed to save settings" }
        }
    }

    fun startOnlineRound(room: OnlineRoomDto, players: List<OnlinePlayerDto>) {
        viewModelScope.launch {
            _actionLoading.value = true
            _actionError.value = null
            _onlineSecretVisible.value = false
            val res = onlineRepository.startNewRound(room, players, wordPairs.value)
            _actionLoading.value = false
            res.onFailure { _actionError.value = it.localizedMessage ?: "Failed to start round" }
        }
    }

    fun toggleOnlineSecretVisible() {
        _onlineSecretVisible.value = !_onlineSecretVisible.value
        playSound(if (_onlineSecretVisible.value) GameSound.REVEAL else GameSound.HIDE)
    }

    fun markOnlineWordReady(roomCode: String) {
        viewModelScope.launch {
            onlineRepository.markWordReady(roomCode).onFailure {
                _actionError.value = it.localizedMessage
            }
        }
    }

    fun advanceOnlineToClues(room: OnlineRoomDto) {
        viewModelScope.launch {
            onlineRepository.advancePhase(room.roomCode, GamePhase.CLUES).onSuccess {
                startTimer(room.clueTimerSeconds.toInt())
            }.onFailure {
                _actionError.value = it.localizedMessage
            }
        }
    }

    fun advanceOnlineClueTurn(room: OnlineRoomDto, speakerUid: String) {
        viewModelScope.launch {
            onlineRepository.advanceClueTurn(room, speakerUid).onSuccess {
                val nextIdx = room.currentTurnIndex.toInt() + 1
                if (nextIdx >= room.turnOrder.size) {
                    if (room.discussionTimerEnabled) startTimer(room.discussionTimerSeconds.toInt()) else stopTimer()
                } else {
                    startTimer(room.clueTimerSeconds.toInt())
                }
            }.onFailure {
                _actionError.value = it.localizedMessage
            }
        }
    }

    fun proceedOnlineToVoting(room: OnlineRoomDto) {
        stopTimer()
        viewModelScope.launch {
            onlineRepository.advancePhase(room.roomCode, GamePhase.VOTING).onSuccess {
                if (room.votingTimerEnabled) startTimer(room.votingTimerSeconds.toInt())
            }.onFailure {
                _actionError.value = it.localizedMessage
            }
        }
    }

    fun castOnlineVote(room: OnlineRoomDto, targetUid: String) {
        viewModelScope.launch {
            _actionLoading.value = true
            val res = onlineRepository.castVote(room, targetUid)
            _actionLoading.value = false
            res.onSuccess { playSound(GameSound.VOTE_CAST) }
                .onFailure { _actionError.value = it.localizedMessage ?: "Vote failed" }
        }
    }

    fun tallyOnlineVotes(room: OnlineRoomDto, players: List<OnlinePlayerDto>) {
        stopTimer()
        viewModelScope.launch {
            _actionLoading.value = true
            val res = onlineRepository.tallyOnlineVotes(room, players)
            _actionLoading.value = false
            res.onFailure { _actionError.value = it.localizedMessage ?: "Failed to tally votes" }
        }
    }

    fun startOnlineRevote(room: OnlineRoomDto, players: List<OnlinePlayerDto>) {
        viewModelScope.launch {
            _actionLoading.value = true
            onlineRepository.startRevote(room, players).onFailure {
                _actionError.value = it.localizedMessage
            }
            _actionLoading.value = false
        }
    }

    fun proceedOnlineToImposterGuess(roomCode: String) {
        viewModelScope.launch {
            onlineRepository.advancePhase(roomCode, GamePhase.IMPOSTER_GUESS).onFailure {
                _actionError.value = it.localizedMessage
            }
        }
    }

    fun submitOnlineImposterGuess(room: OnlineRoomDto, players: List<OnlinePlayerDto>, guess: String) {
        viewModelScope.launch {
            _actionLoading.value = true
            onlineRepository.submitOnlineImposterGuess(room, players, guess)
                .onSuccess { playSound(GameSound.VICTORY) }
                .onFailure { _actionError.value = it.localizedMessage ?: "Failed to submit guess" }
            _actionLoading.value = false
        }
    }

    fun returnOnlineToLobby(roomCode: String, resetScores: Boolean, players: List<OnlinePlayerDto>) {
        stopTimer()
        viewModelScope.launch {
            onlineRepository.returnToLobby(roomCode, resetScores, players).onFailure {
                _actionError.value = it.localizedMessage
            }
        }
    }

    fun leaveOnlineRoom() {
        val code = _activeRoomCode.value
        if (!code.isNullOrBlank()) {
            viewModelScope.launch {
                onlineRepository.setConnectionStatus(code, false)
            }
        }
        stopTimer()
        _activeRoomCode.value = null
        _activeMode.value = GameMode.LOCAL_PASS_AND_PLAY
    }

    // --- Admin Word Bank Operations ---

    fun addOrUpdateWordPair(pair: WordPair) {
        viewModelScope.launch {
            _actionLoading.value = true
            val localRes = wordRepository.addOrUpdatePair(pair)
            localRes.onSuccess { saved ->
                if (_isAdmin.value && _currentUser.value != null) {
                    onlineRepository.saveCloudWordPair(saved)
                }
                _actionSuccess.value = "Saved ${saved.id}"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Invalid word pair"
            }
            _actionLoading.value = false
        }
    }

    fun deleteWordPair(pairId: String) {
        viewModelScope.launch {
            _actionLoading.value = true
            wordRepository.deletePair(pairId).onSuccess {
                if (_isAdmin.value && _currentUser.value != null) {
                    onlineRepository.deleteCloudWordPair(pairId)
                }
                _actionSuccess.value = "Deleted $pairId"
            }.onFailure {
                _actionError.value = it.localizedMessage
            }
            _actionLoading.value = false
        }
    }

    fun importWordPairsJson(jsonText: String) {
        viewModelScope.launch {
            _actionLoading.value = true
            wordRepository.importJson(jsonText).onSuccess { count ->
                _actionSuccess.value = "Imported $count word pairs"
            }.onFailure {
                _actionError.value = it.localizedMessage ?: "Import failed"
            }
            _actionLoading.value = false
        }
    }

    fun resetWordPairsTo500() {
        viewModelScope.launch {
            _actionLoading.value = true
            wordRepository.resetToBundled500().onSuccess { count ->
                _actionSuccess.value = "Restored $count original pairs"
            }
            _actionLoading.value = false
        }
    }

    fun exportWordPairsJson(): String = wordRepository.exportToJsonString()

    fun generateNextCustomPairId(): String = wordRepository.generateNextCustomId()

    fun getKnowledgeForCurrentRound(onlineRoom: OnlineRoomDto?): KnowledgeFact {
        val pair = if (_activeMode.value == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
            WordPair(
                id = onlineRoom.revealedPairId ?: "",
                region = onlineRoom.revealedRegion ?: "Bangladesh",
                topic = onlineRoom.revealedTopic ?: "General Knowledge",
                playerWord = onlineRoom.revealedPlayerWord ?: "",
                imposterWord = onlineRoom.revealedImposterWord ?: "",
                difficulty = onlineRoom.revealedDifficulty ?: "Easy"
            )
        } else {
            _localState.value.currentAssignment?.wordPair ?: WordPair(
                id = "BDG-001",
                region = "Bangladesh",
                topic = "Bangladeshi Cricketers",
                playerWord = "Shakib Al Hasan",
                imposterWord = "Cricketer",
                difficulty = "Easy"
            )
        }
        return KnowledgeRepository.getKnowledgeForPair(pair)
    }

    companion object {
        private const val TAG = "GameViewModel"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) {
                    "APPLICATION_KEY missing"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                GameViewModel(
                    db = db,
                    wordRepository = WordRepository(app),
                    preferencesRepository = PreferencesRepository(app),
                    onlineRepository = OnlineGameRepository(db)
                )
            }
        }
    }
}
