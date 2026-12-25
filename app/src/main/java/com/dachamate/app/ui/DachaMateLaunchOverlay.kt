package com.dachamate.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dachamate.app.R
import com.dachamate.app.ui.theme.LocalDachaMateColors
import com.dachamate.app.ui.theme.LocalDachaMateThemeOption
import com.dachamate.app.ui.theme.drawDachaThemePattern
import kotlinx.coroutines.delay

private const val LAUNCH_OVERLAY_DURATION_SECONDS = 5
private const val WCAG_BADGE_ASPECT_RATIO = 368f / 130f

@Composable
internal fun DachaMateLaunchOverlay(onDismiss: () -> Unit) {
    var secondsRemaining by remember { mutableIntStateOf(LAUNCH_OVERLAY_DURATION_SECONDS) }
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val cardScale = remember { Animatable(0.94f) }

    LaunchedEffect(Unit) {
        cardScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    LaunchedEffect(Unit) {
        for (remaining in LAUNCH_OVERLAY_DURATION_SECONDS downTo 1) {
            secondsRemaining = remaining
            delay(1_000)
        }
        currentOnDismiss()
    }

    val backdropColor = MaterialTheme.colorScheme.background.copy(alpha = 0.96f)
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val themeOption = LocalDachaMateThemeOption.current
    val semantic = LocalDachaMateColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropColor)
            .drawBehind {
                drawCircle(
                    color = primaryContainer.copy(alpha = 0.55f),
                    radius = size.maxDimension * 0.42f,
                    center = Offset(size.width * 0.15f, size.height * 0.18f),
                )
                drawDachaThemePattern(
                    pattern = themeOption.pattern,
                    primaryAccent = semantic.patternAccent,
                    secondaryAccent = semantic.patternSecondary,
                    intensity = if (semantic.isDark) 0.45f else 0.36f,
                )
            }
            .clickable(
                onClickLabel = stringResource(R.string.launch_overlay_tap),
                role = Role.Button,
                onClick = onDismiss,
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .semantics(mergeDescendants = true) {}
            .testTag("launch_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top balance spacer so main launch card remains optically centred on tall screens.
            Box(Modifier.size(1.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 390.dp)
                    .padding(vertical = 12.dp)
                    .graphicsLayer {
                        scaleX = cardScale.value
                        scaleY = cardScale.value
                    },
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(primaryContainer.copy(alpha = 0.4f))
                            .padding(10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.mipmap.dachamate_logo),
                            contentDescription = stringResource(R.string.app_name),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        text = stringResource(R.string.launch_overlay_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    LinearProgressIndicator(
                        progress = { secondsRemaining / LAUNCH_OVERLAY_DURATION_SECONDS.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .clip(RoundedCornerShape(50)),
                        color = primary,
                        trackColor = primaryContainer,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = primaryContainer.copy(alpha = 0.65f),
                    ) {
                        Text(
                            text = stringResource(R.string.launch_overlay_tap),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.launch_overlay_countdown, secondsRemaining),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Bottom-centre branding area directly below the centred DachaMate logo card.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.wcag_22_aa_gold),
                    contentDescription = stringResource(R.string.wcag_badge_title),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .widthIn(min = 120.dp, max = 168.dp)
                        .fillMaxWidth(0.46f)
                        .aspectRatio(WCAG_BADGE_ASPECT_RATIO)
                        .testTag("launch_wcag_badge"),
                )
                Text(
                    text = stringResource(R.string.wcag_badge_status),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
