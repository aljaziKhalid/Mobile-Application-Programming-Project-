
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
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.rememberNavController

import com.mystiq.data.local.DatabaseProvider
import com.mystiq.data.repository.SpreadRepository
import com.mystiq.data.repository.UserRepository
import com.mystiq.data.session.SessionManager

import com.mystiq.ui.navigation.MystiqNavHost
import com.mystiq.ui.navigation.Screen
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

                // Onboarding data
                var selectedGender by remember {
                    mutableStateOf<String?>(null)
                }

                var selectedBodyShape by remember {
                    mutableStateOf<String?>(null)
                }

                // Current logged-in user
                val currentUserId by SessionManager.userId.collectAsState()

                // Database
                val database = remember {
                    DatabaseProvider.getDatabase(applicationContext)
                }

                // Repositories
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

                // Authentication ViewModel Factory
                val authViewModelFactory = remember(userRepository) {
                    AuthViewModelFactory(userRepository)
                }

                // ViewModels
                val signInViewModel: SignInViewModel = viewModel(
                    factory = authViewModelFactory
                )

                val signUpViewModel: SignUpViewModel = viewModel(
                    factory = authViewModelFactory
                )

                val signInUiState by signInViewModel.uiState.collectAsState()

                // Navigate after successful login
                LaunchedEffect(
                    signInUiState.isLoginSuccessful,
                    signInUiState.userId
                ) {
                    val userId = signInUiState.userId

                    if (signInUiState.isLoginSuccessful && userId != null) {

                        SessionManager.login(userId)

                        navController.navigate(Screen.Onboarding.route) {
                            popUpTo(Screen.SignIn.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }

                // Main Navigation Host
                MystiqNavHost(
                    navController = navController,

                    // Authentication
                    signInEmail = signInUiState.email,
                    signInPassword = signInUiState.password,
                    signInErrorMessage = signInUiState.errorMessage,

                    onEmailChange = signInViewModel::onEmailChange,
                    onPasswordChange = signInViewModel::onPasswordChange,

                    onSignInClick = {
                        signInViewModel.signIn()
                    },

                    isSignInEnabled = signInUiState.isSignInEnabled,
                    signUpViewModel = signUpViewModel,

                    // User and database
                    currentUserId = currentUserId,
                    userDao = database.userDao(),
                    clothingItemDao = database.clothingItemDao(),
                    wearLogDao = database.wearLogDao(),
                    spreadRepository = spreadRepository,

                    // Onboarding
                    onOnboardingFinish = { gender, bodyShape ->
                        selectedGender = gender
                        selectedBodyShape = bodyShape
                    },

                    // Logout
                    onLogout = {
                        SessionManager.logout()

                        selectedGender = null
                        selectedBodyShape = null

                        signInViewModel.resetLoginSuccess()

                        navController.navigate(Screen.SignIn.route) {
                            popUpTo(
                                navController.graph.findStartDestination().id
                            ) {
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
