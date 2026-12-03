
package com.mystiq.ui.screens.WareTracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mystiq.data.local.dao.WearLogDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WearTrackerViewModel(
    private val wearLogDao: WearLogDao,
    private val userId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(WearTrackerUiState())
    val uiState: StateFlow<WearTrackerUiState> =
        _uiState.asStateFlow()

    init {
        observeItems()
    }

    private fun observeItems() {
        viewModelScope.launch {
            wearLogDao.observeWearTrackerItems(userId).collect { rows ->

                val thirtyDaysAgo =
                    System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)

                val dateFormat = SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale.getDefault()
                )

                val items = rows.map { row ->

                    val lastWornMillis = row.lastWornEpochMillis

                    WearItem(
                        name = row.name,
                        wearTimes = row.wearCount,
                        lastWorn = lastWornMillis?.let {
                            dateFormat.format(Date(it))
                        } ?: "Never",
                        isAlert = lastWornMillis == null ||
                                lastWornMillis < thirtyDaysAgo,
                        image = row.imageUri
                    )
                }

                _uiState.value = WearTrackerUiState(
                    items = items
                )
            }
        }
    }
}
