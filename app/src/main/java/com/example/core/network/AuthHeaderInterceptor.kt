package com.example.core.network

import com.example.core.config.AppConfig
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds Supabase apikey header and the signed-in user's JWT access token as Bearer.
 * Supports both legacy JWT anon keys (eyJ...) and new publishable keys (sb_publishable_...):
 * publishable keys are sent ONLY via the `apikey` header, never as `Authorization: Bearer`.
 */
class AuthHeaderInterceptor(
    private val config: AppConfig,
    private val accessTokenProvider: () -> String?,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        val isAuthRoute = path.contains("/auth/v1/")
        val anonKey = config.supabaseAnonKey.trim()
        val builder = request.newBuilder()
            .header("Accept", "application/json")

        if (anonKey.isNotEmpty()) {
            builder.header("apikey", anonKey)
        }

        val token = accessTokenProvider()?.trim()
        when {
            !token.isNullOrEmpty() -> builder.header("Authorization", "Bearer $token")
            isAuthRoute && anonKey.startsWith("eyJ") -> {
                builder.header("Authorization", "Bearer $anonKey")
            }
        }

        return chain.proceed(builder.build())
    }
}
