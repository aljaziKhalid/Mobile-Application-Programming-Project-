package com.mystiq.ui.screens.userinfo

enum class BodyShape(val label: String) {
    HOURGLASS("Hourglass"),
    PEAR("Pear"),
    APPLE("Apple"),
    RECTANGLE("Rectangle"),
    INVERTED_TRIANGLE("Inverted Triangle");

    companion object {
        /** Turns the text saved in user_profiles.bodyShape back into a BodyShape (or null). */
        fun fromLabel(label: String?): BodyShape? =
            entries.firstOrNull { it.label.equals(label?.trim(), ignoreCase = true) }
    }
}

data class UserInfoUiState(
    val isLoading: Boolean = true,
    val name: String = "",
    val email: String = "",
    val height: String = "",          // kept as text while typing, converted to Float on save
    val bodyShape: BodyShape? = null,
    val nameError: String? = null,
    val emailError: String? = null,
    val heightError: String? = null,
    val isSaving: Boolean = false,
    val message: String? = null       // shown once in a snackbar ("Changes saved", errors)
)
