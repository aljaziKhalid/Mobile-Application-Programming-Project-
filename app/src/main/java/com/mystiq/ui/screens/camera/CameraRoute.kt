
package com.mystiq.ui.screens.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mystiq.ui.components.MystiqBottomBar
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

@Composable
fun CameraRoute(
    onBackClick: () -> Unit,
    onImageReady: (String) -> Unit,
    onCaptureClick: () -> Unit,
    onHomeClick: () -> Unit,
    onClosetClick: () -> Unit,
    onAddClick: () -> Unit,
    onOutfitsClick: () -> Unit,
    onProfileClick: () -> Unit,
    viewModel: CameraViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var cameraPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var captureRequest by remember {
        mutableIntStateOf(0)
    }

    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            cameraPermissionGranted = granted
        }

    LaunchedEffect(Unit) {
        if (!cameraPermissionGranted) {
            cameraPermissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    val galleryPicker =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            uri?.let {
                val savedUri = saveGalleryImage(
                    context = context,
                    sourceUri = it
                )

                if (savedUri != null) {
                    onImageReady(savedUri)
                } else {
                    Toast.makeText(
                        context,
                        "Could not save selected image",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

    Scaffold(
        bottomBar = {
            MystiqBottomBar(
                selectedTab = "add",
                onHomeClick = onHomeClick,
                onClosetClick = onClosetClick,
                onAddClick = onAddClick,
                onOutfitsClick = onOutfitsClick,
                onProfileClick = onProfileClick
            )
        }
    ) { innerPadding ->
        CameraScreen(
            uiState = uiState,
            hasCameraPermission = cameraPermissionGranted,
            captureRequest = captureRequest,
            onImageCaptured = onImageReady,
            onCameraError = { message ->
                Toast.makeText(
                    context,
                    message,
                    Toast.LENGTH_LONG
                ).show()
            },
            onBackClick = onBackClick,
            onFlashClick = viewModel::onFlashClick,
            onCaptureClick = {
                captureRequest++
            },
            onGalleryClick = {
                galleryPicker.launch("image/*")
            },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

private fun saveGalleryImage(
    context: Context,
    sourceUri: Uri
): String? {
    return try {
        val directory = File(
            context.filesDir,
            "clothing_images"
        )

        if (!directory.exists() && !directory.mkdirs()) {
            return null
        }

        val mimeType = context.contentResolver.getType(sourceUri)
        val extension = when (mimeType) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            "image/heic", "image/heif" -> "heic"
            else -> "jpg"
        }

        val destination = File(
            directory,
            "gallery_${UUID.randomUUID()}.$extension"
        )

        try {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destination).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
        } catch (e: Exception) {
            destination.delete()
            throw e
        }

        Uri.fromFile(destination).toString()
    } catch (e: Exception) {
        android.util.Log.e(
            "CameraRoute",
            "Failed to save gallery image",
            e
        )
        null
    }
}
