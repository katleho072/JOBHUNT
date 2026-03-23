package com.example.jobhunt.data.api

import com.example.jobhunt.data_models.Application
import com.example.jobhunt.data_models.ApplicationStatsResponse
import com.example.jobhunt.data_models.ApplicationStatus
import com.example.jobhunt.data_models.DashboardStats
import com.example.jobhunt.data_models.Education
import com.example.jobhunt.data_models.JobApplicationResponse
import com.example.jobhunt.data_models.JobMatch
import com.example.jobhunt.data_models.JobMatchPreviewResponse
import com.example.jobhunt.data_models.JobMatchResponse
import com.example.jobhunt.data_models.JobType
import com.example.jobhunt.data_models.SalaryRange
import com.example.jobhunt.data_models.UserProfile
import com.example.jobhunt.data_models.UserProfileResponse
import com.example.jobhunt.data_models.WorkExperience


object ConverterUtils {

    fun convertToAppUserProfile(backendProfile: UserProfileResponse): UserProfile {
        return UserProfile(
            userId = backendProfile.id.toString(),
            fullName = backendProfile.full_name,
            email = backendProfile.email,
            phone = backendProfile.phone,
            resumeText = backendProfile.resume_text ?: "",
            skills = backendProfile.skills ?: emptyList(),
            experience = backendProfile.experience?.map { exp ->
                WorkExperience(
                    title = exp.title,
                    company = exp.company,
                    startDate = exp.start_date,
                    endDate = exp.end_date,
                    description = exp.description,
                    skillsUsed = emptyList() // Add if your backend provides this
                )
            } ?: emptyList(),
            education = backendProfile.education?.map { edu ->
                Education(
                    degree = edu.degree,
                    institution = edu.institution,
                    graduationYear = edu.graduation_year
                )
            } ?: emptyList()
        )
    }

    fun convertToAppJobMatches(backendMatches: List<JobMatchResponse>): List<JobMatch> {
        return backendMatches.map { backendMatch ->
            JobMatch(
                id = backendMatch.id.toString(),
                backendId = backendMatch.id.toString(),
                title = backendMatch.title,
                company = backendMatch.company,
                location = backendMatch.location,
                type = try {
                    JobType.valueOf(backendMatch.job_type.uppercase())
                } catch (e: IllegalArgumentException) {
                    JobType.FULL_TIME // Default
                },
                salaryRange = SalaryRange(
                    min = backendMatch.min_salary ?: 0,
                    max = backendMatch.max_salary ?: 0,
                    currency = "R"
                ),
                matchScore = backendMatch.match_score,
                matchingSkills = backendMatch.matching_skills ?: emptyList(),
                canQuickApply = backendMatch.can_quick_apply ?: false,
                postedDate = backendMatch.posted_date?.let { parseDate(it) } ?: System.currentTimeMillis()
            )
        }
    }

    fun convertToAppJobMatchesFromPreview(backendMatches: List<JobMatchPreviewResponse>): List<JobMatch> {
        return backendMatches.map { preview ->
            JobMatch(
                id = preview.job_id.toString(),
                backendId = preview.job_id.toString(),
                title = preview.title,
                company = preview.company,
                location = "", // Not in preview
                type = JobType.FULL_TIME, // Default
                salaryRange = SalaryRange(0, 0, "USD"), // Default
                matchScore = preview.match_score,
                matchingSkills = preview.reasons,
                canQuickApply = false, // Default
                postedDate = System.currentTimeMillis()
            )
        }
    }

    fun convertToAppApplication(backendApp: JobApplicationResponse): Application {
        return Application(
            id = backendApp.id.toString(),
            jobId = backendApp.job_id.toString(),
            jobTitle = backendApp.job_title,
            company = backendApp.company,
            appliedDate = backendApp.applied_date,
            status = try {
                ApplicationStatus.valueOf(backendApp.status.uppercase())
            } catch (e: IllegalArgumentException) {
                ApplicationStatus.APPLIED
            },
            statusUpdated = backendApp.updated_at,
            isAutoApplied = backendApp.is_auto_applied ?: false,
            matchScore = backendApp.match_score
        )
    }

    private fun parseDate(dateString: String): Long {
        return try {
            // Implement date parsing based on your backend format
            // Example for ISO format:
            // java.time.Instant.parse(dateString).toEpochMilli()
            System.currentTimeMillis()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }

    fun convertToDashboardStats(
        applications: List<Application>,
        backendStats: ApplicationStatsResponse
    ): DashboardStats {
        return DashboardStats(
            totalApplications = backendStats.total,
            pendingApplications = calculatePending(applications),
            interviewInvites = backendStats.by_status["interview"] ?: 0,
            offersReceived = backendStats.by_status["offer"] ?: 0,
            rejectionRate = if (backendStats.total > 0) {
                (backendStats.by_status["rejected"] ?: 0).toDouble() / backendStats.total * 100
            } else 0.0,
            averageMatchScore = applications.map { it.matchScore }.average().takeIf { !it.isNaN() } ?: 0.0,
            dailyApplications = calculateDailyApplications(applications),
            weeklyApplications = calculateWeeklyApplications(applications)
        )
    }

    private fun calculatePending(applications: List<Application>): Int {
        return applications.count { app ->
            app.status == ApplicationStatus.APPLIED ||
                    app.status == ApplicationStatus.UNDER_REVIEW ||
                    app.status == ApplicationStatus.INTERVIEW_SCHEDULED
        }
    }

    private fun calculateDailyApplications(applications: List<Application>): Int {
        val today = System.currentTimeMillis()
        val oneDayAgo = today - 24 * 60 * 60 * 1000
        return applications.count { it.appliedDate >= oneDayAgo }
    }

    private fun calculateWeeklyApplications(applications: List<Application>): Int {
        val today = System.currentTimeMillis()
        val oneWeekAgo = today - 7 * 24 * 60 * 60 * 1000
        return applications.count { it.appliedDate >= oneWeekAgo }
    }
}
