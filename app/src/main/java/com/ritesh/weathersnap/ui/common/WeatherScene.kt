package com.ritesh.weathersnap.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.ritesh.weathersnap.R
import com.ritesh.weathersnap.domain.model.Weather
import java.util.Locale

enum class WeatherScene(@DrawableRes val drawableRes: Int) {
    Snow(R.drawable.weather_bg_snow),
    Rain(R.drawable.weather_bg_rain),
    Cloudy(R.drawable.weather_bg_cloudy),
    Hot(R.drawable.weather_bg_hot),
    Mild(R.drawable.weather_bg_mild)
}

fun weatherSceneFor(weather: Weather?): WeatherScene {
    if (weather == null) return WeatherScene.Mild
    val condition = weather.condition.lowercase(Locale.ROOT)
    return when {
        condition.contains("snow") || condition.contains("freezing") -> WeatherScene.Snow
        condition.contains("rain") || condition.contains("drizzle") || condition.contains("thunder") -> WeatherScene.Rain
        condition.contains("cloud") || condition.contains("overcast") || condition.contains("fog") -> WeatherScene.Cloudy
        weather.temperatureC >= 30.0 -> WeatherScene.Hot
        weather.temperatureC <= 10.0 -> WeatherScene.Snow
        else -> WeatherScene.Mild
    }
}

@Composable
fun WeatherSceneBackground(
    weather: Weather?,
    modifier: Modifier = Modifier,
    strongScrim: Boolean = false
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(weatherSceneFor(weather).drawableRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0f to Color.Black.copy(alpha = if (strongScrim) 0.58f else 0.42f),
                            0.28f to Color.Black.copy(alpha = if (strongScrim) 0.30f else 0.16f),
                            0.58f to Color.Transparent,
                            1f to Color.Black.copy(alpha = if (strongScrim) 0.78f else 0.64f)
                        )
                    )
                )
        )
    }
}
