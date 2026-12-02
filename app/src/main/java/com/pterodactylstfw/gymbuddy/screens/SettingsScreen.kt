package com.pterodactylstfw.gymbuddy.screens

import com.pterodactylstfw.gymbuddy.ui.theme.SpaceGrotesk
import android.widget.Toast
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.GoogleAuthProvider
import com.pterodactylstfw.gymbuddy.R
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.pterodactylstfw.gymbuddy.viewmodel.SettingsViewModel
import com.pterodactylstfw.gymbuddy.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel,
    profileViewModel: ProfileViewModel
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val themeMode by viewModel.themeMode.collectAsState()
    val unitSystem by viewModel.unitSystemMetric.collectAsState()
    val autoComplete by viewModel.autoCompleteSet.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var deletePassword by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val webClientId = stringResource(id = R.string.default_web_client_id)

    val onDeleteFinished: () -> Unit = {
        Toast.makeText(context, "Account deleted successfully", Toast.LENGTH_SHORT).show()
        navController.navigate("login") { popUpTo(0) { inclusive = true } }
    }
    val onDeleteError: (String) -> Unit = { error -> Toast.makeText(context, error, Toast.LENGTH_LONG).show() }

    // Google users confirm with the Google account picker, then we delete
    val deleteWithGoogle: () -> Unit = {
        scope.launch {
            try {
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(
                        GetGoogleIdOption.Builder()
                            .setFilterByAuthorizedAccounts(true)
                            .setServerClientId(webClientId)
                            .build()
                    )
                    .build()
                val credential = CredentialManager.create(context).getCredential(context, request).credential
                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                    profileViewModel.deleteAccount(GoogleAuthProvider.getCredential(idToken, null), onDeleteFinished, onDeleteError)
                } else {
                    onDeleteError("Could not confirm your Google account.")
                }
            } catch (e: GetCredentialCancellationException) {
                // user closed the picker: nothing to do
            } catch (e: Exception) {
                onDeleteError(e.localizedMessage ?: "Could not confirm your Google account.")
            }
        }
    }
    var showThemeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.ExtraBold, fontFamily = SpaceGrotesk) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {

            // account
            SettingsGroupHeader("ACCOUNT")
            SettingsCard {
                SettingsNavRow(
                    icon = Icons.Outlined.Person,
                    title = "Profile",
                    subtitle = "Manage your physical metrics",
                    onClick = { navController.navigate("edit_profile") }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // preferences
            SettingsGroupHeader("PREFERENCES")
            SettingsCard {
                val themeLabel = when (themeMode) {
                    "light" -> "Light"
                    "dark" -> "Dark"
                    else -> "System default"
                }
                SettingsNavRow(
                    icon = Icons.Outlined.DarkMode,
                    title = "Theme",
                    subtitle = themeLabel,
                    onClick = { showThemeDialog = true }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), thickness = 0.5.dp, modifier = Modifier.padding(start = 56.dp))
                SettingsSwitchRow(
                    icon = Icons.Outlined.Language,
                    title = "Unit System",
                    subtitle = if (unitSystem) "Metric (kg, km)" else "Imperial (lb, mi)",
                    checked = unitSystem,
                    onCheckedChange = { viewModel.toggleUnitSystem(it) }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // workout
            SettingsGroupHeader("WORKOUT")
            SettingsCard {
                SettingsSwitchRow(
                    icon = Icons.Outlined.CheckCircle,
                    title = "Auto Complete Set",
                    subtitle = "Log sets on numeric entry",
                    checked = autoComplete,
                    onCheckedChange = { viewModel.toggleAutoCompleteSet(it) }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // sign out
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        profileViewModel.signOut()
                        navController.navigate("login") { popUpTo(0) { inclusive = true } }
                    }
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Sign Out", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black, fontFamily = SpaceGrotesk, fontSize = 14.sp, letterSpacing = 1.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // delete account
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        showDeleteDialog = true
                    }
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("DELETE ACCOUNT", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Black, fontFamily = SpaceGrotesk, fontSize = 14.sp, letterSpacing = 1.sp)
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Account") },
                text = { Text("Are you sure you want to delete your account? This action cannot be undone and all your data will be lost.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            if (profileViewModel.isGoogleUser) deleteWithGoogle() else showPasswordDialog = true
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showPasswordDialog) {
            AlertDialog(
                onDismissRequest = { showPasswordDialog = false; deletePassword = "" },
                title = { Text("Confirm your password") },
                text = {
                    Column {
                        Text("For your security, enter your password to delete your account.")
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = deletePassword,
                            onValueChange = { deletePassword = it },
                            label = { Text("Password") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = deletePassword.isNotEmpty(),
                        onClick = {
                            val email = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.email.orEmpty()
                            val credential = EmailAuthProvider.getCredential(email, deletePassword)
                            showPasswordDialog = false
                            deletePassword = ""
                            profileViewModel.deleteAccount(credential, onDeleteFinished, onDeleteError)
                        }
                    ) {
                        Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPasswordDialog = false; deletePassword = "" }) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showThemeDialog) {
            val options = listOf(
                "system" to "System default",
                "light" to "Light",
                "dark" to "Dark"
            )
            AlertDialog(
                onDismissRequest = { showThemeDialog = false },
                title = { Text("Choose theme") },
                text = {
                    Column {
                        options.forEach { (mode, label) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectThemeMode(mode)
                                        showThemeDialog = false
                                    }
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (themeMode == mode || (mode == "system" && themeMode == null)),
                                    onClick = {
                                        viewModel.selectThemeMode(mode)
                                        showThemeDialog = false
                                    }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = label,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showThemeDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun SettingsGroupHeader(title: String) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.secondary,
        style = MaterialTheme.typography.labelSmall,
        letterSpacing = 1.5.sp,
        modifier = Modifier.padding(start = 12.dp, bottom = 12.dp)
    )
}

@Composable
fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(content = content)
    }
}

@Composable
fun SettingsNavRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
            Text(text = subtitle, color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
fun SettingsSwitchRow(icon: ImageVector, title: String, subtitle: String? = null, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp)
            if (subtitle != null) {
                Text(text = subtitle, color = MaterialTheme.colorScheme.secondary, fontSize = 12.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}
