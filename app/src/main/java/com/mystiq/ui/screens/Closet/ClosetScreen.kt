package com.mystiq.ui.screens.closet

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.mystiq.ui.components.MystiqBottomBar
import com.mystiq.ui.theme.Mystiq_FinalTheme
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ClosetScreen(
    uiState: ClosetUiState,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRetryClick: () -> Unit,
    onAddItemClick: () -> Unit,
    onStatsClick: () -> Unit,
    onWearTrackerClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onItemClick: (Long) -> Unit,
    onMarkWornClick: (Long) -> Unit,
    onHomeClick: () -> Unit,
    onOutfitsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onWishlistClick: () -> Unit = {},
    onAddToOutfit: (Long) -> Unit = {},
    onRemoveFromOutfit: (Long) -> Unit = {},
    onClearOutfit: () -> Unit = {},
    onSaveOutfit: () -> Unit = {},
    onSnackbarShown: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val dragState = remember { OutfitDragState() }
    val snackbarHostState = remember { SnackbarHostState() }
    var rootOffset by remember { mutableStateOf(Offset.Zero) }

    // Show one-shot messages ("Outfit saved", errors) as a snackbar.
    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onSnackbarShown()
        }
    }

    // The outer Box lets the floating "ghost" image be drawn above the whole Scaffold.
    Box(
        modifier = modifier.onGloballyPositioned { rootOffset = it.positionInRoot() }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                MystiqBottomBar(
                    selectedTab = "closet",
                    onHomeClick = onHomeClick,
                    onClosetClick = {},
                    onAddClick = onAddItemClick,
                    onOutfitsClick = onOutfitsClick,
                    onProfileClick = onProfileClick
                )
            }
        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {

                ClosetHeader(
                    onBackClick = onBackClick,
                    onWishlistClick = onWishlistClick,
                    onStatsClick = onStatsClick,
                    onAddClick = onAddItemClick
                )

                Spacer(Modifier.height(12.dp))

                SearchRow(
                    query = uiState.searchQuery,
                    onQueryChange = onSearchQueryChange,
                    onCategoriesClick = onCategoriesClick
                )

                OutfitDropZone(
                    outfitItems = uiState.outfitItems,
                    isDragging = dragState.isDragging,
                    isHighlighted = dragState.isOverDropZone,
                    isSaving = uiState.isSavingOutfit,
                    canSave = uiState.canSaveOutfit,
                    onBoundsChanged = { dragState.dropZoneBounds = it },
                    onWearTrackerClick = onWearTrackerClick,
                    onOutfitsClick = onOutfitsClick,
                    onRemoveItem = onRemoveFromOutfit,
                    onClearClick = onClearOutfit,
                    onSaveClick = onSaveOutfit
                )

                SectionTitle("My Clothing Items")

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        uiState.isLoading -> {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        uiState.errorMessage != null -> {
                            ErrorState(
                                message = uiState.errorMessage,
                                onRetryClick = onRetryClick
                            )
                        }

                        uiState.items.isEmpty() -> {
                            EmptyClosetState(
                                onScanClick = onAddItemClick
                            )
                        }

                        uiState.visibleItems.isEmpty() -> {
                            Text(
                                text = "No items match \"${uiState.searchQuery}\"",
                                color = MaterialTheme.colorScheme.onBackground.copy(
                                    alpha = 0.85f
                                )
                            )
                        }

                        else -> {
                            ClothingGrid(
                                items = uiState.visibleItems,
                                outfitItemIds = uiState.outfitItems.map { it.id }.toSet(),
                                dragState = dragState,
                                onItemClick = onItemClick,
                                onMarkWornClick = onMarkWornClick,
                                onAddToOutfit = onAddToOutfit
                            )
                        }
                    }
                }
            }
        }

        // Floating copy of the picture that follows the finger while dragging.
        dragState.draggedItem?.let { dragged ->
            DragGhost(
                item = dragged,
                fingerPosition = dragState.fingerPosition,
                rootOffset = rootOffset
            )
        }
    }
}

@Composable
private fun ClosetHeader(
    onBackClick: () -> Unit,
    onWishlistClick: () -> Unit,
    onStatsClick: () -> Unit,
    onAddClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        IconButton(onClick = onBackClick) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
            )
        }

        Text(
            text = "Closet",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )

        SquareIconButton(
            Icons.Outlined.FavoriteBorder,
            "Wishlist",
            onWishlistClick
        )

        Spacer(Modifier.width(8.dp))

        SquareIconButton(
            Icons.Filled.BarChart,
            "Closet statistics",
            onStatsClick
        )

        Spacer(Modifier.width(8.dp))

        SquareIconButton(
            Icons.Filled.Add,
            "Add item",
            onAddClick
        )
    }
}

