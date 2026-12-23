package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import java.security.MessageDigest
import java.util.UUID

sealed class GoogleCredentialOutcome {
    data class Success(val idToken: String, val rawNonce: String) : GoogleCredentialOutcome()
    data object Cancelled : GoogleCredentialOutcome()
    data class Error(val message: String) : GoogleCredentialOutcome()
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

/**
 * Launches the native Android Credential Manager Google Sign-In sheet.
 * Sends a SHA-256 hashed nonce to Google and returns the raw nonce so Supabase
 * Auth can verify the ID token safely against replay attacks.
 */
suspend fun requestGoogleIdToken(
    context: Context,
    webClientId: String,
): GoogleCredentialOutcome {
    val activityContext = context.findActivity() ?: context
    val rawNonce = UUID.randomUUID().toString()
    val hashedNonce = MessageDigest.getInstance("SHA-256")
        .digest(rawNonce.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }

    val googleOption = try {
        GetSignInWithGoogleOption.Builder(webClientId)
            .setNonce(hashedNonce)
            .build()
    } catch (_: IllegalArgumentException) {
        return GoogleCredentialOutcome.Error("GOOGLE_WEB_CLIENT_ID is invalid. Check AI Studio Secrets.")
    }

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleOption)
        .build()

    val credentialManager = CredentialManager.create(activityContext)
    return try {
        val result = credentialManager.getCredential(
            context = activityContext,
            request = request,
        )
        val credential = GoogleIdTokenCredential.createFrom(result.credential.data)
        GoogleCredentialOutcome.Success(
            idToken = credential.idToken,
            rawNonce = rawNonce,
        )
    } catch (_: GetCredentialCancellationException) {
        GoogleCredentialOutcome.Cancelled
    } catch (_: NoCredentialException) {
        GoogleCredentialOutcome.Error(
            "No Google account found on this device. Sign into a Google account in device Settings or use email sign-up."
        )
    } catch (_: GoogleIdTokenParsingException) {
        GoogleCredentialOutcome.Error("Received an unexpected Google credential format.")
    } catch (e: GetCredentialException) {
        GoogleCredentialOutcome.Error(
            e.errorMessage?.toString()?.takeIf { it.isNotBlank() }
                ?: "Google sign-in is unavailable on this device right now."
        )
    } catch (e: Exception) {
        GoogleCredentialOutcome.Error(
            e.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "Google sign-in could not start on this device."
        )
    }
}
