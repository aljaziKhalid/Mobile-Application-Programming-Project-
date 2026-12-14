
package com.mystiq.ui.screens.WareTracker

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mystiq.data.local.dao.WearLogDao

@Composable
fun WearTrackerRoute(
    wearLogDao: WearLogDao,
    userId: Long,
    onNavigateBack: () -> Unit,
    onHomeClick: () -> Unit,
    onClosetClick: () -> Unit,
    onAddClick: () -> Unit,
    onOutfitsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val factory = remember(wearLogDao, userId) {
        WearTrackerViewModelFactory(
            wearLogDao,
            userId
        )
    }

    val wearTrackerViewModel: WearTrackerViewModel = viewModel(
        key = "wear_tracker_$userId",
        factory = factory
    )

    val uiState by wearTrackerViewModel.uiState.collectAsState()

    BackHandler(onBack = onNavigateBack)

    WearTrackerScreen(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onEditDate = wearTrackerViewModel::updateLastWornDate,
        onDeleteRecord = wearTrackerViewModel::deleteLastRecord,
        onResetTracking = wearTrackerViewModel::resetTracking,
        onClearMessage = wearTrackerViewModel::clearMessage,
        onHomeClick = onHomeClick,
        onClosetClick = onClosetClick,
        onAddClick = onAddClick,
        onOutfitsClick = onOutfitsClick,
        onProfileClick = onProfileClick
    )
}
