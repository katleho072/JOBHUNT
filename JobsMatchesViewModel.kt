package com.example.jobhunt.viewmodel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jobhunt.data_models.ApplicationStatus
import com.example.jobhunt.data_models.AuthManager
import com.example.jobhunt.data_models.JobMatch
import com.example.jobhunt.repository.JobHunterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JobMatchesState(
    val jobMatches: List<JobMatch> = emptyList(),
    val filteredMatches: List<JobMatch> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedFilter: String = "All",
    val savedJobs: Set<String> = emptySet()
)


@HiltViewModel
class JobMatchesViewModel @Inject constructor(
    private val repository: JobHunterRepository,
    private val authManager: AuthManager
) : ViewModel() {

    private val _state = MutableStateFlow(JobMatchesState())
    val state: StateFlow<JobMatchesState> = _state.asStateFlow()

    // Get current user ID from auth manager
    private val currentUserId: String get() = authManager.userId.toString()

    init {
        loadJobMatches()
        observeSavedJobs()
    }

    fun loadJobMatches() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                repository.getJobMatches(currentUserId).collect { matches ->
                    _state.update { currentState ->
                        val filtered = filterMatches(
                            matches,
                            currentState.searchQuery,
                            currentState.selectedFilter
                        )
                        currentState.copy(
                            jobMatches = matches,
                            filteredMatches = filtered,
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = "Failed to load job matches: ${e.message ?: "Unknown error"}",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun refreshJobMatches() {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true, error = null) }

            try {
                val result = repository.refreshJobMatches(currentUserId)

                if (result.isSuccess) {
                    // Reload matches after refresh
                    loadJobMatches()
                    _state.update { it.copy(isRefreshing = false) }
                } else {
                    _state.update {
                        it.copy(
                            isRefreshing = false,
                            error = result.exceptionOrNull()?.message ?: "Refresh failed"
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

    fun updateSearchQuery(query: String) {
        _state.update { currentState ->
            val filtered = filterMatches(
                currentState.jobMatches,
                query,
                currentState.selectedFilter
            )
            currentState.copy(
                searchQuery = query,
                filteredMatches = filtered
            )
        }
    }

    fun updateFilter(filter: String) {
        _state.update { currentState ->
            val filtered = filterMatches(
                currentState.jobMatches,
                currentState.searchQuery,
                filter
            )
            currentState.copy(
                selectedFilter = filter,
                filteredMatches = filtered
            )
        }
    }

    fun applyToJob(jobId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                val result = repository.applyToJob(jobId, autoApply = false)

                if (result.isSuccess) {
                    val application = result.getOrThrow()

                    // Update the job match to show applied status
                    _state.update { currentState ->
                        val updatedMatches = currentState.jobMatches.map { job ->
                            if (job.id == jobId) {
                                job.copy(applicationStatus = ApplicationStatus.APPLIED)
                            } else job
                        }

                        val filtered = filterMatches(
                            updatedMatches,
                            currentState.searchQuery,
                            currentState.selectedFilter
                        )

                        currentState.copy(
                            jobMatches = updatedMatches,
                            filteredMatches = filtered,
                            isLoading = false
                        )
                    }

                    // Show success message
                    _state.update {
                        it.copy(
                            error = "Successfully applied to ${application.jobTitle}!"
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Application failed: ${result.exceptionOrNull()?.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Application failed: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun quickApplyToJob(jobId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                val result = repository.applyToJob(jobId, autoApply = true)

                if (result.isSuccess) {
                    val application = result.getOrThrow()

                    // Update UI
                    _state.update { currentState ->
                        val updatedMatches = currentState.jobMatches.map { job ->
                            if (job.id == jobId) {
                                job.copy(applicationStatus = ApplicationStatus.APPLIED)
                            } else job
                        }

                        val filtered = filterMatches(
                            updatedMatches,
                            currentState.searchQuery,
                            currentState.selectedFilter
                        )

                        currentState.copy(
                            jobMatches = updatedMatches,
                            filteredMatches = filtered,
                            isLoading = false
                        )
                    }

                    _state.update {
                        it.copy(
                            error = "Quick applied to ${application.jobTitle}!"
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Quick apply failed"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Quick apply failed: ${e.message}"
                    )
                }
            }
        }
    }

    fun saveJob(jobId: String) {
        viewModelScope.launch {
            val job = _state.value.jobMatches.find { it.id == jobId }
            job?.let {
                val result = repository.saveJobMatch(it)
                if (result.isSuccess) {
                    _state.update { currentState ->
                        currentState.copy(
                            savedJobs = currentState.savedJobs + jobId
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            error = "Failed to save job: ${result.exceptionOrNull()?.message}"
                        )
                    }
                }
            }
        }
    }

    fun removeSavedJob(jobId: String) {
        viewModelScope.launch {
            val result = repository.removeSavedJob(jobId)
            if (result.isSuccess) {
                _state.update { currentState ->
                    currentState.copy(
                        savedJobs = currentState.savedJobs - jobId
                    )
                }
            } else {
                _state.update {
                    it.copy(
                        error = "Failed to remove saved job"
                    )
                }
            }
        }
    }

    private fun observeSavedJobs() {
        viewModelScope.launch {
            // In a real app, you might have a flow for saved jobs
            // For now, we'll just use the local state
        }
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
                        job.location.lowercase().contains(lowerQuery) ||
                        job.matchingSkills.any { it.lowercase().contains(lowerQuery) } ||
                        job.description.lowercase().contains(lowerQuery)
            }
        }

        // Apply filter
        filtered = when (filter) {
            "High Match" -> filtered.filter { it.matchScore >= 80 }
            "Remote" -> filtered.filter {
                it.location.contains("Remote", ignoreCase = true) ||
                        it.location.contains("Anywhere", ignoreCase = true)
            }
            "Quick Apply" -> filtered.filter { it.canQuickApply }
            "Saved" -> filtered.filter { it.id in _state.value.savedJobs }
            "Applied" -> filtered.filter { it.applicationStatus == ApplicationStatus.APPLIED }
            else -> filtered
        }

        // Sort by match score (highest first)
        return filtered.sortedByDescending { it.matchScore }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun retryFailedAction() {
        loadJobMatches()
    }
}




/*
@HiltViewModel
class JobMatchesViewModel @Inject constructor(
    private val repository: JobHunterRepository
) : ViewModel() {

    private val _state = MutableStateFlow(JobMatchesState())
    val state: StateFlow<JobMatchesState> = _state.asStateFlow()

    private val currentUserId = "user_123"

    init {
        loadJobMatches()
    }

    fun loadJobMatches() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                repository.getJobMatches(currentUserId).collect { matches ->
                    _state.update { currentState ->
                        val filtered = filterMatches(
                            matches,
                            currentState.searchQuery,
                            currentState.selectedFilter
                        )
                        currentState.copy(
                            jobMatches = matches,
                            filteredMatches = filtered,
                            isLoading = false
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        error = e.message ?: "Failed to load job matches",
                        isLoading = false
                    )
                }
            }
        }
    }

    fun refreshJobMatches() {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true) }

            try {
                val result = repository.refreshJobMatches(currentUserId)

                if (result.isSuccess) {
                    _state.update { it.copy(isRefreshing = false) }
                } else {
                    _state.update {
                        it.copy(
                            isRefreshing = false,
                            error = result.exceptionOrNull()?.message ?: "Refresh failed"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isRefreshing = false,
                        error = e.message ?: "Refresh failed"
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _state.update { currentState ->
            val filtered = filterMatches(
                currentState.jobMatches,
                query,
                currentState.selectedFilter
            )
            currentState.copy(
                searchQuery = query,
                filteredMatches = filtered
            )
        }
    }

    fun updateFilter(filter: String) {
        _state.update { currentState ->
            val filtered = filterMatches(
                currentState.jobMatches,
                currentState.searchQuery,
                filter
            )
            currentState.copy(
                selectedFilter = filter,
                filteredMatches = filtered
            )
        }
    }

    fun applyToJob(jobId: String) {
        viewModelScope.launch {
            _state.update { currentState ->
                currentState.copy(isLoading = true)
            }

            try {
                val result = repository.applyToJob(jobId)

                if (result.isSuccess) {
                    // Update the job match to show applied status
                    _state.update { currentState ->
                        val updatedMatches = currentState.jobMatches.map { job ->
                            if (job.id == jobId) {
                                job.copy(applicationStatus = ApplicationStatus.APPLIED)
                            } else job
                        }

                        val filtered = filterMatches(
                            updatedMatches,
                            currentState.searchQuery,
                            currentState.selectedFilter
                        )

                        currentState.copy(
                            jobMatches = updatedMatches,
                            filteredMatches = filtered,
                            isLoading = false
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = result.exceptionOrNull()?.message ?: "Application failed"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Application failed"
                    )
                }
            }
        }
    }

    fun saveJob(jobId: String) {
        viewModelScope.launch {
            val job = _state.value.jobMatches.find { it.id == jobId }
            job?.let {
                repository.saveJobMatch(it)
                _state.update { currentState ->
                    currentState.copy(
                        savedJobs = currentState.savedJobs + jobId
                    )
                }
            }
        }
    }

    fun removeSavedJob(jobId: String) {
        viewModelScope.launch {
            repository.removeSavedJob(jobId)
            _state.update { currentState ->
                currentState.copy(
                    savedJobs = currentState.savedJobs - jobId
                )
            }
        }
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

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
*/
