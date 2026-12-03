
package com.mystiq.ui.screens.WareTracker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mystiq.data.local.dao.WearLogDao

@Composable
fun WearTrackerRoute(
    wearLogDao: WearLogDao,
    userId: Long,
    onNavigateBack: () -> Unit = {},
    onHomeClick: () -> Unit = {},
    onClosetClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onOutfitsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val factory = androidx.compose.runtime.remember(
        wearLogDao,
        userId
    ) {
        WearTrackerViewModelFactory(
            wearLogDao,
            userId
        )
    }

    val viewModel: WearTrackerViewModel = viewModel(
        key = "wear_tracker_$userId",
        factory = factory
    )

    val state by viewModel.uiState.collectAsState()

    WearTrackerScreen(
        state = state,
        onBackClick = onNavigateBack,
        onHomeClick = onHomeClick,
        onClosetClick = onClosetClick,
        onAddClick = onAddClick,
        onOutfitsClick = onOutfitsClick,
        onProfileClick = onProfileClick
    )
}
