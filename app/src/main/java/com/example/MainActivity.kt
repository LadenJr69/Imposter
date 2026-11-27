package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.localization.AppStrings
import com.example.model.DifficultyFilter
import com.example.model.GameMode
import com.example.model.GamePhase
import com.example.model.GamePlayer
import com.example.model.GameSettings
import com.example.model.PlayerRole
import com.example.model.RegionFilter
import com.example.model.UiState
import com.example.ui.screens.AdminWordsScreen
import com.example.ui.screens.ClueRoundScreen
import com.example.ui.screens.CreateRoomScreen
import com.example.ui.screens.DiscussionScreen
import com.example.ui.screens.GameSettingsScreen
import com.example.ui.screens.GoogleSignInGateScreen
import com.example.ui.screens.HowToPlayScreen
import com.example.ui.screens.ImposterFinalGuessScreen
import com.example.ui.screens.JoinRoomScreen
import com.example.ui.screens.KnowledgeCardScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.screens.SecretWordRevealScreen
import com.example.ui.screens.UserSettingsScreen
import com.example.ui.screens.VotingResultsScreen
import com.example.ui.screens.VotingScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.screens.WinnerAnnouncementScreen
import com.example.ui.theme.DeshChiniTheme
import com.example.ui.theme.ErrorStateCard
import com.example.ui.theme.LoadingOverlayBox
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.OnlineSessionSnapshot

object Routes {
    const val WELCOME = "welcome"
    const val CREATE_ROOM = "create_room"
    const val JOIN_ROOM = "join_room"
    const val LOBBY = "lobby"
    const val GAME_SETTINGS = "game_settings"
    const val WORD_REVEAL = "word_reveal"
    const val CLUE_ROUND = "clue_round"
    const val DISCUSSION = "discussion"
    const val VOTING = "voting"
    const val VOTE_RESULTS = "vote_results"
    const val IMPOSTER_GUESS = "imposter_guess"
    const val WINNER = "winner"
    const val KNOWLEDGE = "knowledge"
    const val LEADERBOARD = "leaderboard"
    const val HOW_TO_PLAY = "how_to_play"
    const val USER_SETTINGS = "user_settings"
    const val ADMIN_WORDS = "admin_words"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GameViewModel = viewModel(factory = GameViewModel.Factory)
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()

