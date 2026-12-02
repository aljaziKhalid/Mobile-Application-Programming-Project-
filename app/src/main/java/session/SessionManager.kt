package com.mystiq.data.session

import com.mystiq.data.local.MystiqDatabase
import com.mystiq.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Remembers which user is signed in, so every screen reads and writes that user's data.
 *
 * Sign-in should call  SessionManager.login(user.userId)
 * Log out should call  SessionManager.logout()
 */
object SessionManager {

    private val _userId = MutableStateFlow<Long?>(null)
    val userId: StateFlow<Long?> = _userId.asStateFlow()

    private val mutex = Mutex()

    fun login(userId: Long) {
        _userId.value = userId
    }

    fun logout() {
        _userId.value = null
    }

    /**
     * Returns the signed-in user's id.
     * Until sign-in saves a real user, it falls back to a local demo account
     * so screens that need a user (Wishlist, User Info) can still be tested.
     */
    suspend fun currentUserIdOrDemo(db: MystiqDatabase): Long = mutex.withLock {
        _userId.value?.let { return@withLock it }

        val demoId = db.userDao().getUserByEmail(DEMO_EMAIL)?.userId
            ?: UserRepository(db, db.userDao(), db.userProfileDao())
                .registerUser(
                    fullName = "Demo User",
                    username = "demo",
                    email = DEMO_EMAIL,
                    password = DEMO_PASSWORD
                )
                .getOrThrow()

        _userId.value = demoId
        demoId
    }

    private const val DEMO_EMAIL = "demo@mystiq.app"
    private const val DEMO_PASSWORD = "demo1234"
}
