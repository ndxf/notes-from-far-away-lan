package com.aakhalid.nfal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aakhalid.nfal.app.data.preferences.AppPreferences
import com.aakhalid.nfal.app.data.repository.NoteRepository
import com.aakhalid.nfal.app.data.repository.SyncResult
import com.aakhalid.nfal.app.domain.Note
import com.aakhalid.nfal.app.util.ConnectivityObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val notes: List<Note>  = emptyList(),
    val isOnline: Boolean  = false,
    val isSyncing: Boolean = false,
    val lastSync: Long     = 0L,
    val columns: Int       = 2,
    val theme: String      = "dark",
    val syncError: String? = null,
)

/** Signals that need to bubble up to the NavHost (auth expiry). */
sealed class HomeEvent {
    data object SessionExpired : HomeEvent()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repo:        NoteRepository,
    private val prefs:       AppPreferences,
    private val connectivity: ConnectivityObserver,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<HomeEvent>()
    val events: SharedFlow<HomeEvent> = _events.asSharedFlow()

    init {
        // Collect notes from Room (always-fresh local cache)
        viewModelScope.launch {
            repo.notes.collect { notes ->
                _uiState.update { it.copy(notes = notes) }
            }
        }
        // Collect connectivity state; trigger sync when coming online
        viewModelScope.launch {
            connectivity.isConnected.collect { online ->
                _uiState.update { it.copy(isOnline = online) }
                if (online) syncNow()
            }
        }
        // Collect persisted settings
        viewModelScope.launch {
            combine(prefs.columns, prefs.theme, prefs.lastSync) { cols, theme, sync ->
                Triple(cols, theme, sync)
            }.collect { (cols, theme, sync) ->
                _uiState.update { it.copy(columns = cols, theme = theme, lastSync = sync) }
            }
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, syncError = null) }
            when (val result = repo.sync()) {
                SyncResult.Success     -> _uiState.update { it.copy(isSyncing = false) }
                SyncResult.AuthError   -> {
                    _uiState.update { it.copy(isSyncing = false) }
                    _events.emit(HomeEvent.SessionExpired)
                }
                SyncResult.NetworkError -> _uiState.update {
                    it.copy(isSyncing = false, syncError = "Could not reach server")
                }
            }
        }
    }

    // ── Note mutations (online only) ──────────────────────────────────────────

    fun createNote(onCreated: (Note) -> Unit) {
        viewModelScope.launch {
            runCatching { repo.createNote("", "") }.fold(
                onSuccess = onCreated,
                onFailure = { /* caller can observe syncError or show snackbar */ }
            )
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            runCatching { repo.deleteNote(id) }
        }
    }

    // ── Settings ──────────────────────────────────────────────────────────────

    fun updateColumns(cols: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(columns = cols) }   // optimistic
            runCatching { repo.updateSettings(null, cols) }
        }
    }

    fun updateTheme(theme: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(theme = theme) }    // optimistic
            runCatching { repo.updateSettings(theme, null) }
        }
    }
}
