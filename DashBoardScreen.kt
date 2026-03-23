package com.example.jobhunt.ui_screens.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.jobhunt.data_models.Application
import com.example.jobhunt.data_models.ApplicationStatus
import com.example.jobhunt.nav.Screen
import com.example.jobhunt.viewmodel.DashboardViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    val viewModel: DashboardViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()


   // val viewModel = remember { DashboardViewModel(context) }
   // val state by viewModel.state.collectAsState()

    LaunchedEffect(state.autoApplyEnabled) {
        if (state.autoApplyEnabled) {
            // Simulate searching for jobs
            delay(2000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") },
                actions = {
                    IconButton(onClick = { navController?.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController?.navigate(Screen.JobMatches.route) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Search, contentDescription = "Find Jobs")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            // Welcome Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Good morning!",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Text(
                            text = "Your job hunter is ${if (state.autoApplyEnabled) "actively searching" else "paused"}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (state.autoApplyEnabled) Color.Green
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                            )

                            Text(
                                text = if (state.autoApplyEnabled) "Active" else "Paused",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Stats Section
            item {
                Text(
                    text = "Today's Stats",
                    style = MaterialTheme.typography.titleLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatCard(
                        title = "Applications",
                        value = state.stats.totalApplications.toString(),
                        icon = Icons.Default.Send,
                        color = MaterialTheme.colorScheme.primary
                    )

                    StatCard(
                        title = "Interviews",
                        value = state.stats.interviewInvites.toString(),
                        icon = Icons.Default.Event,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    StatCard(
                        title = "Matches",
                        value = "12",
                        icon = Icons.Default.ThumbUp,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            // Auto-Apply Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Auto-Apply",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = "Apply to jobs while you sleep",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Switch(
                                checked = state.autoApplyEnabled,
                                onCheckedChange = { viewModel.toggleAutoApply(it) }
                            )
                        }

                        if (state.isAutoApplyRunning) {
                            Column {
                                LinearProgressIndicator(
                                    progress = { state.autoApplyProgress / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "Searching for matching jobs... ${state.autoApplyProgress}%",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        if (state.autoApplyEnabled && !state.isAutoApplyRunning) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Next run: Tonight at 2:00 AM",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Estimated applications: 10-15",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = { viewModel.startAutoApply() },
                                    enabled = !state.isAutoApplyRunning,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Text("Run Now")
                                }
                            }
                        }
                    }
                }
            }

            // Recent Applications
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Applications",
                        style = MaterialTheme.typography.titleLarge
                    )

                    TextButton(onClick = { /* View all */ }) {
                        Text("View All")
                    }
                }
            }

            items(state.recentApplications) { application ->
                ApplicationCard(application = application)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (state.recentApplications.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.HourglassEmpty,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "No applications yet",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "Start applying to jobs to see them here",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { navController?.navigate(Screen.JobMatches.route) },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("Find Jobs")
                            }
                        }
                    }
                }
            }

            // Quick Actions
            item {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ActionButton(
                        title = "Update Profile",
                        icon = Icons.Default.Edit,
                        onClick = { navController?.navigate(Screen.ProfileSetup.route) }
                    )

                    ActionButton(
                        title = "Preferences",
                        icon = Icons.Default.Tune,
                        onClick = { navController?.navigate(Screen.JobPreferences.route) }
                    )

                    ActionButton(
                        title = "Resume",
                        icon = Icons.Default.Description,
                        onClick = { /* TODO: View resume */ }
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(24.dp)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ApplicationCard(application: Application) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = application.jobTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = application.company,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    val statusColor = when (application.status) {
                        ApplicationStatus.APPLIED -> Color.Blue
                        ApplicationStatus.UNDER_REVIEW -> Color(0xFFFFA000)
                        ApplicationStatus.INTERVIEW_SCHEDULED -> Color.Green
                        ApplicationStatus.OFFER_RECEIVED -> Color(0xFF4CAF50)
                       ApplicationStatus.REJECTED -> Color.Red
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(statusColor)
                    )

                    Text(
                        text = application.status.toString().replace("_", " "),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor
                    )

                    Text(
                        text = "• ${getRelativeTime(application.appliedDate)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (application.isAutoApplied) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text("Auto")
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(32.dp)
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

fun getRelativeTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        days > 0 -> "$days days ago"
        hours > 0 -> "$hours hours ago"
        minutes > 0 -> "$minutes minutes ago"
        else -> "Just now"
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    MaterialTheme {
        DashboardScreen()
    }
}




/*
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavHostController? = null
) {
    var isAutoApplyEnabled by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    val applicationsToday by remember { mutableStateOf(8) }
    val interviewInvites by remember { mutableStateOf(2) }
    val recentApplications by remember { mutableStateOf(getMockApplications()) }

    LaunchedEffect(isAutoApplyEnabled) {
        if (isAutoApplyEnabled) {
            isSearching = true
            // Simulate searching for jobs
            delay(2000)
            isSearching = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") },
                actions = {
                    IconButton(onClick = { navController?.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController?.navigate(Screen.JobMatches.route) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Search, contentDescription = "Find Jobs")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            // Welcome Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Good morning, Alex!",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Text(
                            text = "Your job hunter is ${if (isAutoApplyEnabled) "actively searching" else "paused"}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isAutoApplyEnabled) Color.Green
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                            )

                            Text(
                                text = if (isAutoApplyEnabled) "Active" else "Paused",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Stats Section
            item {
                Text(
                    text = "Today's Stats",
                    style = MaterialTheme.typography.titleLarge
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatCard(
                        title = "Applications",
                        value = applicationsToday.toString(),
                        icon = Icons.Default.Send,
                        color = MaterialTheme.colorScheme.primary
                    )

                    StatCard(
                        title = "Interviews",
                        value = interviewInvites.toString(),
                        icon = Icons.Default.Event,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    StatCard(
                        title = "Matches",
                        value = "12",
                        icon = Icons.Default.ThumbUp,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            // Auto-Apply Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Auto-Apply",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = "Apply to jobs while you sleep",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Switch(
                                checked = isAutoApplyEnabled,
                                onCheckedChange = { isAutoApplyEnabled = it }
                            )
                        }

                        if (isSearching) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "Searching for matching jobs...",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (isAutoApplyEnabled && !isSearching) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Next run: Tonight at 2:00 AM",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Estimated applications: 10-15",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Button(
                                    onClick = { */
/* TODO: Run now *//*
 },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Text("Run Now")
                                }
                            }
                        }
                    }
                }
            }

            // Recent Applications
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Applications",
                        style = MaterialTheme.typography.titleLarge
                    )

                    TextButton(onClick = { */
/* View all *//*
 }) {
                        Text("View All")
                    }
                }
            }

            items(recentApplications) { application ->
                ApplicationCard(application = application)
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Quick Actions
            item {
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ActionButton(
                        title = "Update Profile",
                        icon = Icons.Default.Edit,
                        onClick = { navController?.navigate(Screen.ProfileSetup.route) }
                    )

                    ActionButton(
                        title = "Preferences",
                        icon = Icons.Default.Tune,
                        onClick = { navController?.navigate(Screen.JobPreferences.route) }
                    )

                    ActionButton(
                        title = "Resume",
                        icon = Icons.Default.Description,
                        onClick = { */
/* TODO: View resume *//*
 }
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(24.dp)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ApplicationCard(application: Application) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = application.jobTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = application.company,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(application.statusColor)
                    )

                    Text(
                        text = application.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = application.statusColor
                    )

                    Text(
                        text = "• ${application.date}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (application.hasUpdate) {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Text("New")
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(32.dp)
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

// Data Models
data class Application(
    val jobTitle: String,
    val company: String,
    val status: String,
    val statusColor: Color,
    val date: String,
    val hasUpdate: Boolean = false
)

// Mock data
fun getMockApplications(): List<Application> {
    return listOf(
        Application(
            jobTitle = "Senior Android Developer",
            company = "TechCorp Inc.",
            status = "Application Sent",
            statusColor = Color.Blue,
            date = "Today",
            hasUpdate = false
        ),
        Application(
            jobTitle = "Mobile App Developer",
            company = "StartUpXYZ",
            status = "Under Review",
            statusColor = Color(0xFFFFA000),
            date = "Yesterday",
            hasUpdate = true
        ),
        Application(
            jobTitle = "Kotlin Engineer",
            company = "RemoteFirst Co.",
            status = "Interview Scheduled",
            statusColor = Color.Green,
            date = "2 days ago",
            hasUpdate = true
        )
    )
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    MaterialTheme {
        DashboardScreen()
    }
}
*/
