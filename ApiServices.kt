package com.example.jobhunt.data
import com.example.jobhunt.data_models.ApiResponse
import com.example.jobhunt.data_models.JobApplication
import com.example.jobhunt.data_models.JobMatch
import com.example.jobhunt.data_models.JobPosting
import com.example.jobhunt.data_models.JobPreferences
import com.example.jobhunt.data_models.UserProfile
import com.example.jobhunt.data_models.UserResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface ApiService {

    companion object {
        const val BASE_URL = "http://10.0.2.2:8000/api/"
    }



    // ========== AUTHENTICATION ==========
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<UserResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<LoginResponse>

    @GET("auth/me")
    suspend fun getCurrentUser(@Header("Authorization") token: String): ApiResponse<UserResponse>

    // ========== PROFILES ==========
    @Multipart
    @POST("profiles/upload-resume")
    suspend fun uploadResume(
        @Part file: MultipartBody.Part,
        @Part("user_id") userId: RequestBody
    ): ApiResponse<ResumeUploadResponse>

    @POST("profiles/upload-resume-text")
    suspend fun uploadResumeText(@Body request: UploadResumeTextRequest): ApiResponse<ResumeUploadResponse>

    @GET("profiles/{user_id}")
    suspend fun getProfile(@Path("user_id") userId: Int): ApiResponse<UserProfile>

    @POST("profiles/preferences")
    suspend fun savePreferences(@Body preferences: JobPreferences): ApiResponse<JobPreferences>

    // ========== JOBS ==========
    @GET("jobs/search")
    suspend fun searchJobs(
        @Query("query") query: String? = null,
        @Query("location") location: String? = null,
        @Query("job_type") jobType: String? = null,
        @Query("remote_option") remoteOption: String? = null,
        @Query("min_salary") minSalary: Int? = null,
        @Query("max_salary") maxSalary: Int? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): ApiResponse<JobSearchResponse>

    @GET("jobs/matches/{user_id}")
    suspend fun getJobMatches(
        @Path("user_id") userId: Int,
        @Query("min_score") minScore: Int = 70,
        @Query("applied_only") appliedOnly: Boolean = false,
        @Query("limit") limit: Int = 50
    ): ApiResponse<List<JobMatch>>

    @POST("jobs/find-matches/{user_id}")
    suspend fun findNewMatches(
        @Path("user_id") userId: Int,
        @Query("max_matches") maxMatches: Int = 20
    ): ApiResponse<FindMatchesResponse>

    @POST("jobs/apply/{match_id}")
    suspend fun applyToJob(
        @Path("match_id") matchId: Int,
        @Query("auto_apply") autoApply: Boolean = false,
        @Query("notes") notes: String? = null
    ): ApiResponse<JobApplication>

    @POST("jobs/auto-apply/{user_id}")
    suspend fun autoApplyJobs(
        @Path("user_id") userId: Int,
        @Query("max_applications") maxApplications: Int = 10
    ): ApiResponse<AutoApplyResponse>

    // ========== APPLICATIONS ==========
    @GET("applications/user/{user_id}")
    suspend fun getUserApplications(
        @Path("user_id") userId: Int,
        @Query("status") status: String? = null,
        @Query("limit") limit: Int = 50
    ): ApiResponse<List<JobApplication>>

    @GET("applications/stats/{user_id}")
    suspend fun getApplicationStats(@Path("user_id") userId: Int): ApiResponse<ApplicationStats>

    @GET("applications/recent/{user_id}")
    suspend fun getRecentApplications(
        @Path("user_id") userId: Int,
        @Query("days") days: Int = 30
    ): ApiResponse<List<JobApplication>>

    @PUT("applications/{application_id}/status")
    suspend fun updateApplicationStatus(
        @Path("application_id") applicationId: Int,
        @Body request: UpdateStatusRequest
    ): ApiResponse<JobApplication>

    // ========== HEALTH & TEST ==========
    @GET("health")
    suspend fun healthCheck(): ApiResponse<HealthResponse>

    @POST("test-data")
    suspend fun createTestData(): ApiResponse<TestDataResponse>

    @DELETE("test-data")
    suspend fun deleteTestData(): ApiResponse<Map<String, String>>
}

// Supporting data classes
data class RegisterRequest(
    val email: String,
    val password: String,
    val full_name: String,
    val phone: String? = null
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val access_token: String,
    val token_type: String,
    val user_id: Int
)

data class UploadResumeTextRequest(
    val user_id: Int,
    val resume_text: String
)

data class ResumeUploadResponse(
    val analysis: Map<String, Any>,
    val user_id: Int
)

data class JobSearchResponse(
    val total: Int,
    val page: Int,
    val limit: Int,
    val total_pages: Int,
    val jobs: List<JobPosting>
)

data class FindMatchesResponse(
    val matches_found: Int,
    val total_checked: Int,
    val matches: List<JobMatchPreview>
)

data class JobMatchPreview(
    val job_id: Int,
    val title: String,
    val company: String,
    val match_score: Int,
    val reasons: List<String>
)

data class AutoApplyResponse(
    val applications_sent: Int,
    val message: String,
    val applications: List<AppliedJob>
)

data class AppliedJob(
    val job_id: Int,
    val match_id: Int,
    val match_score: Int
)

data class ApplicationStats(
    val total: Int,
    val by_status: Map<String, Int>,
    val auto_applied: Int,
    val manual_applied: Int
)

data class UpdateStatusRequest(
    val status: String,
    val notes: String? = null
)

// Health check response
data class HealthResponse(
    val status: String,
    val timestamp: String,
    val service: String,
    val version: String,
    val database: String
)

data class TestDataResponse(
    val user_id: Int,
    val jobs_created: Int,
    val matches_created: Int
)
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null,
    val error: String? = null
)