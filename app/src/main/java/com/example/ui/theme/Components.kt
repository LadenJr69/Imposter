package com.example.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.AppLanguage
import com.example.model.GAME_AVATARS
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

private val ShutterRailColor = Color(0xFF1E1E24)
private val ShutterHoodTop = Color(0xFF2B2B33)
private val ShutterHoodBottom = Color(0xFF141418)
private val ShutterSlatHighlight = Color(0xFF3A3A43)
private val ShutterSlatMid = Color(0xFF25252C)
private val ShutterSlatShadow = Color(0xFF19191F)
private val ShutterSlatGroove = Color(0xFF0D0D10)
private val ShutterSpecular = Color(0x22FFFFFF)
private val ShutterSeam = Color(0x73000000)

@Composable
fun DeshChiniBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeshChiniTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    backContentDescription: String = "Back",
    actions: @Composable () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = backContentDescription
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.Transparent
        )
    )
}

@Composable
fun LanguageToggleChip(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onToggle,
        modifier = modifier.testTag("language_toggle_button"),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (language == AppLanguage.BANGLA) "বাং" else "EN",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = if (language == AppLanguage.BANGLA) "→ EN" else "→ বাং",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun DeshChiniLogoEmblem(
    size: Dp = 92.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .drawWithCache {
                val radius = this.size.minDimension / 2f
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val bgBrush = Brush.linearGradient(
                    colors = listOf(Color(0xFF26262C), Color(0xFF0A0A0C))
                )
                val outerStroke = Stroke(width = 2.dp.toPx())
                val innerStroke = Stroke(width = 1.6.dp.toPx())
                val lensStroke = Stroke(width = 3.5.dp.toPx())
                val handleWidth = 4.5.dp.toPx()
                val crosshairWidth = 1.2.dp.toPx()
                val lensCenter = Offset(center.x - radius * 0.07f, center.y - radius * 0.07f)

                onDrawBehind {
                    drawCircle(brush = bgBrush, radius = radius, center = center)
                    drawCircle(
                        color = Color(0xFFE4E4E7).copy(alpha = 0.6f),
                        radius = radius - 1.5.dp.toPx(),
                        center = center,
                        style = outerStroke
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.2f),
                        radius = radius * 0.64f,
                        center = center,
                        style = innerStroke
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.25f),
                        start = Offset(center.x - radius * 0.68f, center.y),
                        end = Offset(center.x + radius * 0.68f, center.y),
                        strokeWidth = crosshairWidth
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.25f),
                        start = Offset(center.x, center.y - radius * 0.68f),
                        end = Offset(center.x, center.y + radius * 0.68f),
                        strokeWidth = crosshairWidth
                    )
                    drawCircle(
                        color = Color.White,
                        radius = radius * 0.26f,
                        center = lensCenter,
                        style = lensStroke
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(lensCenter.x + radius * 0.18f, lensCenter.y + radius * 0.18f),
                        end = Offset(center.x + radius * 0.36f, center.y + radius * 0.36f),
                        strokeWidth = handleWidth
                    )
                }
            }
    )
}

@Composable
fun AvatarBadge(
    avatarId: Int,
    size: Dp = 44.dp,
    selected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val avatar = GAME_AVATARS[avatarId.coerceIn(0, GAME_AVATARS.lastIndex)]
    val color = AvatarPalette[avatar.id % AvatarPalette.size]
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.18f))
            .border(
                width = if (selected) 2.5.dp else 1.5.dp,
                color = if (selected) MaterialTheme.colorScheme.secondary else color.copy(alpha = 0.6f),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = avatar.emoji,
            fontSize = (size.value * 0.48f).sp
        )
    }
}

@Composable
fun LiveCountdownTimerCard(
    secondsFlow: StateFlow<Int>,
    totalSeconds: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    val secondsRemaining by secondsFlow.collectAsStateWithLifecycle()
    CountdownTimerCard(
        secondsRemaining = secondsRemaining,
        totalSeconds = totalSeconds,
        label = label,
        modifier = modifier
    )
}

