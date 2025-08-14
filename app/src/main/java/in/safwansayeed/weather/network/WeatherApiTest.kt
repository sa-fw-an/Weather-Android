package `in`.safwansayeed.weather.network

import `in`.safwansayeed.weather.data.WeatherResponse
import kotlinx.coroutines.runBlocking

/**
 * Simple test class to verify API connectivity
 * Run this to test if the API is working correctly
 */
class WeatherApiTest {
    private val apiService = WeatherApiService()
    
    fun testApi() {
        runBlocking {
            println("Testing Weather API...")
            
            // Test with Tokyo coordinates
            val result = apiService.getCurrentWeather(35.0, 139.0)
            
            result.fold(
                onSuccess = { weatherResponse ->
                    println("✅ API Test Successful!")
                    println("City: ${weatherResponse.cityName}")
                    println("Country: ${weatherResponse.sys.country}")
                    println("Temperature: ${weatherResponse.main.temperature}°C")
                    println("Description: ${weatherResponse.weather.firstOrNull()?.description}")
                    println("Humidity: ${weatherResponse.main.humidity}%")
                },
                onFailure = { exception ->
                    println("❌ API Test Failed!")
                    println("Error: ${exception.message}")
                    exception.printStackTrace()
                }
            )
        }
    }
}
