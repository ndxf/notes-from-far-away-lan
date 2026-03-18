package com.aakhalid.nfal.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aakhalid.nfal.app.ui.viewmodel.HomeViewModel
import com.aakhalid.nfal.app.ui.viewmodel.NoteViewModel
import com.aakhalid.nfal.app.util.formatDate
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteViewerScreen(
    noteId: String,
    isOnline: Boolean,
    onBack: () -> Unit,
    onEditRequest: (String) -> Unit,
    onDeleted: () -> Unit,
    homeVm: HomeViewModel = hiltViewModel(),
    noteVm: NoteViewModel = hiltViewModel(),
) {
    val state   by noteVm.state.collectAsState()
    val colors  = MaterialTheme.colorScheme
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()
    var copied  by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title  = { Text("Delete note?") },
            text   = { Text("\"${state.title.ifBlank { "Untitled" }}\" will be permanently deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        homeVm.deleteNote(noteId)
                        onDeleted()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.error),
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            },
            shape = RoundedCornerShape(20.dp),
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back")
                    }
                },
                title = {
                    Text(
                        text  = state.title.ifBlank { "Untitled" },
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                    )
                },
                actions = {
                    // Copy body to clipboard
                    IconButton(onClick = {
                        copyToClipboard(context, state.body)
                        copied = true
                        scope.launch {
                            kotlinx.coroutines.delay(2000)
                            copied = false
                        }
                    }) {
                        Icon(
                            if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                            contentDescription = "Copy body",
                            tint = if (copied) colors.secondary else colors.onSurfaceVariant,
                        )
                    }
                    // Edit — only when online
                    if (isOnline) {
                        IconButton(onClick = { onEditRequest(noteId) }) {
                            Icon(Icons.Outlined.Edit, "Edit", tint = colors.primary)
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Outlined.Delete, "Delete", tint = colors.error)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                ),
            )
        },
        containerColor = colors.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            // Metadata bar
            Surface(
                color     = colors.surfaceVariant,
                modifier  = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    state.note?.let { note ->
                        Text(
                            "Created ${formatDate(note.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                        Text("·", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        Text(
                            "Updated ${formatDate(note.updatedAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // Body
            if (state.body.isBlank()) {
                Text(
                    "Empty note.",
                    style    = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color    = colors.onSurfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                )
            } else {
                Text(
                    text     = state.body,
                    style    = MaterialTheme.typography.bodyMedium,
                    color    = colors.onBackground,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
                )
            }
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val cm   = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("note", text)
    cm.setPrimaryClip(clip)
}
