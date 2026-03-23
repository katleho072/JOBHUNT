package com.example.jobhunt.data_models
import kotlinx.serialization.Serializable
import com.example.jobhunt.data_models.AppSettings
@Serializable
data class JobPosting(
    val id: Int? = null,
    val title: String,
    val company: String,
    val location: String,
    val description: String,
    val requirements: List<String> = emptyList(),
    val salary_min: Int? = null,
    val salary_max: Int? = null,
    val currency: String = "USD",
    val job_type: String = "full_time", // full_time, part_time, contract, internship
    val remote_option: String = "onsite", // remote, hybrid, onsite
    val apply_url: String? = null,
    val source: String = "manual", // linkedin, indeed, glassdoor, manual
    val posted_date: String? = null, // ISO date string
    val is_active: Boolean = true,
    val created_at: String? = null, // ISO date string
    val updated_at: String? = null // ISO date string
) {
    // Helper properties
    val salaryDisplay: String
        get() = when {
            salary_min != null && salary_max != null -> "$currency $salary_min - $salary_max"
            salary_min != null -> "$currency $salary_min+"
            salary_max != null -> "Up to $currency $salary_max"
            else -> "Not specified"
        }

    val jobTypeDisplay: String
        get() = when (job_type) {
            "full_time" -> "Full-time"
            "part_time" -> "Part-time"
            "contract" -> "Contract"
            "internship" -> "Internship"
            else -> job_type.replace("_", " ").replaceFirstChar { it.uppercase() }
        }

    val remoteOptionDisplay: String
        get() = when (remote_option) {
            "remote" -> "Remote"
            "hybrid" -> "Hybrid"
            "onsite" -> "On-site"
            else -> remote_option.replaceFirstChar { it.uppercase() }
        }

    val isRemote: Boolean
        get() = remote_option == "remote"

    val isHybrid: Boolean
        get() = remote_option == "hybrid"

    val isQuickApply: Boolean
        get() = apply_url?.let { url ->
            url.contains("easyapply", ignoreCase = true) ||
                    url.contains("quickapply", ignoreCase = true) ||
                    url.contains("linkedin.com/easyapply", ignoreCase = true) ||
                    url.contains("indeed.com/apply", ignoreCase = true)
        } ?: false

    val postedDateFormatted: String
        get() = posted_date?.let {
            try {
                val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault())
                val date = inputFormat.parse(it)
                val outputFormat = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
                outputFormat.format(date)
            } catch (e: Exception) {
                it
            }
        } ?: "Recently"

    val daysAgo: Int
        get() = posted_date?.let {
            try {
                val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault())
                val postedDate = inputFormat.parse(it)
                val now = java.util.Date()
                val diff = now.time - postedDate.time
                (diff / (1000 * 60 * 60 * 24)).toInt()
            } catch (e: Exception) {
                null
            }
        } ?: 0

    val isNew: Boolean
        get() = daysAgo < 7 // Less than a week old
}

@Serializable
data class User(
    val id: Int? = null,
    val email: String,
    val full_name: String? = null,
    val phone: String? = null,
    val is_active: Boolean = true,
    val created_at: String? = null, // ISO date string
    val updated_at: String? = null  // ISO date string
)

@Serializable
data class UserResponse(
    val id: Int,
    val email: String,
    val full_name: String? = null,
    val phone: String? = null,
    val is_active: Boolean = true,
    val created_at: String,
    val updated_at: String? = null
)

@Serializable
data class LoginResponse(
    val access_token: String,
    val token_type: String,
    val user_id: Int
)

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val full_name: String,
    val phone: String? = null
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class TokenResponse(
    val access_token: String,
    val token_type: String,
    val user_id: Int,
    val expires_in: Int? = null
)

// For JWT token storage
@Serializable
data class AuthToken(
    val accessToken: String,
    val refreshToken: String? = null,
    val expiresAt: Long? = null
) {
    val isExpired: Boolean
        get() = expiresAt?.let { System.currentTimeMillis() > it } ?: false

    val isValid: Boolean
        get() = accessToken.isNotBlank() && !isExpired
}

// Current user session
@Serializable
data class UserSession(
    val user: User,
    val token: AuthToken,
    val profile: UserProfile? = null,
    val preferences: JobPreferences? = null
)

