package com.example.jobhunt.ui_screens.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.jobhunt.nav.Screen
import com.example.jobhunt.preferences.SharedPreferencesHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    val prefsHelper = remember { SharedPreferencesHelper(context) }
    val appSettings = remember { mutableStateOf(prefsHelper.getAppSettings()) }
    val autoApplyEnabled = remember { mutableStateOf(prefsHelper.getAutoApplyStatus()) }
    val userProfile = remember { mutableStateOf(prefsHelper.getUserProfile()) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Profile Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Profile Avatar
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                val initials = userProfile.value?.fullName?.split(" ")
                                    ?.take(2)
                                    ?.joinToString("") { it.firstOrNull()?.toString() ?: "" }
                                    ?.uppercase()
                                    ?: "U"

                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }

                        Column {
                            Text(
                                text = userProfile.value?.fullName ?: "Not Set",
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text(
                                text = userProfile.value?.email ?: "email@example.com",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Button(
                        onClick = { navController?.navigate(Screen.ProfileSetup.route) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Edit Profile")
                    }
                }
            }

            // Auto-Apply Settings
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Auto-Apply Settings",
                        style = MaterialTheme.typography.titleMedium
                    )

                    SettingsSwitch(
                        icon = Icons.Default.AutoAwesome,
                        title = "Enable Auto-Apply",
                        subtitle = "Apply to jobs automatically while you sleep",
                        checked = autoApplyEnabled.value,
                        onCheckedChange = { enabled ->
                            autoApplyEnabled.value = enabled
                            prefsHelper.saveAutoApplyStatus(enabled)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Auto-Apply ${if (enabled) "enabled" else "disabled"}",
                                    withDismissAction = true
                                )
                            }
                        }
                    )

                    if (autoApplyEnabled.value) {
                        Column(
                            modifier = Modifier.padding(start = 40.dp, top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SettingsSwitch(
                                icon = Icons.Default.SmartToy,
                                title = "AI Resume Tailoring",
                                subtitle = "Automatically tailor resume for each job",
                                checked = appSettings.value.aiTailoringEnabled,
                                onCheckedChange = { enabled ->
                                    appSettings.value = appSettings.value.copy(aiTailoringEnabled = enabled)
                                    prefsHelper.saveAppSettings(appSettings.value)
                                }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Speed,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Column {
                                        Text(
                                            text = "Daily Application Limit",
                                            style = MaterialTheme.typography.bodyLarge
                                        )

                                        Text(
                                            text = "Maximum applications per night",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = "${appSettings.value.dailyApplicationLimit} jobs",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Slider(
                                value = appSettings.value.dailyApplicationLimit.toFloat(),
                                onValueChange = { newLimit ->
                                    appSettings.value = appSettings.value.copy(dailyApplicationLimit = newLimit.toInt())
                                    prefsHelper.saveAppSettings(appSettings.value)
                                },
                                valueRange = 5f..50f,
                                steps = 8,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Notification Settings
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleMedium
                    )

                    SettingsSwitch(
                        icon = Icons.Default.Notifications,
                        title = "Push Notifications",
                        subtitle = "Get alerts for new matches and interviews",
                        checked = appSettings.value.pushNotifications,
                        onCheckedChange = { enabled ->
                            appSettings.value = appSettings.value.copy(pushNotifications = enabled)
                            prefsHelper.saveAppSettings(appSettings.value)
                        }
                    )

                    SettingsSwitch(
                        icon = Icons.Default.Email,
                        title = "Email Notifications",
                        subtitle = "Receive daily and weekly summaries",
                        checked = appSettings.value.emailNotifications,
                        onCheckedChange = { enabled ->
                            appSettings.value = appSettings.value.copy(emailNotifications = enabled)
                            prefsHelper.saveAppSettings(appSettings.value)
                        }
                    )
                }
            }

            // App Settings
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "App Settings",
                        style = MaterialTheme.typography.titleMedium
                    )

                    SettingsSwitch(
                        icon = Icons.Default.DarkMode,
                        title = "Dark Mode",
                        subtitle = "Use dark theme",
                        checked = appSettings.value.darkMode,
                        onCheckedChange = { enabled ->
                            appSettings.value = appSettings.value.copy(darkMode = enabled)
                            prefsHelper.saveAppSettings(appSettings.value)
                        }
                    )

                    SettingsSwitch(
                        icon = Icons.Default.Save,
                        title = "Data Saver Mode",
                        subtitle = "Reduce data usage for job searches",
                        checked = appSettings.value.dataSaver,
                        onCheckedChange = { enabled ->
                            appSettings.value = appSettings.value.copy(dataSaver = enabled)
                            prefsHelper.saveAppSettings(appSettings.value)
                        }
                    )
                }
            }

            // Account & Support
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column {
                    SettingsItem(
                        icon = Icons.Default.Help,
                        title = "Help & Support",
                        subtitle = "FAQ, contact support",
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Opening help center...",
                                    withDismissAction = true
                                )
                            }
                        }
                    )

                    Divider(modifier = Modifier.padding(horizontal = 16.dp))

                    SettingsItem(
                        icon = Icons.Default.PrivacyTip,
                        title = "Privacy Policy",
                        subtitle = "How we handle your data",
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Opening privacy policy...",
                                    withDismissAction = true
                                )
                            }
                        }
                    )

                    Divider(modifier = Modifier.padding(horizontal = 16.dp))

                    SettingsItem(
                        icon = Icons.Default.Description,
                        title = "Terms of Service",
                        subtitle = "App usage terms",
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Opening terms of service...",
                                    withDismissAction = true
                                )
                            }
                        }
                    )

                    Divider(modifier = Modifier.padding(horizontal = 16.dp))

                    SettingsItem(
                        icon = Icons.Default.Star,
                        title = "Rate App",
                        subtitle = "Share your experience",
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Opening app store...",
                                    withDismissAction = true
                                )
                            }
                        }
                    )

                    Divider(modifier = Modifier.padding(horizontal = 16.dp))

                    SettingsItem(
                        icon = Icons.Default.Share,
                        title = "Share App",
                        subtitle = "Tell friends about Job Hunter",
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Sharing app...",
                                    withDismissAction = true
                                )
                            }
                        }
                    )
                }
            }

            // App Version & Logout
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Job Hunter v1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            prefsHelper.clearAllData()
                            snackbarHostState.showSnackbar(
                                "Logged out successfully",
                                withDismissAction = true,
                                duration = SnackbarDuration.Short
                            )
                            navController?.navigate(Screen.Welcome.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = SolidColor(MaterialTheme.colorScheme.error)

                    )
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log Out")
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SettingsSwitch(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        color = androidx.compose.ui.graphics.Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    MaterialTheme {
        SettingsScreen()
    }
}


