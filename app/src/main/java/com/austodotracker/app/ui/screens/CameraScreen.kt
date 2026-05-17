package com.austodotracker.app.ui.screens

import android.content.Context
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.austodotracker.app.util.OcrHelper
import com.austodotracker.app.viewmodel.TripViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(mode: String, viewModel: TripViewModel, onPhotoCaptured: () -> Unit, onBack: () -> Unit) {
    val cameraPermission = rememberPermissionState(android.Manifest.permission.CAMERA)
    val context = LocalContext.current
    val title = if (mode == "start") "Start Odometer" else "End Odometer"
    val hint = if (mode == "start") "Zoom in on the odometer digits, then tap capture." else "Zoom in on the odometer digits to end the journey."

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(title) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black.copy(alpha = 0.5f),
                    titleContentColor = Color.White, navigationIconContentColor = Color.White))
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                cameraPermission.status.isGranted -> {
                    CameraPreviewWithCapture(context = context, mode = mode, viewModel = viewModel, onPhotoCaptured = onPhotoCaptured)
                }
                cameraPermission.status.shouldShowRationale -> {
                    CameraPermissionRationale(onGrant = { cameraPermission.launchPermissionRequest() })
                }
                else -> {
                    LaunchedEffect(Unit) { cameraPermission.launchPermissionRequest() }
                    CameraPermissionRationale(onGrant = { cameraPermission.launchPermissionRequest() })
                }
            }
            Box(modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.4f)).padding(bottom = 160.dp, top = 8.dp, start = 16.dp, end = 16.dp)) {
                Text(hint, color = Color.White, style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun CameraPreviewWithCapture(context: Context, mode: String, viewModel: TripViewModel, onPhotoCaptured: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val imageCapture = remember { ImageCapture.Builder().build() }
    var isProcessing by remember { mutableStateOf(false) }
    var ocrError by remember { mutableStateOf<String?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var zoomLevel by remember { mutableFloatStateOf(0f) }

    Box(modifier = Modifier.fillMaxSize().pointerInput(Unit) {
        detectTransformGestures { _, _, zoomChange, _ ->
            val currentRatio = camera?.cameraInfo?.zoomState?.value?.zoomRatio ?: 1f
            val minRatio = camera?.cameraInfo?.zoomState?.value?.minZoomRatio ?: 1f
            val maxRatio = camera?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 1f
            val newRatio = (currentRatio * zoomChange).coerceIn(minRatio, maxRatio)
            camera?.cameraControl?.setZoomRatio(newRatio)
            val range = maxRatio - minRatio
            zoomLevel = if (range > 0f) (newRatio - minRatio) / range else 0f
        }
    }) {
        AndroidView(factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                try {
                    cameraProvider.unbindAll()
                    camera = cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
                } catch (e: Exception) { ocrError = "Camera error: ${e.message}" }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }, modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth().background(Color.Black.copy(alpha = 0.4f), shape = MaterialTheme.shapes.medium)
                .padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { val newZoom = (zoomLevel - 0.1f).coerceAtLeast(0f); zoomLevel = newZoom; camera?.cameraControl?.setLinearZoom(newZoom) }) {
                    Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out", tint = Color.White)
                }
                Slider(value = zoomLevel, onValueChange = { value -> zoomLevel = value; camera?.cameraControl?.setLinearZoom(value) },
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Color.White, inactiveTrackColor = Color.White.copy(alpha = 0.4f)))
                IconButton(onClick = { val newZoom = (zoomLevel + 0.1f).coerceAtMost(1f); zoomLevel = newZoom; camera?.cameraControl?.setLinearZoom(newZoom) }) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in", tint = Color.White)
                }
            }
            if (isProcessing) {
                CircularProgressIndicator(color = Color.White)
            } else {
                Button(onClick = {
                    isProcessing = true
                    val photoFile = File(context.getExternalFilesDir(null), "odometer_${System.currentTimeMillis()}.jpg")
                    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                    val executor = Executors.newSingleThreadExecutor()
                    imageCapture.takePicture(outputOptions, executor, object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                            scope.launch {
                                try {
                                    val result = OcrHelper.readOdometerFromFile(context, photoFile)
                                    if (mode == "start") viewModel.setPendingStart(result.reading ?: 0, photoFile)
                                    else viewModel.setPendingEnd(result.reading ?: 0, photoFile)
                                    withContext(Dispatchers.Main) { onPhotoCaptured() }
                                } catch (e: Exception) {
                                    withContext(Dispatchers.Main) { ocrError = "Could not read photo: ${e.message}"; isProcessing = false }
                                }
                            }
                        }
                        override fun onError(exception: ImageCaptureException) {
                            scope.launch(Dispatchers.Main) { ocrError = "Capture failed: ${exception.message}"; isProcessing = false }
                        }
                    })
                }, shape = CircleShape, modifier = Modifier.size(72.dp), contentPadding = PaddingValues(0.dp)) {
                    Icon(Icons.Default.CameraAlt, contentDescription = "Capture", modifier = Modifier.size(32.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        ocrError?.let { error ->
            Snackbar(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 200.dp, start = 16.dp, end = 16.dp)) { Text(error) }
        }
    }
}

@Composable
private fun CameraPermissionRationale(onGrant: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Text("Camera permission is needed to photograph your odometer.", textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onGrant) { Text("Grant Permission") }
    }
}