@Serializable
data class ApplicationStats(
    val total: Int = 0,
    val by_status: Map<String, Int> = emptyMap(),
    val auto_applied: Int = 0,
    val manual_applied: Int = 0
) {
    // Helper properties
    val pendingCount: Int
        get() = by_status.getOrDefault("applied", 0) +
                by_status.getOrDefault("under_review", 0)

    val interviewCount: Int
        get() = by_status.getOrDefault("interview", 0)

    val offerCount: Int
        get() = by_status.getOrDefault("offer", 0)

    val rejectionCount: Int
        get() = by_status.getOrDefault("rejected", 0)

    val successRate: Float
        get() = if (total > 0) {
            (interviewCount + offerCount).toFloat() / total * 100
        } else 0f
}
@Serializable
data class JobApplication(
    val id: Int? = null,
    val user_id: Int,
    val job_id: Int,
    val application_status: String = "applied", // applied, under_review, interview, rejected, offer
    val is_auto_applied: Boolean = false,
    val applied_date: String, // ISO date string from backend
    val status_updated: String, // ISO date string from backend
    val notes: String? = null,
    val created_at: String? = null, // ISO date string
    val updated_at: String? = null, // ISO date string
    // Enriched fields (not from database, added in API response)
    val job_title: String? = null,
    val company: String? = null,
    val location: String? = null
) {
    // Helper properties
    val statusDisplay: String
        get() = application_status.replace("_", " ").replaceFirstChar { it.uppercase() }

    val isPending: Boolean
        get() = application_status in listOf("applied", "under_review")

    val isActive: Boolean
        get() = application_status in listOf("applied", "under_review", "interview")

    val isRejected: Boolean
        get() = application_status == "rejected"

    val hasOffer: Boolean
        get() = application_status == "offer"

    val statusColor: Long
        get() = when (application_status) {
            "applied" -> 0xFF2196F3 // Blue
            "under_review" -> 0xFFFF9800 // Orange
            "interview" -> 0xFF4CAF50 // Green
            "offer" -> 0xFF4CAF50 // Green
            "rejected" -> 0xFFF44336 // Red
            else -> 0xFF9E9E9E // Gray
        }
}

// Extension for date formatting
fun JobApplication.getAppliedDateFormatted(): String {
    return try {
        // Parse ISO date and format nicely
        val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault())
        val date = inputFormat.parse(applied_date)
        val outputFormat = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
        outputFormat.format(date)
    } catch (e: Exception) {
        applied_date // Return original if parsing fails
    }
}

fun JobApplication.getDaysAgo(): String {
    return try {
        val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault())
        val appliedDate = inputFormat.parse(applied_date)
        val now = java.util.Date()
        val diff = now.time - appliedDate.time
        val days = (diff / (1000 * 60 * 60 * 24)).toInt()

        when {
            days == 0 -> "Today"
            days == 1 -> "Yesterday"
            days < 7 -> "$days days ago"
            days < 30 -> "${days / 7} weeks ago"
            else -> "${days / 30} months ago"
        }
    } catch (e: Exception) {
        "Recently"
    }
}


@Serializable
data class ApiResponse<T>(
   // val success: Boolean,
    val status: String,  // "success", "error"
    val message: String? = null,
    val data: T? = null,
    val code: Int = 200
) {
    val isSuccess: Boolean get() = status == "success"

    companion object {
        fun <T> success(data: T, message: String? = null): ApiResponse<T> {
            return ApiResponse("success", message, data, 200)
        }

        fun <T> error(message: String, code: Int = 400): ApiResponse<T> {
            return ApiResponse("error", message, null, code)
        }

        fun <T> fromThrowable(throwable: Throwable): ApiResponse<T> {
            return error(throwable.message ?: "Unknown error", 500)
        }
    }
}
/*
@Serializable
data class UserProfile(
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String? = "",
    val resumeText: String = "",
    val resumeUri: String? = null,
    val skills: List<String> = emptyList(),
    val experience: List<WorkExperience> = emptyList(),
    val education: List<Education> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdated: Long = System.currentTimeMillis()
)
*/

@Serializable
data class WorkExperience(
    val id: String = "",
    val title: String,
    val company: String,
    val location: String = "",
    val startDate: String,
    val endDate: String? = null,
    val description: String?,
    val isCurrent: Boolean = false,
    val skillsUsed: List<String> = emptyList()
)

