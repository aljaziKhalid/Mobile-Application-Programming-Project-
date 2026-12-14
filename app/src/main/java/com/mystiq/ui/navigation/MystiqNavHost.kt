
package com.mystiq.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.mystic.outfit.OutfitRoute
import com.mystiq.data.local.dao.WearLogDao
import com.mystiq.data.repository.SpreadRepository
import com.mystiq.ui.screens.Spread.SpreadRoute
import com.mystiq.ui.screens.WareTracker.WearTrackerRoute
import com.mystiq.ui.screens.archive.ArchiveRoute
import com.mystiq.ui.screens.auth.SignInScreen
import com.mystiq.ui.screens.auth.SignUpRoute
import com.mystiq.ui.screens.auth.SignUpViewModel
import com.mystiq.ui.screens.bodyshape.BodyShapeRoute
import com.mystiq.ui.screens.camera.CameraRoute
import com.mystiq.ui.screens.closet.ClosetRoute
import com.mystiq.ui.screens.home.HomeRoute
import com.mystiq.ui.screens.profile.ProfileRoute
import com.mystiq.ui.screens.tagging.TaggingRoute
import com.mystiq.ui.screens.userinfo.UserInfoRoute
import com.mystiq.ui.screens.wishlist.WishlistRoute
import com.mystiq.data.local.dao.UserDao
import com.mystiq.data.local.dao.ClothingItemDao
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch


