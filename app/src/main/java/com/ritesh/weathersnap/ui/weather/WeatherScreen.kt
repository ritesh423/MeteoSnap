package com.ritesh.weathersnap.ui.weather

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ritesh.weathersnap.domain.model.City
import com.ritesh.weathersnap.domain.model.Weather
import com.ritesh.weathersnap.ui.common.WeatherSceneBackground
import com.ritesh.weathersnap.ui.theme.FrostWhite
import com.ritesh.weathersnap.ui.theme.MistWhite
import com.ritesh.weathersnap.ui.theme.NightInk
import com.ritesh.weathersnap.ui.theme.OnPhoto
import com.ritesh.weathersnap.ui.theme.OnPhotoMuted
import com.ritesh.weathersnap.ui.theme.StormSurface
import com.ritesh.weathersnap.ui.theme.SunAmber

@Composable
fun WeatherScreen(
    onCreateReport: (Weather) -> Unit,
    onReportsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = hiltViewModel()
) {
    val query by viewModel.inputText.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()
    val isSearchingCities by viewModel.isSearchingCities.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val weather = (state as? WeatherUiState.Success)?.weather

    Box(modifier = modifier.fillMaxSize()) {
        WeatherSceneBackground(weather = weather, modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp)
        ) {
            AppHeader(onReportsClick = onReportsClick)
            Spacer(Modifier.height(12.dp))
            CitySearchField(
                query = query,
                isSearching = isSearchingCities,
                onQueryChange = viewModel::onQueryChange
            )
            AnimatedVisibility(visible = suggestions.isNotEmpty()) {
                CitySuggestions(
                    suggestions = suggestions.take(4),
                    onCitySelected = viewModel::onCitySelected
                )
            }
            AnimatedContent(
                targetState = state,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "weatherState",
                modifier = Modifier.weight(1f)
            ) { current ->
                when (current) {
                    WeatherUiState.Idle, WeatherUiState.Empty -> WelcomeState()
                    WeatherUiState.Loading -> LoadingState()
                    is WeatherUiState.Success -> WeatherDetails(
                        weather = current.weather,
                        onCreateReport = { onCreateReport(current.weather) }
                    )
                    is WeatherUiState.Error -> ErrorState(message = current.message)
                }
            }
        }
    }
}

@Composable
private fun AppHeader(onReportsClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "WEATHERSNAP",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = OnPhoto
            )
            Text(
                text = "Weather worth remembering",
                style = MaterialTheme.typography.bodySmall,
                color = OnPhotoMuted
            )
        }
        Surface(color = Color.Black.copy(alpha = 0.28f), shape = RoundedCornerShape(16.dp)) {
            IconButton(onClick = onReportsClick) {
                Icon(
                    imageVector = Icons.Outlined.Bookmarks,
                    contentDescription = "Open saved reports",
                    tint = OnPhoto
                )
            }
        }
    }
}

@Composable
private fun CitySearchField(
    query: String,
    isSearching: Boolean,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = { Text("Search a city") },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = {
            when {
                isSearching -> CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = SunAmber
                )
                query.isNotEmpty() -> IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Outlined.Clear, contentDescription = "Clear city search")
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = {}),
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = FrostWhite,
            unfocusedTextColor = FrostWhite,
            focusedContainerColor = Color.Black.copy(alpha = 0.42f),
            unfocusedContainerColor = Color.Black.copy(alpha = 0.34f),
            focusedBorderColor = SunAmber,
            unfocusedBorderColor = Color.White.copy(alpha = 0.38f),
            focusedLeadingIconColor = SunAmber,
            unfocusedLeadingIconColor = OnPhotoMuted,
            focusedTrailingIconColor = OnPhoto,
            unfocusedTrailingIconColor = OnPhoto,
            focusedPlaceholderColor = OnPhotoMuted,
            unfocusedPlaceholderColor = OnPhotoMuted,
            cursorColor = SunAmber
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun CitySuggestions(
    suggestions: List<City>,
    onCitySelected: (City) -> Unit
) {
    Surface(
        color = StormSurface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        tonalElevation = 6.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
    ) {
        Column {
            suggestions.forEachIndexed { index, city ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCitySelected(city) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = SunAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.size(12.dp))
                    Text(
                        text = city.displayName,
                        style = MaterialTheme.typography.bodyLarge,
                        color = FrostWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (index != suggestions.lastIndex) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                }
            }
        }
    }
}

@Composable
private fun WelcomeState() {
    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = 28.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = "Find the weather.\nCapture the moment.",
            style = MaterialTheme.typography.displaySmall,
            color = OnPhoto
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Choose a city above to see its live conditions and matching landscape.",
            style = MaterialTheme.typography.bodyLarge,
            color = OnPhotoMuted
        )
    }
}

@Composable
private fun LoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = SunAmber)
    }
}

@Composable
private fun ErrorState(message: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(bottom = 28.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Surface(color = NightInk.copy(alpha = 0.86f), shape = RoundedCornerShape(24.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Weather unavailable", style = MaterialTheme.typography.titleLarge, color = FrostWhite)
                Spacer(Modifier.height(6.dp))
                Text(message, style = MaterialTheme.typography.bodyMedium, color = MistWhite)
            }
        }
    }
}

@Composable
private fun WeatherDetails(weather: Weather, onCreateReport: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(weather.displayLocation, style = MaterialTheme.typography.titleMedium, color = OnPhotoMuted)
        Text(
            text = weather.temperatureLabel,
            style = MaterialTheme.typography.displayLarge,
            color = OnPhoto,
            maxLines = 1
        )
        Text(weather.condition, style = MaterialTheme.typography.headlineLarge, color = OnPhoto)
        Spacer(Modifier.height(22.dp))
        WeatherMetrics(weather = weather)
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onCreateReport,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SunAmber, contentColor = NightInk),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text(
                text = "Capture weather photo",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun WeatherMetrics(weather: Weather) {
    Surface(
        color = Color.Black.copy(alpha = 0.36f),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Metric("HUMIDITY", "${weather.humidityPercent}%", Modifier.weight(1f))
            Metric("WIND", "%.1f m/s".format(weather.windSpeedMs), Modifier.weight(1f))
            Metric("PRESSURE", "${weather.pressureHpa.toInt()} hPa", Modifier.weight(1f))
        }
    }
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = OnPhotoMuted, maxLines = 1)
        Spacer(Modifier.height(3.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = OnPhoto,
            maxLines = 1
        )
    }
}
