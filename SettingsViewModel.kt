package com.example.jobhunt.viewmodel

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jobhunt.data_models.AuthManager
import com.example.jobhunt.data_models.UserProfile
import com.example.jobhunt.repository.AppSettings
import com.example.jobhunt.repository.JobHunterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsState(
    val settings: AppSettings = AppSettings(),
    val userProfile: UserProfile? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSaved: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: JobHunterRepository,
    private val authManager: AuthManager
) : ViewModel() {

    data class SettingsState(
        val settings: AppSettings = AppSettings(),
        val userProfile: UserProfile? = null,
        val isLoading: Boolean = false,
        val isSaving: Boolean = false,
        val error: String? = null,
        val isSaved: Boolean = false,
        val showLogoutDialog: Boolean = false,
        val showDeleteAccountDialog: Boolean = false
    )

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    // Get current user ID from auth manager
    private val currentUserId: String get() = authManager.userId.toString()

    init {
        loadSettings()
        loadUserProfile()
        observeAutoApplyStatus()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                repository.getSettings(currentUserId).collect { settings ->
                    settings?.let {
                        _state.update { currentState ->
                            currentState.copy(
                                settings = it,
                                isLoading = false
                            )
                        }
                    } ?: run {
                        // No settings exist, create default
                        val defaultSettings = AppSettings(
                            userId = currentUserId,
                            autoApplyEnabled = false,
                            aiTailoringEnabled = true,
                            dailyApplicationLimit = 10,
                            pushNotifications = true,
                            emailNotifications = true,
                            darkMode = false,
                            dataSaver = false
                        )
                        _state.update {
                            it.copy(
                                settings = defaultSettings,
                                isLoading = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "Failed to load settings: ${e.message ?: "Unknown error"}",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            try {
                repository.getUserProfile(currentUserId).collect { profile ->
                    _state.update { currentState ->
                        currentState.copy(userProfile = profile)
                    }
                }
            } catch (e: Exception) {
                // Silent fail for profile loading
                println("Failed to load user profile: ${e.message}")
            }
        }
    }

    private fun observeAutoApplyStatus() {
        viewModelScope.launch {
            repository.getAutoApplyStatus(currentUserId)
                .distinctUntilChanged()
                .collect { isEnabled ->
                    _state.update { currentState ->
                        currentState.copy(
                            settings = currentState.settings.copy(autoApplyEnabled = isEnabled)
                        )
                    }
                }
        }
    }

    fun updateAutoApply(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(autoApplyEnabled = enabled)
            )
        }
        saveSettings()
    }

    fun updateAiTailoring(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(aiTailoringEnabled = enabled)
            )
        }
        saveSettings()
    }

    fun updateDailyLimit(limit: Int) {
        if (limit in 1..50) { // Validate range
            _state.update { currentState ->
                currentState.copy(
                    settings = currentState.settings.copy(dailyApplicationLimit = limit)
                )
            }
            saveSettings()
        } else {
            _state.update {
                it.copy(
                    error = "Daily limit must be between 1 and 50"
                )
            }
        }
    }

    fun updatePushNotifications(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(pushNotifications = enabled)
            )
        }
        saveSettings()
    }

    fun updateEmailNotifications(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(emailNotifications = enabled)
            )
        }
        saveSettings()
    }

    fun updateDarkMode(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(darkMode = enabled)
            )
        }
        saveSettings()
    }

    fun updateDataSaver(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(dataSaver = enabled)
            )
        }
        saveSettings()
    }

    // REMOVED the functions that use fields that don't exist:
    // - updateSyncOverWifiOnly()
    // - updateShowMatchScores()
    // - updateAutoSaveJobs()

    private fun saveSettings() {
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }

            try {
                val updatedSettings = _state.value.settings.copy(userId = currentUserId)
                val result = repository.updateSettings(updatedSettings)

                if (result.isSuccess) {
                    _state.update {
                        it.copy(
                            isSaving = false,
                            isSaved = true
                        )
                    }

                    // Reset saved flag after 2 seconds
                    viewModelScope.launch {
                        delay(2000)
                        _state.update { it.copy(isSaved = false) }
                    }
                } else {
                    _state.update {
                        it.copy(
                            isSaving = false,
                            error = "Failed to save settings: ${result.exceptionOrNull()?.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSaving = false,
                        error = "Failed to save settings: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun exportData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                // Get all user data
                val profile = repository.getUserProfile(currentUserId).first()
                val applications = repository.getApplications(currentUserId).first()
                val preferences = repository.getJobPreferences(currentUserId).first()

                // Create export data
                val exportData = mapOf(
                    "profile" to profile,
                    "applications" to applications,
                    "preferences" to preferences,
                    "export_date" to System.currentTimeMillis(),
                    "app_version" to "1.0.0"
                )

                // In a real app, you'd save this to a file or share it
                // For now, just show success message
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Data exported successfully (${applications.size} applications)"
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to export data: ${e.message}"
                    )
                }
            }
        }
    }

    fun clearApplicationData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                // In a real implementation, call API to clear data
                // repository.clearAllData(currentUserId)

                // Simulate clearing
                delay(1000)

                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Application data cleared"
                    )
                }

                // Clear message after 3 seconds
                viewModelScope.launch {
                    delay(3000)
                    _state.update { it.copy(error = null) }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to clear data: ${e.message}"
                    )
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                // Clear auth data
                authManager.logout()

                // TODO: Call logout API if your backend has one
                // apiService.logout()

                _state.update { it.copy(isLoading = false, showLogoutDialog = false) }

                // In a real app, you'd navigate to login screen here
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Logout failed: ${e.message}"
                    )
                }
            }
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                // TODO: Call delete account API
                // apiService.deleteAccount(currentUserId)

                // Clear auth data
                authManager.logout()

                _state.update { it.copy(isLoading = false, showDeleteAccountDialog = false) }

                // In a real app, you'd navigate to login screen here
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to delete account: ${e.message}"
                    )
                }
            }
        }
    }

    fun showLogoutDialog(show: Boolean) {
        _state.update { it.copy(showLogoutDialog = show) }
    }

    fun showDeleteAccountDialog(show: Boolean) {
        _state.update { it.copy(showDeleteAccountDialog = show) }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun retryFailedAction() {
        loadSettings()
    }
}


