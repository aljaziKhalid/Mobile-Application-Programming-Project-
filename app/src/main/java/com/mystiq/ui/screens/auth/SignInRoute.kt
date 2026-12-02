
package com.mystiq.ui.screens.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SignInRoute(
    onSignInSuccess: () -> Unit,
    onSignUpClick: () -> Unit,
    onForgotPasswordClick: () -> Unit = {},
    signInViewModel: SignInViewModel = viewModel()
) {
    val uiState by signInViewModel.uiState.collectAsState()

    SignInScreen(
        email = uiState.email,
        password = uiState.password,

        onEmailChange = { value ->
            signInViewModel.onEmailChange(value)
        },

        onPasswordChange = { value ->
            signInViewModel.onPasswordChange(value)
        },

        onForgotPasswordClick = onForgotPasswordClick,

        onSignInClick = {
            onSignInSuccess()
        },

        onSignUpClick = onSignUpClick,

        isSignInEnabled = uiState.isSignInEnabled
    )
}