            DeshChiniTheme(themePreference = prefs.themePreference) {
                DeshChiniApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DeshChiniApp(viewModel: GameViewModel) {
    val navController = rememberNavController()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val strings = remember(prefs.language) { AppStrings.get(prefs.language) }

    val activeMode by viewModel.activeMode.collectAsStateWithLifecycle()
    val localState by viewModel.localState.collectAsStateWithLifecycle()
    val wordPairs by viewModel.wordPairs.collectAsStateWithLifecycle()
    val allTopics by viewModel.allTopics.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val activeRoomCode by viewModel.activeRoomCode.collectAsStateWithLifecycle()
    val onlineSessionState by viewModel.onlineSessionState.collectAsStateWithLifecycle()
    val onlineSecretVisible by viewModel.onlineSecretVisible.collectAsStateWithLifecycle()
    val actionLoading by viewModel.actionLoading.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val timerTotalSeconds by viewModel.timerTotalSeconds.collectAsStateWithLifecycle()
    val timerPaused by viewModel.timerPaused.collectAsStateWithLifecycle()

    val onlineSnapshot = (onlineSessionState as? UiState.Success)?.data ?: OnlineSessionSnapshot()
    val onlineRoom = onlineSnapshot.room
    val onlinePlayers = onlineSnapshot.players

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var confirmExitToLobby by remember { mutableStateOf(false) }

    val activePhase = if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
        GamePhase.fromWire(onlineRoom.status)
    } else {
        localState.phase
    }

    val gameplayRoutes = setOf(
        Routes.LOBBY,
        Routes.WORD_REVEAL,
        Routes.CLUE_ROUND,
        Routes.DISCUSSION,
        Routes.VOTING,
        Routes.VOTE_RESULTS,
        Routes.IMPOSTER_GUESS,
        Routes.WINNER
    )

    // Keep gameplay screen synchronized with current game phase
    LaunchedEffect(activePhase, activeMode, activeRoomCode, currentRoute) {
        if (currentRoute in gameplayRoutes) {
            val targetRoute = when (activePhase) {
                GamePhase.LOBBY -> Routes.LOBBY
                GamePhase.REVEAL -> Routes.WORD_REVEAL
                GamePhase.CLUES -> Routes.CLUE_ROUND
                GamePhase.DISCUSSION -> Routes.DISCUSSION
                GamePhase.VOTING -> Routes.VOTING
                GamePhase.VOTE_RESULTS -> Routes.VOTE_RESULTS
                GamePhase.IMPOSTER_GUESS -> Routes.IMPOSTER_GUESS
                GamePhase.ROUND_RESULTS, GamePhase.FINISHED -> Routes.WINNER
            }
            if (currentRoute != targetRoute) {
                navController.navigate(targetRoute) {
                    popUpTo(Routes.LOBBY) { inclusive = false }
                    launchSingleTop = true
                }
            }
        }
    }

    // Start online timer when turn or phase shifts
    LaunchedEffect(onlineRoom?.status, onlineRoom?.currentTurnIndex) {
        if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
            when (GamePhase.fromWire(onlineRoom.status)) {
                GamePhase.CLUES -> viewModel.startTimer(onlineRoom.clueTimerSeconds.toInt())
                GamePhase.DISCUSSION -> {
                    if (onlineRoom.discussionTimerEnabled) {
                        viewModel.startTimer(onlineRoom.discussionTimerSeconds.toInt())
                    } else viewModel.stopTimer()
                }
                GamePhase.VOTING -> {
                    if (onlineRoom.votingTimerEnabled) {
                        viewModel.startTimer(onlineRoom.votingTimerSeconds.toInt())
                    } else viewModel.stopTimer()
                }
                else -> viewModel.stopTimer()
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.WELCOME,
        enterTransition = { fadeIn(tween(120)) },
        exitTransition = { fadeOut(tween(90)) },
        popEnterTransition = { fadeIn(tween(120)) },
        popExitTransition = { fadeOut(tween(90)) }
    ) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                strings = strings,
                language = prefs.language,
                hapticsEnabled = prefs.hapticsEnabled,
                wordCount = wordPairs.size,
                onToggleLanguage = { viewModel.toggleLanguage() },
                onPlayLocal = {
                    viewModel.setActiveMode(GameMode.LOCAL_PASS_AND_PLAY)
                    viewModel.returnLocalToLobby(resetScores = false)
                    navController.navigate(Routes.LOBBY)
                },
                onCreateOnlineRoom = {
                    viewModel.clearMessages()
                    navController.navigate(Routes.CREATE_ROOM)
                },
                onJoinOnlineRoom = {
                    viewModel.clearMessages()
                    navController.navigate(Routes.JOIN_ROOM)
                },
                onHowToPlay = { navController.navigate(Routes.HOW_TO_PLAY) },
                onUserSettings = { navController.navigate(Routes.USER_SETTINGS) }
            )
        }

