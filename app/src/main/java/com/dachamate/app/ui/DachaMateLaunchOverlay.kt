package com.dachamate.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dachamate.app.R
import kotlinx.coroutines.delay

private const val LAUNCH_OVERLAY_DURATION_SECONDS = 5

@Composable
internal fun DachaMateLaunchOverlay(onDismiss: () -> Unit) {
    var secondsRemaining by remember { mutableIntStateOf(LAUNCH_OVERLAY_DURATION_SECONDS) }
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    LaunchedEffect(Unit) {
        for (remaining in LAUNCH_OVERLAY_DURATION_SECONDS downTo 1) {
            secondsRemaining = remaining
            delay(1_000)
        }
        currentOnDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDDF7F5EC))
            .clickable(onClickLabel = stringResource(R.string.launch_overlay_tap), role = Role.Button, onClick = onDismiss)
            .semantics(mergeDescendants = true) {}
            .testTag("launch_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .padding(horizontal = 28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.94f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 34.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Image(
                    painter = painterResource(R.mipmap.dachamate_logo),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(112.dp),
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E513B),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = stringResource(R.string.launch_overlay_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF43564A),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.launch_overlay_tap),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1E513B),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.launch_overlay_countdown, secondsRemaining),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF52665A),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
