package com.example.jobhunt.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jobhunt.data_models.AppSettings
import com.example.jobhunt.data_models.Application
import com.example.jobhunt.data_models.ApplicationStatus
import com.example.jobhunt.data_models.AuthManager
import com.example.jobhunt.data_models.DashboardStats
import com.example.jobhunt.repository.JobHunterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: JobHunterRepository,
    private val authManager: AuthManager
) : ViewModel() {

    data class DashboardState(
        val stats: DashboardStats = DashboardStats(),
        val recentApplications: List<Application> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val isAutoApplyRunning: Boolean = false,
        val autoApplyProgress: Int = 0,
        val autoApplyEnabled: Boolean = false,
        val isRefreshing: Boolean = false
    )

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    // Get current user ID from auth manager
    private val currentUserId: String get() = authManager.userId.toString()

    init {
        loadDashboardData()
        loadAutoApplyStatus()
        observeApplications()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                // Load data in parallel
                val (stats, applications) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val statsFlow = repository.getDashboardStats(currentUserId)
                    val appsFlow = repository.getRecentApplications(currentUserId, 5)

                    Pair(statsFlow.first(), appsFlow.first())
                }

                _state.update {
                    it.copy(
                        stats = stats,
                        recentApplications = applications,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to load data: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun refreshDashboardData() {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true, error = null) }

            try {
                // Refresh job matches first
                val refreshResult = repository.refreshJobMatches(currentUserId)

                if (refreshResult.isSuccess) {
                    // Then reload dashboard data
                    loadDashboardData()
                } else {
                    _state.update {
                        it.copy(
                            isRefreshing = false,
                            error = "Failed to refresh matches"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isRefreshing = false,
                        error = "Refresh failed: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    private fun observeApplications() {
        viewModelScope.launch {
            repository.getApplications(currentUserId)
                .distinctUntilChanged()
                .collect { applications ->
                    // Update recent applications
                    val recentApps = applications
                        .sortedByDescending { it.appliedDate }
                        .take(5)

                    // Update stats based on new applications
                    val stats = calculateStats(applications)

                    _state.update { currentState ->
                        currentState.copy(
                            recentApplications = recentApps,
                            stats = stats
                        )
                    }
                }
        }
    }

    private fun calculateStats(applications: List<Application>): DashboardStats {
        val total = applications.size
        val pending = applications.count {
            it.status == ApplicationStatus.APPLIED ||
                    it.status == ApplicationStatus.UNDER_REVIEW ||
                    it.status == ApplicationStatus.INTERVIEW_SCHEDULED
        }
        val interviews = applications.count { it.status == ApplicationStatus.INTERVIEW_SCHEDULED }
        val offers = applications.count { it.status == ApplicationStatus.OFFER_RECEIVED }
        val rejected = applications.count { it.status == ApplicationStatus.REJECTED }

        val rejectionRate = if (total > 0) (rejected.toDouble() / total) * 100 else 0.0

        // Calculate daily applications (last 24 hours)
        val oneDayAgo = System.currentTimeMillis() - (24 * 60 * 60 * 1000)
        val dailyApplications = applications.count { it.appliedDate >= oneDayAgo }

        // Calculate weekly applications (last 7 days)
        val oneWeekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
        val weeklyApplications = applications.count { it.appliedDate >= oneWeekAgo }

        return DashboardStats(
            totalApplications = total,
            pendingApplications = pending,
            interviewInvites = interviews,
            offersReceived = offers,
            rejectionRate = rejectionRate,
            averageMatchScore = applications.map { it.matchScore }.average().takeIf { !it.isNaN() } ?: 0.0,
            dailyApplications = dailyApplications,
            weeklyApplications = weeklyApplications
        )
    }

    private fun loadAutoApplyStatus() {
        viewModelScope.launch {
            repository.getAutoApplyStatus(currentUserId)
                .distinctUntilChanged()
                .collect { isEnabled ->
                    _state.update { it.copy(autoApplyEnabled = isEnabled) }
                }
        }
    }

    fun toggleAutoApply(enabled: Boolean) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                // Update settings in repository
                val settingsResult = repository.getSettings(currentUserId).first()
                val currentSettings = settingsResult ?: AppSettings(
                    userId = currentUserId,
                    autoApplyEnabled = enabled,
                    aiTailoringEnabled = true,
                    dailyApplicationLimit = 15,
                    pushNotifications = true,
                    emailNotifications = true,
                    darkMode = false,  // ← Add this
                    dataSaver = false
                )

                val updatedSettings = currentSettings.copy(autoApplyEnabled = enabled)
                val updateResult = repository.updateSettings(updatedSettings)

                if (updateResult.isSuccess) {
                    _state.update { it.copy(autoApplyEnabled = enabled, isLoading = false) }
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Failed to update auto-apply settings"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to update settings: ${e.message}"
                    )
                }
            }
        }
    }

    fun startAutoApply() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isAutoApplyRunning = true,
                    autoApplyProgress = 0,
                    error = null
                )
            }

            try {
                // Start auto-apply session
                val sessionResult = repository.startAutoApplySession(currentUserId)

                if (sessionResult.isSuccess) {
                    val session = sessionResult.getOrThrow()

                    // Simulate progress updates
                    val totalSteps = 10
                    for (i in 1..totalSteps) {
                        val progress = (i * 100) / totalSteps
                        _state.update { it.copy(autoApplyProgress = progress) }
                        kotlinx.coroutines.delay(500) // Simulate processing time
                    }

                    _state.update {
                        it.copy(
                            isAutoApplyRunning = false,
                            autoApplyProgress = 100
                        )
                    }

                    // Refresh dashboard data
                    loadDashboardData()

                    // Show success message
                    _state.update {
                        it.copy(
                            error = "Auto-apply completed: ${session.applicationsSent} applications sent"
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            isAutoApplyRunning = false,
                            error = "Auto-apply failed: ${sessionResult.exceptionOrNull()?.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isAutoApplyRunning = false,
                        error = "Auto-apply failed: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun stopAutoApply() {
        viewModelScope.launch {
            try {
                // In a real implementation, you'd need to track the current session ID
                repository.stopAutoApplySession("current_session_id")
                _state.update { it.copy(isAutoApplyRunning = false) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "Failed to stop auto-apply: ${e.message}"
                    )
                }
            }
        }
    }

    fun retryFailedAction() {
        loadDashboardData()
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun clearAllData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                // In a real implementation, you'd call API to clear data
                // repository.deleteAllData(currentUserId)

                // For now, just reset state
                _state.update {
                    DashboardState(
                        isLoading = false,
                        autoApplyEnabled = _state.value.autoApplyEnabled
                    )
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
}






/*
class DashboardViewModel(private val context: Context) : ViewModel() {

    private val prefsHelper = SharedPreferencesHelper(context)

    data class DashboardState(
        val stats: DashboardStats = DashboardStats(),
        val recentApplications: List<Application> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val isAutoApplyRunning: Boolean = false,
        val autoApplyProgress: Int = 0,
        val autoApplyEnabled: Boolean = false
    )

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    init {
        loadDashboardData()
        loadAutoApplyStatus()
    }

    fun loadDashboardData() {
        _state.update { it.copy(isLoading = true) }

        val applications = prefsHelper.getApplications()
        val stats = calculateStats(applications)

        _state.update {
            it.copy(
                stats = stats,
                recentApplications = applications.takeLast(5).reversed(),
                isLoading = false,
                error = null
            )
        }
    }

    private fun calculateStats(applications: List<Application>): DashboardStats {
        val total = applications.size
        val pending = applications.count { it.status.ordinal <= 2 } // APPLIED, UNDER_REVIEW, INTERVIEW_SCHEDULED
        val interviews = applications.count { it.status == ApplicationStatus.INTERVIEW_SCHEDULED }
        val offers = applications.count { it.status == ApplicationStatus.OFFER_RECEIVED }

        val rejected = applications.count { it.status == ApplicationStatus.REJECTED }
        val rejectionRate = if (total > 0) (rejected.toDouble() / total) * 100 else 0.0

        return DashboardStats(
            totalApplications = total,
            pendingApplications = pending,
            interviewInvites = interviews,
            offersReceived = offers,
            rejectionRate = rejectionRate,
            averageMatchScore = applications.map { it.matchScore }.average().takeIf { !it.isNaN() } ?: 0.0
        )
    }

    private fun loadAutoApplyStatus() {
        val isEnabled = prefsHelper.getAutoApplyStatus()
        _state.update { it.copy(autoApplyEnabled = isEnabled) }
    }

    fun toggleAutoApply(enabled: Boolean) {
        prefsHelper.saveAutoApplyStatus(enabled)
        _state.update { it.copy(autoApplyEnabled = enabled) }
    }

    fun startAutoApply() {
        viewModelScope.launch {
            _state.update { it.copy(isAutoApplyRunning = true, autoApplyProgress = 0) }

            // Simulate auto-apply process
            for (i in 0..100 step 10) {
                _state.update { it.copy(autoApplyProgress = i) }
                kotlinx.coroutines.delay(300)
            }

            // Add mock applications
            val mockApplication = Application(
                id = "auto_app_${System.currentTimeMillis()}",
                jobId = "auto_job_1",
                jobTitle = "Auto-Applied: Android Developer",
                company = "Tech Company",
                appliedDate = System.currentTimeMillis(),
                status = ApplicationStatus.APPLIED,
                isAutoApplied = true,
                matchScore = 85,
                statusUpdated = 8
            )

            prefsHelper.addApplication(mockApplication)

            _state.update {
                it.copy(
                    isAutoApplyRunning = false,
                    autoApplyProgress = 100
                )
            }

            // Refresh data
            loadDashboardData()
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
*/

data class DashboardState(
    val stats: DashboardStats = DashboardStats(),
    val recentApplications: List<Application> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAutoApplyRunning: Boolean = false,
    val autoApplyProgress: Int = 0
)