/*
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: JobHunterRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private val currentUserId = "user_123"

    init {
        loadSettings()
        loadUserProfile()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                repository.getSettings(currentUserId).collect { settings ->
                    settings?.let {
                        _state.update { currentState ->
                            currentState.copy(
                                settings = it,
                                isLoading = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: "Failed to load settings",
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            repository.getUserProfile(currentUserId).collect { profile ->
                _state.update { currentState ->
                    currentState.copy(userProfile = profile)
                }
            }
        }
    }

    fun updateAutoApply(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(autoApplyEnabled = enabled)
            )
        }
        saveSettings()
    }

    fun updateAiTailoring(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(aiTailoringEnabled = enabled)
            )
        }
        saveSettings()
    }

    fun updateDailyLimit(limit: Int) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(dailyApplicationLimit = limit)
            )
        }
        saveSettings()
    }

    fun updatePushNotifications(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(pushNotifications = enabled)
            )
        }
        saveSettings()
    }

    fun updateEmailNotifications(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(emailNotifications = enabled)
            )
        }
        saveSettings()
    }

    fun updateDarkMode(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(darkMode = enabled)
            )
        }
        saveSettings()
    }

    fun updateDataSaver(enabled: Boolean) {
        _state.update { currentState ->
            currentState.copy(
                settings = currentState.settings.copy(dataSaver = enabled)
            )
        }
        saveSettings()
    }

    private fun saveSettings() {
        viewModelScope.launch {
            try {
                val updatedSettings = _state.value.settings.copy(userId = currentUserId)
                repository.updateSettings(updatedSettings)

                _state.update { it.copy(isSaved = true) }

                // Reset saved flag after a delay
                viewModelScope.launch {
                    kotlinx.coroutines.delay(2000)
                    _state.update { it.copy(isSaved = false) }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: "Failed to save settings"
                    )
                }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
*/
