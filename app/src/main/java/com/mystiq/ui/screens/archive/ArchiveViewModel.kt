package com.mystiq.ui.screens.archive

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mystiq.R
import com.mystiq.data.repository.OutfitRepository
import com.mystiq.data.session.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ArchiveViewModel(
    private val repository: OutfitRepository,
    context: Context
) : ViewModel() {

    private val appContext = context.applicationContext

    private val _uiState = mutableStateOf(
        ArchiveUIState(isLoading = true)
    )

    val uiState: State<ArchiveUIState> = _uiState

    private var loadJob: Job? = null
    private var deleteJob: Job? = null

    private var activeUserId: Long? = null
    private var sessionVersion = 0

    init {
        loadArchive()
    }

    fun loadArchive() {

        loadJob?.cancel()
        deleteJob?.cancel()

        sessionVersion++
        activeUserId = null

        _uiState.value = ArchiveUIState(
            isLoading = true
        )

        loadJob = viewModelScope.launch {

            SessionManager.userId.collectLatest { userId ->

                sessionVersion++
                deleteJob?.cancel()
                activeUserId = userId

                _uiState.value = ArchiveUIState(
                    isLoading = true
                )

                if (userId == null) {

                    _uiState.value = ArchiveUIState(
                        isLoading = false,
                        errorMessage = appContext.getString(
                            R.string.home_session_error
                        )
                    )

                    return@collectLatest
                }

                try {

                    repository.observeDraftCategories(userId)
                        .collect { rows ->

                            if (
                                SessionManager.userId.value != userId
                            ) {
                                return@collect
                            }

                            val drafts = rows
                                .groupBy { it.outfitId }
                                .map { (id, items) ->

                                    val categories = items
                                        .mapNotNull {
                                            it.categoryName
                                        }
                                        .map { it.trim() }
                                        .filter {
                                            it.isNotEmpty()
                                        }
                                        .distinct()

                                    ArchivedOutfit(
                                        id = id,
                                        name = appContext.getString(
                                            R.string.archive_draft_name,
                                            id
                                        ),
                                        categoryNames = categories
                                    )
                                }
                                .sortedByDescending { it.id }

                            val currentState = _uiState.value

                            val availableCategories = drafts
                                .flatMap { it.allCategories }

                            _uiState.value = currentState.copy(
                                archivedOutfits = drafts,
                                isLoading = false,
                                errorMessage = null,

                                selectedCategory =
                                    currentState.selectedCategory
                                        ?.takeIf {
                                            it in availableCategories
                                        },

                                pendingDeleteId =
                                    currentState.pendingDeleteId
                                        ?.takeIf { id ->
                                            drafts.any { it.id == id }
                                        }
                            )
                        }

                } catch (e: CancellationException) {
                    throw e

                } catch (_: Exception) {

                    if (SessionManager.userId.value == userId) {

                        _uiState.value = _uiState.value.copy(
                            archivedOutfits = emptyList(),
                            isLoading = false,
                            pendingDeleteId = null,
                            errorMessage = appContext.getString(
                                R.string.archive_load_error
                            )
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {

        _uiState.value = _uiState.value.copy(
            searchQuery = query
        )
    }

    fun onCategorySelected(category: String?) {

        _uiState.value = _uiState.value.copy(
            selectedCategory = category
        )
    }

    fun clearFilters() {

        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            selectedCategory = null
        )
    }

    fun requestDelete(id: Int) {

        val userId = activeUserId ?: return

        if (SessionManager.userId.value != userId) return

        if (_uiState.value.isDeleting) return

        if (_uiState.value.archivedOutfits.none {
                it.id == id
            }
        ) {
            return
        }

        _uiState.value = _uiState.value.copy(
            pendingDeleteId = id
        )
    }

    fun dismissDelete() {

        if (_uiState.value.isDeleting) return

        _uiState.value = _uiState.value.copy(
            pendingDeleteId = null
        )
    }

    fun confirmDelete() {

        val id = _uiState.value.pendingDeleteId ?: return

        removeOutfit(id)
    }

    private fun removeOutfit(id: Int) {

        val userId = activeUserId ?: return

        if (SessionManager.userId.value != userId) return

        if (_uiState.value.isDeleting) return

        val currentSession = sessionVersion

        _uiState.value = _uiState.value.copy(
            isDeleting = true,
            feedbackMessageRes = null
        )

        deleteJob = viewModelScope.launch {

            try {

                val deleted = repository.deleteDraft(
                    outfitId = id,
                    userId = userId
                )

                if (
                    sessionVersion == currentSession &&
                    SessionManager.userId.value == userId
                ) {

                    _uiState.value = _uiState.value.copy(
                        pendingDeleteId = null,
                        feedbackMessageRes = if (deleted) {
                            R.string.archive_delete_success
                        } else {
                            R.string.archive_delete_error
                        }
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (_: Exception) {

                if (
                    sessionVersion == currentSession &&
                    SessionManager.userId.value == userId
                ) {

                    _uiState.value = _uiState.value.copy(
                        pendingDeleteId = null,
                        feedbackMessageRes =
                            R.string.archive_delete_error
                    )
                }

            } finally {

                if (
                    sessionVersion == currentSession &&
                    SessionManager.userId.value == userId
                ) {

                    _uiState.value = _uiState.value.copy(
                        isDeleting = false
                    )
                }
            }
        }
    }

    fun clearFeedback() {

        _uiState.value = _uiState.value.copy(
            feedbackMessageRes = null
        )
    }
}

class ArchiveViewModelFactory(
    private val repository: OutfitRepository,
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                ArchiveViewModel::class.java
            )
        ) {

            return ArchiveViewModel(
                repository = repository,
                context = context
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}