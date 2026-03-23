package com.example.jobhunt.ui_screens.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.jobhunt.data_models.JobType
import com.example.jobhunt.data_models.RemoteOption
import com.example.jobhunt.viewmodel.JobPreferencesViewModel
import kotlinx.coroutines.launch



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobPreferencesScreen(
    navController: NavHostController? = null
) {
    // Use hiltViewModel() for dependency injection
    val viewModel: JobPreferencesViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val jobTypes = listOf(
        JobType.FULL_TIME,
        JobType.PART_TIME,
        JobType.CONTRACT,
        JobType.INTERNSHIP
    )

    val remoteOptions = listOf(
        RemoteOption.REMOTE,
        RemoteOption.HYBRID,
        RemoteOption.ON_SITE
    )

    val currencies = listOf("USD", "EUR", "GBP", "CAD", "AUD")

    // Observe state changes
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            // Navigate to dashboard after successful save
            navController?.navigate("dashboard") {
                // Clear the back stack including welcome screen
                popUpTo("welcome") { inclusive = true }
            }
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    // Show loading indicator for initial load
    if (state.isLoading && state.preferences == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Job Preferences") },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            BottomAppBar {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Step 2 of 2",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = {
                            // Validate and save preferences
                            if (state.desiredTitles.any { it.isNotBlank() }) {
                                viewModel.savePreferences()
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Please add at least one desired job title",
                                        withDismissAction = true
                                    )
                                }
                            }
                        },
                        enabled = state.desiredTitles.any { it.isNotBlank() } && !state.isLoading
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Saving...")
                        } else {
                            Text("Complete Setup")
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.Done, contentDescription = null)
                        }
                    }
                }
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
            item {
                Text(
                    text = "What are you looking for?",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = "Tell us about your ideal job so we can find perfect matches",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Job Details",
                            style = MaterialTheme.typography.titleMedium
                        )

                        // Desired Job Titles
                        Text(
                            text = "Desired Job Titles *",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        state.desiredTitles.forEachIndexed { index, title ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { newTitle ->
                                        viewModel.updateJobTitle(index, newTitle)
                                    },
                                    label = { Text("Job title ${index + 1}") },
                                    leadingIcon = { Icon(Icons.Default.Work, contentDescription = null) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )

                                if (state.desiredTitles.size > 1) {
                                    IconButton(
                                        onClick = {
                                            viewModel.removeJobTitle(index)
                                        }
                                    ) {
                                        Icon(Icons.Default.RemoveCircle, contentDescription = "Remove")
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.addJobTitle("")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Another Job Title")
                        }

                        // Preferred Locations
                        Text(
                            text = "Preferred Locations",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        state.locations.forEachIndexed { index, location ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = location,
                                    onValueChange = { newLocation ->
                                        viewModel.updateLocation(index, newLocation)
                                    },
                                    label = { Text("City, State or Country") },
                                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )

                                if (state.locations.size > 1) {
                                    IconButton(
                                        onClick = {
                                            viewModel.removeLocation(index)
                                        }
                                    ) {
                                        Icon(Icons.Default.RemoveCircle, contentDescription = "Remove")
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.addLocation("")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Another Location")
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Salary Expectations",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = state.salaryMin,
                                onValueChange = { minSalary ->
                                    viewModel.updateSalary(minSalary, state.salaryMax, state.salaryCurrency)
                                },
                                label = { Text("Min Salary") },
                                leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = state.salaryMax,
                                onValueChange = { maxSalary ->
                                    viewModel.updateSalary(state.salaryMin, maxSalary, state.salaryCurrency)
                                },
                                label = { Text("Max Salary") },
                                leadingIcon = { Icon(Icons.Default.MonetizationOn, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )

                            DropdownMenuButton(
                                selectedValue = state.salaryCurrency,
                                options = currencies,
                                onSelectionChanged = { newCurrency ->
                                    viewModel.updateSalary(state.salaryMin, state.salaryMax, newCurrency)
                                },
                                modifier = Modifier.width(100.dp)
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Work Arrangement",
                            style = MaterialTheme.typography.titleMedium
                        )

                        // Job Types
                        Text(
                            text = "Job Type",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            jobTypes.forEach { jobType ->
                                val displayName = when (jobType) {
                                    JobType.FULL_TIME -> "Full-time"
                                    JobType.PART_TIME -> "Part-time"
                                    JobType.CONTRACT -> "Contract"
                                    JobType.INTERNSHIP -> "Internship"
                                    JobType.TEMPORARY -> TODO()
                                }

                                FilterChip(
                                    selected = state.selectedJobTypes.contains(jobType),
                                    onClick = {
                                        viewModel.toggleJobType(jobType)
                                    },
                                    label = { Text(displayName) }
                                )
                            }
                        }

                        // Remote Options
                        Text(
                            text = "Work Location Preference",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 16.dp)
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            remoteOptions.forEach { option ->
                                val displayName = when (option) {
                                    RemoteOption.REMOTE -> "Remote"
                                    RemoteOption.HYBRID -> "Hybrid"
                                    RemoteOption.ON_SITE -> "On-site"
                                    RemoteOption.FLEXIBLE -> TODO()
                                }

                                FilterChip(
                                    selected = state.selectedRemoteOptions.contains(option),
                                    onClick = {
                                        viewModel.toggleRemoteOption(option)
                                    },
                                    label = { Text(displayName) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                // Debug info - remove in production
                if (BuildConfig.DEBUG) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Debug Info",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Desired Titles: ${state.desiredTitles}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Locations: ${state.locations}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Job Types: ${state.selectedJobTypes.map { it.name }}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Remote Options: ${state.selectedRemoteOptions.map { it.name }}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownMenuButton(
    selectedValue: String,
    options: List<String>,
    onSelectionChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(),
            singleLine = true
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelectionChanged(option)
                        expanded = false
                    }
                )
            }
        }
    }
}









/*
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobPreferencesScreen(
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    val viewModel = remember { JobPreferencesViewModel(context) }
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val jobTypes = listOf("Full-time", "Part-time", "Contract", "Internship")
    val remoteOptions = listOf("Remote", "Hybrid", "On-site")
    val currencies = listOf("USD", "EUR", "GBP", "CAD", "AUD")

    // Observe state changes
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            navController?.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Welcome.route) { inclusive = true }
            }
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    // Show loading indicator
    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Job Preferences") },
                navigationIcon = {
                    IconButton(onClick = { navController?.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            BottomAppBar {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Step 2 of 2",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = {
                            // Validate and save preferences
                            if (state.desiredTitles.any { it.isNotBlank() }) {
                                viewModel.savePreferences()
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Please add at least one desired job title",
                                        withDismissAction = true
                                    )
                                }
                            }
                        },
                        enabled = state.desiredTitles.any { it.isNotBlank() } && !state.isLoading
                    ) {
                        Text("Complete Setup")
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.Done, contentDescription = null)
                    }
                }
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
            item {
                Text(
                    text = "What are you looking for?",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = "Tell us about your ideal job so we can find perfect matches",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Job Details",
                            style = MaterialTheme.typography.titleMedium
                        )

                        // Desired Job Titles
                        Text(
                            text = "Desired Job Titles *",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        state.desiredTitles.forEachIndexed { index, title ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = title,
                                    onValueChange = { newTitle ->
                                        viewModel.updateJobTitle(index, newTitle)
                                    },
                                    label = { Text("Job title ${index + 1}") },
                                    leadingIcon = { Icon(Icons.Default.Work, contentDescription = null) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )

                                if (state.desiredTitles.size > 1) {
                                    IconButton(
                                        onClick = {
                                            viewModel.removeJobTitle(index)
                                        }
                                    ) {
                                        Icon(Icons.Default.RemoveCircle, contentDescription = "Remove")
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.addJobTitle("")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Another Job Title")
                        }

                        // Preferred Locations
                        Text(
                            text = "Preferred Locations",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        state.locations.forEachIndexed { index, location ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = location,
                                    onValueChange = { newLocation ->
                                        viewModel.updateLocation(index, newLocation)
                                    },
                                    label = { Text("City, State or Country") },
                                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )

                                if (state.locations.size > 1) {
                                    IconButton(
                                        onClick = {
                                            viewModel.removeLocation(index)
                                        }
                                    ) {
                                        Icon(Icons.Default.RemoveCircle, contentDescription = "Remove")
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.addLocation("")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Another Location")
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Salary Expectations",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = state.minSalary,
                                onValueChange = { minSalary ->
                                    viewModel.updateSalary(minSalary, state.maxSalary, state.currency)
                                },
                                label = { Text("Min Salary") },
                                leadingIcon = { Icon(Icons.Default.AttachMoney, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = state.maxSalary,
                                onValueChange = { maxSalary ->
                                    viewModel.updateSalary(state.minSalary, maxSalary, state.currency)
                                },
                                label = { Text("Max Salary") },
                                leadingIcon = { Icon(Icons.Default.MonetizationOn, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )

                            DropdownMenuButton(
                                selectedValue = state.currency,
                                options = currencies,
                                onSelectionChanged = { newCurrency ->
                                    viewModel.updateSalary(state.minSalary, state.maxSalary, newCurrency)
                                },
                                modifier = Modifier.width(100.dp)
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Work Arrangement",
                            style = MaterialTheme.typography.titleMedium
                        )

                        // Job Types
                        Text(
                            text = "Job Type",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            jobTypes.forEach { type ->
                                FilterChip(
                                    selected = state.selectedJobTypes.contains(type),
                                    onClick = {
                                        viewModel.toggleJobType(type)
                                    },
                                    label = { Text(type) }
                                )
                            }
                        }

                        // Remote Options
                        Text(
                            text = "Work Location Preference",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(top = 16.dp)
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            remoteOptions.forEach { option ->
                                FilterChip(
                                    selected = state.selectedRemoteOptions.contains(option),
                                    onClick = {
                                        viewModel.toggleRemoteOption(option)
                                    },
                                    label = { Text(option) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
*/
/*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownMenuButton(
    selectedValue: String,
    options: List<String>,
    onSelectionChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(),
            singleLine = true
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelectionChanged(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
*/

@Preview(showBackground = true)
@Composable
fun JobPreferencesScreenPreview() {
    MaterialTheme {
        JobPreferencesScreen()
    }
}





