
package com.mystiq.ui.screens.WareTracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mystiq.data.local.dao.WearLogDao

class WearTrackerViewModelFactory(
    private val wearLogDao: WearLogDao,
    private val userId: Long
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(
                WearTrackerViewModel::class.java
            )
        ) {
            @Suppress("UNCHECKED_CAST")
            return WearTrackerViewModel(
                wearLogDao,
                userId
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}