        composable(Routes.CREATE_ROOM) {
            val user = currentUser
            if (user == null) {
                GoogleSignInGateScreen(
                    title = strings.createRoomTitle,
                    strings = strings,
                    onBack = { navController.popBackStack() },
                    onSignedIn = {}
                )
            } else {
                key(user.uid) {
                    CreateRoomScreen(
                        strings = strings,
                        currentUser = user,
                        defaultName = prefs.defaultPlayerName,
                        defaultAvatarId = prefs.defaultAvatarId,
                        isLoading = actionLoading,
                        errorMessage = actionError,
                        onBack = { navController.popBackStack() },
                        onCreateRoom = { roomName, nickname, avatarId ->
                            viewModel.createOnlineRoom(roomName, nickname, avatarId) {
                                navController.navigate(Routes.LOBBY) {
                                    popUpTo(Routes.CREATE_ROOM) { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }
        }

        composable(Routes.JOIN_ROOM) {
            val user = currentUser
            if (user == null) {
                GoogleSignInGateScreen(
                    title = strings.joinRoomTitle,
                    strings = strings,
                    onBack = { navController.popBackStack() },
                    onSignedIn = {}
                )
            } else {
                key(user.uid) {
                    JoinRoomScreen(
                        strings = strings,
                        currentUser = user,
                        defaultName = prefs.defaultPlayerName,
                        defaultAvatarId = prefs.defaultAvatarId,
                        isLoading = actionLoading,
                        errorMessage = actionError,
                        onBack = { navController.popBackStack() },
                        onJoinRoom = { code, nickname, avatarId ->
                            viewModel.joinOnlineRoom(code, nickname, avatarId) {
                                navController.navigate(Routes.LOBBY) {
                                    popUpTo(Routes.JOIN_ROOM) { inclusive = true }
                                }
                            }
                        }
                    )
                }
            }
        }

        composable(Routes.LOBBY) {
            if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineSessionState is UiState.Loading) {
                LoadingOverlayBox(strings.loading)
            } else if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineSessionState is UiState.Error) {
                val msg = (onlineSessionState as UiState.Error).message
                ErrorStateCard(
                    message = msg,
                    onRetry = {
                        viewModel.leaveOnlineRoom()
                        navController.popBackStack(Routes.WELCOME, false)
                    },
                    retryLabel = strings.back
                )
            } else {
                LobbyScreen(
                    strings = strings,
                    mode = activeMode,
                    localPlayers = localState.players,
                    localSettings = localState.settings,
                    onlineRoom = onlineRoom,
                    onlinePlayers = onlinePlayers,
                    currentUserId = currentUser?.uid,
                    errorMessage = actionError,
                    onBack = {
                        if (activeMode == GameMode.ONLINE_MULTIPLAYER) {
                            viewModel.leaveOnlineRoom()
                        }
                        navController.popBackStack(Routes.WELCOME, false)
                    },
                    onAddLocalPlayer = { name, avatar -> viewModel.addLocalPlayer(name, avatar) },
                    onRemoveLocalPlayer = { id -> viewModel.removeLocalPlayer(id) },
                    onUpdateLocalPlayer = { id, name, avatar -> viewModel.updateLocalPlayer(id, name, avatar) },
                    onOpenGameSettings = { navController.navigate(Routes.GAME_SETTINGS) },
                    onOpenLeaderboard = { navController.navigate(Routes.LEADERBOARD) },
                    onStartGame = {
                        if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
                            viewModel.startOnlineRound(onlineRoom, onlinePlayers)
                        } else {
                            viewModel.startLocalMatchOrNextRound(resetMatchProgress = localState.phase == GamePhase.FINISHED)
                        }
                    }
                )
            }
        }

        composable(Routes.GAME_SETTINGS) {
            val initial = if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
                GameSettings(
                    maxPlayers = onlineRoom.maxPlayers.toInt(),
                    imposterCount = onlineRoom.imposterCount.toInt(),
                    totalRounds = onlineRoom.totalRounds.toInt(),
                    difficulty = DifficultyFilter.fromWire(onlineRoom.difficulty),
                    region = RegionFilter.fromWire(onlineRoom.region),
                    selectedTopics = onlineRoom.selectedTopics.toSet(),
                    clueTimerSeconds = onlineRoom.clueTimerSeconds.toInt(),
                    discussionTimerEnabled = onlineRoom.discussionTimerEnabled,
                    discussionTimerSeconds = onlineRoom.discussionTimerSeconds.toInt(),
                    votingTimerEnabled = onlineRoom.votingTimerEnabled,
                    votingTimerSeconds = onlineRoom.votingTimerSeconds.toInt(),
                    soundEnabled = prefs.soundEnabled
                )
            } else {
                localState.settings
            }
            val playerCount = if (activeMode == GameMode.ONLINE_MULTIPLAYER) onlinePlayers.size else localState.players.size
            GameSettingsScreen(
                strings = strings,
                initialSettings = initial,
                currentPlayerCount = playerCount,
                allTopics = allTopics,
                onBack = { navController.popBackStack() },
                onSaveSettings = { updated ->
                    if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
                        viewModel.updateOnlineSettings(onlineRoom.roomCode, updated, playerCount)
                    } else {
                        viewModel.updateLocalSettings(updated)
                    }
                }
            )
        }

        composable(Routes.WORD_REVEAL) {
            SecretWordRevealScreen(
                strings = strings,
                mode = activeMode,
                localState = localState,
                onlineRoom = onlineRoom,
                onlinePlayers = onlinePlayers,
                onlineSecret = onlineSnapshot.mySecret,
                onlineSecretVisible = onlineSecretVisible,
                currentUserId = currentUser?.uid,
                onExitToLobby = { confirmExitToLobby = true },
                onRevealLocalWord = { viewModel.revealCurrentLocalPlayerWord() },
                onHideAndAdvanceLocal = { viewModel.hideAndAdvanceLocalReveal() },
                onToggleOnlineSecret = { viewModel.toggleOnlineSecretVisible() },
                onMarkOnlineReady = { activeRoomCode?.let { viewModel.markOnlineWordReady(it) } },
                onHostStartCluesOnline = { onlineRoom?.let { viewModel.advanceOnlineToClues(it) } }
            )
        }

        composable(Routes.CLUE_ROUND) {
            ClueRoundScreen(
                strings = strings,
                mode = activeMode,
                localState = localState,
                onlineRoom = onlineRoom,
                onlinePlayers = onlinePlayers,
                currentUserId = currentUser?.uid,
                timerSecondsFlow = viewModel.timerSeconds,
                timerTotalSeconds = timerTotalSeconds,
                onExitToLobby = { confirmExitToLobby = true },
                onCompleteLocalTurn = { note -> viewModel.completeLocalClueTurn(note) },
                onCompleteOnlineTurn = { speakerId ->
                    onlineRoom?.let { viewModel.advanceOnlineClueTurn(it, speakerId) }
                }
            )
        }

        composable(Routes.DISCUSSION) {
            DiscussionScreen(
                strings = strings,
                mode = activeMode,
                localPlayers = localState.players,
                clueNotes = localState.clueNotes,
                discussionTimerEnabled = localState.settings.discussionTimerEnabled,
                onlineRoom = onlineRoom,
                onlinePlayers = onlinePlayers,
                currentUserId = currentUser?.uid,
                timerSecondsFlow = viewModel.timerSeconds,
                timerTotalSeconds = timerTotalSeconds,
                timerPaused = timerPaused,
                onTogglePause = { viewModel.toggleTimerPause() },
                onExitToLobby = { confirmExitToLobby = true },
                onProceedToVoting = {
                    if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
                        viewModel.proceedOnlineToVoting(onlineRoom)
                    } else {
                        viewModel.proceedLocalToVoting()
                    }
                }
            )
        }

