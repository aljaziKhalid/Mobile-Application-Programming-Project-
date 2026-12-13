
package com.mystiq.ui.screens.Spread

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mystiq.data.repository.SpreadRepository

@Composable
fun SpreadRoute(
    repository: SpreadRepository,
    userId: Long,
    onNavigateBack: () -> Unit = {},
    onNavigateHome: () -> Unit = {},
    onNavigateWearTracker: () -> Unit = {}
) {
    val factory = remember(repository, userId) {
        SpreadViewModelFactory(
            repository = repository,
            userId = userId
        )
    }

    val spreadViewModel: SpreadViewModel = viewModel(
        key = "spread_$userId",
        factory = factory
    )

    val state by spreadViewModel.uiState.collectAsState()

    SpreadScreenContent(
        state = state,
        onBackClick = onNavigateBack,
        onHomeClick = onNavigateHome,
        onWearTrackerClick = onNavigateWearTracker
    )
}
