package de.contentpass.lib

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeviceUserAgentInterceptorTests {
    private fun sentRequest(userAgent: String?): Request {
        val sent = slot<Request>()
        val chain = mockk<Interceptor.Chain>()
        every { chain.request() } returns Request.Builder().url("https://example.com/stats").build()
        every { chain.proceed(capture(sent)) } returns mockk()

        DeviceUserAgentInterceptor(userAgent).intercept(chain)

        return sent.captured
    }

    @Test
    fun sendsTheDeviceUserAgent() {
        val deviceUserAgent = "Dalvik/2.1.0 (Linux; U; Android 14; Pixel 8 Build/AP2A.240805.005)"

        assertEquals(deviceUserAgent, sentRequest(deviceUserAgent).header("User-Agent"))
    }

    @Test
    fun leavesTheUserAgentToOkHttpWithoutADeviceUserAgent() {
        assertNull(sentRequest(null).header("User-Agent"))
        assertNull(sentRequest("").header("User-Agent"))
    }
}
