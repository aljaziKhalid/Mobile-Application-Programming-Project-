
package com.mystiq.ui.screens.WareTracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mystiq.data.local.dao.WearLogDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WearTrackerViewModel(
    private val wearLogDao: WearLogDao,
    private val userId: Long
) : ViewModel() {

    private val _uiState = MutableStateFlow(WearTrackerUiState())
    val uiState: StateFlow<WearTrackerUiState> = _uiState.asStateFlow()

    private val dateFormat = SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    )

    init {
        observeItems()
    }

    private fun observeItems() {
        viewModelScope.launch {
            wearLogDao.observeWearTrackerItems(userId).collect { rows ->

                val thirtyDaysAgo =
                    System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)

                val items = rows.map { row ->
                    val lastWornMillis = row.lastWornEpochMillis

                    WearItem(
                        id = row.clothingItemId,
                        name = row.name,
                        wearTimes = row.wearCount,
                        lastWorn = lastWornMillis?.let {
                            dateFormat.format(Date(it))
                        } ?: "Never",
                        isAlert = lastWornMillis == null ||
                                lastWornMillis < thirtyDaysAgo,
                        image = row.imageUri.orEmpty(),
                        lastWearLogId = row.lastWearLogId
                    )
                }

                _uiState.value = _uiState.value.copy(items = items)
            }
        }
    }

    fun updateLastWornDate(item: WearItem, dateText: String) {
        viewModelScope.launch {
            try {
                val parsedDate = dateFormat.parse(dateText)

                if (parsedDate == null) {
                    _uiState.value = _uiState.value.copy(
                        message = "Invalid date. Use dd MMM yyyy."
                    )
                    return@launch
                }

                val logId = item.lastWearLogId

                if (logId == null) {
                    _uiState.value = _uiState.value.copy(
                        message = "This item has no wear record to edit."
                    )
                    return@launch
                }

                wearLogDao.updateWearLogDate(
                    wearLogId = logId,
                    newDateMillis = parsedDate.time
                )

                _uiState.value = _uiState.value.copy(
                    message = "Wear date updated successfully."
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    message = "Couldn't update the wear date."
                )
            }
        }
    }

    fun deleteLastRecord(item: WearItem) {
        viewModelScope.launch {
            try {
                val logId = item.lastWearLogId

                if (logId == null) {
                    _uiState.value = _uiState.value.copy(
                        message = "There is no wear record to delete."
                    )
                    return@launch
                }

                wearLogDao.deleteWearLogById(logId)

                _uiState.value = _uiState.value.copy(
                    message = "Last wear record deleted."
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    message = "Couldn't delete the wear record."
                )
            }
        }
    }

    fun resetTracking(item: WearItem) {
        viewModelScope.launch {
            try {
                wearLogDao.clearWearLogsForItem(
                    userId = userId,
                    itemId = item.id
                )

                _uiState.value = _uiState.value.copy(
                    message = "Tracking reset successfully."
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    message = "Couldn't reset tracking."
                )
            }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}