        composable(Routes.VOTING) {
            VotingScreen(
                strings = strings,
                mode = activeMode,
                localState = localState,
                onlineRoom = onlineRoom,
                onlinePlayers = onlinePlayers,
                currentUserId = currentUser?.uid,
                timerSecondsFlow = viewModel.timerSeconds,
                timerTotalSeconds = timerTotalSeconds,
                onExitToLobby = { confirmExitToLobby = true },
                onOpenLocalBallot = { viewModel.openLocalBallot() },
                onSubmitLocalVote = { targetId -> viewModel.submitLocalVote(targetId) },
                onCastOnlineVote = { targetUid ->
                    onlineRoom?.let { viewModel.castOnlineVote(it, targetUid) }
                },
                onTallyOnlineVotes = {
                    onlineRoom?.let { viewModel.tallyOnlineVotes(it, onlinePlayers) }
                }
            )
        }

        composable(Routes.VOTE_RESULTS) {
            VotingResultsScreen(
                strings = strings,
                mode = activeMode,
                localState = localState,
                onlineRoom = onlineRoom,
                onlinePlayers = onlinePlayers,
                currentUserId = currentUser?.uid,
                onStartRevote = {
                    if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
                        viewModel.startOnlineRevote(onlineRoom, onlinePlayers)
                    } else {
                        viewModel.startLocalRevote()
                    }
                },
                onProceedNext = {
                    if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
                        viewModel.proceedOnlineToImposterGuess(onlineRoom.roomCode)
                    } else {
                        viewModel.proceedLocalAfterVoteResults()
                    }
                }
            )
        }

        composable(Routes.IMPOSTER_GUESS) {
            val isOnline = activeMode == GameMode.ONLINE_MULTIPLAYER
            val imposterName = if (isOnline) {
                val impId = onlineRoom?.votedOutUid ?: onlineRoom?.revealedImposterUids?.firstOrNull()
                onlinePlayers.firstOrNull { it.uid == impId }?.displayName ?: "Imposter"
            } else {
                val impId = localState.latestVoteSummary?.eliminatedPlayerId
                    ?: localState.currentAssignment?.imposterIds?.firstOrNull()
                localState.players.firstOrNull { it.id == impId }?.name ?: "Imposter"
            }
            val imposterWord = if (isOnline) {
                onlineSnapshot.mySecret?.assignedWord ?: ""
            } else {
                localState.currentAssignment?.wordPair?.imposterWord ?: ""
            }
            val isMyDeviceImposter = if (isOnline) {
                onlineSnapshot.mySecret?.role == PlayerRole.IMPOSTER.wireValue ||
                    onlineRoom?.votedOutUid == currentUser?.uid
            } else true

            ImposterFinalGuessScreen(
                strings = strings,
                mode = activeMode,
                imposterName = imposterName,
                imposterCategoryWord = imposterWord,
                isCurrentDeviceImposter = isMyDeviceImposter,
                onSubmitGuess = { guess ->
                    if (isOnline && onlineRoom != null) {
                        viewModel.submitOnlineImposterGuess(onlineRoom, onlinePlayers, guess)
                    } else {
                        viewModel.submitLocalImposterGuess(guess)
                    }
                }
            )
        }

        composable(Routes.WINNER) {
            WinnerAnnouncementScreen(
                strings = strings,
                mode = activeMode,
                localState = localState,
                onlineRoom = onlineRoom,
                onlinePlayers = onlinePlayers,
                currentUserId = currentUser?.uid,
                onOpenKnowledgeCard = { navController.navigate(Routes.KNOWLEDGE) },
                onOpenLeaderboard = { navController.navigate(Routes.LEADERBOARD) },
                onPlayNextOrAgain = {
                    if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
                        if (onlineRoom.currentRound >= onlineRoom.totalRounds) {
                            viewModel.returnOnlineToLobby(onlineRoom.roomCode, resetScores = true, players = onlinePlayers)
                        } else {
                            viewModel.startOnlineRound(onlineRoom, onlinePlayers)
                        }
                    } else {
                        val isMatchDone = localState.currentRound >= localState.settings.totalRounds
                        viewModel.startLocalMatchOrNextRound(resetMatchProgress = isMatchDone)
                    }
                },
                onBackToLobby = {
                    if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
                        viewModel.returnOnlineToLobby(onlineRoom.roomCode, resetScores = false, players = onlinePlayers)
                    } else {
                        viewModel.returnLocalToLobby(resetScores = false)
                    }
                }
            )
        }

        composable(Routes.KNOWLEDGE) {
            val isOnline = activeMode == GameMode.ONLINE_MULTIPLAYER
            val fact = viewModel.getKnowledgeForCurrentRound(onlineRoom)
            val playerWord = if (isOnline) onlineRoom?.revealedPlayerWord.orEmpty() else localState.currentAssignment?.wordPair?.playerWord.orEmpty()
            val imposterWord = if (isOnline) onlineRoom?.revealedImposterWord.orEmpty() else localState.currentAssignment?.wordPair?.imposterWord.orEmpty()
            val difficulty = if (isOnline) onlineRoom?.revealedDifficulty.orEmpty() else localState.currentAssignment?.wordPair?.difficulty.orEmpty()

            KnowledgeCardScreen(
                strings = strings,
                language = prefs.language,
                playerWord = playerWord,
                imposterWord = imposterWord,
                difficulty = difficulty,
                fact = fact,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.LEADERBOARD) {
            val players = if (activeMode == GameMode.ONLINE_MULTIPLAYER) {
                onlinePlayers.map {
                    GamePlayer(
                        id = it.uid,
                        name = it.displayName,
                        avatarId = it.avatarId.toInt(),
                        score = it.score.toInt(),
                        roundsWon = it.roundsWon.toInt()
                    )
                }
            } else {
                localState.players
            }
            LeaderboardScreen(
                strings = strings,
                players = players,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HOW_TO_PLAY) {
            HowToPlayScreen(
                strings = strings,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.USER_SETTINGS) {
            UserSettingsScreen(
                strings = strings,
                prefs = prefs,
                currentUser = currentUser,
                isAdmin = isAdmin,
                onBack = { navController.popBackStack() },
                onSetLanguage = { viewModel.setLanguage(it) },
                onSetTheme = { viewModel.setTheme(it) },
                onSetSound = { viewModel.setSoundEnabled(it) },
                onSetHaptics = { viewModel.setHapticsEnabled(it) },
                onSaveProfile = { name, avatar -> viewModel.savePlayerProfile(name, avatar) },
                onOpenAdminBank = {
                    if (isAdmin) navController.navigate(Routes.ADMIN_WORDS)
                }
            )
        }

        composable(Routes.ADMIN_WORDS) {
            val user = currentUser
            if (user == null) {
                GoogleSignInGateScreen(
                    title = strings.adminTitle,
                    strings = strings,
                    onBack = { navController.popBackStack() },
                    onSignedIn = {}
                )
            } else {
                key(user.uid) {
                    AdminWordsScreen(
                        strings = strings,
                        isAdmin = isAdmin,
                        wordPairs = wordPairs,
                        allTopics = allTopics,
                        generateNewId = { viewModel.generateNextCustomPairId() },
                        exportJsonProvider = { viewModel.exportWordPairsJson() },
                        onBack = { navController.popBackStack() },
                        onSavePair = { viewModel.addOrUpdateWordPair(it) },
                        onDeletePair = { viewModel.deleteWordPair(it) },
                        onImportJson = { viewModel.importWordPairsJson(it) },
                        onReset500 = { viewModel.resetWordPairsTo500() }
                    )
                }
            }
        }
    }

    if (confirmExitToLobby) {
        AlertDialog(
            onDismissRequest = { confirmExitToLobby = false },
            title = { Text(strings.backToLobbyBtn) },
            text = { Text(strings.deleteConfirmMsg.takeIf { false } ?: if (prefs.language.code == "bn") "বর্তমান রাউন্ড ছেড়ে লবিতে ফিরে যেতে চান?" else "Return to the lobby and end the current round?") },
            confirmButton = {
                Button(onClick = {
                    confirmExitToLobby = false
                    if (activeMode == GameMode.ONLINE_MULTIPLAYER && onlineRoom != null) {
                        viewModel.returnOnlineToLobby(onlineRoom.roomCode, resetScores = false, players = onlinePlayers)
                    } else {
                        viewModel.returnLocalToLobby(resetScores = false)
                    }
                }) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmExitToLobby = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
