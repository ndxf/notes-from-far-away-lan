package com.aakhalid.nfal.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aakhalid.nfal.app.data.repository.NoteRepository
import com.aakhalid.nfal.app.domain.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NoteEditState(
    val note: Note?        = null,
    val title: String      = "",
    val body: String       = "",
    val isSaving: Boolean  = false,
    val isDirty: Boolean   = false,
    val savedOk: Boolean   = false,
    val error: String?     = null,
)

@HiltViewModel
class NoteViewModel @Inject constructor(
    private val repo: NoteRepository,
    savedState: SavedStateHandle,
) : ViewModel() {

    private val noteId: String = checkNotNull(savedState["noteId"])

    private val _state = MutableStateFlow(NoteEditState())
    val state: StateFlow<NoteEditState> = _state.asStateFlow()

    private var autoSaveJob: Job? = null

    init {
        viewModelScope.launch {
            repo.notes.map { list -> list.firstOrNull { it.id == noteId } }
                .distinctUntilChanged()
                .collect { note ->
                    if (note != null && !_state.value.isDirty) {
                        // Refresh from cache when not editing
                        _state.update { it.copy(note = note, title = note.title, body = note.body) }
                    }
                }
        }
    }

    fun onTitleChange(value: String) {
        _state.update { it.copy(title = value, isDirty = true, savedOk = false) }
        scheduleAutoSave()
    }

    fun onBodyChange(value: String) {
        _state.update { it.copy(body = value, isDirty = true, savedOk = false) }
        scheduleAutoSave()
    }

    private fun scheduleAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(700)
            saveNow()
        }
    }

    fun saveNow() {
        val s = _state.value
        if (!s.isDirty) return
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            runCatching { repo.updateNote(noteId, s.title, s.body) }.fold(
                onSuccess = { _state.update { it.copy(isSaving = false, isDirty = false, savedOk = true) } },
                onFailure = { e -> _state.update { it.copy(isSaving = false, error = e.message) } },
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Flush any pending auto-save when navigating away
        if (_state.value.isDirty) {
            viewModelScope.launch { saveNow() }
        }
    }
}
