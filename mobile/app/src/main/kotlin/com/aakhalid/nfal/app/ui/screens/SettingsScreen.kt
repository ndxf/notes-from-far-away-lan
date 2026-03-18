package com.aakhalid.nfal.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aakhalid.nfal.app.data.preferences.AppPreferences
import com.aakhalid.nfal.app.ui.viewmodel.AuthViewModel
import com.aakhalid.nfal.app.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    homeVm: HomeViewModel = hiltViewModel(),
    authVm: AuthViewModel = hiltViewModel(),
    prefs: AppPreferences = hiltViewModel<SettingsPrefsViewModel>().prefs,
) {
    val state   by homeVm.uiState.collectAsState()
    val colors  = MaterialTheme.colorScheme
    val scope   = rememberCoroutineScope()
    val context = LocalContext.current

    var serverUrl    by remember { mutableStateOf("") }
    var editingUrl   by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        serverUrl = prefs.serverUrl.first()
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title  = { Text("Sign out?") },
            text   = { Text("Your cached notes will be cleared from this device. They remain safe on your server.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        authVm.logout()
                        onLogout()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.error),
                ) { Text("Sign out") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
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
                title = { Text("Settings") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
            )
        },
        containerColor = colors.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {

            // ── Appearance ──────────────────────────────────────────────────
            SectionHeader("Appearance")

            // Theme toggle
            SettingsRow(
                icon  = if (state.theme == "dark") Icons.Outlined.DarkMode else Icons.Outlined.LightMode,
                label = "Theme",
                value = if (state.theme == "dark") "Void Elegance (Dark)" else "Citrus Dream (Light)",
            ) {
                Switch(
                    checked         = state.theme == "dark",
                    onCheckedChange = { isDark ->
                        homeVm.updateTheme(if (isDark) "dark" else "light")
                    }
                )
            }

            // Columns slider
            SectionHeader("Layout")
            Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.GridView, null, tint = colors.onSurfaceVariant)
                        Text("Grid columns", style = MaterialTheme.typography.bodyMedium)
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.primaryContainer,
                    ) {
                        Text(
                            "${state.columns}",
                            style    = MaterialTheme.typography.labelLarge,
                            color    = colors.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                }
                Slider(
                    value         = state.columns.toFloat(),
                    onValueChange = { homeVm.updateColumns(it.toInt()) },
                    valueRange    = 1f..5f,
                    steps         = 3,
                    colors        = SliderDefaults.colors(thumbColor = colors.primary, activeTrackColor = colors.primary),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("1", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    Text("5", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }

            // ── Server ───────────────────────────────────────────────────────
            SectionHeader("Server")

            if (editingUrl) {
                OutlinedTextField(
                    value         = serverUrl,
                    onValueChange = { serverUrl = it },
                    label         = { Text("Server URL") },
                    leadingIcon   = { Icon(Icons.Outlined.Language, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine    = true,
                    shape         = RoundedCornerShape(16.dp),
                    modifier      = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    trailingIcon  = {
                        Row {
                            IconButton(onClick = { editingUrl = false }) {
                                Icon(Icons.Outlined.Close, "Cancel", tint = colors.error)
                            }
                            IconButton(onClick = {
                                scope.launch {
                                    prefs.setServerUrl(serverUrl.trim())
                                    homeVm.syncNow()
                                    editingUrl = false
                                }
                            }) {
                                Icon(Icons.Outlined.Check, "Save", tint = colors.primary)
                            }
                        }
                    }
                )
            } else {
                SettingsRow(
                    icon  = Icons.Outlined.Language,
                    label = "Server URL",
                    value = serverUrl.ifBlank { "Not set" },
                ) {
                    IconButton(onClick = { editingUrl = true }) {
                        Icon(Icons.Outlined.Edit, "Edit URL", tint = colors.primary)
                    }
                }
            }

            // Sync now
            SettingsRow(
                icon  = Icons.Outlined.Sync,
                label = "Sync now",
                value = if (state.isOnline) "Connected" else "Offline",
            ) {
                IconButton(
                    onClick  = { homeVm.syncNow() },
                    enabled  = state.isOnline && !state.isSyncing,
                ) {
                    if (state.isSyncing) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Outlined.Refresh, "Sync", tint = colors.primary)
                    }
                }
            }

            // Export
            SettingsRow(
                icon  = Icons.Outlined.Download,
                label = "Export notes",
                value = "Opens in browser",
            ) {
                IconButton(
                    onClick = {
                        val exportUrl = "${serverUrl.trimEnd('/')}/api/settings/export"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(exportUrl))
                        context.startActivity(intent)
                    },
                    enabled = state.isOnline && serverUrl.isNotBlank(),
                ) {
                    Icon(Icons.Outlined.OpenInBrowser, "Export", tint = colors.primary)
                }
            }

            // ── Account ──────────────────────────────────────────────────────
            SectionHeader("Account")

            Surface(
                modifier  = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                shape     = RoundedCornerShape(16.dp),
                color     = colors.errorContainer.copy(alpha = 0.3f),
            ) {
                TextButton(
                    onClick  = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors   = ButtonDefaults.textButtonColors(contentColor = colors.error),
                ) {
                    Icon(Icons.Outlined.Logout, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign out")
                }
            }

            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text     = title,
        style    = MaterialTheme.typography.labelLarge,
        color    = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 12.dp, top = 20.dp, bottom = 4.dp),
    )
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing()
    }
}

// Thin ViewModel shell used only to inject AppPreferences into a composable.
@dagger.hilt.android.lifecycle.HiltViewModel
class SettingsPrefsViewModel @Inject constructor(
    val prefs: AppPreferences,
) : androidx.lifecycle.ViewModel()
