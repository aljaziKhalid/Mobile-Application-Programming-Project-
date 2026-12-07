
package com.mystiq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController

import com.mystiq.data.local.DatabaseProvider
import com.mystiq.data.repository.SpreadRepository
import com.mystiq.data.repository.UserRepository
import com.mystiq.ui.screens.auth.AuthViewModelFactory
import com.mystiq.ui.screens.auth.SignInViewModel
import com.mystiq.ui.screens.auth.SignUpViewModel
import com.mystiq.ui.theme.Mystiq_FinalTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            Mystiq_FinalTheme {

                val navController = rememberNavController()

                var selectedGender by remember {
                    mutableStateOf<String?>(null)
                }

                var selectedBodyShape by remember {
                    mutableStateOf<String?>(null)
                }

                var currentUserId by remember {
                    mutableStateOf<Long?>(null)
                }

                val database = remember {
                    DatabaseProvider.getDatabase(applicationContext)
                }

                val spreadRepository = remember(database) {
                    SpreadRepository(
                        wearLogDao = database.wearLogDao()
                    )
                }

                val userRepository = remember(database) {
                    UserRepository(
                        database = database,
                        userDao = database.userDao(),
                        userProfileDao = database.userProfileDao()
                    )
                }

                val authViewModelFactory = remember(userRepository) {
                    AuthViewModelFactory(userRepository)
                }

                val signInViewModel: SignInViewModel = viewModel(
                    factory = authViewModelFactory
                )

                val signUpViewModel: SignUpViewModel = viewModel(
                    factory = authViewModelFactory
                )

                val signInUiState by signInViewModel.uiState.collectAsState()

                // Navigate to onboarding after successful login
                LaunchedEffect(
                    signInUiState.isLoginSuccessful,
                    signInUiState.userId
                ) {
                    if (
                        signInUiState.isLoginSuccessful &&
                        signInUiState.userId != null
                    ) {
                        currentUserId = signInUiState.userId

                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(Screen.SignIn.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }

                MystiqNavHost(
                    navController = navController,

                    // Authentication
                    signInEmail = signInUiState.email,
                    signInPassword = signInUiState.password,
                    onEmailChange = signInViewModel::onEmailChange,
                    onPasswordChange = signInViewModel::onPasswordChange,
                    onSignInClick = {
                        signInViewModel.signIn()
                    },
                    isSignInEnabled = signInUiState.isSignInEnabled,
                    signUpViewModel = signUpViewModel,

                    // User and database
                    currentUserId = currentUserId,
                    wearLogDao = database.wearLogDao(),
                    spreadRepository = spreadRepository,

                    // Onboarding data
                    onOnboardingFinish = { gender, bodyShape ->
                        selectedGender = gender
                        selectedBodyShape = bodyShape
                    },

                    // Logout
                    onLogout = {
                        currentUserId = null
                        selectedGender = null
                        selectedBodyShape = null

                        navController.navigate(Screen.SignIn.route) {
                            popUpTo(0) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
