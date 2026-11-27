package com.example.ui.screens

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
import androidx.compose.material.icons.filled.AccountCircle
import com.example.ui.theme.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.AuthRepository
import com.example.localization.Strings
import com.example.model.AppLanguage
import com.example.model.GamePlayer
import com.example.model.KnowledgeFact
import com.example.model.ThemePreference
import com.example.model.UserPreferences
import com.example.ui.theme.AvatarBadge
import com.example.ui.theme.DeshChiniBackground
import com.example.ui.theme.DeshChiniTopBar
import com.google.firebase.auth.FirebaseUser

@Composable
fun KnowledgeCardScreen(
    strings: Strings,
    language: AppLanguage,
    playerWord: String,
    imposterWord: String,
    difficulty: String,
    fact: KnowledgeFact,
    onBack: () -> Unit
) {
    val explanation = if (language == AppLanguage.BANGLA) fact.explanationBn else fact.explanationEn
    val verifiedFact = if (language == AppLanguage.BANGLA) fact.verifiedFactBn else fact.verifiedFactEn

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = strings.knowledgeTitle,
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
                        .widthIn(max = 580.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(AppIcons.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(fact.region, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text("• $difficulty", style = MaterialTheme.typography.labelMedium)
                            }
                            Text(
                                text = playerWord,
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "${strings.imposterWordLabel}: $imposterWord • ${strings.topicLabel}: ${fact.topic}",
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(AppIcons.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(strings.knowledgeTitle, style = MaterialTheme.typography.titleLarge)
                            }
                            Text(
                                text = explanation,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(AppIcons.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                                Text(
                                    text = strings.verifiedFactLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            Text(
                                text = verifiedFact,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }

                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("knowledge_back_button")
                    ) {
                        Text(strings.back)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(
    strings: Strings,
    players: List<GamePlayer>,
    onBack: () -> Unit
) {
    val sorted = remember(players) {
        players.sortedWith(compareByDescending<GamePlayer> { it.score }.thenByDescending { it.roundsWon })
    }

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = strings.leaderboardTitle,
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
                Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                    if (sorted.all { it.score == 0 }) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(
                                text = strings.noScoresYet,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        itemsIndexed(sorted, key = { _, p -> p.id }) { index, player ->
                            val rank = index + 1
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(
                                    containerColor = if (rank == 1 && player.score > 0) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "#$rank",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    AvatarBadge(avatarId = player.avatarId)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(player.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "${strings.roundsWonLabel}: ${player.roundsWon}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (rank == 1 && player.score > 0) {
                                            Icon(
                                                imageVector = AppIcons.EmojiEvents,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = "${player.score} pts",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HowToPlayScreen(
    strings: Strings,
    onBack: () -> Unit
) {
    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = strings.howToPlayTitle,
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    strings.howToPlaySteps.forEach { (title, body) ->
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = body,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun UserSettingsScreen(
    strings: Strings,
    prefs: UserPreferences,
    currentUser: FirebaseUser?,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetTheme: (ThemePreference) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onSaveProfile: (String, Int) -> Unit,
    onOpenAdminBank: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var profileName by remember(prefs.defaultPlayerName) { mutableStateOf(prefs.defaultPlayerName) }
    var profileAvatar by remember(prefs.defaultAvatarId) { mutableIntStateOf(prefs.defaultAvatarId) }
    var authBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = strings.userSettingsTitle,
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
                    // Language & Theme
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AppLanguage.entries.forEach { lang ->
                                    FilterChip(
                                        selected = prefs.language == lang,
                                        onClick = { onSetLanguage(lang) },
                                        label = { Text(if (lang == AppLanguage.BANGLA) "বাংলা" else "English") },
                                        modifier = Modifier.testTag("settings_lang_${lang.code}")
                                    )
                                }
                            }

                            Text(strings.themeLabel, style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = prefs.themePreference == ThemePreference.SYSTEM,
                                    onClick = { onSetTheme(ThemePreference.SYSTEM) },
                                    label = { Text(strings.themeSystem) }
                                )
                                FilterChip(
                                    selected = prefs.themePreference == ThemePreference.LIGHT,
                                    onClick = { onSetTheme(ThemePreference.LIGHT) },
                                    label = { Text(strings.themeLight) }
                                )
                                FilterChip(
                                    selected = prefs.themePreference == ThemePreference.DARK,
                                    onClick = { onSetTheme(ThemePreference.DARK) },
                                    label = { Text(strings.themeDark) }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.soundEffectsLabel, style = MaterialTheme.typography.titleMedium)
                                Switch(checked = prefs.soundEnabled, onCheckedChange = onSetSound)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.hapticsLabel, style = MaterialTheme.typography.titleMedium)
                                Switch(checked = prefs.hapticsEnabled, onCheckedChange = onSetHaptics)
                            }
                        }
                    }

                    // Player Profile & Account
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(strings.playerProfileSection, style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = profileName,
                                onValueChange = { if (it.length <= 24) profileName = it },
                                label = { Text(strings.yourNickname) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            AvatarPickerRow(selectedAvatarId = profileAvatar, onSelect = { profileAvatar = it })
                            Button(
                                onClick = { onSaveProfile(profileName, profileAvatar) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(strings.save)
                            }

                            if (currentUser != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(strings.signedInAs, style = MaterialTheme.typography.labelMedium)
                                        Text(currentUser.email ?: currentUser.displayName ?: currentUser.uid, style = MaterialTheme.typography.bodyLarge)
                                    }
                                    if (isAdmin) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.tertiaryContainer
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(AppIcons.Verified, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Text(strings.adminBadge, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = { AuthRepository.signOut(credentialManager, scope) },
                                    modifier = Modifier.fillMaxWidth().testTag("settings_sign_out_button")
                                ) {
                                    Icon(AppIcons.Logout, contentDescription = null)
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text(strings.signOutBtn)
                                }
                            } else {
                                authError?.let {
                                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                                }
                                OutlinedButton(
                                    onClick = {
                                        authBusy = true
                                        authError = null
                                        AuthRepository.onGoogleSignInClicked(
                                            context = context,
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onAuthSuccess = { authBusy = false },
                                            onAuthError = { msg -> authBusy = false; authError = msg },
                                            onAuthCancelled = { authBusy = false }
                                        )
                                    },
                                    enabled = !authBusy,
                                    modifier = Modifier.fillMaxWidth().testTag("settings_google_sign_in_button")
                                ) {
                                    Text(strings.signInGoogleBtn)
                                }
                            }
                        }
                    }

                    // Admin-only section: strictly hidden unless authenticated user has verified Admin role!
                    if (isAdmin) {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(AppIcons.AdminPanelSettings, contentDescription = null)
                                    Text(strings.adminSectionTitle, style = MaterialTheme.typography.titleMedium)
                                }
                                Button(
                                    onClick = onOpenAdminBank,
                                    modifier = Modifier.fillMaxWidth().testTag("open_admin_word_bank_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text(strings.openAdminBankBtn)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
