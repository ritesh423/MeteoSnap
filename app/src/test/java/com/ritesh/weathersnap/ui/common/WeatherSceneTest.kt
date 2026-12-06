package com.ritesh.weathersnap.ui.common

import com.ritesh.weathersnap.domain.model.Weather
import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherSceneTest {

    @Test
    fun rainConditionTakesPriorityOverTemperature() {
        assertEquals(WeatherScene.Rain, weatherSceneFor(weather(34.0, "Heavy rain")))
    }

    @Test
    fun cloudyConditionUsesCloudScene() {
        assertEquals(WeatherScene.Cloudy, weatherSceneFor(weather(22.0, "Overcast clouds")))
    }

    @Test
    fun hotClearWeatherUsesHotScene() {
        assertEquals(WeatherScene.Hot, weatherSceneFor(weather(32.0, "Clear sky")))
    }

    @Test
    fun coldClearWeatherUsesSnowScene() {
        assertEquals(WeatherScene.Snow, weatherSceneFor(weather(7.0, "Clear sky")))
    }

    @Test
    fun comfortableClearWeatherUsesMildScene() {
        assertEquals(WeatherScene.Mild, weatherSceneFor(weather(21.0, "Clear sky")))
    }

    private fun weather(temperature: Double, condition: String) = Weather(
        cityName = "Test City",
        country = "Test Country",
        temperatureC = temperature,
        condition = condition,
        humidityPercent = 60,
        windSpeedMs = 3.0,
        pressureHpa = 1012.0
    )
}
