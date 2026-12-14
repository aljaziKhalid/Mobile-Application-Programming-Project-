package com.mystiq.ui.screens.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mystiq.R
import com.mystiq.data.local.DatabaseProvider
import com.mystiq.data.local.dao.OutfitDao
import com.mystiq.data.repository.HomeRepository
import com.mystiq.data.repository.OutfitRepository
import com.mystiq.data.session.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: HomeRepository,
    private val outfitRepository: OutfitRepository,
    private val outfitDao: OutfitDao,
    context: Context
) : ViewModel() {

    private val appContext = context.applicationContext

    private val _uiState = MutableStateFlow(
        HomeUiState(isLoading = true)
    )

    val uiState: StateFlow<HomeUiState> =
        _uiState.asStateFlow()

    private var loadJob: Job? = null

    companion object {
        private const val RECENT_ITEMS_LIMIT = 5
        private const val RECENT_OUTFITS_LIMIT = 5
    }

    init {
        loadRecentOutfits()
    }

    fun loadRecentOutfits() {

        loadJob?.cancel()

        _uiState.value = HomeUiState(
            isLoading = true
        )

        loadJob = viewModelScope.launch {

            SessionManager.userId.collectLatest { userId ->

                if (userId == null) {

                    _uiState.value = HomeUiState(
                        isLoading = false,
                        errorMessage = appContext.getString(
                            R.string.home_session_error
                        )
                    )

                    return@collectLatest
                }

                _uiState.value = HomeUiState(
                    isLoading = true
                )

                try {

                    combine(
                        repository.observeClothing(userId),
                        outfitRepository.observeSavedOutfits(userId),
                        outfitRepository.observeDraftCount(userId)
                    ) { clothing, savedOutfits, draftCount ->

                        val recentItems = clothing
                            .take(RECENT_ITEMS_LIMIT)
                            .map { item ->

                                HomeClothingPreview(
                                    id = item.id,
                                    name = item.name,
                                    category = item.category,
                                    imageUri = item.imageUri
                                )
                            }

                        val clothingById = clothing.associateBy { it.id }

                        val recentOutfits = savedOutfits
                            .take(RECENT_OUTFITS_LIMIT)
                            .map { outfit ->

                                val itemIds = outfitDao.getOutfitClothingIds(
                                    outfitId = outfit.outfitId,
                                    userId = userId
                                )

                                HomeOutfitPreview(
                                    id = outfit.outfitId,
                                    name = appContext.getString(
                                        R.string.home_outfit_name,
                                        outfit.outfitId
                                    ),
                                    imageUris = itemIds.mapNotNull {
                                        clothingById[it]
                                    }.map { it.imageUri },
                                    itemCount = itemIds.size
                                )
                            }

                        HomeUiState(
                            isLoading = false,
                            clothingCount = clothing.size,
                            outfitCount = savedOutfits.size,
                            archivedCount = draftCount,
                            recentItems = recentItems,
                            recentOutfits = recentOutfits,
                            errorMessage = null
                        )

                    }.collect { state ->

                        if (
                            SessionManager.userId.value == userId
                        ) {
                            _uiState.value = state
                        }
                    }

                } catch (e: CancellationException) {
                    throw e

                } catch (_: Exception) {

                    if (
                        SessionManager.userId.value == userId
                    ) {

                        _uiState.value = HomeUiState(
                            isLoading = false,
                            errorMessage = appContext.getString(
                                R.string.home_load_error
                            )
                        )
                    }
                }
            }
        }
    }
}

class HomeViewModelFactory(
    private val repository: HomeRepository,
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                HomeViewModel::class.java
            )
        ) {

            val outfitDao = DatabaseProvider
                .getDatabase(context.applicationContext)
                .outfitDao()

            val outfitRepository = OutfitRepository(outfitDao)

            return HomeViewModel(
                repository = repository,
                outfitRepository = outfitRepository,
                outfitDao = outfitDao,
                context = context
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}