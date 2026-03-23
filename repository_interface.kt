package com.example.jobhunt.repository
import com.example.jobhunt.data.ApiService
import com.example.jobhunt.data_models.AppSettings
import com.example.jobhunt.data_models.Application
import com.example.jobhunt.data_models.ApplicationStatus
import com.example.jobhunt.data_models.AuthManager
import com.example.jobhunt.data_models.AutoApplySession
import com.example.jobhunt.data_models.DashboardStats
import com.example.jobhunt.data_models.JobMatch
import com.example.jobhunt.data_models.JobPreferences
import com.example.jobhunt.data_models.JobSource
import com.example.jobhunt.data_models.JobType
import com.example.jobhunt.data_models.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject


class RealJobHunterRepository @Inject constructor(
    private val apiService: ApiService,
    private val authManager: AuthManager
) : JobHunterRepository {

    // Test if backend is reachable
    suspend fun testConnection(): Boolean {
        return try {
            val response = apiService.healthCheck()
            response.isSuccess
        } catch (e: Exception) {
            false
        }
    }

    // IMPLEMENTATION 1: Job Matches (most important)
    override fun getJobMatches(userId: String): Flow<List<JobMatch>> {
        return flow {
            try {
                // Try to get from API
                val response = apiService.getJobMatches(
                    userId = userId.toIntOrNull() ?: 1,
                    minScore = 70,
                    appliedOnly = false,
                    limit = 20
                )

                if (response.isSuccess) {
                    val matches = response.data?.map { backendMatch ->
                        JobMatch(
                            backendId = backendMatch.id,
                            id = backendMatch.id.toString(),
                            title = backendMatch.title,
                            company = backendMatch.company,
                            companyLogo = null,
                            location = backendMatch.location,
                            type = JobType.FULL_TIME,
                            salaryRange = null,
                            matchScore = backendMatch.matchScore,
                            matchingSkills = emptyList(),
                            description = "",
                            requirements = emptyList(),
                            benefits = emptyList(),
                            postedDate = System.currentTimeMillis(),
                            isHighlighted = false,
                            applyDeadline = null,
                            applicationStatus = ApplicationStatus.NOT_APPLIED,
                            isSaved = false,
                            canQuickApply = false,
                            applyUrl = null,
                            source = JobSource.UNKNOWN
                        )
                    } ?: emptyList()

                    emit(matches)
                } else {
                    // Return empty list if API fails
                    emit(emptyList())
                }
            } catch (e: Exception) {
                // Fallback to empty list on any error
                emit(emptyList())
            }
        }.flowOn(Dispatchers.IO)
    }

    // IMPLEMENTATION 2: Apply to Job
    override suspend fun applyToJob(jobId: String, autoApply: Boolean): Result<Application> {
        return try {
            // For now, simulate success
            Result.success(
                Application(
                    id = "app_${System.currentTimeMillis()}",
                    jobId = jobId,
                    jobTitle = "Applied Job",
                    company = "Company",
                    appliedDate = System.currentTimeMillis(),
                    status = ApplicationStatus.APPLIED,
                    statusUpdated = System.currentTimeMillis(),
                    isAutoApplied = autoApply,
                    matchScore = 85
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // IMPLEMENTATION 3: Dashboard Stats (simple version)
    override fun getDashboardStats(userId: String): Flow<DashboardStats> {
        return flow {
            // Return default stats for now
            emit(
                DashboardStats(
                    totalApplications = 0,
                    pendingApplications = 0,
                    interviewInvites = 0,
                    offersReceived = 0,
                    rejectionRate = 0.0,
                    averageMatchScore = 0.0,
                    dailyApplications = 0,
                    weeklyApplications = 0
                )
            )
        }.flowOn(Dispatchers.IO)
    }

    // ALL OTHER METHODS - Return simple defaults
    override suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        return Result.success(Unit)
    }

    override fun getUserProfile(userId: String): Flow<UserProfile?> {
        return flow { emit(null) }
    }

    override suspend fun updateUserProfile(profile: UserProfile): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun saveJobPreferences(preferences: JobPreferences): Result<Unit> {
        return Result.success(Unit)
    }

    override fun getJobPreferences(userId: String): Flow<JobPreferences?> {
        return flow { emit(null) }
    }

    override suspend fun updateJobPreferences(preferences: JobPreferences): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun refreshJobMatches(userId: String): Result<Int> {
        return Result.success(0)
    }

    override suspend fun saveJobMatch(jobMatch: JobMatch): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun removeSavedJob(jobId: String): Result<Unit> {
        return Result.success(Unit)
    }

    override fun getApplications(userId: String): Flow<List<Application>> {
        return flow { emit(emptyList()) }
    }

    override fun getRecentApplications(userId: String, limit: Int): Flow<List<Application>> {
        return flow { emit(emptyList()) }
    }

    override suspend fun updateApplicationStatus(
        applicationId: String,
        status: ApplicationStatus
    ): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun startAutoApplySession(userId: String): Result<AutoApplySession> {
        return Result.success(
            AutoApplySession(
                id = "session_temp",
                userId = userId,
                startTime = System.currentTimeMillis()
            )
        )
    }

    override suspend fun stopAutoApplySession(sessionId: String): Result<Unit> {
        return Result.success(Unit)
    }

    override fun getAutoApplyStatus(userId: String): Flow<Boolean> {
        return flow { emit(false) }
    }

    override suspend fun updateSettings(settings: AppSettings): Result<Unit> {
        return Result.success(Unit)
    }

    override fun getSettings(userId: String): Flow<AppSettings?> {
        return flow { emit(null) }
    }
}

interface JobHunterRepository {
    // User Profile
    suspend fun saveUserProfile(profile: UserProfile): Result<Unit>
    fun getUserProfile(userId: String): Flow<UserProfile?>
    suspend fun updateUserProfile(profile: UserProfile): Result<Unit>

    // Job Preferences
    suspend fun saveJobPreferences(preferences: JobPreferences): Result<Unit>
    fun getJobPreferences(userId: String): Flow<JobPreferences?>
    suspend fun updateJobPreferences(preferences: JobPreferences): Result<Unit>

    // Job Matches
    fun getJobMatches(userId: String): Flow<List<JobMatch>>
    suspend fun refreshJobMatches(userId: String): Result<Int> // Returns count of new matches
    suspend fun saveJobMatch(jobMatch: JobMatch): Result<Unit>
    suspend fun removeSavedJob(jobId: String): Result<Unit>

    // Applications
    suspend fun applyToJob(jobId: String, autoApply: Boolean = false): Result<Application>
    fun getApplications(userId: String): Flow<List<Application>>
    fun getRecentApplications(userId: String, limit: Int = 10): Flow<List<Application>>
    suspend fun updateApplicationStatus(applicationId: String, status: ApplicationStatus): Result<Unit>

    // Dashboard Stats
    fun getDashboardStats(userId: String): Flow<DashboardStats>

    // Auto-Apply
    suspend fun startAutoApplySession(userId: String): Result<AutoApplySession>
    suspend fun stopAutoApplySession(sessionId: String): Result<Unit>
    fun getAutoApplyStatus(userId: String): Flow<Boolean>

    // Settings
    suspend fun updateSettings(settings: AppSettings): Result<Unit>
    fun getSettings(userId: String): Flow<AppSettings?>
}

