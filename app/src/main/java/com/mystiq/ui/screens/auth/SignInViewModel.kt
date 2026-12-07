
package com.mystiq.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mystiq.data.repository.UserRepository
import com.mystiq.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SignInViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState: StateFlow<SignInUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(email = value, errorMessage = null)
        }
        validateForm()
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(password = value, errorMessage = null)
        }
        validateForm()
    }

    fun resetLoginSuccess() {
        _uiState.update {
            it.copy(
                isLoginSuccessful = false,
                userId = null
            )
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update {
            it.copy(passwordVisible = !it.passwordVisible)
        }
    }

    private fun validateForm() {
        _uiState.update { state ->
            state.copy(
                isSignInEnabled =
                    state.email.isNotBlank() &&
                            state.email.contains("@") &&
                            state.password.isNotBlank() &&
                            !state.isLoading
            )
        }
    }

    fun signIn() {
        val state = _uiState.value

        if (!state.isSignInEnabled) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    isLoginSuccessful = false,
                    userId = null
                )
            }

            try {
                val user = userRepository.loginUser(
                    email = state.email,
                    password = state.password
                )

                if (user != null) {

                    // Save the logged-in user session
                    SessionManager.login(user.userId)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccessful = true,
                            userId = user.userId,
                            errorMessage = null
                        )
                    }

                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoginSuccessful = false,
                            errorMessage = "Incorrect email or password."
                        )
                    }
                    validateForm()
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isLoginSuccessful = false,
                        errorMessage = "Something went wrong. Please try again."
                    )
                }
                validateForm()
            }
        }
    }

    fun setLoading(isLoading: Boolean) {
        _uiState.update {
            it.copy(isLoading = isLoading)
        }
        validateForm()
    }

    fun setError(message: String?) {
        _uiState.update {
            it.copy(errorMessage = message)
        }
    }
}