@Composable
fun CountdownTimerCard(
    secondsRemaining: Int,
    totalSeconds: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    val safeTotal = totalSeconds.coerceAtLeast(1)
    val progress by animateFloatAsState(
        targetValue = (secondsRemaining.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 260, easing = LinearEasing),
        label = "timerProgress"
    )
    val urgent = secondsRemaining <= 10
    val barColor = if (urgent) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (urgent) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
            }
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.Timer,
                        contentDescription = label,
                        tint = barColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "${secondsRemaining}s",
                    style = MaterialTheme.typography.titleLarge,
                    color = barColor,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun SecretWordCard(
    revealed: Boolean,
    secretWord: String,
    isImposter: Boolean,
    yourSecretLabel: String,
    roleLabel: String,
    roleHint: String,
    hiddenPrompt: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (!revealed) {
                MaterialTheme.colorScheme.surfaceVariant
            } else if (isImposter) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
        ),
        border = BorderStroke(
            2.dp,
            if (!revealed) MaterialTheme.colorScheme.outline
            else if (isImposter) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.primary
        )
    ) {
        AnimatedContent(
            targetState = revealed,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "secretReveal"
        ) { isVisible ->
            if (!isVisible) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = AppIcons.VisibilityOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = hiddenPrompt,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val badgeContentColor = if (isImposter) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isImposter) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Visibility,
                                contentDescription = null,
                                tint = badgeContentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = roleLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = badgeContentColor
                            )
                        }
                    }
                    Text(
                        text = yourSecretLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = secretWord,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        color = if (isImposter) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.testTag("revealed_secret_word_text")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = roleHint,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun PhaseStepBar(
    steps: List<String>,
    activeStep: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, label ->
            val isActive = index == activeStep
            val isDone = index < activeStep
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                color = when {
                    isActive -> MaterialTheme.colorScheme.primary
                    isDone -> MaterialTheme.colorScheme.surfaceVariant
                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isActive) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline.copy(alpha = if (isDone) 0.55f else 0.25f)
                )
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        isActive -> MaterialTheme.colorScheme.onPrimary
                        isDone -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/**
 * High-performance GPU-translated "Dokan-er Shutter" (rolling steel shop shutter) card.
 * Uses RenderNode translationY and zero per-frame Brush allocations for smooth drag FPS.
 */
@Composable
fun RollingShopShutterCard(
    playerKey: Any,
    revealed: Boolean,
    secretWord: String,
    isImposter: Boolean,
    yourSecretLabel: String,
    roleLabel: String,
    roleHint: String,
    pullUpHint: String,
    pullDownHint: String,
    onOpen: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val openFraction = remember(playerKey) { Animatable(0f) }
    var isDragging by remember(playerKey) { mutableStateOf(false) }

    LaunchedEffect(playerKey) {
        openFraction.snapTo(0f)
    }

    LaunchedEffect(revealed, playerKey) {
        if (!isDragging) {
            openFraction.animateTo(
                targetValue = if (revealed) 1f else 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val hoodHeight = 30.dp
    val bottomHandleHeight = 50.dp
    val railWidth = 10.dp
    val containerShape = RoundedCornerShape(18.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(288.dp)
            .clip(containerShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(BorderStroke(2.dp, MaterialTheme.colorScheme.outline), containerShape)
    ) {
        val totalHeightPx = with(density) { maxHeight.toPx() }
        val hoodHeightPx = with(density) { hoodHeight.toPx() }
        val handleHeightPx = with(density) { bottomHandleHeight.toPx() }
        val travelPx = (totalHeightPx - hoodHeightPx - handleHeightPx).coerceAtLeast(1f)
        val fraction = openFraction.value.coerceIn(0f, 1f)

        // 1. Secret word compartment underneath the rolling shutter
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = hoodHeight, start = railWidth, end = railWidth)
                .background(
                    if (isImposter) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.primaryContainer
                )
                .padding(horizontal = 20.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            if (fraction > 0.04f || revealed) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(((fraction - 0.05f) / 0.45f).coerceIn(0f, 1f)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val badgeBg = if (isImposter) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                    val badgeFg = if (isImposter) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimary

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = badgeBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = AppIcons.Visibility,
                                contentDescription = null,
                                tint = badgeFg,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = roleLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = badgeFg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = yourSecretLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = secretWord,
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        color = if (isImposter) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.testTag("revealed_secret_word_text")
                    )

                    Text(
                        text = roleHint,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 2. Left & Right metallic side shutter guide rails
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(top = hoodHeight)
                .width(railWidth)
                .fillMaxHeight()
                .background(ShutterRailColor)
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(top = hoodHeight)
                .width(railWidth)
                .fillMaxHeight()
                .background(ShutterRailColor)
        )

        // 3. Corrugated rolling steel shutter curtain (GPU translationY, zero relayout/allocations)
        val curtainHeightPx = totalHeightPx - hoodHeightPx

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = hoodHeight, start = railWidth, end = railWidth)
                .height(with(density) { curtainHeightPx.toDp() })
                .graphicsLayer {
                    translationY = -(openFraction.value.coerceIn(0f, 1f) * travelPx)
                }
                .pointerInput(playerKey, revealed) {
                    detectVerticalDragGestures(
                        onDragStart = { isDragging = true },
                        onDragEnd = {
                            isDragging = false
                            scope.launch {
                                val current = openFraction.value
                                val shouldOpen = if (revealed) current > 0.62f else current > 0.28f
                                if (shouldOpen) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    openFraction.animateTo(
                                        1f,
                                        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
                                    )
                                    if (!revealed) onOpen()
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    openFraction.animateTo(
                                        0f,
                                        spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
                                    )
                                    if (revealed) onClose()
                                }
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            scope.launch {
                                openFraction.animateTo(if (revealed) 1f else 0f, spring())
                            }
                        },
                        onVerticalDrag = { _, dragAmount ->
                            scope.launch {
                                val deltaFraction = -dragAmount / travelPx
                                openFraction.snapTo((openFraction.value + deltaFraction).coerceIn(0f, 1f))
                            }
                        }
                    )
                }
                .clickable {
                    haptic.performHapticFeedback(
                        if (!revealed) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                    )
                    if (!revealed) onOpen() else onClose()
                }
                .testTag(if (!revealed) "reveal_my_word_button" else "shutter_curtain_handle")
        ) {
            // Static cached corrugated slats (zero object allocation during drag/animation)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val slatHeight = 18.dp.toPx()
                        val slatAreaHeight = (size.height - handleHeightPx).coerceAtLeast(0f)
                        val strokeW = 1.dp.toPx()
                        val seamW = 1.5.dp.toPx()
                        val plateW = 44.dp.toPx()
                        val plateH = 24.dp.toPx()
                        val plateRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        val plateStroke = Stroke(width = 1.2.dp.toPx())

                        onDrawBehind {
                            drawRect(color = ShutterSlatMid, size = Size(size.width, slatAreaHeight))

                            var y = 0f
                            while (y < slatAreaHeight) {
                                val h = (slatAreaHeight - y).coerceAtMost(slatHeight)
                                if (h > 4f) {
                                    val bandH = h * 0.25f
                                    drawRect(
                                        color = ShutterSlatHighlight,
                                        topLeft = Offset(0f, y),
                                        size = Size(size.width, bandH)
                                    )
                                    drawRect(
                                        color = ShutterSlatShadow,
                                        topLeft = Offset(0f, y + h * 0.65f),
                                        size = Size(size.width, h * 0.22f)
                                    )
                                    drawRect(
                                        color = ShutterSlatGroove,
                                        topLeft = Offset(0f, y + h * 0.87f),
                                        size = Size(size.width, h * 0.13f)
                                    )
                                    drawLine(
                                        color = ShutterSpecular,
                                        start = Offset(0f, y + strokeW),
                                        end = Offset(size.width, y + strokeW),
                                        strokeWidth = strokeW
                                    )
                                }
                                y += slatHeight
                            }

                            val centerX = size.width / 2f
                            drawLine(
                                color = ShutterSeam,
                                start = Offset(centerX, 0f),
                                end = Offset(centerX, slatAreaHeight),
                                strokeWidth = seamW
                            )
                            if (slatAreaHeight > 44.dp.toPx()) {
                                val plateTop = slatAreaHeight - plateH - 12.dp.toPx()
                                drawRoundRect(
                                    color = ShutterSlatGroove,
                                    topLeft = Offset(centerX - plateW / 2f, plateTop),
                                    size = Size(plateW, plateH),
                                    cornerRadius = plateRadius
                                )
                                drawRoundRect(
                                    color = Color(0xFF52525B),
                                    topLeft = Offset(centerX - plateW / 2f, plateTop),
                                    size = Size(plateW, plateH),
                                    cornerRadius = plateRadius,
                                    style = plateStroke
                                )
                            }

                            drawRect(
                                color = ShutterHoodBottom,
                                topLeft = Offset(0f, slatAreaHeight),
                                size = Size(size.width, handleHeightPx)
                            )
                            drawLine(
                                color = Color(0x59D4D4D8),
                                start = Offset(0f, slatAreaHeight),
                                end = Offset(size.width, slatAreaHeight),
                                strokeWidth = seamW
                            )
                        }
                    }
            ) {}

            // Center padlock emblem on closed shutter
            if (fraction < 0.35f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = bottomHandleHeight * 0.4f)
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(ShutterSlatGroove.copy(alpha = 0.9f))
                        .border(1.dp, Color(0xFF71717A), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFFFAFAFA),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Bottom Shutter Handle & Pull Prompt
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(bottomHandleHeight)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(56.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFE4E4E7))
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (revealed) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        contentDescription = null,
                        tint = Color(0xFFFAFAFA),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (revealed) pullDownHint else pullUpHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFAFAFA),
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 4. Top Rolling Shutter Hood Housing
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(hoodHeight)
                .background(
                    Brush.verticalGradient(colors = listOf(ShutterHoodTop, ShutterHoodBottom))
                )
                .border(
                    width = 1.dp,
                    color = Color(0xFF3F3F46),
                    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF71717A))
                )
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF52525B))
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF71717A))
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val yOffsetFraction: Float,
    val speed: Float,
    val radiusDp: Float,
    val colorIndex: Int
)