@Composable
private fun SquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    FilledIconButton(
        onClick = onClick,
        modifier = modifier.size(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary
        )
    ) {
        Icon(
            icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(30.dp)
        )
    }
}

@Composable
private fun SearchRow(
    query: String,
    onQueryChange: (String) -> Unit,
    onCategoriesClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.weight(1f),
            placeholder = {
                Text("Search")
            },
            leadingIcon = {
                Icon(
                    Icons.Filled.Search,
                    contentDescription = null
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceVariant,
                unfocusedContainerColor = colors.surfaceVariant,
                focusedTextColor = colors.onSurfaceVariant,
                unfocusedTextColor = colors.onSurfaceVariant,
                focusedPlaceholderColor = colors.onSurfaceVariant.copy(alpha = 0.6f),
                unfocusedPlaceholderColor = colors.onSurfaceVariant.copy(alpha = 0.6f),
                focusedLeadingIconColor = colors.onSurfaceVariant,
                unfocusedLeadingIconColor = colors.onSurfaceVariant,
                cursorColor = colors.onSurfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )

        FilledTonalButton(
            onClick = onCategoriesClick,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colors.surfaceVariant,
                contentColor = colors.onSurfaceVariant
            )
        ) {
            Icon(
                Icons.Filled.SwapVert,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )

            Spacer(Modifier.width(4.dp))

            Text("Categories")
        }
    }
}

// =============================================================================================
// Outfit builder: drop zone, tray, thumbnails, drag ghost
// =============================================================================================

/**
 * The body preview + the tray of dropped items. The whole thing is the drop target:
 * it lights up while a dragged item is over it.
 */
@Composable
private fun OutfitDropZone(
    outfitItems: List<ClosetItemUi>,
    isDragging: Boolean,
    isHighlighted: Boolean,
    isSaving: Boolean,
    canSave: Boolean,
    onBoundsChanged: (Rect) -> Unit,
    onWearTrackerClick: () -> Unit,
    onOutfitsClick: () -> Unit,
    onRemoveItem: (Long) -> Unit,
    onClearClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)

    val borderColor by animateColorAsState(
        targetValue = when {
            isHighlighted -> colors.primary
            isDragging -> colors.primary.copy(alpha = 0.45f)
            else -> Color.Transparent
        },
        label = "dropZoneBorder"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { onBoundsChanged(it.boundsInRoot()) }
            .clip(shape)
            .background(
                if (isHighlighted) colors.primary.copy(alpha = 0.08f) else Color.Transparent
            )
            .border(2.dp, borderColor, shape)
    ) {
        BodyPreview(
            onWearTrackerClick = onWearTrackerClick,
            onOutfitsClick = onOutfitsClick
        )

        OutfitTray(
            outfitItems = outfitItems,
            isSaving = isSaving,
            canSave = canSave,
            onRemoveItem = onRemoveItem,
            onClearClick = onClearClick,
            onSaveClick = onSaveClick
        )
    }
}

