package com.example.jobhunt.repository

import com.example.jobhunt.data_models.Application
import com.example.jobhunt.data_models.ApplicationStatus
import com.example.jobhunt.data_models.DashboardStats
import com.example.jobhunt.data_models.JobMatch
import com.example.jobhunt.data_models.JobPreferences
import com.example.jobhunt.data_models.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

// BaseRepository.kt
abstract class BaseJobHunterRepository : JobHunterRepository {

    // Default implementations that return empty/placeholder values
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

    override fun getJobMatches(userId: String): Flow<List<JobMatch>> {
        return flow { emit(emptyList()) }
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

    override suspend fun applyToJob(jobId: String, autoApply: Boolean): Result<Application> {
        return Result.success(
            Application(
                id = "temp_$jobId",
                jobId = jobId,
                jobTitle = "Temp Job",
                company = "Temp Company",
                appliedDate = System.currentTimeMillis(),
                status = ApplicationStatus.APPLIED,
                statusUpdated = System.currentTimeMillis(),
                matchScore = 0
            )
        )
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

    override fun getDashboardStats(userId: String): Flow<DashboardStats> {
        return flow {
            emit(DashboardStats())
        }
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
