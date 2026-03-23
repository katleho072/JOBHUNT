package com.example.jobhunt.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.jobhunt.data_models.AuthManager
import com.example.jobhunt.data_models.JobPreferences
import com.example.jobhunt.data_models.JobType
import com.example.jobhunt.data_models.RemoteOption
import com.example.jobhunt.data_models.SalaryRange
import com.example.jobhunt.preferences.SharedPreferencesHelper
import com.example.jobhunt.repository.JobHunterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class JobPreferencesViewModel @Inject constructor(
    private val repository: JobHunterRepository,
    private val authManager: AuthManager
) : ViewModel() {

    data class JobPreferencesState(
        val preferences: JobPreferences? = null,
        val isLoading: Boolean = false,
        val error: String? = null,
        val isSaved: Boolean = false,
        val salaryMin: String = "",
        val salaryMax: String = "",
        val salaryCurrency: String = "USD",
        val desiredTitles: List<String> = emptyList(),
        val locations: List<String> = emptyList(),
        val selectedJobTypes: Set<JobType> = emptySet(),
        val selectedRemoteOptions: Set<RemoteOption> = emptySet()
    )

    private val _state = MutableStateFlow(JobPreferencesState())
    val state: StateFlow<JobPreferencesState> = _state.asStateFlow()

    // Get current user ID from auth manager
    private val currentUserId: String get() = authManager.userId.toString()

    init {
        loadPreferences()
    }

    private fun loadPreferences() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                repository.getJobPreferences(currentUserId).collect { preferences ->
                    preferences?.let { prefs ->
                        _state.update {
                            it.copy(
                                preferences = prefs,
                                salaryMin = prefs.salaryRange?.min?.toString() ?: "",
                                salaryMax = prefs.salaryRange?.max?.toString() ?: "",
                                salaryCurrency = prefs.salaryRange?.currency ?: "USD",
                                desiredTitles = prefs.desiredTitles,
                                locations = prefs.locations,
                                selectedJobTypes = prefs.jobTypes.toSet(),
                                selectedRemoteOptions = prefs.remoteOptions.toSet(),
                                isLoading = false
                            )
                        }
                    } ?: run {
                        // No preferences saved yet, use defaults
                        _state.update {
                            it.copy(
                                preferences = JobPreferences(
                                    userId = currentUserId,
                                    desiredTitles = emptyList(),
                                    locations = emptyList(),
                                    salaryRange = null,
                                    jobTypes = emptyList(),
                                    remoteOptions = emptyList(),
                                    experienceLevel = null
                                ),
                                isLoading = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to load preferences: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun addJobTitle(title: String) {
        if (title.isNotBlank()) {
            _state.update { currentState ->
                val titles = currentState.desiredTitles.toMutableList()
                if (!titles.contains(title)) {
                    titles.add(title)
                }
                currentState.copy(desiredTitles = titles)
            }
        }
    }

    fun updateJobTitle(index: Int, title: String) {
        _state.update { currentState ->
            val titles = currentState.desiredTitles.toMutableList()
            if (index < titles.size) {
                titles[index] = title
                currentState.copy(desiredTitles = titles)
            } else {
                currentState
            }
        }
    }

    fun removeJobTitle(index: Int) {
        _state.update { currentState ->
            val titles = currentState.desiredTitles.toMutableList()
            if (index < titles.size) {
                titles.removeAt(index)
                currentState.copy(desiredTitles = titles)
            } else {
                currentState
            }
        }
    }

    fun addLocation(location: String) {
        if (location.isNotBlank()) {
            _state.update { currentState ->
                val locations = currentState.locations.toMutableList()
                if (!locations.contains(location)) {
                    locations.add(location)
                }
                currentState.copy(locations = locations)
            }
        }
    }

    fun updateLocation(index: Int, location: String) {
        _state.update { currentState ->
            val locations = currentState.locations.toMutableList()
            if (index < locations.size) {
                locations[index] = location
                currentState.copy(locations = locations)
            } else {
                currentState
            }
        }
    }

    fun removeLocation(index: Int) {
        _state.update { currentState ->
            val locations = currentState.locations.toMutableList()
            if (index < locations.size) {
                locations.removeAt(index)
                currentState.copy(locations = locations)
            } else {
                currentState
            }
        }
    }

    fun updateSalary(min: String, max: String, currency: String) {
        _state.update { currentState ->
            currentState.copy(
                salaryMin = min,
                salaryMax = max,
                salaryCurrency = currency
            )
        }
    }

    fun toggleJobType(jobType: JobType) {
        _state.update { currentState ->
            val types = currentState.selectedJobTypes.toMutableSet()
            if (types.contains(jobType)) {
                types.remove(jobType)
            } else {
                types.add(jobType)
            }
            currentState.copy(selectedJobTypes = types)
        }
    }

    fun toggleRemoteOption(option: RemoteOption) {
        _state.update { currentState ->
            val options = currentState.selectedRemoteOptions.toMutableSet()
            if (options.contains(option)) {
                options.remove(option)
            } else {
                options.add(option)
            }
            currentState.copy(selectedRemoteOptions = options)
        }
    }

    fun savePreferences() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            try {
                val currentState = _state.value

                // Parse salary values
                val minSalary = currentState.salaryMin.toIntOrNull()
                val maxSalary = currentState.salaryMax.toIntOrNull()

                val salaryRange = if (minSalary != null && maxSalary != null && minSalary <= maxSalary) {
                    SalaryRange(minSalary, maxSalary, currentState.salaryCurrency)
                } else {
                    null
                }

                // Create JobPreferences object
                val preferences = JobPreferences(
                    userId = currentUserId,
                    desiredTitles = currentState.desiredTitles,
                    locations = currentState.locations,
                    salaryRange = salaryRange,
                    jobTypes = currentState.selectedJobTypes.toList(),
                    remoteOptions = currentState.selectedRemoteOptions.toList(),
                    experienceLevel = null // Add if you have this field
                )

                // Save to backend
                val result = repository.saveJobPreferences(preferences)

                if (result.isSuccess) {
                    _state.update {
                        it.copy(
                            preferences = preferences,
                            isLoading = false,
                            isSaved = true,
                            error = null
                        )
                    }

                    // Clear saved status after 3 seconds
                    viewModelScope.launch {
                        delay(3000)
                        _state.update { it.copy(isSaved = false) }
                    }
                } else {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = "Failed to save preferences: ${result.exceptionOrNull()?.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to save preferences: ${e.message ?: "Unknown error"}"
                    )
                }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun retryFailedAction() {
        loadPreferences()
    }
}











/*class JobPreferencesViewModel(private val context: Context) : ViewModel() {

    private val prefsHelper = SharedPreferencesHelper(context)

    data class JobPreferencesState(
        val desiredTitles: List<String> = listOf(""),
        val locations: List<String> = listOf(""),
        val minSalary: String = "",
        val maxSalary: String = "",
        val currency: String = "USD",
        val selectedJobTypes: Set<String> = emptySet(),
        val selectedRemoteOptions: Set<String> = emptySet(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val isSaved: Boolean = false
    )

    private val _state = MutableStateFlow(JobPreferencesState())
    val state: StateFlow<JobPreferencesState> = _state.asStateFlow()

    init {
        loadSavedPreferences()
    }

    private fun loadSavedPreferences() {
        val savedPrefs = prefsHelper.getJobPreferences()
        savedPrefs?.let { prefs ->
            _state.update { currentState ->
                currentState.copy(
                    desiredTitles = if (prefs.desiredTitles.isNotEmpty())
                        prefs.desiredTitles else listOf(""),
                    locations = if (prefs.locations.isNotEmpty())
                        prefs.locations else listOf(""),
                    minSalary = prefs.salaryRange?.min?.toString() ?: "",
                    maxSalary = prefs.salaryRange?.max?.toString() ?: "",
                    currency = prefs.salaryRange?.currency ?: "USD",
                    selectedJobTypes = prefs.jobTypes.map { type ->
                        when (type) {
                            JobType.FULL_TIME -> "Full-time"
                            JobType.PART_TIME -> "Part-time"
                            JobType.CONTRACT -> "Contract"
                            JobType.INTERNSHIP -> "Internship"
                            else -> ""
                        }
                    }.filter { it.isNotBlank() }.toSet(),
                    selectedRemoteOptions = prefs.remoteOptions.map { option ->
                        when (option) {
                            RemoteOption.REMOTE -> "Remote"
                            RemoteOption.HYBRID -> "Hybrid"
                            RemoteOption.ON_SITE -> "On-site"
                            else -> ""
                        }
                    }.filter { it.isNotBlank() }.toSet()
                )
            }
        }
    }

    fun addJobTitle(title: String) {
        if (title.isNotBlank()) {
            _state.update { currentState ->
                val titles = currentState.desiredTitles.toMutableList()
                if (!titles.contains(title)) {
                    titles.add(title)
                }
                currentState.copy(desiredTitles = titles)
            }
        }
    }

    fun updateJobTitle(index: Int, title: String) {
        _state.update { currentState ->
            val titles = currentState.desiredTitles.toMutableList()
            if (index < titles.size) {
                titles[index] = title
                currentState.copy(desiredTitles = titles)
            } else {
                currentState
            }
        }
    }

    fun removeJobTitle(index: Int) {
        _state.update { currentState ->
            val titles = currentState.desiredTitles.toMutableList()
            if (index < titles.size && titles.size > 1) {
                titles.removeAt(index)
                currentState.copy(desiredTitles = titles)
            } else {
                currentState
            }
        }
    }

    fun addLocation(location: String) {
        if (location.isNotBlank()) {
            _state.update { currentState ->
                val locations = currentState.locations.toMutableList()
                if (!locations.contains(location)) {
                    locations.add(location)
                }
                currentState.copy(locations = locations)
            }
        }
    }

    fun updateLocation(index: Int, location: String) {
        _state.update { currentState ->
            val locations = currentState.locations.toMutableList()
            if (index < locations.size) {
                locations[index] = location
                currentState.copy(locations = locations)
            } else {
                currentState
            }
        }
    }

    fun removeLocation(index: Int) {
        _state.update { currentState ->
            val locations = currentState.locations.toMutableList()
            if (index < locations.size && locations.size > 1) {
                locations.removeAt(index)
                currentState.copy(locations = locations)
            } else {
                currentState
            }
        }
    }

    fun updateSalary(min: String, max: String, currency: String) {
        _state.update { currentState ->
            currentState.copy(
                minSalary = min,
                maxSalary = max,
                currency = currency
            )
        }
    }

    fun toggleJobType(jobType: String) {
        _state.update { currentState ->
            val types = currentState.selectedJobTypes.toMutableSet()
            if (types.contains(jobType)) {
                types.remove(jobType)
            } else {
                types.add(jobType)
            }
            currentState.copy(selectedJobTypes = types)
        }
    }

    fun toggleRemoteOption(option: String) {
        _state.update { currentState ->
            val options = currentState.selectedRemoteOptions.toMutableSet()
            if (options.contains(option)) {
                options.remove(option)
            } else {
                options.add(option)
            }
            currentState.copy(selectedRemoteOptions = options)
        }
    }

    fun savePreferences() {
        _state.update { it.copy(isLoading = true) }

        // Save to SharedPreferences
        val currentState = _state.value
        prefsHelper.saveJobPreferencesState(
            desiredTitles = currentState.desiredTitles,
            locations = currentState.locations,
            minSalary = currentState.minSalary,
            maxSalary = currentState.maxSalary,
            currency = currentState.currency,
            selectedJobTypes = currentState.selectedJobTypes,
            selectedRemoteOptions = currentState.selectedRemoteOptions
        )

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
}*/

data class JobPreferencesState(
    val preferences: JobPreferences = JobPreferences(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSaved: Boolean = false,
    val salaryMin: String = "",
    val salaryMax: String = "",
    val salaryCurrency: String = "USD"
)