@Serializable
data class Education(
    val id: String = "",
    val degree: String,
    val institution: String,
    val fieldOfStudy: String = "",
    val graduationYear: String,
    val gpa: String? = null
)



@Serializable
data class JobPreferences(
    val userId: String = "",
    val desiredTitles: List<String> = emptyList(),
    val locations: List<String> = emptyList(),
    val salaryRange: SalaryRange? = null,
    val jobTypes: List<JobType> = emptyList(),
    val remoteOptions: List<RemoteOption> = emptyList(),
    val industries: List<String> = emptyList(),
    val skillsToHighlight: List<String> = emptyList(),
    val experienceLevel: ExperienceLevel? = null,
    val companySizes: List<CompanySize> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val lastUpdated: Long = System.currentTimeMillis()
)

@Serializable
data class SalaryRange(
    val min: Int,
    val max: Int,
    val currency: String = "USD",
    val isNegotiable: Boolean = true
)

enum class JobType {
    FULL_TIME,
    PART_TIME,
    CONTRACT,
    INTERNSHIP,
    TEMPORARY
}

enum class RemoteOption {
    REMOTE,
    HYBRID,
    ON_SITE,
    FLEXIBLE
}

enum class ExperienceLevel {
    ENTRY,
    MID,
    SENIOR,
    LEAD,
    EXECUTIVE
}

enum class CompanySize {
    STARTUP,
    SMALL,
    MEDIUM,
    LARGE,
    ENTERPRISE
}


@Serializable
data class JobMatch(
    val backendId: String? = null, // For API calls that need the original ID
    val id: String,
    val title: String,
    val company: String,
    val companyLogo: String? = null,
    val location: String,
    val type: JobType,
    val salaryRange: SalaryRange? = null,
    val matchScore: Int,
    val matchingSkills: List<String>,
    val description: String = "",
    val requirements: List<String> = emptyList(),
    val benefits: List<String> = emptyList(),
    val postedDate: Long,
    val isHighlighted: Boolean = false,
    val applyDeadline: Long? = null,
    val applicationStatus: ApplicationStatus = ApplicationStatus.NOT_APPLIED,
    val isSaved: Boolean = false,
    val canQuickApply: Boolean = false,
    val applyUrl: String? = null,
    val source: JobSource = JobSource.UNKNOWN
)

enum class ApplicationStatus {
    NOT_APPLIED,
    APPLIED,
    UNDER_REVIEW,
    INTERVIEW_SCHEDULED,
    OFFER_RECEIVED,
    REJECTED,
    WITHDRAWN
}

enum class JobSource {
    LINKEDIN,
    INDEED,
    GLASSDOOR,
    COMPANY_SITE,
    UNKNOWN
}


@Serializable
data class DashboardStats(
    val totalApplications: Int = 0,
    val pendingApplications: Int = 0,
    val interviewInvites: Int = 0,
    val offersReceived: Int = 0,
    val rejectionRate: Double = 0.0,
    val averageMatchScore: Double = 0.0,
    val dailyApplications: Int = 0,
    val weeklyApplications: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)


@Serializable
data class Application(
    val id: String,
    val jobId: String,
    val jobTitle: String,
    val company: String,
    val appliedDate: Long,
    val status: ApplicationStatus,
    val statusUpdated: Long,
    val nextStep: String? = null,
    val nextStepDate: Long? = null,
    val isAutoApplied: Boolean = false,
    val notes: String = "",
    val matchScore: Int = 0
)

// Backend response models (should match your backend)
data class UserProfileResponse(
    val id: Int,
    val email: String,
    val full_name: String,
    val phone: String? = null,
    val resume_text: String? = null,
    val skills: List<String>? = null,
    val experience: List<WorkExperienceResponse>? = null,
    val education: List<EducationResponse>? = null
)

data class WorkExperienceResponse(
    val title: String,
    val company: String,
    val start_date: String,
    val end_date: String? = null,
    val description: String? = null
)

data class EducationResponse(
    val degree: String,
    val institution: String,
    val graduation_year: String
)

data class JobMatchResponse(
    val id: Int,
    val title: String,
    val company: String,
    val location: String,
    val job_type: String,
    val min_salary: Int? = null,
    val max_salary: Int? = null,
    val match_score: Int,
    val matching_skills: List<String>? = null,
    val can_quick_apply: Boolean? = null,
    val posted_date: String? = null
)

