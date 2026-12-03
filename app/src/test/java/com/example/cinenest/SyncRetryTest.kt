package com.example.cinenest

import com.example.cinenest.data.sync.shouldRetry
import java.io.IOException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class SyncRetryTest {

    private fun httpError(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody(null)))

    @Test
    fun noInternet_isRetried() {
        assertTrue(shouldRetry(IOException(), attempt = 0))
    }

    @Test
    fun serverErrorAndRateLimit_areRetried() {
        assertTrue(shouldRetry(httpError(500), attempt = 0))
        assertTrue(shouldRetry(httpError(429), attempt = 1))
    }

    @Test
    fun wrongApiKey_isNotRetried() {
        assertFalse(shouldRetry(httpError(401), attempt = 0))
    }

    @Test
    fun thirdAttempt_isTheLast() {
        assertFalse(shouldRetry(IOException(), attempt = 2))
    }
}
