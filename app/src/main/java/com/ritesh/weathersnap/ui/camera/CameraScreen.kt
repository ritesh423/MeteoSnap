package com.ritesh.weathersnap.ui.camera

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ritesh.weathersnap.ui.theme.FrostWhite
import com.ritesh.weathersnap.ui.theme.MistWhite
import com.ritesh.weathersnap.ui.theme.NightInk
import com.ritesh.weathersnap.ui.theme.OnPhoto
import com.ritesh.weathersnap.ui.theme.OnPhotoMuted
import com.ritesh.weathersnap.ui.theme.StormSurface
import com.ritesh.weathersnap.ui.theme.SunAmber
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Composable
fun CameraScreen(
    onClose: () -> Unit,
    onImageCaptured: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { hasPermission = it }
    )

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    Box(modifier = modifier.fillMaxSize().background(NightInk)) {
        if (hasPermission) {
            CameraPreview(onImageCaptured = onImageCaptured)
        } else {
            PermissionRecovery(onRequest = { permissionLauncher.launch(Manifest.permission.CAMERA) })
        }
        CameraTopBar(onClose = onClose)
    }
}

@Composable
private fun CameraTopBar(onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.58f),
                    1f to Color.Transparent
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = Color.Black.copy(alpha = 0.32f), shape = RoundedCornerShape(16.dp)) {
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, contentDescription = "Close camera", tint = OnPhoto)
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = "WEATHER CAMERA",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = OnPhotoMuted
        )
    }
}

@Composable
private fun CameraPreview(onImageCaptured: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val imageCapture = remember { ImageCapture.Builder().build() }
    val executor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    var isCapturing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(executor) {
        onDispose { executor.shutdown() }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    val providerFuture = ProcessCameraProvider.getInstance(ctx)
                    providerFuture.addListener({
                        runCatching {
                            val provider = providerFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.surfaceProvider = surfaceProvider
                            }
                            provider.unbindAll()
                            provider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageCapture
                            )
                        }.onFailure {
                            errorMessage = "Camera preview could not start."
                        }
                    }, ContextCompat.getMainExecutor(ctx))
                }
            }
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.76f)
                    )
                )
                .navigationBarsPadding()
                .padding(top = 64.dp, bottom = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CaptureButton(
                    enabled = !isCapturing,
                    onClick = {
                        isCapturing = true
                        errorMessage = null
                        scope.launch {
                            runCatching {
                                captureToCache(context, imageCapture, executor)
                            }.onSuccess(onImageCaptured)
                                .onFailure { errorMessage = "Photo capture failed. Please try again." }
                            isCapturing = false
                        }
                    }
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (isCapturing) "Saving photo…" else "Tap to capture",
                    style = MaterialTheme.typography.labelMedium,
                    color = OnPhoto
                )
            }
        }

        errorMessage?.let { message ->
            Surface(
                color = StormSurface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = FrostWhite,
                    modifier = Modifier.padding(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CaptureButton(enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(84.dp)
            .semantics {
                contentDescription = "Capture weather photo"
                role = Role.Button
            }
            .border(3.dp, OnPhoto, CircleShape)
            .padding(7.dp)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (enabled) SunAmber else MistWhite.copy(alpha = 0.42f), CircleShape)
        )
        if (!enabled) CircularProgressIndicator(color = NightInk, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun PermissionRecovery(onRequest: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Text("Camera access needed", style = MaterialTheme.typography.headlineLarge, color = FrostWhite)
        Spacer(Modifier.height(10.dp))
        Text(
            text = "WeatherSnap uses the camera only to attach your own photo to this report.",
            style = MaterialTheme.typography.bodyLarge,
            color = MistWhite.copy(alpha = 0.76f)
        )
        Spacer(Modifier.height(22.dp))
        Button(
            onClick = onRequest,
            colors = ButtonDefaults.buttonColors(containerColor = SunAmber, contentColor = NightInk),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Allow camera", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.weight(1f))
    }
}

private suspend fun captureToCache(
    context: android.content.Context,
    imageCapture: ImageCapture,
    executor: ExecutorService
): String = suspendCancellableCoroutine { continuation ->
    val file = File(context.cacheDir, "temp_${System.currentTimeMillis()}.jpg")
    val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
    imageCapture.takePicture(
        outputOptions,
        executor,
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                if (continuation.isActive) continuation.resume(file.absolutePath)
            }

            override fun onError(exception: ImageCaptureException) {
                if (continuation.isActive) continuation.resumeWithException(exception)
            }
        }
    )
}
