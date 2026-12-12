
package com.mystiq.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mystiq.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SignUpViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, errorMessage = null) }
        validateForm()
    }

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
        validateForm()
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
        validateForm()
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
        validateForm()
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(confirmPassword = value, errorMessage = null)
        }
        validateForm()
    }

    fun togglePasswordVisibility() {
        _uiState.update {
            it.copy(passwordVisible = !it.passwordVisible)
        }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update {
            it.copy(
                confirmPasswordVisible = !it.confirmPasswordVisible
            )
        }
    }

    private fun validateForm() {
        _uiState.update { state ->
            state.copy(
                isSignUpEnabled =
                    state.fullName.isNotBlank() &&
                            state.username.isNotBlank() &&
                            android.util.Patterns.EMAIL_ADDRESS
                                .matcher(state.email.trim())
                                .matches() &&
                            state.password.length >= 6 &&
                            state.password == state.confirmPassword &&
                            !state.isLoading &&
                            !state.isSignUpSuccessful
            )
        }
    }

    private fun getValidationError(state: SignUpUiState): String? {
        return when {
            state.fullName.isBlank() ->
                "Please enter your full name."

            state.username.isBlank() ->
                "Please enter a username."

            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(state.email.trim()).matches() ->
                "Please enter a valid email address."

            state.password.length < 6 ->
                "Password must be at least 6 characters."

            state.password != state.confirmPassword ->
                "Passwords do not match."

            else -> null
        }
    }

    fun signUp() {
        val state = _uiState.value

        if (state.isLoading || state.isSignUpSuccessful) return

        val validationError = getValidationError(state)

        if (validationError != null) {
            _uiState.update {
                it.copy(errorMessage = validationError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            val result = userRepository.registerUser(
                fullName = state.fullName,
                username = state.username,
                email = state.email.trim(),
                password = state.password
            )

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSignUpSuccessful = true,
                            isSignUpEnabled = false,
                            errorMessage = null,
                            password = "",
                            confirmPassword = ""
                        )
                    }
                },

                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = when (error.message) {
                                "Email already exists" ->
                                    "This email is already registered."

                                else ->
                                    "Something went wrong. Please try again."
                            }
                        )
                    }
                    validateForm()
                }
            )
        }
    }

    fun resetSignUpSuccess() {
        _uiState.update {
            it.copy(isSignUpSuccessful = false)
        }
        validateForm()
    }
}
