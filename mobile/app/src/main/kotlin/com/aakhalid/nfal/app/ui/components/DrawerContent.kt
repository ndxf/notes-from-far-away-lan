package com.aakhalid.nfal.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aakhalid.nfal.app.domain.Note
import com.aakhalid.nfal.app.util.formatDate
import com.aakhalid.nfal.app.util.truncate

@Composable
fun DrawerContent(
    notes: List<Note>,
    activeNoteId: String?,
    onNoteClick: (Note) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(colors.surface)
            .padding(top = 48.dp)   // clear status bar
    ) {
        // Header
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                Icons.Outlined.StickyNote2,
                contentDescription = null,
                tint   = colors.primary,
                modifier = Modifier.size(22.dp),
            )
            Text(
                "Notes Far Away",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color    = colors.outlineVariant,
        )
        Spacer(Modifier.height(8.dp))

        // Note count badge
        Text(
            text  = "${notes.size} ${if (notes.size == 1) "note" else "notes"}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        )

        // Note list
        LazyColumn(
            modifier       = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 4.dp),
        ) {
            items(notes, key = { it.id }) { note ->
                DrawerNoteItem(
                    note      = note,
                    isActive  = note.id == activeNoteId,
                    onClick   = { onNoteClick(note) },
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            color    = colors.outlineVariant,
        )

        // Settings row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onSettingsClick)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Outlined.Settings, contentDescription = null, tint = colors.onSurfaceVariant)
            Text("Settings", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }

        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

@Composable
private fun DrawerNoteItem(
    note: Note,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val bgColor = if (isActive) colors.primaryContainer else colors.surface

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text     = note.title.ifBlank { "Untitled" },
                style    = if (note.title.isBlank())
                    MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic)
                else MaterialTheme.typography.bodyMedium,
                color    = if (isActive) colors.onPrimaryContainer else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (note.body.isNotBlank()) {
                Text(
                    text     = truncate(note.body, 60),
                    style    = MaterialTheme.typography.bodySmall,
                    color    = (if (isActive) colors.onPrimaryContainer else colors.onSurfaceVariant).copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text  = formatDate(note.updatedAt),
                style = MaterialTheme.typography.labelSmall,
                color = (if (isActive) colors.onPrimaryContainer else colors.onSurfaceVariant).copy(alpha = 0.5f),
            )
        }
    }
}
