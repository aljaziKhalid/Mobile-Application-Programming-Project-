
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
        _uiState.update { it.copy(fullName = value) }
        validateForm()
    }

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value) }
        validateForm()
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value) }
        validateForm()
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value) }
        validateForm()
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value) }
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

    fun signUp() {
        val state = _uiState.value

        if (!state.isSignUpEnabled) return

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
                email = state.email,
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

    // Reset success state after navigation
    fun resetSignUpSuccess() {
        _uiState.update {
            it.copy(isSignUpSuccessful = false)
        }
        validateForm()
    }
}
