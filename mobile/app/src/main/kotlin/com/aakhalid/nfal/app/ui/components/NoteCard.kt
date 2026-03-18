package com.aakhalid.nfal.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aakhalid.nfal.app.domain.Note
import com.aakhalid.nfal.app.ui.theme.LocalNfalColors
import com.aakhalid.nfal.app.util.formatDate
import com.aakhalid.nfal.app.util.truncate

private val CardShape = RoundedCornerShape(20.dp)

@Composable
fun NoteCard(
    note: Note,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors     = MaterialTheme.colorScheme
    val extra      = LocalNfalColors.current
    val interSource = remember { MutableInteractionSource() }
    val isPressed  by interSource.collectIsPressedAsState()

    // Lift-on-press spring animation
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 6.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "cardElevation"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) colors.primary.copy(alpha = 0.5f) else extra.cardBorder,
        label = "cardBorder"
    )

    Box(
        modifier = modifier
            .shadow(elevation, CardShape, ambientColor = extra.fabShadow.copy(alpha = 0.15f))
            .clip(CardShape)
            .background(colors.surface)
            .border(1.dp, borderColor, CardShape)
            .clickable(interactionSource = interSource, indication = null, onClick = onClick)
    ) {
        Column {
            // Accent gradient stripe at the top — visible when pressed
            if (isPressed) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(colors.primary, colors.secondary)
                            )
                        )
                )
            } else {
                Spacer(Modifier.height(3.dp))
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                // Title
                if (note.title.isNotBlank()) {
                    Text(
                        text     = note.title,
                        style    = MaterialTheme.typography.titleSmall,
                        color    = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Text(
                        text  = "Untitled",
                        style = MaterialTheme.typography.titleSmall.copy(fontStyle = FontStyle.Italic),
                        color = colors.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                }

                // Body preview
                if (note.body.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text     = truncate(note.body, 160),
                        style    = MaterialTheme.typography.bodySmall,
                        color    = colors.onSurfaceVariant,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 18.sp,
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Timestamp footer
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = null,
                        tint   = colors.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(10.dp),
                    )
                    Text(
                        text  = formatDate(note.updatedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                }
            }
        }
    }
}
