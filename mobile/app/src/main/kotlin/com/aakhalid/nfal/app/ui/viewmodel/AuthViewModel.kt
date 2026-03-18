package com.aakhalid.nfal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aakhalid.nfal.app.data.preferences.AppPreferences
import com.aakhalid.nfal.app.data.repository.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthUiState {
    data object Loading       : AuthUiState()
    data object NeedsSetup    : AuthUiState()   // server has no password yet
    data object NeedsLogin    : AuthUiState()   // no stored token / token invalid
    data object Authenticated : AuthUiState()
    data class  Error(val message: String) : AuthUiState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repo:  NoteRepository,
    private val prefs: AppPreferences,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Loading)
    val uiState: StateFlow<AuthUiState> = _uiState

    init { checkInitialState() }

    private fun checkInitialState() {
        viewModelScope.launch {
            val serverUrl = prefs.serverUrl.first()
            if (serverUrl.isBlank()) {
                // No server configured yet — ask user for URL + first login
                _uiState.value = AuthUiState.NeedsSetup
                return@launch
            }

            val token = prefs.jwtToken.first()
            if (token.isBlank()) {
                _uiState.value = AuthUiState.NeedsLogin
                return@launch
            }

            // Token present — validate by checking auth status; if 401 we'll catch it below
            runCatching { repo.getAuthStatus() }.fold(
                onSuccess = { _uiState.value = AuthUiState.Authenticated },
                onFailure = { _uiState.value = AuthUiState.NeedsLogin },
            )
        }
    }

    fun login(password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            runCatching { repo.login(password) }.fold(
                onSuccess = { _uiState.value = AuthUiState.Authenticated },
                onFailure = { _uiState.value = AuthUiState.Error(it.message ?: "Login failed") },
            )
        }
    }

    /** Called from ServerSetupScreen — saves URL then attempts login. */
    fun setupAndLogin(serverUrl: String, password: String) {
        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            prefs.setServerUrl(serverUrl)
            runCatching { repo.login(password) }.fold(
                onSuccess = { _uiState.value = AuthUiState.Authenticated },
                onFailure = { e ->
                    // Clear the URL so the user can fix it
                    prefs.setServerUrl("")
                    _uiState.value = AuthUiState.Error(e.message ?: "Could not connect")
                },
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            repo.logout()
            _uiState.value = AuthUiState.NeedsLogin
        }
    }

    fun clearError() {
        if (_uiState.value is AuthUiState.Error) _uiState.value = AuthUiState.NeedsLogin
    }
}
