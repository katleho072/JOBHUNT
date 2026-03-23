package com.example.jobhunt.viewmodel

import com.example.jobhunt.data_models.UserProfile
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jobhunt.data_models.AuthManager
import com.example.jobhunt.data_models.Education
import com.example.jobhunt.data_models.WorkExperience
import com.example.jobhunt.preferences.SharedPreferencesHelper
import com.example.jobhunt.repository.JobHunterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject


@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: JobHunterRepository,
    private val authManager: AuthManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    data class ProfileState(
        val profile: UserProfile? = null,
        val resumeFileName: String? = null,
        val resumeUri: Uri? = null,
        val isLoading: Boolean = false,
        val isUploadingResume: Boolean = false,
        val error: String? = null,
        val isSaved: Boolean = false,
        val uploadProgress: Int = 0
    )

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    // Get current user ID from auth manager
    private val currentUserId: String get() = authManager.userId.toString()
    private val currentUserEmail: String? get() = authManager.userEmail
    private val currentUserName: String? get() = authManager.userName

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                repository.getUserProfile(currentUserId).collect { profile ->
                    profile?.let { loadedProfile ->
                        _state.update {
                            it.copy(
                                profile = loadedProfile,
                                isLoading = false
                            )
                        }
                    } ?: run {
                        // No profile exists, create default from auth data
                        val defaultProfile = UserProfile(
                            userId = currentUserId,
                            fullName = currentUserName ?: "",
                            email = currentUserEmail ?: "",
                            phone = null,
                            resumeText = "",
                            skills = emptyList(),
                            experience = emptyList(),
                            education = emptyList()
                        )

                        _state.update {
                            it.copy(
                                profile = defaultProfile,
                                isLoading = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to load profile: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun updateFullName(fullName: String) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                currentState.copy(
                    profile = profile.copy(fullName = fullName)
                )
            } ?: currentState
        }
    }

    fun updateEmail(email: String) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                currentState.copy(
                    profile = profile.copy(email = email)
                )
            } ?: currentState
        }
    }

    fun updatePhone(phone: String) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                currentState.copy(
                    profile = profile.copy(phone = phone)
                )
            } ?: currentState
        }
    }

    fun updateSkills(skills: List<String>) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                currentState.copy(
                    profile = profile.copy(skills = skills)
                )
            } ?: currentState
        }
    }

    fun addSkill(skill: String) {
        if (skill.isNotBlank()) {
            _state.update { currentState ->
                currentState.profile?.let { profile ->
                    val currentSkills = profile.skills.toMutableList()
                    if (!currentSkills.contains(skill)) {
                        currentSkills.add(skill)
                    }
                    currentState.copy(
                        profile = profile.copy(skills = currentSkills)
                    )
                } ?: currentState
            }
        }
    }

    fun removeSkill(skill: String) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                val currentSkills = profile.skills.toMutableList()
                currentSkills.remove(skill)
                currentState.copy(
                    profile = profile.copy(skills = currentSkills)
                )
            } ?: currentState
        }
    }

    fun updateResumeText(resumeText: String) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                currentState.copy(
                    profile = profile.copy(resumeText = resumeText)
                )
            } ?: currentState
        }
    }

    fun updateResumeInfo(fileName: String?, uri: Uri?) {
        _state.update { currentState ->
            currentState.copy(
                resumeFileName = fileName,
                resumeUri = uri
            )
        }
    }

    suspend fun uploadResumeFile(fileUri: Uri): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                _state.update { it.copy(isUploadingResume = true, uploadProgress = 0) }

                // Read file content
                val contentResolver = context.contentResolver
                val inputStream = contentResolver.openInputStream(fileUri)
                val fileBytes = inputStream?.readBytes()
                inputStream?.close()

                if (fileBytes == null) {
                    return@withContext Result.failure(Exception("Failed to read file"))
                }

                // Create multipart request
                val requestFile = fileBytes.toRequestBody("application/pdf".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("file", "resume.pdf", requestFile)
                val userId = RequestBody.create("text/plain".toMediaTypeOrNull(), currentUserId)

                // Simulate upload progress
                for (progress in 0..100 step 10) {
                    _state.update { it.copy(uploadProgress = progress) }
                    delay(100)
                }

                // TODO: Call your API service for file upload
                // val response = apiService.uploadResume(body, userId)

                // For now, simulate success
                delay(500) // Simulate API call

                // Update profile with resume text (you'd parse the file content here)
                _state.update { currentState ->
                    currentState.profile?.let { profile ->
                        currentState.copy(
                            profile = profile.copy(resumeText = "Resume uploaded from file"),
                            isUploadingResume = false,
                            uploadProgress = 100
                        )
                    } ?: currentState
                }

                Result.success(Unit)
            } catch (e: Exception) {
                _state.update { it.copy(isUploadingResume = false, error = "Upload failed: ${e.message}") }
                Result.failure(e)
            }
        }
    }

    fun uploadResumeText() {
        viewModelScope.launch {
            _state.update { it.copy(isUploadingResume = true, error = null) }

            try {
                val currentProfile = _state.value.profile
                if (currentProfile?.resumeText?.isNotBlank() == true) {
                    // TODO: Call your API service for text upload
                    // val response = apiService.uploadResumeText(
                    //     UploadResumeTextRequest(
                    //         user_id = currentUserId.toInt(),
                    //         resume_text = currentProfile.resumeText
                    //     )
                    // )

                    // Simulate API call
                    delay(1000)

                    _state.update {
                        it.copy(
                            isUploadingResume = false,
                            isSaved = true,
                            error = "Resume uploaded successfully!"
                        )
                    }

                    // Clear success message after 3 seconds
                    viewModelScope.launch {
                        delay(3000)
                        _state.update { it.copy(isSaved = false, error = null) }
                    }
                } else {
                    _state.update {
                        it.copy(
                            isUploadingResume = false,
                            error = "Resume text is empty"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isUploadingResume = false,
                        error = "Upload failed: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun saveProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                val currentProfile = _state.value.profile
                if (currentProfile != null) {
                    // Save profile to backend
                    val result = repository.saveUserProfile(currentProfile)

                    if (result.isSuccess) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                isSaved = true,
                                error = "Profile saved successfully!"
                            )
                        }

                        // Clear success message after 3 seconds
                        viewModelScope.launch {
                            delay(3000)
                            _state.update { it.copy(isSaved = false, error = null) }
                        }
                    } else {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = "Failed to save profile: ${result.exceptionOrNull()?.message}"
                            )
                        }
                    }
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "No profile data to save"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to save profile: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun updateProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                val currentProfile = _state.value.profile
                if (currentProfile != null) {
                    // Update profile in backend
                    val result = repository.updateUserProfile(currentProfile)

                    if (result.isSuccess) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                isSaved = true,
                                error = "Profile updated successfully!"
                            )
                        }

                        // Clear success message after 3 seconds
                        viewModelScope.launch {
                            delay(3000)
                            _state.update { it.copy(isSaved = false, error = null) }
                        }
                    } else {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = "Failed to update profile"
                            )
                        }
                    }
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "No profile data to update"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to update profile: ${e.message}"
                    )
                }
            }
        }
    }

    fun addWorkExperience(experience: WorkExperience) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                val currentExperience = profile.experience.toMutableList()
                currentExperience.add(experience)
                currentState.copy(
                    profile = profile.copy(experience = currentExperience)
                )
            } ?: currentState
        }
    }

    fun updateWorkExperience(index: Int, experience: WorkExperience) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                val currentExperience = profile.experience.toMutableList()
                if (index < currentExperience.size) {
                    currentExperience[index] = experience
                    currentState.copy(
                        profile = profile.copy(experience = currentExperience)
                    )
                } else {
                    currentState
                }
            } ?: currentState
        }
    }

    fun removeWorkExperience(index: Int) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                val currentExperience = profile.experience.toMutableList()
                if (index < currentExperience.size) {
                    currentExperience.removeAt(index)
                    currentState.copy(
                        profile = profile.copy(experience = currentExperience)
                    )
                } else {
                    currentState
                }
            } ?: currentState
        }
    }

    fun addEducation(education: Education) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                val currentEducation = profile.education.toMutableList()
                currentEducation.add(education)
                currentState.copy(
                    profile = profile.copy(education = currentEducation)
                )
            } ?: currentState
        }
    }

    fun updateEducation(index: Int, education: Education) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                val currentEducation = profile.education.toMutableList()
                if (index < currentEducation.size) {
                    currentEducation[index] = education
                    currentState.copy(
                        profile = profile.copy(education = currentEducation)
                    )
                } else {
                    currentState
                }
            } ?: currentState
        }
    }

    fun removeEducation(index: Int) {
        _state.update { currentState ->
            currentState.profile?.let { profile ->
                val currentEducation = profile.education.toMutableList()
                if (index < currentEducation.size) {
                    currentEducation.removeAt(index)
                    currentState.copy(
                        profile = profile.copy(education = currentEducation)
                    )
                } else {
                    currentState
                }
            } ?: currentState
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun retryFailedAction() {
        loadProfile()
    }
}





/*

class ProfileViewModel(private val context: Context) : ViewModel() {

    private val prefsHelper = SharedPreferencesHelper(context)

    data class ProfileState(
        val profile: UserProfile = UserProfile(),
        val resumeFileName: String? = null,
        val resumeUri: Uri? = null,
        val isLoading: Boolean = false,
        val error: String? = null,
        val isSaved: Boolean = false
    )

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    init {
        loadSavedProfile()
    }

    private fun loadSavedProfile() {
        val savedProfile = prefsHelper.getUserProfile()
        savedProfile?.let { profile ->
            _state.update { currentState ->
                currentState.copy(
                    profile = profile,
                    resumeUri = profile.resumeUri?.let { Uri.parse(it) }
                )
            }
        }
    }

    fun updateFullName(fullName: String) {
        _state.update { currentState ->
            currentState.copy(
                profile = currentState.profile.copy(fullName = fullName)
            )
        }
    }

    fun updateEmail(email: String) {
        _state.update { currentState ->
            currentState.copy(
                profile = currentState.profile.copy(email = email)
            )
        }
    }

    fun updatePhone(phone: String) {
        _state.update { currentState ->
            currentState.copy(
                profile = currentState.profile.copy(phone = phone)
            )
        }
    }

    fun updateResumeInfo(fileName: String?, uri: Uri?) {
        _state.update { currentState ->
            currentState.copy(
                resumeFileName = fileName,
                resumeUri = uri
            )
        }
    }

    fun saveProfile() {
        _state.update { it.copy(isLoading = true) }

        // Save to SharedPreferences
        val currentState = _state.value
        prefsHelper.saveUserProfileState(
            fullName = currentState.profile.fullName,
            email = currentState.profile.email,
            phone = currentState.profile.phone!!,
            resumeFileName = currentState.resumeFileName,
            resumeUri = currentState.resumeUri
        )

        // Mark first time user as completed
        prefsHelper.setFirstTimeUserCompleted()

        _state.update {
            it.copy(
                isLoading = false,
                isSaved = true,
                error = null
            )
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}

*/



/*
data class ProfileState(
    val profile: UserProfile = UserProfile(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSaved: Boolean = false,
    val resumeFileName: String? = null,
    val resumeUri: Uri? = null
)
*/

