package com.example.jobhunt.data_models
import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey


class AuthManager(private val context: Context) {

    companion object {
        private const val PREFS_NAME = "job_hunter_auth_prefs"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_TOKEN_EXPIRY = "token_expiry"
    }

    private val prefs: SharedPreferences by lazy {
        try {
            // Use encrypted preferences for security
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (e: Exception) {
            // Fallback to regular preferences if encryption fails
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    // Token properties
    var accessToken: String?
        get() = prefs.getString(KEY_ACCESS_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_ACCESS_TOKEN, value).apply()

    var refreshToken: String?
        get() = prefs.getString(KEY_REFRESH_TOKEN, null)
        set(value) = prefs.edit().putString(KEY_REFRESH_TOKEN, value).apply()

    var userId: Int
        get() = prefs.getInt(KEY_USER_ID, -1)
        set(value) = prefs.edit().putInt(KEY_USER_ID, value).apply()

    var userEmail: String?
        get() = prefs.getString(KEY_USER_EMAIL, null)
        set(value) = prefs.edit().putString(KEY_USER_EMAIL, value).apply()

    var userName: String?
        get() = prefs.getString(KEY_USER_NAME, null)
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply()

    var tokenExpiry: Long
        get() = prefs.getLong(KEY_TOKEN_EXPIRY, 0)
        set(value) = prefs.edit().putLong(KEY_TOKEN_EXPIRY, value).apply()

    // Check if token is valid (not expired)
    val isTokenValid: Boolean
        get() = accessToken != null && tokenExpiry > System.currentTimeMillis()

    // Save login data after successful authentication
    fun saveLoginData(
        accessToken: String,
        refreshToken: String? = null,
        userId: Int,
        userEmail: String,
        userName: String? = null,
        tokenExpiryMinutes: Int = 60 // Default: 60 minutes
    ) {
        val expiryTime = System.currentTimeMillis() + (tokenExpiryMinutes * 60 * 1000)

        prefs.edit().apply {
            putString(KEY_ACCESS_TOKEN, accessToken)
            refreshToken?.let { putString(KEY_REFRESH_TOKEN, it) }
            putInt(KEY_USER_ID, userId)
            putString(KEY_USER_EMAIL, userEmail)
            userName?.let { putString(KEY_USER_NAME, it) }
            putBoolean(KEY_IS_LOGGED_IN, true)
            putLong(KEY_TOKEN_EXPIRY, expiryTime)
            apply()
        }
    }

    // Clear all auth data (logout)
    fun logout() {
        prefs.edit().clear().apply()
    }

    // Save user profile data
    fun saveUserProfile(
        fullName: String? = null,
        phone: String? = null,
        resumeUploaded: Boolean = false
    ) {
        prefs.edit().apply {
            fullName?.let { putString(KEY_USER_NAME, it) }
            // Add more profile fields as needed
            apply()
        }
    }

    // Check if user has completed setup
    val isSetupComplete: Boolean
        get() = isLoggedIn && userId != -1 && userEmail != null

    // Get auth header for API calls
    val authHeader: String?
        get() = accessToken?.let { "Bearer $it" }

    // Refresh token (placeholder - implement based on your backend)
    suspend fun refreshAccessToken(): Boolean {
        return try {
            // Implement token refresh logic here
            // Call your refresh token endpoint
            // Update accessToken and tokenExpiry
            true
        } catch (e: Exception) {
            false
        }
    }

    // Get user info as a map
    fun getUserInfo(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "email" to userEmail,
            "name" to userName,
            "isLoggedIn" to isLoggedIn,
            "tokenValid" to isTokenValid
        )
    }
}
