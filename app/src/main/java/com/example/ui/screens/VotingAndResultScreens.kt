package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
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
import com.example.model.RoundWinner
import com.example.ui.theme.AppIcons
import com.example.ui.theme.AvatarBadge
import com.example.ui.theme.ConfettiCelebrationOverlay
import com.example.ui.theme.DeshChiniBackground
import com.example.ui.theme.DeshChiniTopBar
import com.example.ui.theme.LiveCountdownTimerCard
import com.example.ui.theme.PhaseStepBar
import kotlinx.coroutines.flow.StateFlow

@Composable
fun VotingScreen(
    strings: Strings,
    mode: GameMode,
    localState: LocalGameState,
    onlineRoom: OnlineRoomDto?,
    onlinePlayers: List<OnlinePlayerDto>,
    currentUserId: String?,
    timerSecondsFlow: StateFlow<Int>,
    timerTotalSeconds: Int,
    onExitToLobby: () -> Unit,
    onOpenLocalBallot: () -> Unit,
    onSubmitLocalVote: (String) -> Unit,
    onCastOnlineVote: (String) -> Unit,
    onTallyOnlineVotes: () -> Unit
) {
    val isOnline = mode == GameMode.ONLINE_MULTIPLAYER
    val isRevote = if (isOnline) (onlineRoom?.revoteCount ?: 0L) > 0L else localState.revoteRound > 0
    val showTimer = if (isOnline) (onlineRoom?.votingTimerEnabled == true) else localState.settings.votingTimerEnabled

    var selectedSuspectId by remember(localState.currentVoterIndex, localState.revoteRound, onlineRoom?.revoteCount) {
        mutableStateOf<String?>(null)
    }

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = if (isRevote) strings.revoteTitle else strings.votingTitle,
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
                        activeStep = 3
                    )

                    if (showTimer && timerTotalSeconds > 0) {
                        LiveCountdownTimerCard(
                            secondsFlow = timerSecondsFlow,
                            totalSeconds = timerTotalSeconds,
                            label = strings.votingTimerLabel
                        )
                    }

                    if (!isOnline) {
                        val voter = localState.players.getOrNull(localState.currentVoterIndex)
                        val votedCount = localState.castVotes.size
                        Text(
                            text = "${strings.votingProgress}: $votedCount / ${localState.players.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (voter != null) {
                            if (!localState.isBallotVisible) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Text(strings.passToVoter, style = MaterialTheme.typography.titleMedium)
                                        AvatarBadge(avatarId = voter.avatarId, size = 64.dp, selected = true)
                                        Text(
                                            text = voter.name,
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Button(
                                            onClick = onOpenLocalBallot,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(54.dp)
                                                .testTag("open_voting_ballot_button")
                                        ) {
                                            Icon(AppIcons.HowToVote, contentDescription = null)
                                            Spacer(modifier = Modifier.size(8.dp))
                                            Text(strings.openBallotBtn, style = MaterialTheme.typography.titleMedium)
                                        }
                                    }
                                }
                            } else {
                                Text(strings.selectSuspectPrompt, style = MaterialTheme.typography.titleMedium)
                                val candidates = localState.players.filter { it.id in localState.eligibleVoteCandidateIds }
                                LazyColumn(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(candidates, key = { it.id }) { candidate ->
                                        val isSelf = candidate.id == voter.id
                                        val isSelected = selectedSuspectId == candidate.id
                                        VoteCandidateCard(
                                            name = candidate.name,
                                            avatarId = candidate.avatarId,
                                            isSelf = isSelf,
                                            isSelected = isSelected,
                                            selfNote = strings.cannotVoteSelf,
                                            onClick = { if (!isSelf) selectedSuspectId = candidate.id },
                                            testTag = "vote_candidate_${candidate.id}"
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        selectedSuspectId?.let { target ->
                                            onSubmitLocalVote(target)
                                            selectedSuspectId = null
                                        }
                                    },
                                    enabled = selectedSuspectId != null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                        .height(54.dp)
                                        .testTag("confirm_secret_vote_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {
                                    Text(strings.confirmVoteBtn, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    } else {
                        // Online voting
                        val myPlayer = onlinePlayers.firstOrNull { it.uid == currentUserId }
                        val votedCount = onlinePlayers.count { it.hasVoted }
                        val eligibleIds = onlineRoom?.eligibleCandidateUids.orEmpty()
                            .ifEmpty { onlinePlayers.map { it.uid } }
                        val candidates = onlinePlayers.filter { it.uid in eligibleIds }

                        Text(
                            text = "${strings.votingProgress}: $votedCount / ${onlinePlayers.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        if (myPlayer?.hasVoted == true) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text(
                                        text = strings.voteSubmittedWait,
                                        style = MaterialTheme.typography.titleMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        } else {
                            Text(strings.selectSuspectPrompt, style = MaterialTheme.typography.titleMedium)
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(candidates, key = { it.uid }) { candidate ->
                                    val isSelf = candidate.uid == currentUserId
                                    val isSelected = selectedSuspectId == candidate.uid
                                    VoteCandidateCard(
                                        name = candidate.displayName,
                                        avatarId = candidate.avatarId.toInt(),
                                        isSelf = isSelf,
                                        isSelected = isSelected,
                                        selfNote = strings.cannotVoteSelf,
                                        onClick = { if (!isSelf) selectedSuspectId = candidate.uid },
                                        testTag = "vote_candidate_${candidate.uid}"
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    selectedSuspectId?.let { onCastOnlineVote(it) }
                                },
                                enabled = selectedSuspectId != null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .height(54.dp)
                                    .testTag("confirm_online_vote_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text(strings.confirmVoteBtn, style = MaterialTheme.typography.titleMedium)
                            }
                        }

                        if (onlineRoom?.hostUid == currentUserId) {
                            Button(
                                onClick = onTallyOnlineVotes,
                                enabled = votedCount >= onlinePlayers.size && onlinePlayers.isNotEmpty(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .height(52.dp)
                                    .testTag("tally_online_votes_button")
                            ) {
                                Text(strings.tallyVotesBtn, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoteCandidateCard(
    name: String,
    avatarId: Int,
    isSelf: Boolean,
    isSelected: Boolean,
    selfNote: String,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        onClick = onClick,
        enabled = !isSelf,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.secondary) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AvatarBadge(avatarId = avatarId, selected = isSelected)
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                if (isSelf) {
                    Text(
                        text = selfNote,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun VotingResultsScreen(
    strings: Strings,
    mode: GameMode,
    localState: LocalGameState,
    onlineRoom: OnlineRoomDto?,
    onlinePlayers: List<OnlinePlayerDto>,
    currentUserId: String?,
    onStartRevote: () -> Unit,
    onProceedNext: () -> Unit
) {
    val isOnline = mode == GameMode.ONLINE_MULTIPLAYER
    val isHost = !isOnline || (onlineRoom?.hostUid == currentUserId)

    val players: List<GamePlayer> = if (isOnline) {
        onlinePlayers.map { GamePlayer(id = it.uid, name = it.displayName, avatarId = it.avatarId.toInt()) }
    } else {
        localState.players
    }

    val tally: Map<String, Int> = if (isOnline) {
        onlineRoom?.voteTally?.mapValues { it.value.toInt() } ?: emptyMap()
    } else {
        localState.latestVoteSummary?.tally ?: emptyMap()
    }

    val votedOutId = if (isOnline) onlineRoom?.votedOutUid else localState.latestVoteSummary?.eliminatedPlayerId
    val isFirstTie = if (isOnline) {
        votedOutId == null && (onlineRoom?.revoteCount ?: 0L) == 0L && onlineRoom?.roundWinner == null
    } else {
        localState.latestVoteSummary?.isTie == true && localState.revoteRound == 0
    }
    val isSecondTie = if (isOnline) {
        votedOutId == null && onlineRoom?.roundWinner == RoundWinner.IMPOSTER.wireValue
    } else {
        localState.latestVoteSummary?.isTie == true && localState.revoteRound > 0
    }
    val imposterCaught = if (isOnline) {
        votedOutId != null && votedOutId in (onlineRoom?.revealedImposterUids ?: emptyList())
    } else {
        votedOutId != null && votedOutId in (localState.currentAssignment?.imposterIds ?: emptySet())
    }

    val maxVotes = (tally.values.maxOrNull() ?: 1).coerceAtLeast(1)

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = { DeshChiniTopBar(title = strings.voteResultsTitle) }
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
                    val (bannerTitle, bannerDesc, isGoodForCitizens) = when {
                        isFirstTie -> Triple(strings.tieFirstTitle, strings.tieFirstDesc, false)
                        isSecondTie -> Triple(strings.tieSecondTitle, strings.tieSecondDesc, false)
                        imposterCaught -> Triple(strings.imposterCaughtTitle, strings.imposterCaughtDesc, true)
                        else -> Triple(strings.innocentVotedOutTitle, strings.innocentVotedOutDesc, false)
                    }

                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = if (isGoodForCitizens) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Gavel,
                                contentDescription = null,
                                tint = if (isGoodForCitizens) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = bannerTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = bannerDesc,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(players.sortedByDescending { tally[it.id] ?: 0 }, key = { it.id }) { player ->
                            val count = tally[player.id] ?: 0
                            val isEliminated = player.id == votedOutId
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = if (isEliminated) BorderStroke(2.dp, MaterialTheme.colorScheme.secondary) else null
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AvatarBadge(avatarId = player.avatarId, size = 38.dp)
                                        Text(
                                            text = player.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "$count ${strings.votesUnit}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { count.toFloat() / maxVotes.toFloat() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = if (isEliminated) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    if (isHost) {
                        if (isFirstTie) {
                            Button(
                                onClick = onStartRevote,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .height(54.dp)
                                    .testTag("start_revote_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(strings.startRevoteBtn, style = MaterialTheme.typography.titleMedium)
                            }
                        } else {
                            Button(
                                onClick = onProceedNext,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .height(54.dp)
                                    .testTag("proceed_after_vote_results_button")
                            ) {
                                Text(
                                    text = if (imposterCaught) strings.proceedFinalGuessBtn else strings.viewWinnerBtn,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ImposterFinalGuessScreen(
    strings: Strings,
    mode: GameMode,
    imposterName: String,
    imposterCategoryWord: String,
    isCurrentDeviceImposter: Boolean,
    onSubmitGuess: (String) -> Unit
) {
    var guessText by remember { mutableStateOf("") }
    val canInput = mode == GameMode.LOCAL_PASS_AND_PLAY || isCurrentDeviceImposter

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = { DeshChiniTopBar(title = strings.finalGuessTitle) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = AppIcons.Psychology,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = imposterName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.finalGuessSubtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )

                        if (canInput) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "${strings.yourCategoryWas}: $imposterCategoryWord",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }

                            OutlinedTextField(
                                value = guessText,
                                onValueChange = { if (it.length <= 80) guessText = it },
                                label = { Text(strings.enterSecretGuess) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("imposter_final_guess_input")
                            )

                            Button(
                                onClick = { onSubmitGuess(guessText) },
                                enabled = guessText.isNotBlank(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("submit_imposter_guess_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text(strings.submitGuessBtn, style = MaterialTheme.typography.titleMedium)
                            }
                        } else {
                            Text(
                                text = strings.waitingForImposterGuess,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WinnerAnnouncementScreen(
    strings: Strings,
    mode: GameMode,
    localState: LocalGameState,
    onlineRoom: OnlineRoomDto?,
    onlinePlayers: List<OnlinePlayerDto>,
    currentUserId: String?,
    onOpenKnowledgeCard: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onPlayNextOrAgain: () -> Unit,
    onBackToLobby: () -> Unit
) {
    val isOnline = mode == GameMode.ONLINE_MULTIPLAYER
    val isHost = !isOnline || (onlineRoom?.hostUid == currentUserId)

    val winner = if (isOnline) {
        RoundWinner.fromWire(onlineRoom?.roundWinner) ?: RoundWinner.CITIZENS
    } else {
        localState.latestResolution?.winner ?: RoundWinner.CITIZENS
    }
    val isImposterWin = winner == RoundWinner.IMPOSTER

    val players: List<GamePlayer> = if (isOnline) {
        onlinePlayers.map { GamePlayer(id = it.uid, name = it.displayName, avatarId = it.avatarId.toInt(), score = it.score.toInt()) }
    } else {
        localState.players
    }

    val imposterIds = if (isOnline) {
        onlineRoom?.revealedImposterUids?.toSet() ?: emptySet()
    } else {
        localState.latestResolution?.imposterIds ?: emptySet()
    }
    val imposterNames = players.filter { it.id in imposterIds }.joinToString(", ") { it.name }

    val citizenWord = if (isOnline) onlineRoom?.revealedPlayerWord.orEmpty() else localState.currentAssignment?.wordPair?.playerWord.orEmpty()
    val imposterWord = if (isOnline) onlineRoom?.revealedImposterWord.orEmpty() else localState.currentAssignment?.wordPair?.imposterWord.orEmpty()
    val guessText = if (isOnline) onlineRoom?.imposterFinalGuess else localState.latestResolution?.imposterFinalGuess
    val guessCorrect = if (isOnline) onlineRoom?.imposterGuessCorrect else localState.latestResolution?.imposterGuessCorrect

    val currentRound = if (isOnline) (onlineRoom?.currentRound?.toInt() ?: 1) else localState.currentRound
    val totalRounds = if (isOnline) (onlineRoom?.totalRounds?.toInt() ?: 5) else localState.settings.totalRounds
    val isMatchDone = currentRound >= totalRounds

    DeshChiniBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            ConfettiCelebrationOverlay(isImposterWin = isImposterWin)

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = {
                    DeshChiniTopBar(
                        title = if (isMatchDone) strings.matchCompleteTitle else "${strings.roundLabel} $currentRound / $totalRounds"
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
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Winner Hero Card
                        val heroContentColor = if (isImposterWin) {
                            MaterialTheme.colorScheme.onSecondary
                        } else {
                            MaterialTheme.colorScheme.onPrimary
                        }
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isImposterWin) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = AppIcons.EmojiEvents,
                                    contentDescription = null,
                                    tint = heroContentColor,
                                    modifier = Modifier.size(52.dp)
                                )
                                Text(
                                    text = if (isImposterWin) strings.imposterWinsTitle else strings.citizensWinTitle,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = heroContentColor,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("winner_announcement_title")
                                )
                                Text(
                                    text = "${strings.imposterWasLabel}: $imposterNames",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = heroContentColor.copy(alpha = 0.85f)
                                )
                            }
                        }

                        // Word Reveal Comparison
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(strings.citizenWordLabel, style = MaterialTheme.typography.labelMedium)
                                    Text(
                                        text = citizenWord,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(strings.imposterWordLabel, style = MaterialTheme.typography.labelMedium)
                                    Text(
                                        text = imposterWord,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        if (!guessText.isNullOrBlank()) {
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(strings.finalGuessResultLabel, style = MaterialTheme.typography.labelMedium)
                                        Text("\"$guessText\"", style = MaterialTheme.typography.titleMedium)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (guessCorrect == true) MaterialTheme.colorScheme.secondaryContainer
                                        else MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = if (guessCorrect == true) strings.guessCorrectLabel else strings.guessWrongLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Knowledge Card CTA
                        Button(
                            onClick = onOpenKnowledgeCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("open_knowledge_card_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = MaterialTheme.colorScheme.onTertiary
                            )
                        ) {
                            Icon(AppIcons.MenuBook, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(strings.viewKnowledgeCardBtn, style = MaterialTheme.typography.titleMedium)
                        }

                        // Compact Scoreboard
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(strings.pointsAwardedLabel, style = MaterialTheme.typography.titleMedium)
                                    OutlinedButton(onClick = onOpenLeaderboard) {
                                        Icon(AppIcons.Leaderboard, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.size(4.dp))
                                        Text(strings.leaderboardBtn)
                                    }
                                }
                                players.sortedByDescending { it.score }.forEach { p ->
                                    val delta = if (!isOnline) localState.latestResolution?.scoreDeltas?.get(p.id) ?: 0 else 0
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AvatarBadge(avatarId = p.avatarId, size = 34.dp)
                                        Text(p.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                                        if (delta > 0) {
                                            Text(
                                                text = "+$delta",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = "${p.score} pts",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        if (isHost) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onBackToLobby,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .testTag("winner_back_to_lobby_button")
                                ) {
                                    Text(strings.backToLobbyBtn)
                                }
                                Button(
                                    onClick = onPlayNextOrAgain,
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .height(52.dp)
                                        .testTag("play_next_or_again_button")
                                ) {
                                    Text(if (isMatchDone) strings.playAgainBtn else strings.nextRoundBtn)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
