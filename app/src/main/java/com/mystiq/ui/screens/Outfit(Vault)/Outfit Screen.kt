package com.example.mystic.vault

import androidx.compose.runtime.Composable
import com.example.mystic.outfit.OutfitRoute

/**
 * The old "Vault" screen used hard-coded placeholder outfits.
 * It now just forwards to the real Outfit screen (saved outfits from Room),
 * so any navigation that still points at VaultRoute keeps working.
 *
 * If nothing in your NavHost references VaultRoute any more, you can delete this file.
 */
@Composable
fun VaultRoute(onBackClick: () -> Unit = {}) {
    OutfitRoute(onBackClick = onBackClick)
}