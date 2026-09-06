package com.medrussia.app.data.remote.platform

import com.medrussia.app.data.remote.platform.model.TokenResponse
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenManagerTest {

    @Test
    fun testTokenLifecycleInMemory() = runTest {
        val manager = TokenManager(null)

        assertNull(manager.getAccessToken())
        assertNull(manager.getRefreshToken())
        assertFalse(manager.isAuthenticated.value)

        val tokens = TokenResponse(
            accessToken = "access_jwt_123",
            refreshToken = "refresh_token_456",
            expiresInSeconds = 900
        )
        manager.saveTokens(tokens)

        assertEquals("access_jwt_123", manager.getAccessToken())
        assertEquals("refresh_token_456", manager.getRefreshToken())
        assertTrue(manager.isAuthenticated.value)

        manager.clearTokens()

        assertNull(manager.getAccessToken())
        assertNull(manager.getRefreshToken())
        assertFalse(manager.isAuthenticated.value)
    }
}
