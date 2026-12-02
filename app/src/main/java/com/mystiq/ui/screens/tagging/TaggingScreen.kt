
package com.mystiq.ui.screens.tagging

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

import com.mystiq.ui.theme.MystiqBackground
import com.mystiq.ui.theme.MystiqField
import com.mystiq.ui.theme.MystiqText

@Composable
fun TaggingScreen(
    uiState: TaggingUiState,
    onBackClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onColorChange: (String) -> Unit,
    onBrandChange: (String) -> Unit,
    onAddItemClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = MystiqText,
        unfocusedTextColor = MystiqText,
        focusedContainerColor = MystiqField,
        unfocusedContainerColor = MystiqField,
        focusedBorderColor = MystiqText,
        unfocusedBorderColor = MystiqText.copy(alpha = 0.5f),
        focusedLabelColor = MystiqText,
        unfocusedLabelColor = MystiqText
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MystiqBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        TextButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text(
                text = "←",
                color = MystiqText
            )
        }

        Text(
            text = "Tag your clothing item",
            style = MaterialTheme.typography.titleLarge,
            color = MystiqText
        )

        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(
                    MystiqField,
                    RoundedCornerShape(8.dp)
                )
                .border(
                    2.dp,
                    MystiqText,
                    RoundedCornerShape(8.dp)
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!uiState.imageUri.isNullOrBlank()) {
                AsyncImage(
                    model = Uri.parse(uiState.imageUri),
                    contentDescription = "Selected clothing image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(
                    text = "Clothing item image",
                    color = MystiqText
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = uiState.name,
            onValueChange = onNameChange,
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = fieldColors
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.category,
            onValueChange = onCategoryChange,
            label = { Text("Category") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = fieldColors
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.color,
            onValueChange = onColorChange,
            label = { Text("Color") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = fieldColors
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = uiState.brand,
            onValueChange = onBrandChange,
            label = { Text("Brand") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(8.dp),
            colors = fieldColors
        )

        uiState.errorMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onAddItemClick,
            enabled = !uiState.isSaving && !uiState.isSaved,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MystiqText,
                contentColor = MystiqField
            )
        ) {
            Text(
                text = if (uiState.isSaving) {
                    "Saving..."
                } else {
                    "Add item"
                }
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}