@Composable
private fun BodyPreview(
    onWearTrackerClick: () -> Unit,
    onOutfitsClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
    ) {

        Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier
                .size(170.dp)
                .align(Alignment.Center)
        )

        SquareIconButton(
            icon = Icons.Filled.AutoAwesome,
            contentDescription = "Outfits",
            onClick = onOutfitsClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 8.dp)
        )

        Surface(
            onClick = onWearTrackerClick,
            shape = RoundedCornerShape(16.dp),
            color = colors.tertiaryContainer,
            contentColor = colors.onTertiaryContainer,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 8.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Outlined.EventAvailable,
                    contentDescription = null
                )

                Text(
                    "Wear\nTracker",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun OutfitTray(
    outfitItems: List<ClosetItemUi>,
    isSaving: Boolean,
    canSave: Boolean,
    onRemoveItem: (Long) -> Unit,
    onClearClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    if (outfitItems.isEmpty()) {
        Text(
            text = "Long-press an item and drag it here to build an outfit",
            style = MaterialTheme.typography.labelMedium,
            color = colors.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        )
        return
    }

    Column(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 8.dp, end = 8.dp)
            ) {
                items(
                    items = outfitItems,
                    key = { it.id }
                ) { item ->
                    OutfitThumbnail(
                        item = item,
                        onRemoveClick = { onRemoveItem(item.id) }
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {

                Button(
                    onClick = onSaveClick,
                    enabled = canSave,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = colors.onPrimary
                        )
                    } else {
                        Text("Save outfit")
                    }
                }

                TextButton(onClick = onClearClick) {
                    Text("Clear")
                }
            }
        }

        if (outfitItems.size < MIN_OUTFIT_ITEMS) {
            Text(
                text = "Add at least $MIN_OUTFIT_ITEMS items to save",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onBackground.copy(alpha = 0.7f),
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun OutfitThumbnail(
    item: ClosetItemUi,
    onRemoveClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Box(modifier = Modifier.size(58.dp)) {

        ItemImage(
            imageUri = item.imageUri,
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceVariant),
            placeholderTint = colors.onSurfaceVariant.copy(alpha = 0.6f)
        )

        Surface(
            onClick = onRemoveClick,
            shape = CircleShape,
            color = colors.primary,
            contentColor = colors.onPrimary,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 6.dp, y = (-6).dp)
                .size(22.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Remove ${item.name} from outfit",
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun DragGhost(
    item: ClosetItemUi,
    fingerPosition: Offset,
    rootOffset: Offset
) {
    val ghostSize = 84.dp
    val halfSizePx = with(LocalDensity.current) { ghostSize.toPx() / 2f }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 12.dp,
        modifier = Modifier
            .size(ghostSize)
            .offset {
                IntOffset(
                    x = (fingerPosition.x - rootOffset.x - halfSizePx).roundToInt(),
                    y = (fingerPosition.y - rootOffset.y - halfSizePx).roundToInt()
                )
            }
            .graphicsLayer { alpha = 0.92f }
    ) {
        ItemImage(
            imageUri = item.imageUri,
            modifier = Modifier.fillMaxSize(),
            placeholderTint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

// =============================================================================================
// Closet grid..
// =============================================================================================

@Composable
private fun SectionTitle(title: String) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall
        )

        Spacer(Modifier.width(12.dp))

        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 2.dp,
            color = colors.onBackground.copy(alpha = 0.5f)
        )
    }
}

@Composable
private fun EmptyClosetState(onScanClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector = Icons.Outlined.Checkroom,
            contentDescription = null,
            tint = colors.onBackground.copy(alpha = 0.85f),
            modifier = Modifier.size(96.dp)
        )

        Text(
            text = "Your closet is empty",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Start building your digital wardrobe\nby adding your first clothing item",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onBackground.copy(alpha = 0.85f),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onScanClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary
            )
        ) {
            Icon(
                Icons.Outlined.CameraAlt,
                contentDescription = null
            )

            Spacer(Modifier.width(10.dp))

            Text(
                "Scan your first item",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetryClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.errorContainer,
        contentColor = colors.onErrorContainer
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 20.dp,
                vertical = 12.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                message,
                color = colors.onErrorContainer
            )

            TextButton(onClick = onRetryClick) {
                Text(
                    "Try again",
                    color = colors.onErrorContainer
                )
            }
        }
    }
}

@Composable
private fun ClothingGrid(
    items: List<ClosetItemUi>,
    outfitItemIds: Set<Long>,
    dragState: OutfitDragState,
    onItemClick: (Long) -> Unit,
    onMarkWornClick: (Long) -> Unit,
    onAddToOutfit: (Long) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(
            items = items,
            key = { it.id }
        ) { item ->

            DraggableClothingItemCard(
                item = item,
                isInOutfit = item.id in outfitItemIds,
                dragState = dragState,
                onClick = { onItemClick(item.id) },
                onMarkWornClick = { onMarkWornClick(item.id) },
                onAddToOutfit = { onAddToOutfit(item.id) }
            )
        }
    }
}

/**
 * Wraps a clothing card so it can be long-pressed and dragged onto the outfit drop zone.
 * A normal tap and the "Mark as worn" button keep working as before.
 */
@Composable
private fun DraggableClothingItemCard(
    item: ClosetItemUi,
    isInOutfit: Boolean,
    dragState: OutfitDragState,
    onClick: () -> Unit,
    onMarkWornClick: () -> Unit,
    onAddToOutfit: () -> Unit
) {
    var cardOrigin by remember { mutableStateOf(Offset.Zero) }
    val haptics = LocalHapticFeedback.current

    val currentItem by rememberUpdatedState(item)
    val currentOnDrop by rememberUpdatedState(onAddToOutfit)

    val isBeingDragged = dragState.draggedItem?.id == item.id

    Box(
        modifier = Modifier
            .onGloballyPositioned { cardOrigin = it.positionInRoot() }
            .graphicsLayer { alpha = if (isBeingDragged) 0.35f else 1f }
            .semantics {
                // Alternative to drag & drop for TalkBack / switch users.
                customActions = listOf(
                    CustomAccessibilityAction("Add to outfit") {
                        onAddToOutfit()
                        true
                    }
                )
            }
            .pointerInput(item.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { localOffset ->
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        dragState.start(currentItem, cardOrigin + localOffset)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        dragState.dragBy(dragAmount)
                    },
                    onDragEnd = {
                        dragState.end { currentOnDrop() }
                    },
                    onDragCancel = {
                        dragState.cancel()
                    }
                )
            }
    ) {
        ClothingItemCard(
            item = item,
            isInOutfit = isInOutfit,
            onClick = onClick,
            onMarkWornClick = onMarkWornClick
        )
    }
}

