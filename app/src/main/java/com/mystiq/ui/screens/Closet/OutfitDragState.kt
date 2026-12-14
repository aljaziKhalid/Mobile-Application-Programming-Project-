package com.mystiq.ui.screens.closet

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

/**
 * Holds the state of one in-progress drag from the clothing grid to the outfit drop zone.
 *.
 * All positions are in ROOT coordinates, so the grid card, the drop zone and the floating
 * "ghost" image can all be compared with each other regardless of where they sit on screen.
 */
@Stable
class OutfitDragState {

    var draggedItem by mutableStateOf<ClosetItemUi?>(null)
        private set

    /** Current finger position (root coordinates). */
    var fingerPosition by mutableStateOf(Offset.Zero)
        private set

    /** Bounds of the outfit drop zone (root coordinates). Set by the drop zone itself. */
    var dropZoneBounds by mutableStateOf(Rect.Zero)

    val isDragging: Boolean
        get() = draggedItem != null

    val isOverDropZone: Boolean
        get() = isDragging && dropZoneBounds.contains(fingerPosition)

    fun start(item: ClosetItemUi, position: Offset) {
        draggedItem = item
        fingerPosition = position
    }

    fun dragBy(delta: Offset) {
        fingerPosition += delta
    }

    /** Finger lifted. Calls [onDrop] only if it was released over the drop zone. */
    fun end(onDrop: (ClosetItemUi) -> Unit) {
        val item = draggedItem
        val dropped = item != null && dropZoneBounds.contains(fingerPosition)
        draggedItem = null
        if (dropped && item != null) onDrop(item)
    }

    fun cancel() {
        draggedItem = null
    }
}