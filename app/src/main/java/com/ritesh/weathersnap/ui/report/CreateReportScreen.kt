package com.ritesh.weathersnap.ui.report

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ritesh.weathersnap.navigation.CAPTURED_IMAGE_KEY
import com.ritesh.weathersnap.ui.common.WeatherSceneBackground
import com.ritesh.weathersnap.ui.theme.FrostWhite
import com.ritesh.weathersnap.ui.theme.MistWhite
import com.ritesh.weathersnap.ui.theme.NightInk
import com.ritesh.weathersnap.ui.theme.OnPhoto
import com.ritesh.weathersnap.ui.theme.OnPhotoMuted
import com.ritesh.weathersnap.ui.theme.StormSurface
import com.ritesh.weathersnap.ui.theme.StormSurfaceHigh
import com.ritesh.weathersnap.ui.theme.SunAmber
import java.io.File

@Composable
fun CreateReportScreen(
    onBack: () -> Unit,
    onOpenCamera: () -> Unit,
    onSaved: () -> Unit,
    savedStateHandle: SavedStateHandle,
    modifier: Modifier = Modifier,
    viewModel: CreateReportViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val capturedImagePath by savedStateHandle
        .getStateFlow<String?>(CAPTURED_IMAGE_KEY, null)
        .collectAsStateWithLifecycle()

    LaunchedEffect(capturedImagePath) {
        capturedImagePath?.let {
            viewModel.onImageCaptured(it)
            savedStateHandle[CAPTURED_IMAGE_KEY] = null
        }
    }
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NightInk)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        PhotoHero(
            state = state,
            onBack = onBack,
            onOpenCamera = onOpenCamera
        )
        ReportEditor(
            state = state,
            onNotesChange = viewModel::onNotesChange,
            onOpenCamera = onOpenCamera,
            onSave = viewModel::onSaveClick
        )
    }
}

@Composable
private fun PhotoHero(
    state: CreateReportUiState,
    onBack: () -> Unit,
    onOpenCamera: () -> Unit
) {
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(500.dp)
    ) {
        if (state.imagePath != null) {
            AsyncImage(
                model = ImageRequest.Builder(context).data(File(state.imagePath)).build(),
                contentDescription = "Captured weather photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.44f),
                            0.38f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.72f)
                        )
                    )
            )
        } else {
            WeatherSceneBackground(
                weather = state.weather,
                strongScrim = true,
                modifier = Modifier.fillMaxSize()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(color = Color.Black.copy(alpha = 0.34f), shape = RoundedCornerShape(16.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = OnPhoto)
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = if (state.imagePath == null) "SCENE PREVIEW" else "CAMERA EVIDENCE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = OnPhotoMuted
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp)
        ) {
            Text(
                text = state.weather.temperatureLabel,
                style = MaterialTheme.typography.displaySmall,
                color = OnPhoto
            )
            Text(
                text = state.weather.displayLocation,
                style = MaterialTheme.typography.titleLarge,
                color = OnPhoto
            )
            Text(
                text = state.weather.condition,
                style = MaterialTheme.typography.bodyLarge,
                color = OnPhotoMuted
            )
            if (state.imagePath == null && !state.isCompressing) {
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onOpenCamera,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SunAmber,
                        contentColor = NightInk
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.height(52.dp)
                ) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("Open camera", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (state.isCompressing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.58f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = SunAmber)
                    Spacer(Modifier.height(12.dp))
                    Text("Preparing photo…", color = OnPhoto)
                }
            }
        }
    }
}

@Composable
private fun ReportEditor(
    state: CreateReportUiState,
    onNotesChange: (String) -> Unit,
    onOpenCamera: () -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = StormSurface,
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
            )
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Text("Create report", style = MaterialTheme.typography.headlineLarge, color = FrostWhite)
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (state.imagePath == null) {
                "Add a real photo to preserve what the weather looked like."
            } else {
                "Photo ready. Add context before saving it locally."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MistWhite.copy(alpha = 0.76f)
        )

        if (state.imagePath != null) {
            Spacer(Modifier.height(18.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "PHOTO SIZE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistWhite.copy(alpha = 0.62f)
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "${formatBytes(state.originalSizeBytes)} → ${formatBytes(state.compressedSizeBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SunAmber
                )
            }
        }

        Spacer(Modifier.height(22.dp))
        Text("NOTES", style = MaterialTheme.typography.labelSmall, color = MistWhite.copy(alpha = 0.62f))
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = state.notes,
            onValueChange = onNotesChange,
            placeholder = { Text("What did the weather feel like?") },
            minLines = 4,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = FrostWhite,
                unfocusedTextColor = FrostWhite,
                focusedContainerColor = StormSurfaceHigh,
                unfocusedContainerColor = StormSurfaceHigh,
                focusedBorderColor = SunAmber,
                unfocusedBorderColor = Color.White.copy(alpha = 0.14f),
                focusedPlaceholderColor = MistWhite.copy(alpha = 0.54f),
                unfocusedPlaceholderColor = MistWhite.copy(alpha = 0.54f),
                cursorColor = SunAmber
            ),
            modifier = Modifier.fillMaxWidth()
        )

        state.errorMessage?.let { message ->
            Spacer(Modifier.height(12.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFFFB4AB))
        }

        Spacer(Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onOpenCamera,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f).height(56.dp)
            ) {
                Text(if (state.imagePath == null) "Camera" else "Retake")
            }
            Button(
                onClick = onSave,
                enabled = state.canSave,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SunAmber,
                    contentColor = NightInk,
                    disabledContainerColor = StormSurfaceHigh,
                    disabledContentColor = MistWhite.copy(alpha = 0.38f)
                ),
                modifier = Modifier.weight(1.45f).height(56.dp)
            ) {
                Text(if (state.isSaving) "Saving…" else "Save report", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 KB"
    val kb = bytes / 1024.0
    return if (kb >= 1024) "%.1f MB".format(kb / 1024.0) else "%.0f KB".format(kb)
}