data class JobApplicationResponse(
    val id: Int,
    val job_id: Int,
    val job_title: String,
    val company: String,
    val applied_date: Long, // Or String if it's ISO format
    val status: String,
    val updated_at: Long, // Or String if it's ISO format
    val is_auto_applied: Boolean? = null,
    val match_score: Int
)

data class ApplicationStatsResponse(
    val total: Int,
    val by_status: Map<String, Int>,
    val auto_applied: Int,
    val manual_applied: Int
)

data class FindMatchesResponse(
    val matches_found: Int,
    val total_checked: Int,
    val matches: List<JobMatchPreviewResponse>
)

data class JobMatchPreviewResponse(
    val job_id: Int,
    val title: String,
    val company: String,
    val match_score: Int,
    val reasons: List<String>
)



// Add to your data classes if missing
/*
data class AppSettings(
    val userId: String,
    val autoApplyEnabled: Boolean,
    val aiTailoringEnabled: Boolean,
    val dailyApplicationLimit: Int,
    val pushNotifications: Boolean,
    val emailNotifications: Boolean
)
*/



// If you need to convert between String and Enum:
fun String.toJobType(): JobType? {
    return when (this.lowercase()) {
        "full-time", "fulltime" -> JobType.FULL_TIME
        "part-time", "parttime" -> JobType.PART_TIME
        "contract" -> JobType.CONTRACT
        "internship" -> JobType.INTERNSHIP
        else -> null
    }
}

fun String.toRemoteOption(): RemoteOption? {
    return when (this.lowercase()) {
        "remote", "anywhere" -> RemoteOption.REMOTE
        "hybrid" -> RemoteOption.HYBRID
        "on-site", "onsite", "office" -> RemoteOption.ON_SITE
        else -> null
    }
}

// Updated UserProfile with more fields
@Serializable
data class UserProfile(
    val userId: String,
    val fullName: String,
    val email: String,
    val phone: String? = null,
    val resumeText: String = "",
    val skills: List<String> = emptyList(),
    val experience: List<WorkExperience> = emptyList(),
    val education: List<Education> = emptyList(),
    val linkedInUrl: String? = null,
    val githubUrl: String? = null,
    val portfolioUrl: String? = null,
    val summary: String? = null
)


// If you want to add the missing fields later:
@Serializable
data class AppSettings(
    val userId: String = "",
    val autoApplyEnabled: Boolean = false,
    val aiTailoringEnabled: Boolean = true,
    val dailyApplicationLimit: Int = 10,
    val pushNotifications: Boolean = true,
    val emailNotifications: Boolean = true,
    val darkMode: Boolean = false,
    val dataSaver: Boolean = false,

    // Add these if you want them:
    //will change just now
    //val syncOverWifiOnly: Boolean = true,
    //val showMatchScores: Boolean = true,
   // val autoSaveJobs: Boolean = false,
   // val notificationSound: Boolean = true,
   // val vibration: Boolean = true,
   // val analyticsEnabled: Boolean = true,
   // val crashReportsEnabled: Boolean = true
)

@Serializable
data class AutoApplySession(
    val id: String,
    val userId: String,
    val startTime: Long,
    val endTime: Long? = null,
    val applicationsSent: Int = 0,
    val status: AutoApplyStatus = AutoApplyStatus.RUNNING
)

enum class AutoApplyStatus {
    RUNNING,
    PAUSED,
    COMPLETED,
    FAILED
}

/*
// WorkExperience data class
@Serializable
data class WorkExperience(
    val title: String,
    val company: String,
    val startDate: String, // Format: "YYYY-MM" or "YYYY-MM-DD"
    val endDate: String? = null, // null for current position
    val description: String? = null,
    val skillsUsed: List<String> = emptyList(),
    val location: String? = null
)

// Education data class
@Serializable
data class Education(
    val degree: String,
    val institution: String,
    val graduationYear: String, // Format: "YYYY"
    val fieldOfStudy: String? = null,
    val gpa: String? = null,
    val honors: List<String> = emptyList()
)
*/




// Update your DashboardStats to include daily/weekly applications
/*
data class DashboardStats(
    val totalApplications: Int = 0,
    val pendingApplications: Int = 0,
    val interviewInvites: Int = 0,
    val offersReceived: Int = 0,
    val rejectionRate: Double = 0.0,
    val averageMatchScore: Double = 0.0,
    val dailyApplications: Int = 0,
    val weeklyApplications: Int = 0
)*/
