package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import com.example.ui.theme.AppIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.Strings
import com.example.model.DifficultyFilter
import com.example.model.GameMode
import com.example.model.GamePlayer
import com.example.model.GameSettings
import com.example.model.OnlinePlayerDto
import com.example.model.OnlineRoomDto
import com.example.model.RegionFilter
import com.example.ui.theme.AvatarBadge
import com.example.ui.theme.DeshChiniBackground
import com.example.ui.theme.DeshChiniTopBar
import com.example.ui.theme.ErrorStateCard

@Composable
fun LobbyScreen(
    strings: Strings,
    mode: GameMode,
    localPlayers: List<GamePlayer>,
    localSettings: GameSettings,
    onlineRoom: OnlineRoomDto?,
    onlinePlayers: List<OnlinePlayerDto>,
    currentUserId: String?,
    errorMessage: String?,
    onBack: () -> Unit,
    onAddLocalPlayer: (String, Int) -> Unit,
    onRemoveLocalPlayer: (String) -> Unit,
    onUpdateLocalPlayer: (String, String, Int) -> Unit,
    onOpenGameSettings: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onStartGame: () -> Unit
) {
    val context = LocalContext.current
    var newPlayerName by remember { mutableStateOf("") }
    var newPlayerAvatar by remember { mutableIntStateOf((localPlayers.size) % 10) }
    var editingPlayer by remember { mutableStateOf<GamePlayer?>(null) }

    val isOnline = mode == GameMode.ONLINE_MULTIPLAYER
    val isHost = !isOnline || (onlineRoom?.hostUid == currentUserId)
    val playerCount = if (isOnline) onlinePlayers.size else localPlayers.size

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = strings.lobbyTitle,
                    onBack = onBack,
                    backContentDescription = strings.back,
                    actions = {
                        IconButton(
                            onClick = onOpenLeaderboard,
                            modifier = Modifier.testTag("lobby_leaderboard_button")
                        ) {
                            Icon(AppIcons.Leaderboard, contentDescription = strings.leaderboardBtn)
                        }
                    }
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
                ) {
                    errorMessage?.let {
                        ErrorStateCard(message = it)
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Compact Mode & Room Header
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isOnline) strings.onlineRoomTag else strings.localPassPlayTag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (isOnline) (onlineRoom?.roomName ?: "...") else "Pass & Play",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            if (isOnline && onlineRoom != null) {
                                Surface(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Room Code", onlineRoom.roomCode))
                                        Toast.makeText(context, strings.codeCopied, Toast.LENGTH_SHORT).show()
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.testTag("copy_room_code_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = onlineRoom.roomCode,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Icon(
                                            imageVector = AppIcons.ContentCopy,
                                            contentDescription = strings.copyCode,
                                            modifier = Modifier.size(16.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Add player input (Local mode only)
                    if (!isOnline && localPlayers.size < 10) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AvatarBadge(
                                avatarId = newPlayerAvatar,
                                size = 46.dp,
                                modifier = Modifier.clickable {
                                    newPlayerAvatar = (newPlayerAvatar + 1) % 10
                                }
                            )
                            OutlinedTextField(
                                value = newPlayerName,
                                onValueChange = { if (it.length <= 24) newPlayerName = it },
                                placeholder = { Text(strings.addPlayerHint) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("add_local_player_input")
                            )
                            Button(
                                onClick = {
                                    onAddLocalPlayer(newPlayerName, newPlayerAvatar)
                                    newPlayerName = ""
                                    newPlayerAvatar = (newPlayerAvatar + 1) % 10
                                },
                                enabled = newPlayerName.isNotBlank(),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("add_local_player_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = strings.addPlayerBtn)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Player list header + quick settings summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.playersHeader} ($playerCount/10)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        val activeRounds = if (isOnline) (onlineRoom?.totalRounds?.toInt() ?: 5) else localSettings.totalRounds
                        val activeImposters = if (isOnline) (onlineRoom?.imposterCount?.toInt() ?: 1) else localSettings.imposterCount
                        Text(
                            text = "${strings.roundsLabel}: $activeRounds • ${strings.imposterCountLabel}: $activeImposters",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isOnline) {
                            items(onlinePlayers, key = { it.uid }) { player ->
                                Card(
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        AvatarBadge(avatarId = player.avatarId.toInt())
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = player.displayName,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                if (player.host) {
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                                    ) {
                                                        Text(
                                                            text = strings.hostBadge,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = if (player.connected) "● ${strings.connectedLabel}" else "○ ${strings.disconnectedLabel}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (player.connected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        Text(
                                            text = "${player.score} pts",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        } else {
                            items(localPlayers, key = { it.id }) { player ->
                                Card(
                                    onClick = { editingPlayer = player },
                                    shape = MaterialTheme.shapes.medium,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        AvatarBadge(avatarId = player.avatarId)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = player.name,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                if (player.host) {
                                                    Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = strings.hostBadge,
                                                        tint = MaterialTheme.colorScheme.tertiary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "${player.score} pts",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (localPlayers.size > 3) {
                                            IconButton(
                                                onClick = { onRemoveLocalPlayer(player.id) },
                                                modifier = Modifier.testTag("remove_player_${player.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = strings.delete,
                                                    tint = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (playerCount < 3) {
                        Text(
                            text = strings.minPlayersNotice,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    if (isHost) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenGameSettings,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("lobby_open_settings_cta")
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = null)
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(strings.gameSettingsBtn, maxLines = 1)
                            }
                            Button(
                                onClick = onStartGame,
                                enabled = playerCount >= 3,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(54.dp)
                                    .testTag("start_game_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(strings.startGameBtn, style = MaterialTheme.typography.titleMedium)
                            }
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
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    editingPlayer?.let { target ->
        var editName by remember(target.id) { mutableStateOf(target.name) }
        var editAvatar by remember(target.id) { mutableIntStateOf(target.avatarId) }
        AlertDialog(
            onDismissRequest = { editingPlayer = null },
            title = { Text(strings.edit) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { if (it.length <= 24) editName = it },
                        label = { Text(strings.yourNickname) },
                        singleLine = true
                    )
                    AvatarPickerRow(selectedAvatarId = editAvatar, onSelect = { editAvatar = it })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateLocalPlayer(target.id, editName, editAvatar)
                    editingPlayer = null
                }) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { editingPlayer = null }) { Text(strings.cancel) }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameSettingsScreen(
    strings: Strings,
    initialSettings: GameSettings,
    currentPlayerCount: Int,
    allTopics: List<String>,
    onBack: () -> Unit,
    onSaveSettings: (GameSettings) -> Unit
) {
    var settings by remember(initialSettings) { mutableStateOf(initialSettings) }
    val maxAllowedImposters = GameSettings.maxAllowedImposters(currentPlayerCount.coerceAtLeast(3))

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = strings.gameSettingsTitle,
                    onBack = onBack,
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
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Imposters & Rounds
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(strings.imposterCountLabel, style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 2, 3).forEach { count ->
                                    val supported = count <= maxAllowedImposters
                                    FilterChip(
                                        selected = settings.imposterCount == count,
                                        onClick = {
                                            if (supported) settings = settings.copy(imposterCount = count)
                                        },
                                        enabled = supported,
                                        label = { Text("$count") },
                                        modifier = Modifier.testTag("imposter_count_chip_$count")
                                    )
                                }
                            }
                            Text(
                                text = strings.imposterLimitNote,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(strings.roundsLabel, style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GameSettings.ALLOWED_ROUND_COUNTS.forEach { r ->
                                    FilterChip(
                                        selected = settings.totalRounds == r,
                                        onClick = { settings = settings.copy(totalRounds = r) },
                                        label = { Text("$r") },
                                        modifier = Modifier.testTag("rounds_chip_$r")
                                    )
                                }
                            }

                            Text(strings.maxPlayersLabel, style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(4, 6, 8, 10).forEach { maxP ->
                                    FilterChip(
                                        selected = settings.maxPlayers == maxP,
                                        onClick = { settings = settings.copy(maxPlayers = maxP) },
                                        label = { Text("$maxP") }
                                    )
                                }
                            }
                        }
                    }

                    // Difficulty, Region, Categories
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(strings.difficultyLabel, style = MaterialTheme.typography.titleMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DifficultyFilter.entries.forEach { diff ->
                                    FilterChip(
                                        selected = settings.difficulty == diff,
                                        onClick = { settings = settings.copy(difficulty = diff) },
                                        label = { Text(diff.wireValue) }
                                    )
                                }
                            }

                            Text(strings.regionLabel, style = MaterialTheme.typography.titleMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RegionFilter.entries.forEach { reg ->
                                    FilterChip(
                                        selected = settings.region == reg,
                                        onClick = { settings = settings.copy(region = reg) },
                                        label = { Text(reg.wireValue) }
                                    )
                                }
                            }

                            Text(strings.categoryLabel, style = MaterialTheme.typography.titleMedium)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FilterChip(
                                    selected = settings.selectedTopics.isEmpty(),
                                    onClick = { settings = settings.copy(selectedTopics = emptySet()) },
                                    label = { Text(strings.allCategories) }
                                )
                                allTopics.forEach { topic ->
                                    val selected = topic in settings.selectedTopics
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            val updated = if (selected) {
                                                settings.selectedTopics - topic
                                            } else {
                                                settings.selectedTopics + topic
                                            }
                                            settings = settings.copy(selectedTopics = updated)
                                        },
                                        label = { Text(topic) }
                                    )
                                }
                            }
                        }
                    }

                    // Timers & Sound
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(strings.clueTimerLabel, style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GameSettings.ALLOWED_CLUE_TIMERS.forEach { sec ->
                                    FilterChip(
                                        selected = settings.clueTimerSeconds == sec,
                                        onClick = { settings = settings.copy(clueTimerSeconds = sec) },
                                        label = { Text("$sec ${strings.secondsUnit}") }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.discussionTimerLabel, style = MaterialTheme.typography.titleMedium)
                                Switch(
                                    checked = settings.discussionTimerEnabled,
                                    onCheckedChange = { settings = settings.copy(discussionTimerEnabled = it) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.votingTimerLabel, style = MaterialTheme.typography.titleMedium)
                                Switch(
                                    checked = settings.votingTimerEnabled,
                                    onCheckedChange = { settings = settings.copy(votingTimerEnabled = it) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.soundEffectsLabel, style = MaterialTheme.typography.titleMedium)
                                Switch(
                                    checked = settings.soundEnabled,
                                    onCheckedChange = { settings = settings.copy(soundEnabled = it) }
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onSaveSettings(settings)
                            onBack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("save_game_settings_button")
                    ) {
                        Text(strings.save, style = MaterialTheme.typography.titleMedium)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
