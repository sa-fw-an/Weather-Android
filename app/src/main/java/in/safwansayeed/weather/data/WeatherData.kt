package `in`.safwansayeed.weather.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    @SerialName("main") val main: MainWeatherData,
    @SerialName("weather") val weather: List<Weather>,
    @SerialName("name") val cityName: String,
    @SerialName("sys") val sys: Sys
)

@Serializable
data class MainWeatherData(
    @SerialName("temp") val temperature: Double,
    @SerialName("feels_like") val feelsLike: Double,
    @SerialName("humidity") val humidity: Int,
    @SerialName("pressure") val pressure: Int
)

@Serializable
data class Weather(
    @SerialName("main") val main: String,
    @SerialName("description") val description: String,
    @SerialName("icon") val icon: String
)

@Serializable
data class Sys(
    @SerialName("country") val country: String
)

data class WeatherInfo(
    val cityName: String,
    val country: String,
    val temperature: Int,
    val feelsLike: Int,
    val description: String,
    val humidity: Int,
    val pressure: Int,
    val weatherMain: String
)
