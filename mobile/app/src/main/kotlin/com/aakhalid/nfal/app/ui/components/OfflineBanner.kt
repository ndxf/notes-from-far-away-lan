package com.aakhalid.nfal.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aakhalid.nfal.app.ui.theme.LocalNfalColors
import com.aakhalid.nfal.app.util.formatSyncTime

@Composable
fun OfflineBanner(
    isOffline: Boolean,
    lastSyncMs: Long,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = isOffline,
        enter   = slideInVertically() + fadeIn(),
        exit    = slideOutVertically() + fadeOut(),
        modifier = modifier,
    ) {
        val extra = LocalNfalColors.current
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(extra.offlineBg)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = "Offline",
                tint   = extra.offlineText,
                modifier = Modifier.size(16.dp),
            )
            Column {
                Text(
                    text  = "Offline — read-only",
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.offlineText,
                )
                if (lastSyncMs > 0L) {
                    Text(
                        text  = "Last synced ${formatSyncTime(lastSyncMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = extra.offlineText.copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}
