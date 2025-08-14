package `in`.safwansayeed.weather.network

import `in`.safwansayeed.weather.data.WeatherResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class WeatherApiService {
    private val apiKey = "324ddcc13abeee4573d42469977a82bb"
    private val baseUrl = "https://api.openweathermap.org/data/2.5"
    
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }
    
    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()
    
    suspend fun getCurrentWeather(lat: Double, lon: Double): Result<WeatherResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val url = "$baseUrl/weather?lat=$lat&lon=$lon&appid=$apiKey&units=metric"
                println("WeatherAPI: Making request to: $url")
                
                val request = Request.Builder()
                    .url(url)
                    .addHeader("User-Agent", "WeatherApp/1.0")
                    .build()
                    
                val response = client.newCall(request).execute()
                
                println("WeatherAPI: Response code: ${response.code}")
                println("WeatherAPI: Response message: ${response.message}")
                
                if (response.isSuccessful) {
                    val responseBody = response.body?.string()
                    println("WeatherAPI: Response body: $responseBody")
                    
                    if (responseBody.isNullOrBlank()) {
                        println("WeatherAPI: Empty response body")
                        Result.failure(Exception("Empty response from weather service"))
                    } else {
                        try {
                            val weatherResponse = json.decodeFromString<WeatherResponse>(responseBody)
                            println("WeatherAPI: Successfully parsed response")
                            Result.success(weatherResponse)
                        } catch (e: Exception) {
                            println("WeatherAPI: JSON parsing error: ${e.message}")
                            println("WeatherAPI: Raw response: $responseBody")
                            Result.failure(Exception("Failed to parse weather data: ${e.message}"))
                        }
                    }
                } else {
                    val errorBody = response.body?.string()
                    println("WeatherAPI: Error response body: $errorBody")
                    
                    val errorMessage = when (response.code) {
                        401 -> "Invalid API key. Please check your OpenWeatherMap API key."
                        404 -> "Location not found. Please try a different location."
                        429 -> "Too many requests. Please try again later."
                        500, 502, 503, 504 -> "Weather service is temporarily unavailable. Please try again later."
                        else -> "HTTP ${response.code}: ${response.message}"
                    }
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: UnknownHostException) {
                println("WeatherAPI: Network error - no internet connection")
                Result.failure(Exception("No internet connection. Please check your network connection."))
            } catch (e: SocketTimeoutException) {
                println("WeatherAPI: Timeout error")
                Result.failure(Exception("Request timed out. Please check your internet connection and try again."))
            } catch (e: IOException) {
                println("WeatherAPI: IO error: ${e.message}")
                Result.failure(Exception("Network error: ${e.message ?: "Unknown network error"}"))
            } catch (e: Exception) {
                println("WeatherAPI: Unexpected error: ${e.message}")
                e.printStackTrace()
                Result.failure(Exception("Unexpected error: ${e.message ?: "Unknown error occurred"}"))
            }
        }
    }
}
