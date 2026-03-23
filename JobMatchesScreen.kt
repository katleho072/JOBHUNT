package com.example.jobhunt.ui_screens.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.jobhunt.data_models.ApplicationStatus
import com.example.jobhunt.data_models.JobMatch
import com.example.jobhunt.data_models.JobSource
import com.example.jobhunt.data_models.JobType
import com.example.jobhunt.data_models.SalaryRange
import com.example.jobhunt.viewmodel.JobMatchesViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobMatchesScreen(
    navController: NavHostController? = null
) {
    // Use hiltViewModel for dependency injection
    val viewModel: JobMatchesViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Observe error state
    LaunchedEffect(state.error) {
        state.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    // Observe refresh completion
    LaunchedEffect(state.isRefreshing) {
        if (!state.isRefreshing && state.error == null) {
            snackbarHostState.showSnackbar("Job matches refreshed!")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Job Matches") },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Refresh button with loading state
                    if (state.isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(24.dp)
                                .padding(8.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        IconButton(
                            onClick = {
                                viewModel.refreshJobMatches()
                            },
                            enabled = !state.isLoading
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                        }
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
        ) {
            // Search and Filter Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Search Bar
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        label = { Text("Search jobs, companies, skills...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !state.isLoading
                    )

                    // Filter Chips
                    Text(
                        text = "Filter by:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("All", "High Match", "Remote", "Quick Apply", "Saved").forEach { filter ->
                            FilterChip(
                                selected = state.selectedFilter == filter,
                                onClick = { viewModel.updateFilter(filter) },
                                label = { Text(filter) },
                                leadingIcon = if (state.selectedFilter == filter) {
                                    { Icon(Icons.Default.Check, contentDescription = null) }
                                } else null,
                                enabled = !state.isLoading
                            )
                        }
                    }
                }
            }

            // Stats Summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${state.filteredMatches.size} matches found",
                    style = MaterialTheme.typography.bodyMedium
                )

                if (state.jobMatches.isNotEmpty()) {
                    val avgScore = state.jobMatches.map { it.matchScore }.average().toInt()
                    Text(
                        text = "Avg match: ${avgScore}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Loading Indicator for initial load
            if (state.isLoading && state.jobMatches.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Finding your perfect job matches...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Job Matches List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(state.filteredMatches) { job ->
                        JobMatchCard(
                            job = job,
                            onApply = {
                                viewModel.applyToJob(job.id)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Application sent to ${job.company}!",
                                        withDismissAction = true
                                    )
                                }
                            },
                            onSave = {
                                if (job.isSaved) {
                                    viewModel.removeSavedJob(job.id)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Removed ${job.title} from saved jobs",
                                            withDismissAction = true
                                        )
                                    }
                                } else {
                                    viewModel.saveJob(job.id)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "Saved ${job.title}",
                                            withDismissAction = true
                                        )
                                    }
                                }
                            },
                            onQuickApply = {
                                viewModel.quickApplyToJob(job.id)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Quick applied to ${job.company}!",
                                        withDismissAction = true
                                    )
                                }
                            }
                        )
                    }

                    if (state.filteredMatches.isEmpty() && !state.isLoading) {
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
                                        Icons.Default.SearchOff,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "No job matches found",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = if (state.searchQuery.isNotEmpty() || state.selectedFilter != "All") {
                                            "Try adjusting your search or filter"
                                        } else {
                                            "Refresh to find new matches"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = { viewModel.refreshJobMatches() },
                                        modifier = Modifier.padding(top = 8.dp),
                                        enabled = !state.isRefreshing
                                    ) {
                                        if (state.isRefreshing) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Refreshing...")
                                        } else {
                                            Icon(Icons.Default.Refresh, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Refresh Jobs")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Updated JobMatchCard Component with enhanced features
@Composable
fun JobMatchCard(
    job: JobMatch,
    onApply: () -> Unit,
    onSave: () -> Unit,
    onQuickApply: () -> Unit
) {
    var showDetails by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showDetails = !showDetails },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                job.isHighlighted -> MaterialTheme.colorScheme.primaryContainer
                job.applicationStatus == ApplicationStatus.APPLIED -> MaterialTheme.colorScheme.secondaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with Match Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = job.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (job.backendId != null) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ) {
                                Text("✓", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    Text(
                        text = job.company,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Match Score Badge
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = when {
                        job.matchScore >= 90 -> Color(0xFF4CAF50)  // Green
                        job.matchScore >= 80 -> Color(0xFF8BC34A)  // Light Green
                        job.matchScore >= 70 -> Color(0xFFCDDC39)  // Lime
                        job.matchScore >= 60 -> Color(0xFFFFC107)  // Amber
                        job.matchScore >= 50 -> Color(0xFFFF9800)  // Orange
                        else -> Color(0xFFF44336)  // Red
                    },
                    contentColor = Color.White
                ) {
                    Text(
                        text = "${job.matchScore}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Job Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InfoChip(
                    icon = Icons.Default.LocationOn,
                    text = job.location
                )

                InfoChip(
                    icon = Icons.Default.Work,
                    text = when (job.type) {
                        JobType.FULL_TIME -> "Full-time"
                        JobType.PART_TIME -> "Part-time"
                        JobType.CONTRACT -> "Contract"
                        JobType.INTERNSHIP -> "Internship"
                        else -> "Unknown"
                    }
                )

                job.salaryRange?.let {
                    InfoChip(
                        icon = Icons.Default.AttachMoney,
                        text = "${it.currency} ${it.min / 1000}k-${it.max / 1000}k"
                    )
                }
            }

            // Skills Match
            if (job.matchingSkills.isNotEmpty()) {
                Text(
                    text = "Skills Match:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    job.matchingSkills.take(5).forEach { skill ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                        ) {
                            Text(
                                text = skill,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (job.matchingSkills.size > 5) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "+${job.matchingSkills.size - 5}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Extended details (collapsible)
            if (showDetails) {
                AnimatedVisibility(
                    visible = showDetails,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        // Description
                        if (job.description.isNotBlank()) {
                            Text(
                                text = job.description.take(200) + if (job.description.length > 200) "..." else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Requirements
                        if (job.requirements.isNotEmpty()) {
                            Text(
                                text = "Requirements:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Column {
                                job.requirements.take(3).forEach { req ->
                                    Text(
                                        text = "• $req",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Application Status
                        job.applicationStatus?.let { status ->
                            if (status != ApplicationStatus.NOT_APPLIED) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = when (status) {
                                        ApplicationStatus.APPLIED -> Color(0xFFE3F2FD)
                                        ApplicationStatus.UNDER_REVIEW -> Color(0xFFE8F5E8)
                                        ApplicationStatus.INTERVIEW_SCHEDULED -> Color(0xFFFFF3E0)
                                        ApplicationStatus.OFFER_RECEIVED -> Color(0xFFE8F5E8)
                                        ApplicationStatus.REJECTED -> Color(0xFFFFEBEE)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = when (status) {
                                                ApplicationStatus.APPLIED -> Icons.Default.Send
                                                ApplicationStatus.UNDER_REVIEW -> Icons.Default.HourglassEmpty
                                                ApplicationStatus.INTERVIEW_SCHEDULED -> Icons.Default.Event
                                                ApplicationStatus.OFFER_RECEIVED -> Icons.Default.Celebration
                                                ApplicationStatus.REJECTED -> Icons.Default.Close
                                                else -> Icons.Default.Info
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = when (status) {
                                                ApplicationStatus.APPLIED -> "Applied"
                                                ApplicationStatus.UNDER_REVIEW -> "Under Review"
                                                ApplicationStatus.INTERVIEW_SCHEDULED -> "Interview Scheduled"
                                                ApplicationStatus.OFFER_RECEIVED -> "Offer Received"
                                                ApplicationStatus.REJECTED -> "Not Selected"
                                                else -> "Unknown"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Apply/Quick Apply Button
                if (job.canQuickApply && job.applicationStatus != ApplicationStatus.APPLIED) {
                    Button(
                        onClick = onQuickApply,
                        modifier = Modifier.weight(2f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Quick Apply")
                    }
                } else if (job.applicationStatus == ApplicationStatus.APPLIED) {
                    OutlinedButton(
                        onClick = onApply,
                        modifier = Modifier.weight(2f),
                        enabled = false
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Applied")
                    }
                } else {
                    Button(
                        onClick = onApply,
                        modifier = Modifier.weight(2f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Apply Now")
                    }
                }

                // Save/Unsave Button
                OutlinedButton(
                    onClick = onSave,
                    modifier = Modifier.weight(1f),
                    colors = if (job.isSaved) {
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    } else {
                        ButtonDefaults.outlinedButtonColors()
                    }
                ) {
                    Icon(
                        if (job.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (job.isSaved) "Saved" else "Save"
                    )
                }

                // Share Button
                IconButton(
                    onClick = { /* Share job */ },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share")
                }
            }

            // Quick Apply Status
            if (job.canQuickApply && job.applicationStatus != ApplicationStatus.APPLIED) {
                Text(
                    text = "⚡ Can apply automatically with one click",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Show/Hide details button
            TextButton(
                onClick = { showDetails = !showDetails },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(
                    text = if (showDetails) "Show Less" else "Show More",
                    style = MaterialTheme.typography.labelSmall
                )
                Icon(
                    imageVector = if (showDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// InfoChip Component
@Composable
fun InfoChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true)
@Composable
fun JobMatchesScreenPreview() {
    MaterialTheme {
        JobMatchesScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun JobMatchCardPreview() {
    MaterialTheme {
        JobMatchCard(
            job = JobMatch(
                id = "1",
                backendId = 123.toString(),
                title = "Senior Android Developer",
                company = "TechCorp Inc.",
                companyLogo = null,
                location = "Remote, United States",
                type = JobType.FULL_TIME,
                salaryRange = SalaryRange(120000, 160000, "USD"),
                matchScore = 95,
                matchingSkills = listOf("Kotlin", "Jetpack Compose", "Android SDK", "Retrofit", "MVVM", "Coroutines"),
                description = "We're looking for a Senior Android Developer with 5+ years of experience...",
                requirements = listOf("5+ years Android development", "Strong Kotlin skills", "Experience with Jetpack Compose"),
                benefits = emptyList(),
                postedDate = System.currentTimeMillis(),
                isHighlighted = false,
                applyDeadline = null,
                applicationStatus = ApplicationStatus.NOT_APPLIED,
                isSaved = false,
                canQuickApply = true,
                applyUrl = "https://careers.techcorp.com/android",
                source = JobSource.LINKEDIN
            ),
            onApply = {},
            onSave = {},
            onQuickApply = {}
        )
    }
}




/*
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobMatchesScreen(
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    val viewModel = remember { JobMatchesViewModel(context) }
    val state = viewModel.state

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Job Matches") },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.refreshJobMatches()
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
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
        ) {
            // Search and Filter Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Search Bar
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        label = { Text("Search jobs, companies, skills...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Filter Chips
                    Text(
                        text = "Filter by:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("All", "High Match", "Remote", "Quick Apply").forEach { filter ->
                            FilterChip(
                                selected = state.selectedFilter == filter,
                                onClick = { viewModel.updateFilter(filter) },
                                label = { Text(filter) },
                                leadingIcon = if (state.selectedFilter == filter) {
                                    { Icon(Icons.Default.Check, contentDescription = null) }
                                } else null
                            )
                        }
                    }
                }
            }

            // Stats Summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${state.filteredMatches.size} matches found",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Sorted by: Best Match",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Loading Indicator
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            // Job Matches List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(16.dp)
            ) {
                items(state.filteredMatches) { job ->
                    JobMatchCard(
                        job = job,
                        onApply = {
                            viewModel.applyToJob(job.id)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Application sent to ${job.company}!",
                                    withDismissAction = true
                                )
                            }
                        },
                        onSave = {
                            viewModel.saveJob(job.id)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    "Saved ${job.title}",
                                    withDismissAction = true
                                )
                            }
                        }
                    )
                }

                if (state.filteredMatches.isEmpty() && !state.isLoading) {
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
                                    Icons.Default.SearchOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "No job matches found",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "Try adjusting your search or check back later",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { viewModel.refreshJobMatches() },
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                    Text("Refresh Jobs")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// JobMatchCard Component
@Composable
fun JobMatchCard(
    job: JobMatch,
    onApply: () -> Unit,
    onSave: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (job.isHighlighted) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with Match Score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = job.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = job.company,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Match Score Badge
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = when {
                        job.matchScore >= 90 -> Color(0xFF4CAF50)
                        job.matchScore >= 70 -> Color(0xFF8BC34A)
                        job.matchScore >= 50 -> Color(0xFFFFC107)
                        else -> Color(0xFFFF9800)
                    },
                    contentColor = Color.White
                ) {
                    Text(
                        text = "${job.matchScore}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Job Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                InfoChip(
                    icon = Icons.Default.LocationOn,
                    text = job.location
                )

                InfoChip(
                    icon = Icons.Default.Work,
                    text = when (job.type) {
                        JobType.FULL_TIME -> "Full-time"
                        JobType.PART_TIME -> "Part-time"
                        JobType.CONTRACT -> "Contract"
                        JobType.INTERNSHIP -> "Internship"
                        else -> "Unknown"
                    }
                )

                InfoChip(
                    icon = Icons.Default.AttachMoney,
                    text = job.salaryRange?.let {
                        "${it.currency} ${it.min}k-${it.max}k"
                    } ?: "Not specified"
                )
            }

            // Skills Match
            Text(
                text = "Skills Match:",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                job.matchingSkills.take(5).forEach { skill ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ) {
                        Text(
                            text = skill,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onApply,
                    modifier = Modifier.weight(2f),
                    enabled = job.canQuickApply
                ) {
                    if (job.canQuickApply) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Quick Apply")
                    } else {
                        Icon(Icons.Default.Info, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("View & Apply")
                    }
                }

                OutlinedButton(
                    onClick = onSave,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        if (job.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (job.isSaved) "Saved" else "Save"
                    )
                }

                IconButton(onClick = { */
/* Share job *//*
 }) {
                    Icon(Icons.Default.Share, contentDescription = "Share")
                }
            }

            // Quick Apply Status
            if (job.canQuickApply) {
                Text(
                    text = "✓ Can apply automatically while you sleep",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

// InfoChip Component
@Composable
fun InfoChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// JobMatchesViewModel
class JobMatchesViewModel(private val context: Context) {
    data class State(
        val jobMatches: List<JobMatch> = emptyList(),
        val filteredMatches: List<JobMatch> = emptyList(),
        val isLoading: Boolean = false,
        val isRefreshing: Boolean = false,
        val error: String? = null,
        val searchQuery: String = "",
        val selectedFilter: String = "All"
    )

    private val _state = mutableStateOf(State())
    val state: State get() = _state.value

    private val prefsHelper = SharedPreferencesHelper(context)

    init {
        loadJobMatches()
    }

    fun loadJobMatches() {
        _state.value = _state.value.copy(isLoading = true)

        // Load from SharedPreferences or use mock data
        val savedMatches = prefsHelper.getJobMatches()
        if (savedMatches.isNotEmpty()) {
            _state.value = _state.value.copy(
                jobMatches = savedMatches,
                filteredMatches = filterMatches(savedMatches, "", "All"),
                isLoading = false
            )
        } else {
            // Use mock data
            val mockMatches = getMockJobMatches()
            _state.value = _state.value.copy(
                jobMatches = mockMatches,
                filteredMatches = filterMatches(mockMatches, "", "All"),
                isLoading = false
            )
            // Save to SharedPreferences
            prefsHelper.saveJobMatches(mockMatches)
        }
    }

    fun refreshJobMatches() {
        _state.value = _state.value.copy(isRefreshing = true)

        // Simulate API call
        kotlinx.coroutines.MainScope().launch {
            kotlinx.coroutines.delay(1500)

            // In real app, fetch from API and update
            val newMatches = getMockJobMatches().take(3)
            val updatedMatches = _state.value.jobMatches + newMatches

            _state.value = _state.value.copy(
                jobMatches = updatedMatches,
                filteredMatches = filterMatches(updatedMatches, _state.value.searchQuery, _state.value.selectedFilter),
                isRefreshing = false
            )

            // Save updated matches
            prefsHelper.saveJobMatches(updatedMatches)
        }
    }

    fun updateSearchQuery(query: String) {
        _state.value = _state.value.copy(
            searchQuery = query,
            filteredMatches = filterMatches(_state.value.jobMatches, query, _state.value.selectedFilter)
        )
    }

    fun updateFilter(filter: String) {
        _state.value = _state.value.copy(
            selectedFilter = filter,
            filteredMatches = filterMatches(_state.value.jobMatches, _state.value.searchQuery, filter)
        )
    }

    fun applyToJob(jobId: String) {
        // Save application to SharedPreferences
        val job = _state.value.jobMatches.find { it.id == jobId }
        job?.let {
            val application = Application(
                id = "app_${System.currentTimeMillis()}",
                jobId = jobId,
                jobTitle = job.title,
                company = job.company,
                appliedDate = System.currentTimeMillis(),
                status = ApplicationStatus.APPLIED,
                matchScore = job.matchScore,
                statusUpdated = System.currentTimeMillis()  // Add this
            )
            prefsHelper.addApplication(application)
        }
    }

    fun saveJob(jobId: String) {
        // Update job as saved in state
        _state.value = _state.value.copy(
            jobMatches = _state.value.jobMatches.map { job ->
                if (job.id == jobId) job.copy(isSaved = true) else job
            },
            filteredMatches = _state.value.filteredMatches.map { job ->
                if (job.id == jobId) job.copy(isSaved = true) else job
            }
        )
    }

    private fun filterMatches(
        matches: List<JobMatch>,
        query: String,
        filter: String
    ): List<JobMatch> {
        var filtered = matches

        // Apply search query
        if (query.isNotBlank()) {
            val lowerQuery = query.lowercase()
            filtered = filtered.filter { job ->
                job.title.lowercase().contains(lowerQuery) ||
                        job.company.lowercase().contains(lowerQuery) ||
                        job.matchingSkills.any { it.lowercase().contains(lowerQuery) }
            }
        }

        // Apply filter
        filtered = when (filter) {
            "High Match" -> filtered.filter { it.matchScore >= 80 }
            "Remote" -> filtered.filter { it.location.contains("Remote", ignoreCase = true) }
            "Quick Apply" -> filtered.filter { it.canQuickApply }
            else -> filtered
        }

        return filtered
    }

    private fun getMockJobMatches(): List<JobMatch> {
        return listOf(
            JobMatch(
                id = "1",
                title = "Senior Android Developer",
                company = "TechCorp Inc.",
                location = "Remote",
                type = JobType.FULL_TIME,
                salaryRange = SalaryRange(120, 160, "USD"),
                matchScore = 95,
                matchingSkills = listOf("Kotlin", "Jetpack Compose", "Android SDK", "Retrofit"),
                canQuickApply = true,
                postedDate = System.currentTimeMillis()
            ),
            JobMatch(
                id = "2",
                title = "Mobile App Developer",
                company = "StartUpXYZ",
                location = "New York, NY",
                type = JobType.FULL_TIME,
                salaryRange = SalaryRange(100, 140, "USD"),
                matchScore = 85,
                matchingSkills = listOf("Kotlin", "Firebase", "MVVM", "CI/CD"),
                canQuickApply = true,
                postedDate = System.currentTimeMillis()
            ),
            JobMatch(
                id = "3",
                title = "Kotlin Engineer",
                company = "RemoteFirst Co.",
                location = "Remote",
                type = JobType.CONTRACT,
                salaryRange = SalaryRange(70, 90, "USD"),
                matchScore = 78,
                matchingSkills = listOf("Kotlin", "Coroutines", "Ktor", "Microservices"),
                canQuickApply = false,
                postedDate = System.currentTimeMillis()
            ),
            JobMatch(
                id = "4",
                title = "Android Engineer",
                company = "BigBank Financial",
                location = "Chicago, IL",
                type = JobType.FULL_TIME,
                salaryRange = SalaryRange(130, 170, "USD"),
                matchScore = 92,
                matchingSkills = listOf("Android", "Kotlin", "Unit Testing", "Clean Architecture"),
                canQuickApply = true,
                postedDate = System.currentTimeMillis()
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun JobMatchesScreenPreview() {
    MaterialTheme {
        JobMatchesScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun JobMatchCardPreview() {
    MaterialTheme {
        JobMatchCard(
            job = JobMatch(
                id = "1",
                title = "Senior Android Developer",
                company = "TechCorp Inc.",
                location = "Remote",
                type = JobType.FULL_TIME,
                salaryRange = SalaryRange(120, 160, "USD"),
                matchScore = 95,
                matchingSkills = listOf("Kotlin", "Compose", "MVVM"),
                canQuickApply = true,
                postedDate = System.currentTimeMillis()
            ),
            onApply = {},
            onSave = {}
        )
    }
}
*/




