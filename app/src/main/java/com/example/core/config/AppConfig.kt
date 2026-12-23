package com.example.core.config

import com.example.BuildConfig

data class AppConfig(
    val supabaseUrl: String,
    val supabaseAnonKey: String,
    val googleWebClientId: String = "",
) {
    val normalizedSupabaseUrl: String?
        get() {
            val trimmed = supabaseUrl.trim().trimEnd('/')
            if (trimmed.isEmpty()) return null
            if (trimmed.contains("your-project-ref", ignoreCase = true)) return null
            if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) return null
            return trimmed
        }

    val baseUrlWithSlash: String?
        get() = normalizedSupabaseUrl?.let { "$it/" }

    val hasSupabaseUrl: Boolean
        get() = normalizedSupabaseUrl != null

    val hasAnonKey: Boolean
        get() {
            val trimmed = supabaseAnonKey.trim()
            return trimmed.isNotEmpty() &&
                !trimmed.startsWith("your-supabase", ignoreCase = true)
        }

    val normalizedGoogleWebClientId: String?
        get() {
            val trimmed = googleWebClientId.trim()
            if (trimmed.isEmpty()) return null
            if (trimmed.startsWith("your-google-web-client-id", ignoreCase = true)) return null
            return trimmed
        }

    val hasGoogleWebClientId: Boolean
        get() = normalizedGoogleWebClientId != null

    val isConfigured: Boolean
        get() = hasSupabaseUrl && hasAnonKey

    companion object {
        fun fromBuildConfig(): AppConfig = AppConfig(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseAnonKey = BuildConfig.SUPABASE_ANON_KEY,
            googleWebClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID,
        )
    }
}