@Composable
private fun ClothingItemCard(
    item: ClosetItemUi,
    isInOutfit: Boolean,
    onClick: () -> Unit,
    onMarkWornClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceVariant,
            contentColor = colors.onSurfaceVariant
        )
    ) {
        Column {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                ItemImage(
                    imageUri = item.imageUri,
                    modifier = Modifier.fillMaxSize(),
                    placeholderTint = colors.onSurfaceVariant.copy(alpha = 0.6f)
                )

                // Small check badge on items that are already in the outfit.
                if (isInOutfit) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primary,
                        contentColor = colors.onPrimary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "In outfit",
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(
                    horizontal = 8.dp,
                    vertical = 6.dp
                )
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.7f)
                )

                Spacer(Modifier.height(6.dp))

                FilledTonalButton(
                    onClick = onMarkWornClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mark as worn")
                }
            }
        }
    }
}

// =============================================================================================
// Item picture loading (no image library needed)
// =============================================================================================

/**
 * Shows the clothing picture from [imageUri], or the hanger icon if there is no picture
 * (or it can't be read). Decoding happens off the main thread and is down-sampled.
 *
 * If your project already uses Coil, you can replace the body with AsyncImage.
 */
@Composable
private fun ItemImage(
    imageUri: String?,
    modifier: Modifier = Modifier,
    placeholderTint: Color
) {
    val context = LocalContext.current

    val bitmap by produceState<ImageBitmap?>(initialValue = null, imageUri) {
        value = if (imageUri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                decodeSampledBitmap(context, imageUri, targetPx = 320)
            }
        }
    }

    val loaded = bitmap

    if (loaded != null) {
        Image(
            bitmap = loaded,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.Checkroom,
                contentDescription = null,
                tint = placeholderTint
            )
        }
    }
}

private fun decodeSampledBitmap(
    context: Context,
    uriString: String,
    targetPx: Int
): ImageBitmap? = try {
    val uri = Uri.parse(uriString).let {
        // A bare file path has no scheme; treat it as a file.
        if (it.scheme == null) Uri.fromFile(File(uriString)) else it
    }
    val resolver = context.contentResolver

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

    var sampleSize = 1
    while (
        bounds.outWidth / (sampleSize * 2) >= targetPx &&
        bounds.outHeight / (sampleSize * 2) >= targetPx
    ) {
        sampleSize *= 2
    }

    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    resolver.openInputStream(uri)
        ?.use { BitmapFactory.decodeStream(it, null, options) }
        ?.asImageBitmap()
} catch (e: Exception) {
    null
}

// ---------- Previews ----------

@Composable
private fun PreviewScreen(state: ClosetUiState) {
    Mystiq_FinalTheme {
        ClosetScreen(
            uiState = state,
            onBackClick = {},
            onSearchQueryChange = {},
            onRetryClick = {},
            onAddItemClick = {},
            onStatsClick = {},
            onWearTrackerClick = {},
            onCategoriesClick = {},
            onItemClick = {},
            onMarkWornClick = {},
            onHomeClick = {},
            onOutfitsClick = {},
            onProfileClick = {}
        )
    }
}

@Preview(name = "Empty", showBackground = true, heightDp = 800)
@Composable
private fun ClosetEmptyPreview() =
    PreviewScreen(ClosetUiState(isLoading = false))

@Preview(name = "Loading", showBackground = true, heightDp = 800)
@Composable
private fun ClosetLoadingPreview() =
    PreviewScreen(ClosetUiState(isLoading = true))

@Preview(name = "Error", showBackground = true, heightDp = 800)
@Composable
private fun ClosetErrorPreview() =
    PreviewScreen(
        ClosetUiState(
            isLoading = false,
            errorMessage = "Your closet couldn't be loaded."
        )
    )

@Preview(name = "Content", showBackground = true, heightDp = 800)
@Composable
private fun ClosetContentPreview() =
    PreviewScreen(
        ClosetUiState(
            isLoading = false,
            items = listOf(
                ClosetItemUi(1, "White shirt", "Tops"),
                ClosetItemUi(2, "Blue jeans", "Bottoms"),
                ClosetItemUi(3, "Black boots", "Shoes")
            )
        )
    )

@Preview(name = "Outfit in progress", showBackground = true, heightDp = 800)
@Composable
private fun ClosetOutfitPreview() {
    val shirt = ClosetItemUi(1, "White shirt", "Tops")
    val jeans = ClosetItemUi(2, "Blue jeans", "Bottoms")
    val boots = ClosetItemUi(3, "Black boots", "Shoes")

    PreviewScreen(
        ClosetUiState(
            isLoading = false,
            items = listOf(shirt, jeans, boots),
            outfitItems = listOf(shirt, jeans)
        )
    )
}