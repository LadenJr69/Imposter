package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.localization.Strings
import com.example.model.GameMode
import com.example.model.GamePlayer
import com.example.model.LocalGameState
import com.example.model.OnlinePlayerDto
import com.example.model.OnlineRoomDto
import com.example.model.PlayerRole
import com.example.model.PlayerSecretDto
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AvatarBadge
import com.example.ui.theme.DeshChiniBackground
import com.example.ui.theme.DeshChiniTopBar
import com.example.ui.theme.LiveCountdownTimerCard
import com.example.ui.theme.PhaseStepBar
import com.example.ui.theme.RollingShopShutterCard
import kotlinx.coroutines.flow.StateFlow

@Composable
fun SecretWordRevealScreen(
    strings: Strings,
    mode: GameMode,
    localState: LocalGameState,
    onlineRoom: OnlineRoomDto?,
    onlinePlayers: List<OnlinePlayerDto>,
    onlineSecret: PlayerSecretDto?,
    onlineSecretVisible: Boolean,
    currentUserId: String?,
    onExitToLobby: () -> Unit,
    onRevealLocalWord: () -> Unit,
    onHideAndAdvanceLocal: () -> Unit,
    onToggleOnlineSecret: () -> Unit,
    onMarkOnlineReady: () -> Unit,
    onHostStartCluesOnline: () -> Unit
) {
    val isOnline = mode == GameMode.ONLINE_MULTIPLAYER
    val roundNum = if (isOnline) (onlineRoom?.currentRound?.toInt() ?: 1) else localState.currentRound
    val totalRounds = if (isOnline) (onlineRoom?.totalRounds?.toInt() ?: 5) else localState.settings.totalRounds

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = "${strings.roundLabel} $roundNum / $totalRounds",
                    onBack = onExitToLobby,
                    backContentDescription = strings.back
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PhaseStepBar(
                        steps = strings.phaseSteps,
                        activeStep = 0
                    )

                    if (!isOnline) {
                        val player = localState.players.getOrNull(localState.revealPlayerIndex)
                        val assignment = localState.currentAssignment
                        if (player != null && assignment != null) {
                            val word = assignment.assignedWords[player.id].orEmpty()
                            val role = assignment.roles[player.id] ?: PlayerRole.CITIZEN
                            val isImposter = role == PlayerRole.IMPOSTER

                            // Simple player handoff header
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AvatarBadge(avatarId = player.avatarId, size = 48.dp, selected = true)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = strings.passDeviceTo,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = player.name,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.testTag("reveal_player_name")
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "${localState.revealPlayerIndex + 1} / ${localState.players.size}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            // Dokan-er Shutter (Rolling Shop Shutter) Reveal UI
                            RollingShopShutterCard(
                                playerKey = "local_${roundNum}_${localState.revealPlayerIndex}_${player.id}",
                                revealed = localState.isCurrentWordVisible,
                                secretWord = word,
                                isImposter = isImposter,
                                yourSecretLabel = strings.yourSecretWord,
                                roleLabel = if (isImposter) strings.imposterRoleLabel else strings.citizenRoleLabel,
                                roleHint = if (isImposter) strings.imposterHint else strings.citizenHint,
                                pullUpHint = strings.shutterPullUpHint,
                                pullDownHint = strings.shutterPullDownHint,
                                onOpen = onRevealLocalWord,
                                onClose = onHideAndAdvanceLocal
                            )

                            if (localState.isCurrentWordVisible) {
                                Button(
                                    onClick = onHideAndAdvanceLocal,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("hide_and_continue_button"),
                                    shape = MaterialTheme.shapes.medium,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(AppIcons.VisibilityOff, contentDescription = null)
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text(
                                        text = strings.shutterDropNextBtn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    } else {
                        // Online: each device shows ONLY current user's secret behind their own shutter
                        val myPlayer = onlinePlayers.firstOrNull { it.uid == currentUserId }
                        val role = PlayerRole.fromWire(onlineSecret?.role)
                        val isImposter = role == PlayerRole.IMPOSTER
                        val word = onlineSecret?.assignedWord ?: "..."
                        val readyCount = onlinePlayers.count { it.wordRevealed }

                        if (myPlayer != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AvatarBadge(avatarId = myPlayer.avatarId.toInt(), size = 46.dp, selected = true)
                                    Text(
                                        text = myPlayer.displayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "${strings.readyProgress}: $readyCount/${onlinePlayers.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        RollingShopShutterCard(
                            playerKey = "online_${roundNum}_${currentUserId.orEmpty()}",
                            revealed = onlineSecretVisible,
                            secretWord = word,
                            isImposter = isImposter,
                            yourSecretLabel = strings.yourSecretWord,
                            roleLabel = if (isImposter) strings.imposterRoleLabel else strings.citizenRoleLabel,
                            roleHint = if (isImposter) strings.imposterHint else strings.citizenHint,
                            pullUpHint = strings.shutterPullUpHint,
                            pullDownHint = strings.shutterPullDownHint,
                            onOpen = { if (!onlineSecretVisible) onToggleOnlineSecret() },
                            onClose = { if (onlineSecretVisible) onToggleOnlineSecret() }
                        )

                        OutlinedButton(
                            onClick = onToggleOnlineSecret,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("online_toggle_secret_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(
                                imageVector = if (onlineSecretVisible) AppIcons.VisibilityOff else AppIcons.Visibility,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(if (onlineSecretVisible) strings.shutterHideBtn else strings.shutterPeekBtn)
                        }

                        if (myPlayer?.wordRevealed != true) {
                            Button(
                                onClick = onMarkOnlineReady,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("online_mark_ready_button"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(strings.onlineReadyBtn, style = MaterialTheme.typography.titleMedium)
                            }
                        }

                        if (onlineRoom?.hostUid == currentUserId) {
                            Button(
                                onClick = onHostStartCluesOnline,
                                enabled = readyCount >= 1,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("host_start_clues_button"),
                                shape = MaterialTheme.shapes.medium,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text(strings.clueRoundTitle, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun ClueRoundScreen(
    strings: Strings,
    mode: GameMode,
    localState: LocalGameState,
    onlineRoom: OnlineRoomDto?,
    onlinePlayers: List<OnlinePlayerDto>,
    currentUserId: String?,
    timerSecondsFlow: StateFlow<Int>,
    timerTotalSeconds: Int,
    onExitToLobby: () -> Unit,
    onCompleteLocalTurn: (String) -> Unit,
    onCompleteOnlineTurn: (String) -> Unit
) {
    val isOnline = mode == GameMode.ONLINE_MULTIPLAYER
    val turnOrder = if (isOnline) onlineRoom?.turnOrder.orEmpty() else localState.currentAssignment?.turnOrder.orEmpty()
    val turnIndex = if (isOnline) (onlineRoom?.currentTurnIndex?.toInt() ?: 0) else localState.currentTurnIndex
    val currentSpeakerId = turnOrder.getOrNull(turnIndex)
    var clueNote by remember(turnIndex) { mutableStateOf("") }
    var showNoteInput by remember(turnIndex) { mutableStateOf(false) }

    val orderedPlayers: List<GamePlayer> = if (isOnline) {
        val byId = onlinePlayers.associateBy { it.uid }
        turnOrder.mapNotNull { id ->
            byId[id]?.let {
                GamePlayer(
                    id = it.uid,
                    name = it.displayName,
                    avatarId = it.avatarId.toInt(),
                    clueCompleted = it.clueCompleted
                )
            }
        }
    } else {
        val byId = localState.players.associateBy { it.id }
        turnOrder.mapNotNull { byId[it] }
    }

    val currentSpeaker = orderedPlayers.firstOrNull { it.id == currentSpeakerId }
    val canAdvanceOnline = isOnline && (onlineRoom?.hostUid == currentUserId || currentSpeakerId == currentUserId)

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = strings.clueRoundTitle,
                    onBack = onExitToLobby,
                    backContentDescription = strings.back
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PhaseStepBar(
                        steps = strings.phaseSteps,
                        activeStep = 1
                    )

                    LiveCountdownTimerCard(
                        secondsFlow = timerSecondsFlow,
                        totalSeconds = timerTotalSeconds,
                        label = strings.clueTimerLabel
                    )

                    if (currentSpeaker != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    AvatarBadge(avatarId = currentSpeaker.avatarId, size = 54.dp, selected = true)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${strings.currentTurnLabel} (${turnIndex + 1}/${orderedPlayers.size.coerceAtLeast(1)})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = currentSpeaker.name,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.testTag("current_clue_speaker_name")
                                        )
                                    }
                                    if (!isOnline) {
                                        IconButton(onClick = { showNoteInput = !showNoteInput }) {
                                            Icon(
                                                imageVector = AppIcons.EditNote,
                                                contentDescription = strings.clueNotePlaceholder,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = AppIcons.RecordVoiceOver,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = strings.clueRuleBanner,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = !isOnline && showNoteInput) {
                        OutlinedTextField(
                            value = clueNote,
                            onValueChange = { if (it.length <= 40) clueNote = it },
                            placeholder = { Text(strings.clueNotePlaceholder) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(orderedPlayers, key = { _, p -> p.id }) { idx, p ->
                            val isCurrent = p.id == currentSpeakerId
                            val isDone = idx < turnIndex || p.clueCompleted
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCurrent) MaterialTheme.colorScheme.surfaceVariant
                                    else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AvatarBadge(avatarId = p.avatarId, size = 38.dp, selected = isCurrent)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.name, style = MaterialTheme.typography.titleMedium)
                                        val note = localState.clueNotes[p.id]
                                        if (!note.isNullOrBlank()) {
                                            Text(
                                                text = "\"$note\"",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = when {
                                            isDone -> MaterialTheme.colorScheme.primaryContainer
                                            isCurrent -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    ) {
                                        Text(
                                            text = when {
                                                isDone -> strings.completedBadge
                                                isCurrent -> strings.speakingBadge
                                                else -> strings.waitingBadge
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (!isOnline || canAdvanceOnline) {
                        Button(
                            onClick = {
                                if (isOnline && currentSpeakerId != null) {
                                    onCompleteOnlineTurn(currentSpeakerId)
                                } else {
                                    onCompleteLocalTurn(clueNote)
                                    clueNote = ""
                                }
                            },
                            enabled = currentSpeakerId != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .height(54.dp)
                                .testTag("complete_clue_turn_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(strings.completeTurnBtn, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiscussionScreen(
    strings: Strings,
    mode: GameMode,
    localPlayers: List<GamePlayer>,
    clueNotes: Map<String, String>,
    discussionTimerEnabled: Boolean,
    onlineRoom: OnlineRoomDto?,
    onlinePlayers: List<OnlinePlayerDto>,
    currentUserId: String?,
    timerSecondsFlow: StateFlow<Int>,
    timerTotalSeconds: Int,
    timerPaused: Boolean,
    onTogglePause: () -> Unit,
    onExitToLobby: () -> Unit,
    onProceedToVoting: () -> Unit
) {
    val isOnline = mode == GameMode.ONLINE_MULTIPLAYER
    val isHost = !isOnline || (onlineRoom?.hostUid == currentUserId)
    val showTimer = if (isOnline) (onlineRoom?.discussionTimerEnabled == true) else discussionTimerEnabled

    val displayPlayers = if (isOnline) {
        onlinePlayers.map { GamePlayer(id = it.uid, name = it.displayName, avatarId = it.avatarId.toInt()) }
    } else {
        localPlayers
    }

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = strings.discussionTitle,
                    onBack = onExitToLobby,
                    backContentDescription = strings.back
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PhaseStepBar(
                        steps = strings.phaseSteps,
                        activeStep = 2
                    )

                    if (showTimer && timerTotalSeconds > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                LiveCountdownTimerCard(
                                    secondsFlow = timerSecondsFlow,
                                    totalSeconds = timerTotalSeconds,
                                    label = strings.discussionTimerLabel
                                )
                            }
                            OutlinedButton(
                                onClick = onTogglePause,
                                modifier = Modifier.height(64.dp)
                            ) {
                                Icon(
                                    imageVector = if (timerPaused) Icons.Default.PlayArrow else AppIcons.Pause,
                                    contentDescription = strings.timerPaused
                                )
                            }
                        }
                    }

                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Forum,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)
                            )
                            Column {
                                Text(strings.discussionSubtitle, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = strings.discussionPrompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(displayPlayers, key = { _, p -> p.id }) { _, p ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AvatarBadge(avatarId = p.avatarId, size = 40.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(p.name, style = MaterialTheme.typography.titleMedium)
                                        val note = clueNotes[p.id]
                                        if (!note.isNullOrBlank()) {
                                            Text(
                                                text = "\"$note\"",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isHost) {
                        Button(
                            onClick = onProceedToVoting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                                .height(54.dp)
                                .testTag("proceed_to_voting_button"),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(AppIcons.HowToVote, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(strings.proceedToVotingBtn, style = MaterialTheme.typography.titleMedium)
                        }
                    } else {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(
                                text = strings.waitingForHost,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
