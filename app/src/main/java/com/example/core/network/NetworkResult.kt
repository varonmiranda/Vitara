package com.example.core.network

import com.example.domain.model.SettingsFocusField

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()

    data class NotConfigured(
        val message: String = "Set SUPABASE_URL and SUPABASE_ANON_KEY in AI Studio Secrets.",
    ) : ApiResult<Nothing>()

    data class Offline(
        val message: String = "Offline, showing last saved plan.",
    ) : ApiResult<Nothing>()

    data class Unauthorized(
        val message: String = "Your session expired. Please sign in again.",
    ) : ApiResult<Nothing>()

    data class ValidationError(
        val code: String,
        val message: String,
        val focusField: SettingsFocusField,
    ) : ApiResult<Nothing>()

    data class ServerError(
        val httpCode: Int,
        val code: String?,
        val message: String,
    ) : ApiResult<Nothing>()

    data class NetworkFailure(
        val message: String,
        val cause: Throwable? = null,
    ) : ApiResult<Nothing>()
}
