package com.aakhalid.nfal.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aakhalid.nfal.app.ui.viewmodel.NoteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    noteId: String,
    onBack: () -> Unit,
    vm: NoteViewModel = hiltViewModel(),
) {
    val state    by vm.state.collectAsState()
    val colors   = MaterialTheme.colorScheme
    val bodyFocus = remember { FocusRequester() }

    // Auto-focus body when the note is newly created (empty)
    LaunchedEffect(state.note) {
        if (state.note != null && state.note!!.title.isBlank() && state.note!!.body.isBlank()) {
            bodyFocus.requestFocus()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = {
                        vm.saveNow()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back")
                    }
                },
                title = { /* title is inline in the body area */ },
                actions = {
                    when {
                        state.isSaving -> CircularProgressIndicator(
                            modifier    = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color       = colors.primary,
                        )
                        state.savedOk -> Icon(
                            Icons.Outlined.Check,
                            contentDescription = "Saved",
                            tint   = colors.secondary,
                            modifier = Modifier.padding(end = 8.dp),
                        )
                        state.isDirty -> IconButton(onClick = { vm.saveNow() }) {
                            Icon(
                                Icons.Outlined.Save,
                                contentDescription = "Save",
                                tint = colors.primary,
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
            )
        },
        containerColor = colors.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(8.dp))

            // Inline title field
            BasicTextField(
                value          = state.title,
                onValueChange  = vm::onTitleChange,
                textStyle      = TextStyle(
                    fontSize   = 22.sp,
                    fontFamily = MaterialTheme.typography.titleLarge.fontFamily,
                    fontWeight = MaterialTheme.typography.titleLarge.fontWeight,
                    color      = colors.onBackground,
                    letterSpacing = (-0.3).sp,
                ),
                cursorBrush    = SolidColor(colors.primary),
                singleLine     = false,
                maxLines       = 3,
                modifier       = Modifier.fillMaxWidth(),
                decorationBox  = { inner ->
                    Box {
                        if (state.title.isEmpty()) {
                            Text(
                                "Title",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurfaceVariant.copy(alpha = 0.35f),
                            )
                        }
                        inner()
                    }
                }
            )

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = colors.outlineVariant)
            Spacer(Modifier.height(16.dp))

            // Body field
            BasicTextField(
                value          = state.body,
                onValueChange  = vm::onBodyChange,
                textStyle      = TextStyle(
                    fontSize   = 15.sp,
                    color      = colors.onBackground,
                    lineHeight = 24.sp,
                ),
                cursorBrush    = SolidColor(colors.primary),
                modifier       = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 300.dp)
                    .focusRequester(bodyFocus),
                decorationBox  = { inner ->
                    Box {
                        if (state.body.isEmpty()) {
                            Text(
                                "Start writing…",
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp),
                                color = colors.onSurfaceVariant.copy(alpha = 0.35f),
                            )
                        }
                        inner()
                    }
                }
            )

            // Space so content isn't hidden behind nav bar
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            Spacer(Modifier.height(32.dp))
        }
    }
}
