package com.example.moviediary.ui.camera

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.moviediary.ui.AppViewModelProvider
import kotlinx.coroutines.launch
import java.io.File

/**
 * CameraX screen: live preview + capture. The photo is saved to the app's private
 * storage and its path is stored on the movie in Room. The Detail screen then shows it.
 */
@Composable
fun CameraScreen(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CameraViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    // Unavailable hardware: some devices have no camera at all
    val hasCamera = remember { context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY) }

    // PERMISSION: check if already granted, otherwise ask
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }
    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    // The ImageCapture "use case" that actually takes the picture
    val imageCapture = remember { ImageCapture.Builder().build() }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    when {
        !hasCamera -> MessageWithButton(
            message = "This device has no camera.",
            buttonText = "Go back",
            onClick = onDone,
            modifier = modifier
        )

        !hasPermission -> MessageWithButton(
            message = "Camera permission is needed to take a photo.",
            buttonText = "Grant permission",
            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            modifier = modifier
        )

        else -> Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // PREVIEW: PreviewView is a classic Android View, so we put it in Compose with AndroidView
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    startCamera(ctx, lifecycleOwner, previewView, imageCapture)
                    previewView
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            val error = errorMessage
            if (error != null) {
                Text(text = error, color = MaterialTheme.colorScheme.error)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onDone, modifier = Modifier.weight(1f)) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        isSaving = true
                        errorMessage = null
                        // CAPTURE
                        takePhoto(
                            context = context,
                            imageCapture = imageCapture,
                            onPhotoSaved = { path ->
                                coroutineScope.launch {
                                    viewModel.savePhoto(path)
                                    onDone()
                                }
                            },
                            onPhotoError = { message ->
                                isSaving = false
                                errorMessage = message
                            }
                        )
                    },
                    enabled = !isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isSaving) "Saving..." else "Take photo")
                }
            }
        }
    }
}

/**
 * Connects the camera to the preview and to ImageCapture.
 * bindToLifecycle = CameraX opens/closes the camera automatically with the screen's lifecycle.
 */
private fun startCamera(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    previewView: PreviewView,
    imageCapture: ImageCapture
) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    cameraProviderFuture.addListener({
        val cameraProvider = cameraProviderFuture.get()
        val preview = Preview.Builder().build()
        preview.setSurfaceProvider(previewView.surfaceProvider)

        try {
            // Use the back camera if there is one, otherwise the front camera
            val cameraSelector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                CameraSelector.DEFAULT_BACK_CAMERA
            } else {
                CameraSelector.DEFAULT_FRONT_CAMERA
            }
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageCapture)
        } catch (e: Exception) {
            Log.e("CameraScreen", "Could not start the camera", e)
        }
    }, ContextCompat.getMainExecutor(context))
}

/** Saves the photo to a new file in the app's private folder. */
private fun takePhoto(
    context: Context,
    imageCapture: ImageCapture,
    onPhotoSaved: (String) -> Unit,
    onPhotoError: (String) -> Unit
) {
    val photoFile = File(context.filesDir, "movie_photo_${System.currentTimeMillis()}.jpg")
    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                onPhotoSaved(photoFile.absolutePath)
            }

            override fun onError(exception: ImageCaptureException) {
                onPhotoError("Couldn't save the photo. Try again.")
                Log.e("CameraScreen", "Photo capture failed", exception)
            }
        }
    )
}

@Composable
private fun MessageWithButton(
    message: String,
    buttonText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message)
        Button(onClick = onClick, modifier = Modifier.padding(top = 16.dp)) {
            Text(buttonText)
        }
    }
}
