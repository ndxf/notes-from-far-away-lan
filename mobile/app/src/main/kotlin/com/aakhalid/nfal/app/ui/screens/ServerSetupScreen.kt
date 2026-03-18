package com.aakhalid.nfal.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aakhalid.nfal.app.ui.viewmodel.AuthUiState
import com.aakhalid.nfal.app.ui.viewmodel.AuthViewModel

@Composable
fun ServerSetupScreen(
    onAuthenticated: () -> Unit,
    vm: AuthViewModel = hiltViewModel(),
) {
    val uiState by vm.uiState.collectAsState()
    val colors  = MaterialTheme.colorScheme
    val focus   = LocalFocusManager.current

    var serverUrl     by remember { mutableStateOf("http://") }
    var password      by remember { mutableStateOf("") }
    var showPassword  by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Authenticated) onAuthenticated()
    }

    val isLoading = uiState is AuthUiState.Loading
    val errorMsg  = (uiState as? AuthUiState.Error)?.message

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Icon + heading
            Icon(
                Icons.Outlined.Wifi,
                contentDescription = null,
                tint   = colors.primary,
                modifier = Modifier.size(52.dp),
            )
            Text(
                "Connect to Your Server",
                style     = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Text(
                "Enter the LAN address of your Notes Far Away server and your password.",
                style     = MaterialTheme.typography.bodyMedium,
                color     = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(4.dp))

            // Server URL field
            OutlinedTextField(
                value         = serverUrl,
                onValueChange = { serverUrl = it },
                label         = { Text("Server URL") },
                placeholder   = { Text("http://192.168.1.42:6970") },
                leadingIcon   = { Icon(Icons.Outlined.Language, null) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction    = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                singleLine    = true,
                shape         = RoundedCornerShape(16.dp),
                modifier      = Modifier.fillMaxWidth(),
            )

            // Password field
            OutlinedTextField(
                value         = password,
                onValueChange = { password = it },
                label         = { Text("Password") },
                leadingIcon   = { Icon(Icons.Outlined.Lock, null) },
                trailingIcon  = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = "Toggle password",
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None
                                       else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction    = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focus.clearFocus()
                        if (serverUrl.isNotBlank() && password.isNotBlank()) {
                            vm.setupAndLogin(serverUrl.trim(), password)
                        }
                    }
                ),
                singleLine    = true,
                shape         = RoundedCornerShape(16.dp),
                modifier      = Modifier.fillMaxWidth(),
            )

            // Error
            AnimatedVisibility(errorMsg != null) {
                Text(
                    errorMsg ?: "",
                    style  = MaterialTheme.typography.bodySmall,
                    color  = colors.error,
                    textAlign = TextAlign.Center,
                )
            }

            // Connect button
            Button(
                onClick  = { vm.setupAndLogin(serverUrl.trim(), password) },
                enabled  = !isLoading && serverUrl.isNotBlank() && password.isNotBlank(),
                shape    = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color    = colors.onPrimary,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(Icons.Outlined.ConnectWithoutContact, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Connect")
                }
            }
        }
    }
}
