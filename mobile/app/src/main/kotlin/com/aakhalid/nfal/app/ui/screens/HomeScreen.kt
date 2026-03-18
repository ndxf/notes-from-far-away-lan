package com.aakhalid.nfal.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aakhalid.nfal.app.domain.Note
import com.aakhalid.nfal.app.ui.components.DrawerContent
import com.aakhalid.nfal.app.ui.components.NoteCard
import com.aakhalid.nfal.app.ui.components.OfflineBanner
import com.aakhalid.nfal.app.ui.components.PulseFab
import com.aakhalid.nfal.app.ui.viewmodel.HomeEvent
import com.aakhalid.nfal.app.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNoteClick: (Note) -> Unit,
    onNoteCreate: (Note) -> Unit,
    onSettingsClick: () -> Unit,
    onSessionExpired: () -> Unit,
    vm: HomeViewModel = hiltViewModel(),
) {
    val state       by vm.uiState.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope       = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var activeNoteId by remember { mutableStateOf<String?>(null) }

    // Listen for auth expiry events
    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            if (event is HomeEvent.SessionExpired) onSessionExpired()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)) {
                DrawerContent(
                    notes          = state.notes,
                    activeNoteId   = activeNoteId,
                    onNoteClick    = { note ->
                        activeNoteId = note.id
                        scope.launch { drawerState.close() }
                        onNoteClick(note)
                    },
                    onSettingsClick = {
                        scope.launch { drawerState.close() }
                        onSettingsClick()
                    },
                )
            }
        }
    ) {
        Scaffold(
            modifier     = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar       = {
                Column {
                    TopAppBar(
                        title = { Text("Notes") },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Outlined.Menu, "Open drawer")
                            }
                        },
                        actions = {
                            // Note count badge
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                tonalElevation = 0.dp,
                            ) {
                                Text(
                                    "${state.notes.size}",
                                    style    = MaterialTheme.typography.labelMedium,
                                    color    = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            if (state.isSyncing) {
                                CircularProgressIndicator(
                                    modifier    = Modifier.size(20.dp).padding(end = 4.dp),
                                    strokeWidth = 2.dp,
                                )
                            }
                        },
                        scrollBehavior = scrollBehavior,
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor       = MaterialTheme.colorScheme.background,
                            scrolledContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                    )
                    OfflineBanner(
                        isOffline  = !state.isOnline,
                        lastSyncMs = state.lastSync,
                    )
                }
            },
            floatingActionButton = {
                // FAB is only shown when online — offline = read-only
                AnimatedVisibility(
                    visible = state.isOnline,
                    enter   = scaleIn() + fadeIn(),
                    exit    = scaleOut() + fadeOut(),
                ) {
                    PulseFab(
                        onClick = {
                            vm.createNote { note ->
                                activeNoteId = note.id
                                onNoteCreate(note)
                            }
                        }
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            if (state.notes.isEmpty()) {
                EmptyState(
                    isOnline = state.isOnline,
                    modifier = Modifier.padding(innerPadding),
                )
            } else {
                NoteGrid(
                    notes    = state.notes,
                    columns  = state.columns,
                    onNoteClick = { note ->
                        activeNoteId = note.id
                        onNoteClick(note)
                    },
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun NoteGrid(
    notes: List<Note>,
    columns: Int,
    onNoteClick: (Note) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalStaggeredGrid(
        columns        = StaggeredGridCells.Fixed(columns.coerceIn(1, 5)),
        modifier       = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalItemSpacing   = 10.dp,
    ) {
        items(notes, key = { it.id }) { note ->
            NoteCard(
                note    = note,
                onClick = { onNoteClick(note) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Composable
private fun EmptyState(
    isOnline: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (isOnline) Icons.Outlined.NoteAdd else Icons.Outlined.CloudOff,
            contentDescription = null,
            tint     = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(64.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text      = if (isOnline) "No notes yet" else "No cached notes",
            style     = MaterialTheme.typography.titleMedium,
            color     = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        Text(
            text      = if (isOnline) "Tap + to create your first note"
                        else "Connect to your server to sync notes",
            style     = MaterialTheme.typography.bodySmall,
            color     = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            textAlign = TextAlign.Center,
            modifier  = Modifier.padding(horizontal = 32.dp, vertical = 6.dp),
        )
    }
}
