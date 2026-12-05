
package com.mystiq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mystiq.ui.screens.tagging.TaggingRoute

import com.mystiq.data.local.DatabaseProvider
import com.mystiq.data.repository.UserRepository
import com.mystiq.ui.screens.WareTracker.WearTrackerRoute
import com.mystiq.ui.screens.auth.AuthViewModelFactory
import com.mystiq.ui.screens.auth.SignInScreen
import com.mystiq.ui.screens.auth.SignInViewModel
import com.mystiq.ui.screens.auth.SignUpRoute
import com.mystiq.ui.screens.auth.SignUpViewModel
import com.mystiq.ui.screens.home.HomeRoute
import com.mystiq.ui.screens.closet.ClosetRoute
import com.example.mystic.outfit.OutfitRoute
import com.mystiq.ui.screens.archive.ArchiveRoute
import com.mystiq.ui.screens.camera.CameraRoute
import com.mystiq.ui.screens.profile.ProfileRoute
import com.mystiq.ui.screens.bodyshape.BodyShapeRoute
import com.mystiq.ui.screens.wishlist.WishlistRoute
import com.mystiq.ui.screens.userinfo.UserInfoRoute
import com.mystiq.ui.navigation.MystiqOnboardingNavigation
import com.mystiq.data.repository.SpreadRepository
import com.mystiq.ui.screens.Spread.SpreadRoute
import com.mystiq.ui.theme.Mystiq_FinalTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            Mystiq_FinalTheme {

                var currentScreen by remember {
                    mutableStateOf("home" +
                            "")
                }

                var previousScreen by remember {
                    mutableStateOf("home")
                }

                var selectedGender by remember {
                    mutableStateOf<String?>(null)
                }

                var selectedBodyShape by remember {
                    mutableStateOf<String?>(null)
                }

                var selectedImageUri by remember {
                    mutableStateOf<String?>(null)
                }

                var currentUserId by remember {
                    mutableStateOf<Long?>(null)
                }


                // Initialize Room Database
                val database = remember {
                    DatabaseProvider.getDatabase(applicationContext)
                }

                // Initialize Spread Repository
                val spreadRepository = remember(database) {
                    SpreadRepository(
                        wearLogDao = database.wearLogDao()
                    )
                }

                // Initialize User Repository
                val userRepository = remember(database) {
                    UserRepository(
                        database = database,
                        userDao = database.userDao(),
                        userProfileDao = database.userProfileDao()
                    )
                }

                // Initialize Authentication ViewModel Factory
                val authViewModelFactory = remember(userRepository) {
                    AuthViewModelFactory(userRepository)
                }

                // Create Authentication ViewModels
                val signInViewModel: SignInViewModel = viewModel(
                    factory = authViewModelFactory
                )

                val signUpViewModel: SignUpViewModel = viewModel(
                    factory = authViewModelFactory
                )

                val signInUiState by signInViewModel.uiState.collectAsState()

                // Navigate only after successful login

                LaunchedEffect(
                    signInUiState.isLoginSuccessful,
                    signInUiState.userId
                ) {
                    if (signInUiState.isLoginSuccessful &&
                        signInUiState.userId != null
                    ) {
                        currentUserId = signInUiState.userId
                        currentScreen = "onboarding"
                    }
                }


                fun openOutfits() {
                    previousScreen = currentScreen
                    currentScreen = "outfits"
                }

                when (currentScreen) {

                    "signin" -> {
                        SignInScreen(
                            email = signInUiState.email,
                            password = signInUiState.password,
                            onEmailChange = signInViewModel::onEmailChange,
                            onPasswordChange = signInViewModel::onPasswordChange,
                            onForgotPasswordClick = {},
                            onSignInClick = {
                                signInViewModel.signIn()
                            },
                            onSignUpClick = {
                                currentScreen = "signup"
                            },
                            isSignInEnabled = signInUiState.isSignInEnabled
                        )
                    }

                    "signup" -> {
                        SignUpRoute(
                            onSignInClick = {
                                currentScreen = "signin"
                            },
                            onSignUpSuccess = {
                                currentScreen = "signin"
                            },
                            signUpViewModel = signUpViewModel
                        )
                    }

                    "onboarding" -> {
                        MystiqOnboardingNavigation(
                            onFinish = { gender, bodyShape ->
                                selectedGender = gender
                                selectedBodyShape = bodyShape
                                currentScreen = "home"
                            }
                        )
                    }

                    "home" -> {
                        HomeRoute(
                            onClosetClick = {
                                currentScreen = "closet"
                            },
                            onVaultClick = {
                                openOutfits()
                                           },
                            onArchiveClick = {
                                currentScreen = "archive"
                            },
                            onCameraClick = {
                                currentScreen = "camera"
                            },
                            onProfileClick = {
                                currentScreen = "profile"
                            },
                            onHomeClick = {
                                currentScreen = "home"
                            },
                            onAddClick = {
                                currentScreen = "camera"
                            },
                            onOutfitsClick = {
                                openOutfits()
                            },
                            onWishlistClick = {
                                currentScreen = "wishlist"
                            }
                        )
                    }

                    "closet" -> {
                        ClosetRoute(
                            onBackClick = {
                                currentScreen = "home"
                            },
                            onAddItemClick = {
                                currentScreen = "camera"
                            },
                            onStatsClick = { currentScreen = "spread"
                            },
                            onWearTrackerClick = {
                                currentScreen = "weartracker"
                            },
                            onCategoriesClick = {},
                            onItemClick = {},
                            onHomeClick = {
                                currentScreen = "home"
                            },
                            onProfileClick = {
                                currentScreen = "profile"
                            },
                            onOutfitsClick = {
                                openOutfits()
                            }
                        )
                    }

                    "weartracker" -> {
                        val userId = currentUserId

                        if (userId != null) {
                            WearTrackerRoute(
                                wearLogDao = database.wearLogDao(),
                                userId = userId,
                                onNavigateBack = {
                                    currentScreen = "closet"
                                },
                                onHomeClick = {
                                    currentScreen = "home"
                                },
                                onClosetClick = {
                                    currentScreen = "closet"
                                },
                                onAddClick = {
                                    currentScreen = "camera"
                                },
                                onOutfitsClick = {
                                    openOutfits()
                                },
                                onProfileClick = {
                                    currentScreen = "profile"
                                }
                            )
                        } else {
                            LaunchedEffect(Unit) {
                                currentScreen = "signin"
                            }
                        }
                    }


                    "spread" -> {
                        val userId = currentUserId

                        if (userId != null) {
                            SpreadRoute(
                                repository = spreadRepository,
                                userId = userId,
                                onNavigateBack = {
                                    currentScreen = "closet"
                                },
                                onNavigateHome = {
                                    currentScreen = "home"
                                },
                                onNavigateWearTracker = {
                                    currentScreen = "weartracker"
                                }
                            )
                        } else {
                            LaunchedEffect(Unit) {
                                currentScreen = "signin"
                            }
                        }
                    }


                    "outfits" -> {
                        OutfitRoute(
                            onBackClick = {
                                currentScreen = previousScreen
                            }
                        )
                    }

                    "wishlist" -> {
                        WishlistRoute(
                            onBackClick = {
                                currentScreen = "home"
                            },
                            onAddClick = {
                                currentScreen = "camera"
                            },
                            onItemClick = {}
                        )
                    }

                    "archive" -> {
                        ArchiveRoute(
                            onBackClick = {
                                currentScreen = "home"
                            },
                            onHomeClick = {
                                currentScreen = "home"
                            },
                            onAddClick = {
                                currentScreen = "camera"
                            },
                            onProfileClick = {
                                currentScreen = "profile"
                            }
                        )
                    }



                    "camera" -> {
                        CameraRoute(
                            onBackClick = {
                                currentScreen = "home"
                            },
                            onImageReady = { uri ->
                                selectedImageUri = uri
                                currentScreen = "tagging"
                            },
                            onCaptureClick = {
                                // Camera capture will be implemented next
                            },
                            onHomeClick = {
                                currentScreen = "home"
                            },
                            onClosetClick = {
                                currentScreen = "closet"
                            },
                            onAddClick = {
                                // Already on the Add/Camera screen
                            },
                            onOutfitsClick = {
                                openOutfits()
                            },
                            onProfileClick = {
                                currentScreen = "profile"
                            }
                        )
                    }



                    "tagging" -> {
                        val userId = currentUserId

                        if (userId != null) {
                            TaggingRoute(
                                imageUri = selectedImageUri,
                                userId = userId,
                                onBackClick = {
                                    currentScreen = "camera"
                                },
                                onAddItemClick = {
                                    selectedImageUri = null
                                    currentScreen = "closet"
                                },
                                onHomeClick = {
                                    currentScreen = "home"
                                },
                                onClosetClick = {
                                    currentScreen = "closet"
                                },
                                onAddClick = {
                                    currentScreen = "camera"
                                },
                                onOutfitsClick = {
                                    openOutfits()
                                },
                                onProfileClick = {
                                    currentScreen = "profile"
                                }
                            )
                        } else {
                            LaunchedEffect(Unit) {
                                currentScreen = "signin"
                            }
                        }
                    }




                    "profile" -> {
                        ProfileRoute(
                            onLogoutClick = {
                                signInViewModel.onEmailChange("")
                                signInViewModel.onPasswordChange("")
                                signInViewModel.setError(null)
                                signInViewModel.resetLoginSuccess()

                                currentUserId = null
                                selectedImageUri = null


                                selectedGender = null
                                selectedBodyShape = null

                                currentScreen = "signin"
                            },
                            onClosetClick = {
                                currentScreen = "closet"
                            },
                            onWishlistClick = {
                                currentScreen = "wishlist"
                            },
                            onBodyShapeClick = {
                                currentScreen = "bodyshape"
                            },
                            onEditProfileClick = {
                                currentScreen = "userinfo"
                            },
                            onSettingsClick = {
                                currentScreen = "userinfo"
                            },
                            onPreferencesClick = {},
                            onHomeClick = {
                                currentScreen = "home"
                            },
                            onAddClick = {
                                currentScreen = "camera"
                            },
                            onOutfitsClick = {
                                openOutfits()
                            }
                        )
                    }

                    "userinfo" -> {
                        UserInfoRoute(
                            onBackClick = {
                                currentScreen = "profile"
                            }
                        )
                    }

                    "bodyshape" -> {
                        BodyShapeRoute(
                            onDone = { shape ->
                                selectedBodyShape = shape
                                currentScreen = "profile"
                            }
                        )
                    }
                }
            }
        }
    }
}
