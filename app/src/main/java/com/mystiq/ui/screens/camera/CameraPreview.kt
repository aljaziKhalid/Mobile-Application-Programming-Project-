
package com.mystiq.ui.screens.camera

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.io.File

@Composable
fun CameraPreview(
    hasPermission: Boolean,
    flashEnabled: Boolean,
    captureRequest: Int,
    onImageCaptured: (String) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    if (!hasPermission) {
        Text(
            text = "Camera permission is required",
            modifier = modifier
        )
        return
    }

    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val imageCapture = remember {
        ImageCapture.Builder().build()
    }

    LaunchedEffect(flashEnabled) {
        imageCapture.flashMode =
            if (flashEnabled) {
                ImageCapture.FLASH_MODE_ON
            } else {
                ImageCapture.FLASH_MODE_OFF
            }
    }

    DisposableEffect(lifecycleOwner, previewView) {
        val future = ProcessCameraProvider.getInstance(context)
        var provider: ProcessCameraProvider? = null
        var disposed = false

        val listener = Runnable {
            if (!disposed) {
                try {
                    val cameraProvider = future.get()
                    provider = cameraProvider

                    val preview = Preview.Builder()
                        .build()
                        .apply {
                            surfaceProvider = previewView.surfaceProvider
                        }

                    cameraProvider.unbindAll()

                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageCapture
                    )
                } catch (e: Exception) {
                    Log.e("CameraPreview", "Camera error", e)
                    onError(
                        e.message ?: "Could not start camera"
                    )
                }
            }
        }

        future.addListener(
            listener,
            ContextCompat.getMainExecutor(context)
        )

        onDispose {
            disposed = true
            provider?.unbindAll()
        }
    }

    LaunchedEffect(captureRequest) {
        if (captureRequest > 0) {
            capturePhoto(
                context = context,
                imageCapture = imageCapture,
                onSuccess = onImageCaptured,
                onError = onError
            )
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier.fillMaxSize()
    )
}

private fun capturePhoto(
    context: Context,
    imageCapture: ImageCapture,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit
) {
    val directory = File(context.filesDir, "clothing_images")
    if (!directory.exists() && !directory.mkdirs()) {
        onError("Could not create image folder")
        return
    }

    val photoFile = File(
        directory,
        "clothing_${System.currentTimeMillis()}.jpg"
    )

    val outputOptions =
        ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(
                outputFileResults: ImageCapture.OutputFileResults
            ) {
                onSuccess(Uri.fromFile(photoFile).toString())
            }

            override fun onError(
                exception: androidx.camera.core.ImageCaptureException
            ) {
                Log.e("CameraPreview", "Capture failed", exception)
                onError(
                    exception.message ?: "Could not capture image"
                )
            }
        }
    )
}
