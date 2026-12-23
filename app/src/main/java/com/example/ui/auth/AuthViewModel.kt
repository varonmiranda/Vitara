package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.network.ApiResult
import com.example.domain.repository.SignUpOutcome
import com.example.domain.repository.VitaraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode {
    SIGN_IN,
    SIGN_UP,
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.SIGN_UP,
    val email: String = "",
    val password: String = "",
    val isSubmitting: Boolean = false,
    val isGoogleSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
)

class AuthViewModel(
    private val repository: VitaraRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onModeChange(mode: AuthMode) {
        _uiState.update { it.copy(mode = mode, errorMessage = null, infoMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onSubmit() {
        val current = _uiState.value
        if (current.isSubmitting) return
        val email = current.email.trim()
        val password = current.password

        if (!email.contains("@") || !email.contains(".")) {
            _uiState.update { it.copy(errorMessage = "Enter a valid email address.") }
            return
        }
        if (password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, infoMessage = null) }
            when (current.mode) {
                AuthMode.SIGN_IN -> {
                    when (val res = repository.signIn(email, password)) {
                        is ApiResult.Success -> _uiState.update { it.copy(isSubmitting = false) }
                        is ApiResult.Unauthorized -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = "Invalid email or password.")
                        }
                        is ApiResult.Offline -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = res.message)
                        }
                        is ApiResult.NotConfigured -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = res.message)
                        }
                        is ApiResult.ServerError -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = res.message)
                        }
                        is ApiResult.ValidationError -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = res.message)
                        }
                        is ApiResult.NetworkFailure -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = res.message)
                        }
                    }
                }
                AuthMode.SIGN_UP -> {
                    when (val res = repository.signUp(email, password)) {
                        is ApiResult.Success -> {
                            when (res.data) {
                                is SignUpOutcome.SignedIn -> _uiState.update { it.copy(isSubmitting = false) }
                                is SignUpOutcome.NeedsEmailConfirmation -> _uiState.update {
                                    it.copy(
                                        isSubmitting = false,
                                        mode = AuthMode.SIGN_IN,
                                        infoMessage = "Account created. Confirm ${res.data.email} in your inbox, then sign in.",
                                    )
                                }
                            }
                        }
                        is ApiResult.Unauthorized -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = res.message)
                        }
                        is ApiResult.Offline -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = res.message)
                        }
                        is ApiResult.NotConfigured -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = res.message)
                        }
                        is ApiResult.ServerError -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = res.message)
                        }
                        is ApiResult.ValidationError -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = res.message)
                        }
                        is ApiResult.NetworkFailure -> _uiState.update {
                            it.copy(isSubmitting = false, errorMessage = res.message)
                        }
                    }
                }
            }
        }
    }

    fun onGoogleSignInStarted() {
        _uiState.update { it.copy(isGoogleSubmitting = true, errorMessage = null, infoMessage = null) }
    }

    fun onGoogleSignInCancelled() {
        _uiState.update { it.copy(isGoogleSubmitting = false) }
    }

    fun onGoogleSignInFailed(message: String) {
        _uiState.update { it.copy(isGoogleSubmitting = false, errorMessage = message) }
    }

    fun onGoogleIdTokenReceived(idToken: String, rawNonce: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGoogleSubmitting = true, errorMessage = null, infoMessage = null) }
            when (val res = repository.signInWithGoogleIdToken(idToken, rawNonce)) {
                is ApiResult.Success -> _uiState.update { it.copy(isGoogleSubmitting = false) }
                is ApiResult.Unauthorized -> _uiState.update {
                    it.copy(isGoogleSubmitting = false, errorMessage = "Google sign-in was rejected by Supabase. Check that the Google provider is enabled.")
                }
                is ApiResult.Offline -> _uiState.update {
                    it.copy(isGoogleSubmitting = false, errorMessage = res.message)
                }
                is ApiResult.NotConfigured -> _uiState.update {
                    it.copy(isGoogleSubmitting = false, errorMessage = res.message)
                }
                is ApiResult.ServerError -> _uiState.update {
                    it.copy(isGoogleSubmitting = false, errorMessage = res.message)
                }
                is ApiResult.ValidationError -> _uiState.update {
                    it.copy(isGoogleSubmitting = false, errorMessage = res.message)
                }
                is ApiResult.NetworkFailure -> _uiState.update {
                    it.copy(isGoogleSubmitting = false, errorMessage = res.message)
                }
            }
        }
    }

    class Factory(private val repository: VitaraRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = AuthViewModel(repository) as T
    }
}
