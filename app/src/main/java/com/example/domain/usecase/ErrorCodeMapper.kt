package com.example.domain.usecase

import com.example.core.network.ApiResult
import com.example.domain.model.SettingsFocusField
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

object ErrorCodeMapper {
    private val mapAdapter = Moshi.Builder().build().adapter<Map<String, Any?>>(
        Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
    )

    data class ParsedError(
        val code: String?,
        val message: String?,
    )

    @Suppress("UNCHECKED_CAST")
    fun parseErrorBody(rawBody: String?): ParsedError {
        if (rawBody.isNullOrBlank()) return ParsedError(null, null)
        return runCatching {
            val root = mapAdapter.fromJson(rawBody) ?: return ParsedError(null, rawBody.take(180))
            val errObj = root["error"] as? Map<String, Any?>
            if (errObj != null) {
                ParsedError(
                    code = (errObj["code"] as? String)?.takeIf { it.isNotBlank() },
                    message = (errObj["message"] as? String)?.takeIf { it.isNotBlank() },
                )
            } else {
                ParsedError(
                    code = (root["code"] as? String)?.takeIf { it.isNotBlank() },
                    message = (root["msg"] as? String)?.takeIf { it.isNotBlank() }
                        ?: (root["error_description"] as? String)?.takeIf { it.isNotBlank() }
                        ?: (root["message"] as? String)?.takeIf { it.isNotBlank() },
                )
            }
        }.getOrElse { ParsedError(null, rawBody.take(180)) }
    }

    fun mapHttpError(httpCode: Int, rawErrorBody: String?): ApiResult<Nothing> {
        val parsed = parseErrorBody(rawErrorBody)
        val fallbackMsg = parsed.message ?: "Request failed (HTTP $httpCode)."
        return when (httpCode) {
            401 -> ApiResult.Unauthorized(
                parsed.message ?: "Your session is invalid or expired. Please sign in again."
            )
            422 -> {
                val code = parsed.code ?: "VALIDATION_ERROR"
                ApiResult.ValidationError(
                    code = code,
                    message = fallbackMsg,
                    focusField = mapFocusField(code),
                )
            }
            in 500..599 -> ApiResult.ServerError(
                httpCode = httpCode,
                code = parsed.code,
                message = parsed.message ?: "The server hit an unexpected error (HTTP $httpCode). Please try again.",
            )
            else -> ApiResult.ServerError(
                httpCode = httpCode,
                code = parsed.code,
                message = fallbackMsg,
            )
        }
    }

    fun mapFocusField(errorCode: String?): SettingsFocusField {
        return when (errorCode?.uppercase()) {
            "PROFILE_REQUIRED" -> SettingsFocusField.GENERAL
            "RAMADAN_SLEEP_CONFLICT" -> SettingsFocusField.RAMADAN
            "INVALID_FASTING_WINDOW" -> SettingsFocusField.RAMADAN
            "INVALID_RAMADAN_METHOD" -> SettingsFocusField.RAMADAN
            "INVALID_TIMEZONE", "INVALID_LOCATION" -> SettingsFocusField.LOCATION
            "INVALID_SLEEP_WINDOW", "INVALID_WAKE_TIME" -> SettingsFocusField.SLEEP_WAKE
            "INVALID_CULTURAL_HERITAGE", "INVALID_HERITAGES" -> SettingsFocusField.FOOD_TRADITIONS
            "INVALID_DIETARY_PATTERN" -> SettingsFocusField.DIETARY_PATTERN
            "INVALID_CHRONOTYPE" -> SettingsFocusField.CHRONOTYPE
            else -> SettingsFocusField.GENERAL
        }
    }
}
