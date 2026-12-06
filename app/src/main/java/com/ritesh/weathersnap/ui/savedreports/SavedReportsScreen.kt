package com.ritesh.weathersnap.ui.savedreports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ritesh.weathersnap.domain.model.Report
import com.ritesh.weathersnap.ui.common.WeatherSceneBackground
import com.ritesh.weathersnap.ui.theme.FrostWhite
import com.ritesh.weathersnap.ui.theme.MistWhite
import com.ritesh.weathersnap.ui.theme.NightInk
import com.ritesh.weathersnap.ui.theme.OnPhoto
import com.ritesh.weathersnap.ui.theme.OnPhotoMuted
import com.ritesh.weathersnap.ui.theme.StormSurface
import com.ritesh.weathersnap.ui.theme.SunAmber
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SavedReportsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedReportsViewModel = hiltViewModel()
) {
    val reports by viewModel.reports.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NightInk)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        ReportsHeader(count = reports.size, onBack = onBack)
        if (reports.isEmpty()) {
            EmptyReports(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(items = reports, key = { it.id }) { report ->
                    ReportCard(report = report)
                }
            }
        }
    }
}

@Composable
private fun ReportsHeader(count: Int, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = FrostWhite)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text("Saved reports", style = MaterialTheme.typography.titleLarge, color = FrostWhite)
            Text(
                text = "$count ${if (count == 1) "report" else "reports"} stored on this device",
                style = MaterialTheme.typography.bodySmall,
                color = MistWhite.copy(alpha = 0.68f)
            )
        }
    }
}

@Composable
private fun EmptyReports(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(28.dp))
    ) {
        WeatherSceneBackground(weather = null, strongScrim = true, modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(24.dp)
        ) {
            Text("Your weather journal starts here", style = MaterialTheme.typography.headlineLarge, color = OnPhoto)
            Spacer(Modifier.height(8.dp))
            Text(
                "Search for a city, capture the scene, and your saved reports will appear here.",
                style = MaterialTheme.typography.bodyLarge,
                color = OnPhotoMuted
            )
        }
    }
}

@Composable
private fun ReportCard(report: Report) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = StormSurface)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                if (report.imagePath != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(File(report.imagePath)).build(),
                        contentDescription = "Weather report photo from ${report.weather.displayLocation}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    WeatherSceneBackground(
                        weather = report.weather,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.72f)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Text(
                        report.weather.temperatureLabel,
                        style = MaterialTheme.typography.displaySmall,
                        color = OnPhoto
                    )
                    Text(
                        report.weather.condition,
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnPhotoMuted
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.38f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.TopEnd).padding(14.dp)
                ) {
                    Text(
                        formatTimestamp(report.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = OnPhoto,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = report.weather.displayLocation,
                    style = MaterialTheme.typography.titleLarge,
                    color = FrostWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (report.notes.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = report.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistWhite.copy(alpha = 0.82f)
                    )
                }
                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Metric("HUMIDITY", "${report.weather.humidityPercent}%", Modifier.weight(1f))
                    Metric("WIND", "%.1f m/s".format(report.weather.windSpeedMs), Modifier.weight(1f))
                    Metric("PRESSURE", "${report.weather.pressureHpa.toInt()} hPa", Modifier.weight(1f))
                }
                if (report.originalSizeBytes > 0 || report.compressedSizeBytes > 0) {
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Photo compressed ${formatBytes(report.originalSizeBytes)} → ${formatBytes(report.compressedSizeBytes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SunAmber
                    )
                }
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MistWhite.copy(alpha = 0.56f))
        Spacer(Modifier.size(3.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = FrostWhite,
            maxLines = 1
        )
    }
}

private fun formatTimestamp(epochMs: Long): String {
    val format = SimpleDateFormat("MMM d · HH:mm", Locale.getDefault())
    return format.format(Date(epochMs))
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0) return "0 KB"
    val kb = bytes / 1024.0
    return if (kb >= 1024) "%.1f MB".format(kb / 1024.0) else "%.0f KB".format(kb)
}
