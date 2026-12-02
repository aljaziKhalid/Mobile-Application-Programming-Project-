
package com.mystiq.ui.screens.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import com.mystiq.ui.theme.MystiqBackground
import com.mystiq.ui.theme.MystiqField
import com.mystiq.ui.theme.MystiqText
import com.mystiq.ui.theme.SoftPink

@Composable
fun CameraScreen(
    uiState: CameraUiState,
    hasCameraPermission: Boolean,
    captureRequest: Int,
    onImageCaptured: (String) -> Unit,
    onCameraError: (String) -> Unit,
    onBackClick: () -> Unit,
    onFlashClick: () -> Unit,
    onCaptureClick: () -> Unit,
    onGalleryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MystiqBackground)
            .padding(20.dp)
    ) {
        TextButton(onClick = onBackClick) {
            Text("← Back", color = SoftPink)
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(18.dp),
            color = MystiqField
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Put the clothing item in the box\n" +
                            "and make sure it's clearly visible",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    color = MystiqText
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 16.dp)
                        .background(
                            Color.White,
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            2.dp,
                            MystiqText,
                            RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    CameraPreview(
                        hasPermission = hasCameraPermission,
                        flashEnabled = uiState.flashEnabled,
                        captureRequest = captureRequest,
                        onImageCaptured = onImageCaptured,
                        onError = onCameraError,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onFlashClick) {
                        Text(
                            text = if (uiState.flashEnabled)
                                "⚡ On" else "⚡ Off",
                            color = MystiqText
                        )
                    }

                    Button(
                        onClick = onCaptureClick,
                        enabled = hasCameraPermission,
                        modifier = Modifier.size(68.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MystiqText,
                            contentColor = MystiqField
                        )
                    ) {
                        Text("●")
                    }

                    TextButton(onClick = onGalleryClick) {
                        Text("Gallery", color = MystiqText)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Camera",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            color = SoftPink
        )
    }
}
