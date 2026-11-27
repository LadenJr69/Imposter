package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddCircle
import com.example.ui.theme.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.AuthRepository
import com.example.localization.Strings
import com.example.model.GAME_AVATARS
import com.example.ui.theme.AvatarBadge
import com.example.ui.theme.DeshChiniBackground
import com.example.ui.theme.DeshChiniTopBar
import com.example.ui.theme.ErrorStateCard
import com.google.firebase.auth.FirebaseUser

@Composable
fun GoogleSignInGateScreen(
    title: String,
    strings: Strings,
    onBack: () -> Unit,
    onSignedIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        AuthRepository.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = onSignedIn,
            onUnauthenticated = {}
        )
    }

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = { DeshChiniTopBar(title = title, onBack = onBack, backContentDescription = strings.back) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = strings.signInTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.signInDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        authError?.let {
                            ErrorStateCard(message = it)
                        }
                        Button(
                            onClick = {
                                isLoading = true
                                authError = null
                                AuthRepository.onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onSignedIn()
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        authError = msg
                                    },
                                    onAuthCancelled = {
                                        isLoading = false
                                    }
                                )
                            },
                            enabled = !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("google_sign_in_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = strings.signInGoogleBtn,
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
fun CreateRoomScreen(
    strings: Strings,
    currentUser: FirebaseUser,
    defaultName: String,
    defaultAvatarId: Int,
    isLoading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onCreateRoom: (roomName: String, nickname: String, avatarId: Int) -> Unit
) {
    var roomName by remember { mutableStateOf("Dhaka Squad") }
    var nickname by remember {
        mutableStateOf(defaultName.ifBlank { currentUser.displayName ?: "Player" }.take(30))
    }
    var selectedAvatar by remember { mutableIntStateOf(defaultAvatarId) }

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = strings.createRoomTitle,
                    onBack = onBack,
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
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    errorMessage?.let { ErrorStateCard(message = it) }

                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            OutlinedTextField(
                                value = roomName,
                                onValueChange = { if (it.length <= 40) roomName = it },
                                label = { Text(strings.roomNameLabel) },
                                leadingIcon = { Icon(AppIcons.MeetingRoom, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("create_room_name_input")
                            )

                            OutlinedTextField(
                                value = nickname,
                                onValueChange = { if (it.length <= 30) nickname = it },
                                label = { Text(strings.yourNickname) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("create_room_nickname_input")
                            )

                            Text(
                                text = strings.chooseAvatar,
                                style = MaterialTheme.typography.titleMedium
                            )

                            AvatarPickerRow(
                                selectedAvatarId = selectedAvatar,
                                onSelect = { selectedAvatar = it }
                            )
                        }
                    }

                    Button(
                        onClick = { onCreateRoom(roomName, nickname, selectedAvatar) },
                        enabled = !isLoading && nickname.isNotBlank() && roomName.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_create_room_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.AddCircle, contentDescription = null)
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(strings.createRoomBtn, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JoinRoomScreen(
    strings: Strings,
    currentUser: FirebaseUser,
    defaultName: String,
    defaultAvatarId: Int,
    isLoading: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onJoinRoom: (roomCode: String, nickname: String, avatarId: Int) -> Unit
) {
    var roomCode by remember { mutableStateOf("") }
    var nickname by remember {
        mutableStateOf(defaultName.ifBlank { currentUser.displayName ?: "Player" }.take(30))
    }
    var selectedAvatar by remember { mutableIntStateOf(defaultAvatarId) }

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = strings.joinRoomTitle,
                    onBack = onBack,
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
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    errorMessage?.let { ErrorStateCard(message = it) }

                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            OutlinedTextField(
                                value = roomCode,
                                onValueChange = { input ->
                                    roomCode = input.uppercase().filter { it.isLetterOrDigit() }.take(6)
                                },
                                label = { Text(strings.enterRoomCode) },
                                placeholder = { Text(strings.roomCodeHint) },
                                leadingIcon = { Icon(AppIcons.Key, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("join_room_code_input")
                            )

                            OutlinedTextField(
                                value = nickname,
                                onValueChange = { if (it.length <= 30) nickname = it },
                                label = { Text(strings.yourNickname) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("join_room_nickname_input")
                            )

                            Text(
                                text = strings.chooseAvatar,
                                style = MaterialTheme.typography.titleMedium
                            )

                            AvatarPickerRow(
                                selectedAvatarId = selectedAvatar,
                                onSelect = { selectedAvatar = it }
                            )

                            Text(
                                text = strings.reconnectHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = { onJoinRoom(roomCode, nickname, selectedAvatar) },
                        enabled = !isLoading && roomCode.length == 6 && nickname.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("confirm_join_room_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onSecondary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = strings.joinRoomBtn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AvatarPickerRow(
    selectedAvatarId: Int,
    onSelect: (Int) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(GAME_AVATARS) { avatar ->
            AvatarBadge(
                avatarId = avatar.id,
                size = 52.dp,
                selected = avatar.id == selectedAvatarId,
                modifier = Modifier
                    .clickable { onSelect(avatar.id) }
                    .testTag("avatar_option_${avatar.id}")
            )
        }
    }
}
