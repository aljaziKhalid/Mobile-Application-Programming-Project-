
package com.mystiq.ui.screens.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun SignUpRoute(
    onSignInClick: () -> Unit,
    onSignUpSuccess: () -> Unit,
    signUpViewModel: SignUpViewModel
) {
    val uiState by signUpViewModel.uiState.collectAsState()

    // Navigate only after successful registration
    LaunchedEffect(uiState.isSignUpSuccessful) {
        if (uiState.isSignUpSuccessful) {
            signUpViewModel.resetSignUpSuccess()
            onSignUpSuccess()
        }
    }

    SignUpScreen(
        uiState = uiState,

        onFullNameChange = {
            signUpViewModel.onFullNameChange(it)
        },

        onUsernameChange = {
            signUpViewModel.onUsernameChange(it)
        },

        onEmailChange = {
            signUpViewModel.onEmailChange(it)
        },

        onPasswordChange = {
            signUpViewModel.onPasswordChange(it)
        },

        onConfirmPasswordChange = {
            signUpViewModel.onConfirmPasswordChange(it)
        },

        onTogglePasswordVisibility = {
            signUpViewModel.togglePasswordVisibility()
        },

        onToggleConfirmPasswordVisibility = {
            signUpViewModel.toggleConfirmPasswordVisibility()
        },

        onSignUpClick = {
            signUpViewModel.signUp()
        },

        onSignInClick = onSignInClick
    )
}
