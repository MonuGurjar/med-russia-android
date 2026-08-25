package com.medrussia.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medrussia.app.data.model.UserProfileDto
import com.medrussia.app.data.repository.AuthRepository
import com.medrussia.app.data.repository.SignUpResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val user: UserProfileDto) : AuthUiState()
    data class EmailVerificationSent(val email: String) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _currentUserProfile = MutableStateFlow<UserProfileDto?>(null)
    val currentUserProfile: StateFlow<UserProfileDto?> = _currentUserProfile.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.sessionStatus.collect { isAuthenticated ->
                if (isAuthenticated) {
                    val profile = authRepository.getCurrentProfile()
                    if (profile != null) {
                        _currentUserProfile.value = profile
                        _uiState.value = AuthUiState.Success(profile)
                    }
                } else if (_uiState.value is AuthUiState.Success) {
                    _currentUserProfile.value = null
                    _uiState.value = AuthUiState.Idle
                }
            }
        }
        restoreSession()
    }

    fun restoreSession() {
        viewModelScope.launch {
            val profile = authRepository.getCurrentProfile()
            if (profile != null) {
                _currentUserProfile.value = profile
                _uiState.value = AuthUiState.Success(profile)
            }
        }
    }

    fun handleDeepLink(uriString: String, onAuthSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.handleAuthDeepLink(uriString)
            result.fold(
                onSuccess = { profile ->
                    if (profile != null) {
                        _currentUserProfile.value = profile
                        _uiState.value = AuthUiState.Success(profile)
                        onAuthSuccess()
                    } else {
                        _uiState.value = AuthUiState.Idle
                    }
                },
                onFailure = { error ->
                    _uiState.value = AuthUiState.Error(error.message ?: "Failed to verify session token.")
                }
            )
        }
    }

    fun login(emailOrUsername: String, pass: String, onNavigateHome: () -> Unit) {
        if (emailOrUsername.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your email and password.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.login(emailOrUsername.trim(), pass)
            result.fold(
                onSuccess = { user ->
                    _currentUserProfile.value = user
                    _uiState.value = AuthUiState.Success(user)
                    onNavigateHome()
                },
                onFailure = { error ->
                    val rawMsg = error.message ?: ""
                    if (rawMsg.contains("verify", ignoreCase = true) || rawMsg.contains("confirm", ignoreCase = true)) {
                        _uiState.value = AuthUiState.EmailVerificationSent(emailOrUsername.trim())
                    } else if (rawMsg.contains("exist", ignoreCase = true) || rawMsg.contains("not found", ignoreCase = true)) {
                        _uiState.value = AuthUiState.Error("Account does not exist with this email. Please sign up first.")
                    } else if (rawMsg.contains("invalid", ignoreCase = true) || rawMsg.contains("credential", ignoreCase = true) || rawMsg.contains("password", ignoreCase = true)) {
                        _uiState.value = AuthUiState.Error("Incorrect email or password. Please try again.")
                    } else {
                        _uiState.value = AuthUiState.Error(rawMsg.takeIf { it.isNotBlank() } ?: "Authentication failed. Please verify your credentials.")
                    }
                }
            )
        }
    }

    fun signUp(
        fullName: String,
        email: String,
        phone: String,
        pass: String,
        onNavigateHome: () -> Unit
    ) {
        if (fullName.isBlank() || email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState.Error("Please enter your full name, email, and password.")
            return
        }

        if (pass.length < 6) {
            _uiState.value = AuthUiState.Error("Password must be at least 6 characters.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.signUp(
                fullName = fullName.trim(),
                emailText = email.trim(),
                phoneText = phone.trim(),
                passwordText = pass
            )
            result.fold(
                onSuccess = { res ->
                    when (res) {
                        is SignUpResult.Success -> {
                            _currentUserProfile.value = res.profile
                            _uiState.value = AuthUiState.Success(res.profile)
                            onNavigateHome()
                        }
                        is SignUpResult.RequiresEmailVerification -> {
                            _uiState.value = AuthUiState.EmailVerificationSent(res.email)
                        }
                    }
                },
                onFailure = { error ->
                    val msg = error.message ?: ""
                    if (msg.contains("confirmation", ignoreCase = true) || (msg.contains("email", ignoreCase = true) && msg.contains("requires", ignoreCase = true))) {
                        _uiState.value = AuthUiState.EmailVerificationSent(email.trim())
                    } else if (msg.contains("already registered", ignoreCase = true) || msg.contains("unique", ignoreCase = true)) {
                        _uiState.value = AuthUiState.Error("This email is already registered. Please log in instead.")
                    } else {
                        _uiState.value = AuthUiState.Error(
                            error.message?.takeIf { it.isNotBlank() } ?: "Registration failed. Please check your network and try again."
                        )
                    }
                }
            )
        }
    }

    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            _currentUserProfile.value = null
            _uiState.value = AuthUiState.Idle
            onLoggedOut()
        }
    }

    fun resetError() {
        _uiState.value = AuthUiState.Idle
    }
}
