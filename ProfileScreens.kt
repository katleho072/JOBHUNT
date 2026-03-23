package com.example.jobhunt.ui_screens.screens
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.jobhunt.nav.Screen
import com.example.jobhunt.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    navController: NavHostController? = null
) {
    // Use hiltViewModel() instead of manual ViewModel creation
    val viewModel: ProfileViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // File picker launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let {
                val fileName = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndexOrThrow("_display_name")
                    cursor.moveToFirst()
                    cursor.getString(nameIndex)
                } ?: "resume.pdf"

                viewModel.updateResumeInfo(fileName, uri)

                // Upload the file when selected
                scope.launch {
                    val result = viewModel.uploadResumeFile(uri)
                    if (result.isSuccess) {
                        snackbarHostState.showSnackbar("Resume uploaded successfully!")
                    } else {
                        snackbarHostState.showSnackbar("Failed to upload resume")
                    }
                }
            }
        }
    )

    // Observe state changes
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            navController?.navigate(Screen.JobPreferences.route) {
                popUpTo("profile_setup") { inclusive = true }
            }
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let { error ->
            if (error.isNotBlank() && error != "Profile saved successfully!") {
                snackbarHostState.showSnackbar(error)
                viewModel.clearError()
            }
        }
    }

    // Handle upload completion
    LaunchedEffect(state.isUploadingResume) {
        if (!state.isUploadingResume && state.uploadProgress == 100) {
            snackbarHostState.showSnackbar("Resume processed successfully!")
        }
    }

    // Show loading indicator for initial load
    if (state.isLoading && state.profile == null) {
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
                title = { Text("Profile Setup") },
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
                        text = "Step 1 of 2",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = {
                            // Validate required fields
                            val currentProfile = state.profile
                            if (currentProfile != null &&
                                currentProfile.fullName.isNotBlank() &&
                                currentProfile.email.isNotBlank() &&
                                currentProfile.resumeText.isNotBlank()
                            ) {
                                viewModel.saveProfile()
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Please fill all required fields and upload resume",
                                        withDismissAction = true
                                    )
                                }
                            }
                        },
                        enabled = state.profile?.let { profile ->
                            profile.fullName.isNotBlank() &&
                                    profile.email.isNotBlank() &&
                                    profile.resumeText.isNotBlank()
                        } == true &&
                                !state.isLoading &&
                                !state.isUploadingResume
                    ) {
                        if (state.isLoading || state.isUploadingResume) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Processing...")
                        } else {
                            Text("Next: Job Preferences")
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        val profile = state.profile ?: return@Scaffold

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                Text(
                    text = "Let's create your professional profile",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = "This helps us find the best job matches for you",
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
                            text = "Personal Information",
                            style = MaterialTheme.typography.titleMedium
                        )

                        OutlinedTextField(
                            value = profile.fullName,
                            onValueChange = { viewModel.updateFullName(it) },
                            label = { Text("Full Name *") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            isError = profile.fullName.isBlank(),
                            supportingText = {
                                if (profile.fullName.isBlank()) {
                                    Text("Full name is required")
                                }
                            }
                        )

                        OutlinedTextField(
                            value = profile.email,
                            onValueChange = { viewModel.updateEmail(it) },
                            label = { Text("Email *") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            isError = profile.email.isBlank(),
                            supportingText = {
                                if (profile.email.isBlank()) {
                                    Text("Email is required")
                                }
                            }
                        )

                        OutlinedTextField(
                            value = profile.phone ?: "",
                            onValueChange = { viewModel.updatePhone(it) },
                            label = { Text("Phone Number") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth()
                        )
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
                            text = "Resume Upload",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Upload your resume in PDF, DOC, or DOCX format. We'll use AI to extract your skills and experience.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // File upload option
                        OutlinedCard(
                            onClick = {
                                if (!state.isUploadingResume) {
                                    filePickerLauncher.launch("application/pdf")
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            border = if (state.resumeUri == null) {
                                CardDefaults.outlinedCardBorder()
                            } else {
                                CardDefaults.outlinedCardBorder().copy(
                                    brush = SolidColor(MaterialTheme.colorScheme.primary)
                                )
                            },
                            enabled = !state.isUploadingResume
                        ) {
                            if (state.isUploadingResume) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    LinearProgressIndicator(
                                        progress = { state.uploadProgress / 100f },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Uploading... ${state.uploadProgress}%")
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = state.resumeFileName ?: "Upload Resume *",
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                        if (state.resumeUri != null) {
                                            Text(
                                                text = "Resume uploaded successfully",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        } else {
                                            Text(
                                                text = "PDF, DOC, DOCX (Max 5MB)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Icon(
                                        imageVector = if (state.resumeUri != null) {
                                            Icons.Default.CheckCircle
                                        } else {
                                            Icons.Default.Upload
                                        },
                                        contentDescription = null,
                                        tint = if (state.resumeUri != null) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }

                        // Or paste resume text
                        OutlinedTextField(
                            value = profile.resumeText,
                            onValueChange = { viewModel.updateResumeText(it) },
                            label = { Text("Or paste your resume text here *") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 5,
                            maxLines = 10,
                            shape = MaterialTheme.shapes.medium,
                            isError = profile.resumeText.isBlank(),
                            supportingText = {
                                if (profile.resumeText.isBlank()) {
                                    Text("Resume text is required")
                                } else {
                                    Text("${profile.resumeText.length} characters")
                                }
                            }
                        )

                        // Upload text button
                        if (profile.resumeText.isNotBlank()) {
                            Button(
                                onClick = { viewModel.uploadResumeText() },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !state.isUploadingResume
                            ) {
                                if (state.isUploadingResume) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Processing...")
                                } else {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Upload Resume Text")
                                }
                            }
                        }

                        if (state.resumeUri != null) {
                            Button(
                                onClick = {
                                    viewModel.updateResumeInfo(null, null)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !state.isUploadingResume
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Remove Resume")
                            }
                        }
                    }
                }
            }

            // Skills section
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
                            text = "Skills",
                            style = MaterialTheme.typography.titleMedium
                        )

                        // Add skill input
                        var newSkill by remember { mutableStateOf("") }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newSkill,
                                onValueChange = { newSkill = it },
                                label = { Text("Add a skill") },
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    if (newSkill.isNotBlank()) {
                                        viewModel.addSkill(newSkill)
                                        newSkill = ""
                                    }
                                },
                                enabled = newSkill.isNotBlank()
                            ) {
                                Text("Add")
                            }
                        }

                        // Display skills
                        if (profile.skills.isNotEmpty()) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                profile.skills.forEach { skill ->
                                    SkillChip(
                                        skill = skill,
                                        onRemove = { viewModel.removeSkill(skill) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "* Required fields",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
fun SkillChip(
    skill: String,
    onRemove: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = skill,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp)
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove skill",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}











/*
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    val viewModel = remember { ProfileViewModel(context) }
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // File picker launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let {
                val fileName = context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndexOrThrow("_display_name")
                    cursor.moveToFirst()
                    cursor.getString(nameIndex)
                } ?: "resume.pdf"

                viewModel.updateResumeInfo(fileName, uri)
            }
        }
    )

    // Observe state changes
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            navController?.navigate(Screen.JobPreferences.route)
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
                title = { Text("Profile Setup") },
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
                        text = "Step 1 of 2",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = {
                            // Validate required fields
                            if (state.profile.fullName.isNotBlank() &&
                                state.profile.email.isNotBlank() &&
                                state.resumeUri != null) {
                                viewModel.saveProfile()
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        "Please fill all required fields and upload resume",
                                        withDismissAction = true
                                    )
                                }
                            }
                        },
                        enabled = state.profile.fullName.isNotBlank() &&
                                state.profile.email.isNotBlank() &&
                                state.resumeUri != null &&
                                !state.isLoading
                    ) {
                        Text("Next: Job Preferences")
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null)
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
                    text = "Let's create your professional profile",
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = "This helps us find the best job matches for you",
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
                            text = "Personal Information",
                            style = MaterialTheme.typography.titleMedium
                        )

                        OutlinedTextField(
                            value = state.profile.fullName,
                            onValueChange = { viewModel.updateFullName(it) },
                            label = { Text("Full Name *") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth(),
                            isError = state.profile.fullName.isBlank(),
                            supportingText = {
                                if (state.profile.fullName.isBlank()) {
                                    Text("Full name is required")
                                }
                            }
                        )

                        OutlinedTextField(
                            value = state.profile.email,
                            onValueChange = { viewModel.updateEmail(it) },
                            label = { Text("Email *") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth(),
                            isError = state.profile.email.isBlank(),
                            supportingText = {
                                if (state.profile.email.isBlank()) {
                                    Text("Email is required")
                                }
                            }
                        )

                        state.profile.phone?.let {
                            OutlinedTextField(
                                value = it,
                                onValueChange = { viewModel.updatePhone(it) },
                                label = { Text("Phone Number") },
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.fillMaxWidth()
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
                            text = "Resume Upload",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = "Upload your resume in PDF, DOC, or DOCX format. We'll use AI to extract your skills and experience.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Resume upload section
                        OutlinedCard(
                            onClick = {
                                filePickerLauncher.launch("application/pdf")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            border = if (state.resumeUri == null) {
                                CardDefaults.outlinedCardBorder()
                            } else {
                                CardDefaults.outlinedCardBorder().copy(
                                    brush = SolidColor(MaterialTheme.colorScheme.primary)

                                )
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = state.resumeFileName ?: "Upload Resume *",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    if (state.resumeUri != null) {
                                        Text(
                                            text = "Resume uploaded successfully",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    } else {
                                        Text(
                                            text = "PDF, DOC, DOCX (Max 5MB)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = if (state.resumeUri != null) {
                                        Icons.Default.CheckCircle
                                    } else {
                                        Icons.Default.Upload
                                    },
                                    contentDescription = null,
                                    tint = if (state.resumeUri != null) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }

                        if (state.resumeUri != null) {
                            Button(
                                onClick = {
                                    viewModel.updateResumeInfo(null, null)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Remove Resume")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "* Required fields",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileSetupScreenPreview() {
    MaterialTheme {
        ProfileSetupScreen()
    }
}
*/


