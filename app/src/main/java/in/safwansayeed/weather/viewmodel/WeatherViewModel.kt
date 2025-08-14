package `in`.safwansayeed.weather.viewmodel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import `in`.safwansayeed.weather.data.WeatherInfo
import `in`.safwansayeed.weather.location.LocationManager
import `in`.safwansayeed.weather.network.WeatherApiService
import kotlinx.coroutines.launch

class WeatherViewModel(private val context: Context) : ViewModel() {
    
    var weatherState by mutableStateOf(WeatherUiState())
        private set
    
    private val locationManager = LocationManager(context)
    private val weatherApiService = WeatherApiService()
    
    data class WeatherUiState(
        val isLoading: Boolean = false,
        val weatherInfo: WeatherInfo? = null,
        val error: String? = null,
        val hasLocationPermission: Boolean = false
    )
    
    init {
        checkLocationPermission()
    }
    
    fun checkLocationPermission() {
        weatherState = weatherState.copy(
            hasLocationPermission = locationManager.hasLocationPermission()
        )
    }
    
    fun loadWeatherData() {
        viewModelScope.launch {
            weatherState = weatherState.copy(isLoading = true, error = null)
            
            try {
                if (!locationManager.hasLocationPermission()) {
                    weatherState = weatherState.copy(
                        isLoading = false,
                        error = "Location permission is required to get weather data"
                    )
                    return@launch
                }
                
                Log.d("WeatherViewModel", "Starting to load weather data...")
                
                val locationResult = locationManager.getCurrentLocation()
                locationResult.fold(
                    onSuccess = { location ->
                        Log.d("WeatherViewModel", "Got location: ${location.latitude}, ${location.longitude}")
                        fetchWeatherData(location.latitude, location.longitude)
                    },
                    onFailure = { exception ->
                        Log.e("WeatherViewModel", "Location failed, trying fallback", exception)
                        // Fallback to a default location (New York) for testing
                        Log.d("WeatherViewModel", "Using fallback location: New York")
                        fetchWeatherData(40.7128, -74.0060) // New York coordinates for testing
                    }
                )
            } catch (e: Exception) {
                Log.e("WeatherViewModel", "Unexpected error in loadWeatherData", e)
                weatherState = weatherState.copy(
                    isLoading = false,
                    error = "An unexpected error occurred: ${e.message}"
                )
            }
        }
    }
    
    private suspend fun fetchWeatherData(latitude: Double, longitude: Double) {
        Log.d("WeatherViewModel", "Fetching weather for: $latitude, $longitude")
        
        val weatherResult = weatherApiService.getCurrentWeather(latitude, longitude)
        
        weatherResult.fold(
            onSuccess = { weatherResponse ->
                Log.d("WeatherViewModel", "Weather data received successfully")
                val weatherInfo = WeatherInfo(
                    cityName = weatherResponse.cityName,
                    country = weatherResponse.sys.country,
                    temperature = weatherResponse.main.temperature.toInt(),
                    feelsLike = weatherResponse.main.feelsLike.toInt(),
                    description = weatherResponse.weather.firstOrNull()?.description?.replaceFirstChar { it.uppercase() } ?: "Unknown",
                    humidity = weatherResponse.main.humidity,
                    pressure = weatherResponse.main.pressure,
                    weatherMain = weatherResponse.weather.firstOrNull()?.main ?: "Unknown"
                )
                
                weatherState = weatherState.copy(
                    isLoading = false,
                    weatherInfo = weatherInfo,
                    error = null
                )
            },
            onFailure = { exception ->
                Log.e("WeatherViewModel", "Weather API failed", exception)
                val errorMessage = when {
                    exception.message?.contains("HTTP 401") == true -> 
                        "Invalid API key. Please check your OpenWeatherMap API key."
                    exception.message?.contains("HTTP 429") == true -> 
                        "API limit exceeded. Please try again later."
                    exception.message?.contains("HTTP") == true -> 
                        "Weather service unavailable. Please try again later."
                    exception.message?.contains("No internet connection") == true ->
                        "No internet connection. Please check your network and try again."
                    exception.message?.isNotBlank() == true -> 
                        "Failed to get weather data: ${exception.message}"
                    else -> "Failed to get weather data: Unknown error occurred"
                }
                
                weatherState = weatherState.copy(
                    isLoading = false,
                    error = errorMessage
                )
            }
        )
    }
    
    fun testApiDirectly() {
        viewModelScope.launch {
            weatherState = weatherState.copy(isLoading = true, error = null)
            
            Log.d("WeatherViewModel", "Testing API directly with fixed coordinates...")
            
            // Test with New York coordinates
            fetchWeatherData(40.7128, -74.0060)
        }
    }
    
    fun clearError() {
        weatherState = weatherState.copy(error = null)
    }
}
