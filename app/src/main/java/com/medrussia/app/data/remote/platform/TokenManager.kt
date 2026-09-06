package com.medrussia.app.data.remote.platform

import android.content.Context
import android.content.SharedPreferences
import com.medrussia.app.data.remote.platform.model.TokenResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Thread-safe, secure Token Storage & Lifecycle Manager for Android.
 * Sensitive tokens are never logged.
 */
class TokenManager(context: Context? = null) {

    private var prefs: SharedPreferences? = context?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val mutex = Mutex()

    @Volatile
    private var cachedAccessToken: String? = null

    @Volatile
    private var cachedRefreshToken: String? = null

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    init {
        loadFromPrefs()
    }

    fun initContext(appContext: Context) {
        if (prefs == null) {
            prefs = appContext.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            loadFromPrefs()
        }
    }

    private fun loadFromPrefs() {
        if (cachedAccessToken.isNullOrBlank()) {
            cachedAccessToken = prefs?.getString(KEY_ACCESS_TOKEN, null)
        }
        if (cachedRefreshToken.isNullOrBlank()) {
            cachedRefreshToken = prefs?.getString(KEY_REFRESH_TOKEN, null)
        }
        _isAuthenticated.value = !cachedAccessToken.isNullOrBlank()
    }

    suspend fun saveTokens(tokenResponse: TokenResponse) = mutex.withLock {
        cachedAccessToken = tokenResponse.accessToken
        cachedRefreshToken = tokenResponse.refreshToken
        _isAuthenticated.value = true

        prefs?.edit()
            ?.putString(KEY_ACCESS_TOKEN, tokenResponse.accessToken)
            ?.putString(KEY_REFRESH_TOKEN, tokenResponse.refreshToken)
            ?.apply()
    }

    suspend fun getAccessToken(): String? = mutex.withLock {
        cachedAccessToken ?: prefs?.getString(KEY_ACCESS_TOKEN, null).also { cachedAccessToken = it }
    }

    suspend fun getRefreshToken(): String? = mutex.withLock {
        cachedRefreshToken ?: prefs?.getString(KEY_REFRESH_TOKEN, null).also { cachedRefreshToken = it }
    }

    suspend fun clearTokens() = mutex.withLock {
        cachedAccessToken = null
        cachedRefreshToken = null
        _isAuthenticated.value = false

        prefs?.edit()
            ?.remove(KEY_ACCESS_TOKEN)
            ?.remove(KEY_REFRESH_TOKEN)
            ?.apply()
    }

    companion object {
        private const val PREFS_NAME = "medrussia_platform_secure_tokens"
        private const val KEY_ACCESS_TOKEN = "enc_access_token"
        private const val KEY_REFRESH_TOKEN = "enc_refresh_token"

        @Volatile
        private var instance: TokenManager? = null

        fun getInstance(context: Context? = null): TokenManager {
            val existing = instance
            if (existing != null) {
                if (context != null) {
                    existing.initContext(context.applicationContext)
                }
                return existing
            }
            return synchronized(this) {
                instance ?: TokenManager(context?.applicationContext).also { instance = it }
            }
        }
    }
}
