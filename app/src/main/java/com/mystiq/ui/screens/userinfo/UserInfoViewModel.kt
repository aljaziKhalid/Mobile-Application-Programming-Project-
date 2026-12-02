package com.mystiq.ui.screens.userinfo

import android.app.Application
import android.database.sqlite.SQLiteConstraintException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mystiq.data.local.DatabaseProvider
import com.mystiq.data.local.entity.UserEntity
import com.mystiq.data.local.entity.UserProfileEntity
import com.mystiq.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Loads the signed-in user from `users` + `user_profiles` and saves changes back.
 *  - name, height, body shape -> user_profiles (UserProfileDao)
 *  - email                    -> users (UserDao.updateEmail)
 */
class UserInfoViewModel(application: Application) : AndroidViewModel(application) {

    private val database = DatabaseProvider.getDatabase(application)
    private val userDao = database.userDao()
    private val profileDao = database.userProfileDao()

    private val _uiState = MutableStateFlow(UserInfoUiState())
    val uiState: StateFlow<UserInfoUiState> = _uiState.asStateFlow()

    private var userId: Long? = null
    private var savedUser: UserEntity? = null
    private var savedProfile: UserProfileEntity? = null

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            try {
                val id = SessionManager.currentUserIdOrDemo(database)
                userId = id
                val user = userDao.getUserById(id)
                val profile = profileDao.getProfileByUserId(id).first()
                savedUser = user
                savedProfile = profile

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        name = profile?.fullName ?: user?.username.orEmpty(),
                        email = user?.email.orEmpty(),
                        height = profile?.height?.toInt()?.toString().orEmpty(),
                        bodyShape = BodyShape.fromLabel(profile?.bodyShape)
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, message = "Your info couldn't be loaded.")
                }
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, nameError = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email.trim(), emailError = null) }
    }

    fun onHeightChange(height: String) {
        // Accept digits only, max 3 characters (height in cm)
        if (height.length <= 3 && height.all { it.isDigit() }) {
            _uiState.update { it.copy(height = height, heightError = null) }
        }
    }

    fun onBodyShapeSelect(shape: BodyShape) {
        _uiState.update { it.copy(bodyShape = shape) }
    }

    fun onSaveClick() {
        val state = _uiState.value
        val id = userId ?: return

        val nameError = if (state.name.isBlank()) "Name is required" else null
        val emailError = when {
            state.email.isBlank() -> "Email is required"
            !EMAIL_REGEX.matches(state.email) -> "Enter a valid email"
            else -> null
        }
        val heightValue = state.height.toIntOrNull()
        val heightError =
            if (state.height.isNotEmpty() && (heightValue == null || heightValue !in 50..250)) {
                "Height must be between 50 and 250 cm"
            } else null

        if (nameError != null || emailError != null || heightError != null) {
            _uiState.update {
                it.copy(nameError = nameError, emailError = emailError, heightError = heightError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                // 1) Email lives in the users table
                val newEmail = state.email.lowercase()
                if (newEmail != savedUser?.email) {
                    userDao.updateEmail(id, newEmail)
                    savedUser = savedUser?.copy(email = newEmail)
                }

                // 2) Name, height and body shape live in user_profiles
                val oldProfile = savedProfile
                if (oldProfile == null) {
                    profileDao.insertProfile(
                        UserProfileEntity(
                            userId = id,
                            fullName = state.name.trim(),
                            height = heightValue?.toFloat(),
                            bodyShape = state.bodyShape?.label
                        )
                    )
                    savedProfile = profileDao.getProfileByUserId(id).first()
                } else {
                    val updated = oldProfile.copy(
                        fullName = state.name.trim(),
                        height = heightValue?.toFloat(),
                        bodyShape = state.bodyShape?.label
                    )
                    profileDao.updateProfile(updated)
                    savedProfile = updated
                }

                _uiState.update { it.copy(isSaving = false, message = "Changes saved") }
            } catch (e: SQLiteConstraintException) {
                // The email is unique in the users table
                _uiState.update {
                    it.copy(isSaving = false, emailError = "This email is already used")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, message = "Changes couldn't be saved. Try again.")
                }
            }
        }
    }

    /** Called after the snackbar is shown. */
    fun onSavedMessageShown() {
        _uiState.update { it.copy(message = null) }
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
    }
}