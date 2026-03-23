package com.example.jobhunt.repository
import com.example.jobhunt.data_models.AppSettings
import com.example.jobhunt.data_models.Application
import com.example.jobhunt.data_models.ApplicationStatus
import com.example.jobhunt.data_models.DashboardStats
import com.example.jobhunt.data_models.Education
import com.example.jobhunt.data_models.ExperienceLevel
import com.example.jobhunt.data_models.JobMatch
import com.example.jobhunt.data_models.JobPreferences
import com.example.jobhunt.data_models.JobType
import com.example.jobhunt.data_models.RemoteOption
import com.example.jobhunt.data_models.SalaryRange
import com.example.jobhunt.data_models.UserProfile
import com.example.jobhunt.data_models.WorkExperience
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import java.util.UUID


/*

class FakeJobHunterRepository : JobHunterRepository {

    private val userProfiles = mutableMapOf<String, UserProfile>()
    private val jobPreferences = mutableMapOf<String, JobPreferences>()
    private val savedJobMatches = mutableMapOf<String, JobMatch>()
    private val applications = mutableMapOf<String, Application>()
    private val appSettings = mutableMapOf<String, AppSettings>()

    // State flows for reactive updates
    private val _jobMatches = MutableStateFlow<List<JobMatch>>(emptyList())
    private val _dashboardStats = MutableStateFlow(DashboardStats())
    private val _autoApplyStatus = MutableStateFlow(false)

    // Mock user ID for development
    private val mockUserId = "user_123"

    init {
        // Initialize with mock data
        initializeMockData()
    }

    private fun initializeMockData() {
        // Mock user profile
        userProfiles[mockUserId] = UserProfile(
            userId = mockUserId,
            fullName = "Alex Johnson",
            email = "alex@example.com",
            phone = "+1234567890",
            resumeText = "Experienced Android developer with 5+ years...",
            skills = listOf("Kotlin", "Jetpack Compose", "Android SDK", "Retrofit", "Room"),
            experience = listOf(
                WorkExperience(
                    title = "Senior Android Developer",
                    company = "TechCorp Inc.",
                    startDate = "2020-01",
                    endDate = "2023-12",
                    description = "Led Android team...",
                    skillsUsed = listOf("Kotlin", "Compose", "MVVM")
                )
            ),
            education = listOf(
                Education(
                    degree = "BSc Computer Science",
                    institution = "State University",
                    graduationYear = "2018"
                )
            )
        )

        // Mock job preferences
        jobPreferences[mockUserId] = JobPreferences(
            userId = mockUserId,
            desiredTitles = listOf("Senior Android Developer", "Mobile Tech Lead"),
            locations = listOf("Remote", "New York", "San Francisco"),
            salaryRange = SalaryRange(min = 120000, max = 180000, currency = "USD"),
            jobTypes = listOf(JobType.FULL_TIME, JobType.CONTRACT),
            remoteOptions = listOf(RemoteOption.REMOTE, RemoteOption.HYBRID),
            experienceLevel = ExperienceLevel.SENIOR
        )

        // Mock job matches
        _jobMatches.value = getMockJobMatches()

        // Mock applications
        applications["app_1"] = Application(
            id = "app_1",
            jobId = "job_1",
            jobTitle = "Senior Android Developer",
            company = "TechCorp Inc.",
            appliedDate = System.currentTimeMillis() - 86400000, // Yesterday
            status = ApplicationStatus.UNDER_REVIEW,
            statusUpdated = System.currentTimeMillis(),
            matchScore = 95
        )

        // Mock dashboard stats
        _dashboardStats.value = DashboardStats(
            totalApplications = 24,
            pendingApplications = 8,
            interviewInvites = 3,
            offersReceived = 1,
            rejectionRate = 25.0,
            averageMatchScore = 82.5,
            dailyApplications = 5,
            weeklyApplications = 15
        )

        // Mock settings
        appSettings[mockUserId] = AppSettings(
            userId = mockUserId,
            autoApplyEnabled = true,
            aiTailoringEnabled = true,
            dailyApplicationLimit = 15,
            pushNotifications = true,
            emailNotifications = true
        )
    }

    override suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        return try {
            userProfiles[profile.userId] = profile
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getUserProfile(userId: String): Flow<UserProfile?> {
        return flow {
            emit(userProfiles[userId])
        }
    }

    override suspend fun updateUserProfile(profile: UserProfile): Result<Unit> {
        return saveUserProfile(profile)
    }

    override suspend fun saveJobPreferences(preferences: JobPreferences): Result<Unit> {
        return try {
            jobPreferences[preferences.userId] = preferences
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getJobPreferences(userId: String): Flow<JobPreferences?> {
        return flow {
            emit(jobPreferences[userId])
        }
    }

    override suspend fun updateJobPreferences(preferences: JobPreferences): Result<Unit> {
        return saveJobPreferences(preferences)
    }

    override fun getJobMatches(userId: String): Flow<List<JobMatch>> {
        return _jobMatches
    }

    override suspend fun refreshJobMatches(userId: String): Result<Int> {
        return try {
            delay(1000) // Simulate API call
            val newMatches = getMockJobMatches().take(3) // Simulate 3 new matches
            _jobMatches.update { currentMatches ->
                // Avoid duplicates in real implementation
                currentMatches + newMatches
            }
            Result.success(newMatches.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveJobMatch(jobMatch: JobMatch): Result<Unit> {
        return try {
            savedJobMatches[jobMatch.id] = jobMatch
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun removeSavedJob(jobId: String): Result<Unit> {
        return try {
            savedJobMatches.remove(jobId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun applyToJob(jobId: String, autoApply: Boolean): Result<Application> {
        return try {
            delay(500) // Simulate API call

            val jobMatch = _jobMatches.value.find { it.id == jobId }
                ?: return Result.failure(IllegalArgumentException("Job not found"))

            val application = Application(
                id = "app_${UUID.randomUUID()}",
                jobId = jobId,
                jobTitle = jobMatch.title,
                company = jobMatch.company,
                appliedDate = System.currentTimeMillis(),
                status = ApplicationStatus.APPLIED,
                statusUpdated = System.currentTimeMillis(),
                isAutoApplied = autoApply,
                matchScore = jobMatch.matchScore
            )

            applications[application.id] = application

            // Update dashboard stats
            _dashboardStats.update { stats ->
                stats.copy(
                    totalApplications = stats.totalApplications + 1,
                    dailyApplications = stats.dailyApplications + 1,
                    weeklyApplications = stats.weeklyApplications + 1
                )
            }

            Result.success(application)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getApplications(userId: String): Flow<List<Application>> {
        return flow {
            emit(applications.values.toList())
        }
    }

    override fun getRecentApplications(userId: String, limit: Int): Flow<List<Application>> {
        return flow {
            emit(applications.values.sortedByDescending { it.appliedDate }.take(limit))
        }
    }

    override suspend fun updateApplicationStatus(
        applicationId: String,
        status: ApplicationStatus
    ): Result<Unit> {
        return try {
            val application = applications[applicationId]
                ?: return Result.failure(IllegalArgumentException("Application not found"))

            applications[applicationId] = application.copy(
                status = status,
                statusUpdated = System.currentTimeMillis()
            )

            // Update dashboard stats
            if (status == ApplicationStatus.INTERVIEW_SCHEDULED) {
                _dashboardStats.update { stats ->
                    stats.copy(interviewInvites = stats.interviewInvites + 1)
                }
            } else if (status == ApplicationStatus.OFFER_RECEIVED) {
                _dashboardStats.update { stats ->
                    stats.copy(offersReceived = stats.offersReceived + 1)
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getDashboardStats(userId: String): Flow<DashboardStats> {
        return _dashboardStats
    }

    override suspend fun startAutoApplySession(userId: String): Result<AutoApplySession> {
        return try {
            delay(1000) // Simulate processing

            val session = AutoApplySession(
                id = "session_${UUID.randomUUID()}",
                userId = userId,
                startTime = System.currentTimeMillis()
            )

            _autoApplyStatus.value = true

            // Simulate auto-applying to jobs
            val jobMatches = _jobMatches.value.filter { it.canQuickApply }
            var applicationsSent = 0

            for (job in jobMatches.take(5)) { // Limit to 5 for simulation
                delay(2000) // Simulate processing time per job
                applyToJob(job.id, autoApply = true)
                applicationsSent++
            }

            Result.success(session.copy(applicationsSent = applicationsSent))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun stopAutoApplySession(sessionId: String): Result<Unit> {
        return try {
            _autoApplyStatus.value = false
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getAutoApplyStatus(userId: String): Flow<Boolean> {
        return _autoApplyStatus
    }

    override suspend fun updateSettings(settings: AppSettings): Result<Unit> {
        return try {
            appSettings[settings.userId] = settings
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getSettings(userId: String): Flow<AppSettings?> {
        return flow {
            emit(appSettings[userId])
        }
    }

    private fun getMockJobMatches(): List<JobMatch> {
        return listOf(
            JobMatch(
                id = "job_1",
                title = "Senior Android Developer",
                company = "TechCorp Inc.",
                location = "Remote",
                type = JobType.FULL_TIME,
                salaryRange = SalaryRange(120000, 160000, "USD"),
                matchScore = 95,
                matchingSkills = listOf("Kotlin", "Jetpack Compose", "Android SDK", "Retrofit"),
                canQuickApply = true,
                postedDate = System.currentTimeMillis() - 172800000 // 2 days ago
            ),
            JobMatch(
                id = "job_2",
                title = "Mobile App Developer",
                company = "StartUpXYZ",
                location = "New York, NY",
                type = JobType.FULL_TIME,
                salaryRange = SalaryRange(100000, 140000, "USD"),
                matchScore = 85,
                matchingSkills = listOf("Kotlin", "Firebase", "MVVM", "CI/CD"),
                canQuickApply = true,
                postedDate = System.currentTimeMillis() - 86400000 // 1 day ago
            ),
            JobMatch(
                id = "job_3",
                title = "Kotlin Engineer",
                company = "RemoteFirst Co.",
                location = "Remote",
                type = JobType.CONTRACT,
                salaryRange = SalaryRange(70, 90, "USD"),
                matchScore = 78,
                matchingSkills = listOf("Kotlin", "Coroutines", "Ktor", "Microservices"),
                canQuickApply = false,
                postedDate = System.currentTimeMillis() - 259200000 // 3 days ago
            )
        )
    }
}*/
