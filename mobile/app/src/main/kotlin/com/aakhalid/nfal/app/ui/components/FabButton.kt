package com.aakhalid.nfal.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun PulseFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    // Infinite pulse ring
    val infiniteTransition = rememberInfiniteTransition(label = "fabPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseOutCubic),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulseScale",
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue  = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseOutCubic),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulseAlpha",
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Pulse ring — drawn behind the FAB
        Surface(
            modifier  = Modifier
                .size(56.dp)
                .scale(pulseScale),
            shape     = CircleShape,
            color     = colors.primary.copy(alpha = pulseAlpha),
            tonalElevation = 0.dp,
        ) {}

        // FAB
        FloatingActionButton(
            onClick           = onClick,
            shape             = CircleShape,
            containerColor    = colors.primary,
            contentColor      = colors.onPrimary,
            elevation         = FloatingActionButtonDefaults.elevation(6.dp, 8.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "New note", modifier = Modifier.size(24.dp))
        }
    }
}
