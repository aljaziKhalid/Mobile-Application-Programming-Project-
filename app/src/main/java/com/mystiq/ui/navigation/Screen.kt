package com.mystiq.ui.navigation

sealed class Screen(val route: String) {
    object SignIn : Screen("signin")
    object SignUp : Screen("signup")
    object Onboarding : Screen("onboarding")
    object Gender : Screen("gender")
    object BodyShape : Screen("bodyshape")
    object Home : Screen("home")
    object Closet : Screen("closet")
    object WearTracker : Screen("weartracker")
    object Spread : Screen("spread")
    object Outfits : Screen("outfits")
    object Wishlist : Screen("wishlist")
    object Archive : Screen("archive")
    object Camera : Screen("camera")
    object Tagging : Screen("tagging")
    object Profile : Screen("profile")
    object UserInfo : Screen("userinfo")
}