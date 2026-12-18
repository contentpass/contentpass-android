package de.contentpass.lib

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response

/**
 * Sends the device user agent of Android (`http.agent`, for example
 * `Dalvik/2.1.0 (Linux; U; Android 14; Pixel 8 Build/AP2A.240805.005)`) with every request,
 * instead of OkHttp's default `okhttp/<version>`, which names no device.
 */
internal class DeviceUserAgentInterceptor(
    private val userAgent: String? = System.getProperty("http.agent"),
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (userAgent.isNullOrBlank()) {
            return chain.proceed(request)
        }

        return chain.proceed(request.newBuilder().header("User-Agent", userAgent).build())
    }
}

internal fun createHttpClient(): OkHttpClient = OkHttpClient.Builder()
    .addInterceptor(DeviceUserAgentInterceptor())
    .build()