@Composable
fun MystiqNavHost(
    currentUserId: Long?,
    userDao: UserDao,
    clothingItemDao: ClothingItemDao,
    wearLogDao: WearLogDao,
    navController: NavHostController,
    signInEmail: String,
    signInPassword: String,
    signInErrorMessage: String?,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignInClick: () -> Unit,
    isSignInEnabled: Boolean,
    spreadRepository: SpreadRepository,
    signUpViewModel: SignUpViewModel,
    onOnboardingFinish: suspend (gender: String, bodyShape: String) -> Unit,
    onLogout: (() -> Unit)? = null
) {
    var selectedImageUri by remember {
        mutableStateOf<String?>(null)
    }
    val scope = rememberCoroutineScope()
    NavHost(
        navController = navController,
        startDestination = Screen.SignIn.route
    ) {

        // Sign In
        composable(Screen.SignIn.route) {
            SignInScreen(
                email = signInEmail,
                password = signInPassword,
                onEmailChange = onEmailChange,
                onPasswordChange = onPasswordChange,
                onForgotPasswordClick = {},
                onSignInClick = onSignInClick,
                onSignUpClick = {
                    navController.navigate(Screen.SignUp.route)
                },
                isSignInEnabled = isSignInEnabled,
                errorMessage = signInErrorMessage
            )
        }

        // Sign Up
        composable(Screen.SignUp.route) {
            SignUpRoute(
                onSignInClick = {
                    navController.popBackStack()
                },
                onSignUpSuccess = {
                    navController.popBackStack()
                },
                signUpViewModel = signUpViewModel
            )
        }

        // Onboarding
        composable(Screen.Onboarding.route) {
            MystiqOnboardingNavigation(
                onFinish = { gender, bodyShape ->
                    scope.launch {
                        try {
                            onOnboardingFinish(gender, bodyShape)

                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Onboarding.route) {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            )
        }

        // Home
        composable(Screen.Home.route) {
            HomeRoute(
                onClosetClick = {
                    navController.navigate(Screen.Closet.route)
                },
                onVaultClick = {
                    navController.navigate(Screen.Outfits.route)
                },
                onArchiveClick = {
                    navController.navigate(Screen.Archive.route)
                },
                onCameraClick = {
                    navController.navigate(Screen.Camera.route)
                },
                onProfileClick = {
                    navController.navigate(Screen.Profile.route)
                },
                onHomeClick = {
                    navController.navigate(Screen.Home.route) {
                        launchSingleTop = true
                    }
                },
                onAddClick = {
                    navController.navigate(Screen.Camera.route)
                },
                onOutfitsClick = {
                    navController.navigate(Screen.Outfits.route)
                },
                onWishlistClick = {
                    navController.navigate(Screen.Wishlist.route)
                }
            )
        }

        // Closet
// Closet
        composable(Screen.Closet.route) {
            val userId = currentUserId

            if (userId != null) {
                ClosetRoute(
                    clothingItemDao = clothingItemDao,
                    wearLogDao = wearLogDao,
                    userId = userId,

                    onBackClick = {
                        navController.popBackStack()
                    },
                    onAddItemClick = {
                        navController.navigate(Screen.Camera.route)
                    },
                    onStatsClick = {
                        navController.navigate(Screen.Spread.route)
                    },
                    onWearTrackerClick = {
                        navController.navigate(Screen.WearTracker.route)
                    },
                    onCategoriesClick = {},
                    onItemClick = {},
                    onHomeClick = {
                        navController.navigate(Screen.Home.route)
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Profile.route)
                    },
                    onOutfitsClick = {
                        navController.navigate(Screen.Outfits.route)
                    }
                )
            } else {
                RedirectToSignIn(navController)
            }
        }

        // Wear Tracker
        composable(Screen.WearTracker.route) {
            val userId = currentUserId

            if (userId != null) {
                WearTrackerRoute(
                    wearLogDao = wearLogDao,
                    userId = userId,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onHomeClick = {
                        navController.navigate(Screen.Home.route)
                    },
                    onClosetClick = {
                        navController.navigate(Screen.Closet.route)
                    },
                    onAddClick = {
                        navController.navigate(Screen.Camera.route)
                    },
                    onOutfitsClick = {
                        navController.navigate(Screen.Outfits.route)
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Profile.route)
                    }
                )
            } else {
                RedirectToSignIn(navController)
            }
        }

        // Spread
        composable(Screen.Spread.route) {
            val userId = currentUserId

            if (userId != null) {
                SpreadRoute(
                    repository = spreadRepository,
                    userId = userId,
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onNavigateHome = {
                        navController.navigate(Screen.Home.route)
                    },
                    onNavigateWearTracker = {
                        navController.navigate(Screen.WearTracker.route)
                    }
                )
            } else {
                RedirectToSignIn(navController)
            }
        }

        // Outfits
        composable(Screen.Outfits.route) {
            OutfitRoute(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Wishlist
        composable(Screen.Wishlist.route) {
            WishlistRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onAddClick = {
                    navController.navigate(Screen.Camera.route)
                },
                onItemClick = { itemId ->
                    // Item click action can be added later.
                }
            )
        }

        // Archive
        composable(Screen.Archive.route) {
            ArchiveRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onHomeClick = {
                    navController.navigate(Screen.Home.route)
                },
                onClosetClick = {
                    navController.navigate(Screen.Closet.route)
                },
                onAddClick = {
                    navController.navigate(Screen.Camera.route)
                },
                onOutfitsClick = {
                    navController.navigate(Screen.Outfits.route)
                },
                onProfileClick = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        // Camera
        composable(Screen.Camera.route) {
            CameraRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onImageReady = { uri ->
                    selectedImageUri = uri
                    navController.navigate(Screen.Tagging.route)
                },
                onCaptureClick = {},
                onHomeClick = {
                    navController.navigate(Screen.Home.route)
                },
                onClosetClick = {
                    navController.navigate(Screen.Closet.route)
                },
                onAddClick = {},
                onOutfitsClick = {
                    navController.navigate(Screen.Outfits.route)
                },
                onProfileClick = {
                    navController.navigate(Screen.Profile.route)
                }
            )
        }

        // Tagging
        composable(Screen.Tagging.route) {
            val userId = currentUserId

            if (userId != null) {
                TaggingRoute(
                    imageUri = selectedImageUri,
                    userId = userId,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onAddItemClick = {
                        selectedImageUri = null

                        navController.navigate(Screen.Closet.route) {
                            popUpTo(Screen.Camera.route) {
                                inclusive = true
                            }
                        }
                    },
                    onHomeClick = {
                        navController.navigate(Screen.Home.route)
                    },
                    onClosetClick = {
                        navController.navigate(Screen.Closet.route)
                    },
                    onAddClick = {
                        navController.navigate(Screen.Camera.route)
                    },
                    onOutfitsClick = {
                        navController.navigate(Screen.Outfits.route)
                    },
                    onProfileClick = {
                        navController.navigate(Screen.Profile.route)
                    }
                )
            } else {
                RedirectToSignIn(navController)
            }
        }


        // Profile
        composable(Screen.Profile.route) {
            ProfileRoute(
                currentUserId = currentUserId,
                userDao = userDao,
                clothingItemDao = clothingItemDao,

                onLogoutClick = {
                    if (onLogout != null) {
                        onLogout()
                    } else {
                        navController.navigate(Screen.SignIn.route) {
                            popUpTo(0) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                },

                onClosetClick = {
                    navController.navigate(Screen.Closet.route)
                },

                onWishlistClick = {
                    navController.navigate(Screen.Wishlist.route)
                },

                onBodyShapeClick = {
                    navController.navigate(Screen.BodyShape.route)
                },

                onEditProfileClick = {
                    navController.navigate(Screen.UserInfo.route)
                },

                onSettingsClick = {
                    navController.navigate(Screen.UserInfo.route)
                },

                onPreferencesClick = {},

                onHomeClick = {
                    navController.navigate(Screen.Home.route)
                },

                onAddClick = {
                    navController.navigate(Screen.Camera.route)
                },

                onOutfitsClick = {
                    navController.navigate(Screen.Outfits.route)
                }
            )
        }


        // User Info
        composable(Screen.UserInfo.route) {
            UserInfoRoute(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Body Shape

        composable(Screen.BodyShape.route) {
            BodyShapeRoute(
                onDone = { bodyShape ->
                    scope.launch {
                        try {
                            onOnboardingFinish("", bodyShape)
                            navController.popBackStack()
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun RedirectToSignIn(
    navController: NavHostController
) {
    LaunchedEffect(Unit) {
        navController.navigate(Screen.SignIn.route) {
            popUpTo(Screen.Home.route) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }
}
