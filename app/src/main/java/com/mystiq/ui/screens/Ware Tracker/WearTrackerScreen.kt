
package com.mystiq.ui.screens.WareTracker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mystiq.ui.components.MystiqBottomBar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WearTrackerScreen(
    uiState: WearTrackerUiState,
    onBackClick: () -> Unit,
    onEditDate: (WearItem, String) -> Unit,
    onDeleteRecord: (WearItem) -> Unit,
    onResetTracking: (WearItem) -> Unit,
    onClearMessage: () -> Unit,
    onHomeClick: () -> Unit,
    onClosetClick: () -> Unit,
    onAddClick: () -> Unit,
    onOutfitsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.message) {
        uiState.message?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wear Tracker") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
        bottomBar = {
            MystiqBottomBar(
                selectedTab = "closet",
                onHomeClick = onHomeClick,
                onClosetClick = onClosetClick,
                onAddClick = onAddClick,
                onOutfitsClick = onOutfitsClick,
                onProfileClick = onProfileClick
            )
        }
    ) { innerPadding ->

        if (uiState.items.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Outlined.Checkroom,
                    contentDescription = null
                )
                Text("No clothing items to track yet.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Track how often you wear your clothes.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }

                items(
                    items = uiState.items,
                    key = { it.id }
                ) { item ->
                    WearItemCard(
                        item = item,
                        onEditDate = onEditDate,
                        onDeleteRecord = onDeleteRecord,
                        onResetTracking = onResetTracking
                    )
                }

                item {
                    Spacer(Modifier.padding(bottom = 12.dp))
                }
            }
        }
    }
}

@Composable
private fun WearItemCard(
    item: WearItem,
    onEditDate: (WearItem, String) -> Unit,
    onDeleteRecord: (WearItem) -> Unit,
    onResetTracking: (WearItem) -> Unit
) {
    var showEditDialog by remember(item.id) { mutableStateOf(false) }
    var showDeleteDialog by remember(item.id) { mutableStateOf(false) }
    var showResetDialog by remember(item.id) { mutableStateOf(false) }
    var dateText by remember(item.id, item.lastWorn) {
        mutableStateOf(item.lastWorn)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Checkroom,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 12.dp)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = if (item.isAlert) {
                            "Needs attention"
                        } else {
                            "Recently worn"
                        },
                        color = if (item.isAlert) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text("Times worn: ${item.wearTimes}")

            Text("Last worn: ${item.lastWorn}")

            Button(
                onClick = { showEditDialog = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = item.lastWearLogId != null
            ) {
                Text("Edit Last Worn Date")
            }

            OutlinedButton(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth(),
                enabled = item.lastWearLogId != null
            ) {
                Text("Delete Last Record")
            }

            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Tracking")
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Last Worn Date") },
            text = {
                Column {
                    Text("Enter date in this format: 14 Dec 2026")
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        label = { Text("Date") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEditDate(item, dateText)
                        showEditDialog = false
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Last Record?") },
            text = {
                Text("This will delete the most recent wear record for ${item.name}.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteRecord(item)
                        showDeleteDialog = false
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Tracking?") },
            text = {
                Text("All wear records for ${item.name} will be deleted. This cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetTracking(item)
                        showResetDialog = false
                    }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
