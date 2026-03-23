package com.example.jobhunt.preferences
import android.content.Context
import android.net.Uri
import com.example.jobhunt.data_models.Application
import com.example.jobhunt.data_models.JobMatch
import com.example.jobhunt.data_models.JobPreferences
import com.example.jobhunt.data_models.JobType
import com.example.jobhunt.data_models.RemoteOption
import com.example.jobhunt.data_models.SalaryRange
import com.example.jobhunt.data_models.UserProfile
import com.example.jobhunt.repository.AppSettings
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken


class SharedPreferencesHelper(private val context: Context) {

    private val sharedPrefs = context.getSharedPreferences("job_hunter_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Keys - Fixed: added 'val' before each const
    private companion object {
        const val KEY_USER_PROFILE = "user_profile"
        const val KEY_JOB_PREFERENCES = "job_preferences"
        const val KEY_JOB_MATCHES = "job_matches"
        const val KEY_APPLICATIONS = "applications"
        const val KEY_AUTO_APPLY_STATUS = "auto_apply_status"
        const val KEY_APP_SETTINGS = "app_settings"
        const val KEY_FIRST_TIME_USER = "first_time_user"
        const val KEY_LAST_SYNC_TIME = "last_sync_time"
    }

    // User Profile
    fun saveUserProfile(profile: UserProfile) {
        val json = gson.toJson(profile)
        sharedPrefs.edit().putString(KEY_USER_PROFILE, json).apply()
    }

    fun getUserProfile(): UserProfile? {
        val json = sharedPrefs.getString(KEY_USER_PROFILE, null)
        return try {
            if (json != null) {
                gson.fromJson(json, UserProfile::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun saveUserProfileState(
        fullName: String,
        email: String,
        phone: String,
        resumeFileName: String?,
        resumeUri: Uri?
    ) {
        val profile = UserProfile(
            fullName = fullName,
            email = email,
            phone = phone,
            resumeText = "", // Will be extracted from resume
            resumeUri = resumeUri?.toString()
        )
        saveUserProfile(profile)
    }

    // Job Preferences
    fun saveJobPreferences(preferences: JobPreferences) {
        val json = gson.toJson(preferences)
        sharedPrefs.edit().putString(KEY_JOB_PREFERENCES, json).apply()
    }

    fun getJobPreferences(): JobPreferences? {
        val json = sharedPrefs.getString(KEY_JOB_PREFERENCES, null)
        return try {
            if (json != null) {
                gson.fromJson(json, JobPreferences::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun saveJobPreferencesState(
        desiredTitles: List<String>,
        locations: List<String>,
        minSalary: String,
        maxSalary: String,
        currency: String,
        selectedJobTypes: Set<String>,
        selectedRemoteOptions: Set<String>
    ) {
        val salaryRange = if (minSalary.isNotBlank() && maxSalary.isNotBlank()) {
            SalaryRange(
                min = minSalary.toIntOrNull() ?: 0,
                max = maxSalary.toIntOrNull() ?: 0,
                currency = currency
            )
        } else null

        val jobTypes = selectedJobTypes.mapNotNull { type ->
            when (type) {
                "Full-time" -> JobType.FULL_TIME
                "Part-time" -> JobType.PART_TIME
                "Contract" -> JobType.CONTRACT
                "Internship" -> JobType.INTERNSHIP
                else -> null
            }
        }

        val remoteOptions = selectedRemoteOptions.mapNotNull { option ->
            when (option) {
                "Remote" -> RemoteOption.REMOTE
                "Hybrid" -> RemoteOption.HYBRID
                "On-site" -> RemoteOption.ON_SITE
                else -> null
            }
        }

        val preferences = JobPreferences(
            desiredTitles = desiredTitles.filter { it.isNotBlank() },
            locations = locations.filter { it.isNotBlank() },
            salaryRange = salaryRange,
            jobTypes = jobTypes,
            remoteOptions = remoteOptions
        )

        saveJobPreferences(preferences)
    }

    // Job Matches
    fun saveJobMatches(jobMatches: List<JobMatch>) {
        val json = gson.toJson(jobMatches)
        sharedPrefs.edit().putString(KEY_JOB_MATCHES, json).apply()
    }

    fun getJobMatches(): List<JobMatch> {
        val json = sharedPrefs.getString(KEY_JOB_MATCHES, null)
        return try {
            if (json != null) {
                val type = object : TypeToken<List<JobMatch>>() {}.type
                gson.fromJson(json, type)
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Applications
    fun saveApplications(applications: List<Application>) {
        val json = gson.toJson(applications)
        sharedPrefs.edit().putString(KEY_APPLICATIONS, json).apply()
    }

    fun getApplications(): List<Application> {
        val json = sharedPrefs.getString(KEY_APPLICATIONS, null)
        return try {
            if (json != null) {
                val type = object : TypeToken<List<Application>>() {}.type
                gson.fromJson(json, type)
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addApplication(application: Application) {
        val currentApplications = getApplications().toMutableList()
        currentApplications.add(application)
        saveApplications(currentApplications)
    }

    // Auto-Apply Status
    fun saveAutoApplyStatus(enabled: Boolean) {
        sharedPrefs.edit().putBoolean(KEY_AUTO_APPLY_STATUS, enabled).apply()
    }

    fun getAutoApplyStatus(): Boolean {
        return sharedPrefs.getBoolean(KEY_AUTO_APPLY_STATUS, false)
    }

    // App Settings
    fun saveAppSettings(settings: AppSettings) {
        val json = gson.toJson(settings)
        sharedPrefs.edit().putString(KEY_APP_SETTINGS, json).apply()
    }

    fun getAppSettings(): AppSettings {
        val json = sharedPrefs.getString(KEY_APP_SETTINGS, null)
        return try {
            if (json != null) {
                gson.fromJson(json, AppSettings::class.java)
            } else {
                AppSettings() // Default settings
            }
        } catch (e: Exception) {
            AppSettings()
        }
    }

    // First Time User Flag
    fun isFirstTimeUser(): Boolean {
        return sharedPrefs.getBoolean(KEY_FIRST_TIME_USER, true)
    }

    fun setFirstTimeUserCompleted() {
        sharedPrefs.edit().putBoolean(KEY_FIRST_TIME_USER, false).apply()
    }

    // Last Sync Time
    fun saveLastSyncTime(timestamp: Long) {
        sharedPrefs.edit().putLong(KEY_LAST_SYNC_TIME, timestamp).apply()
    }

    fun getLastSyncTime(): Long {
        return sharedPrefs.getLong(KEY_LAST_SYNC_TIME, 0L)
    }

    // Clear all data (for logout)
    fun clearAllData() {
        sharedPrefs.edit().clear().apply()
    }

    // Check if user has completed onboarding
    fun hasCompletedOnboarding(): Boolean {
        return getUserProfile() != null && getJobPreferences() != null
    }

    // Helper to check if data exists
    fun hasUserData(): Boolean {
        return getUserProfile() != null
    }

    // Get user email (for identification)
    fun getUserEmail(): String? {
        return getUserProfile()?.email
    }
}