@Composable
fun ConfettiCelebrationOverlay(
    isImposterWin: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 2200, easing = LinearEasing))
    }

    if (progress.value >= 0.99f) return

    val particles = remember {
        val rng = Random(42)
        List(18) {
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                yOffsetFraction = rng.nextFloat() * 0.4f,
                speed = 0.7f + rng.nextFloat() * 0.7f,
                radiusDp = (3 + rng.nextInt(4)).toFloat(),
                colorIndex = it % 4
            )
        }
    }

    val colors = remember(isImposterWin) {
        if (isImposterWin) {
            listOf(MonoPureWhite, MonoSilver, MonoAsh, Color(0xFF52525B))
        } else {
            listOf(MonoPureWhite, MonoSilver, Color(0xFFA1A1AA), Color(0xFF71717A))
        }
    }

    val t = progress.value
    val alpha = ((1f - t) * 1.4f).coerceIn(0f, 0.65f)

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEachIndexed { idx, p ->
            val x = p.xFraction * size.width + sin((t * 6.28f + idx).toDouble()).toFloat() * 14.dp.toPx()
            val y = ((t * p.speed + p.yOffsetFraction) * size.height * 1.1f)
            if (y in 0f..size.height) {
                drawCircle(
                    color = colors[p.colorIndex].copy(alpha = alpha),
                    radius = p.radiusDp.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
    }
}

@Composable
fun ErrorStateCard(
    message: String,
    onRetry: (() -> Unit)? = null,
    retryLabel: String = "Retry",
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = AppIcons.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            if (onRetry != null) {
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text(retryLabel)
                }
            }
        }
    }
}

@Composable
fun LoadingOverlayBox(label: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
