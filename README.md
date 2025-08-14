# Weather App Setup Guide

## Getting an OpenWeatherMap API Key

1. Go to https://openweathermap.org/
2. Click "Sign Up" and create a free account
3. After logging in, go to "API Keys" section
4. Copy your API key
5. Replace `"your_api_key_here"` in `WeatherApiService.kt` with your actual API key

## Features

This simple weather app includes:

- **Current Location Weather**: Shows weather for your current GPS location
- **Simple UI**: Clean, Material Design 3 interface
- **Weather Details**: Temperature, feels like, humidity, pressure, and description
- **Error Handling**: Proper error messages and retry functionality
- **Permission Handling**: Requests location permissions when needed
- **Pull to Refresh**: Refresh button to get updated weather data

## Usage

1. Grant location permissions when prompted
2. The app will automatically fetch weather data for your current location
3. Use the refresh button in the top bar to get updated data

## Technical Details

- Uses OpenWeatherMap API for weather data
- Google Play Services for location
- OkHttp for HTTP requests
- Kotlin Serialization for JSON parsing
- Jetpack Compose for UI
- Material Design 3 components

## Required Permissions

- `ACCESS_FINE_LOCATION`: To get precise location
- `ACCESS_COARSE_LOCATION`: To get approximate location
- `INTERNET`: To fetch weather data from API

## Note

Make sure to replace the API key in `WeatherApiService.kt` before building the app. The free tier of OpenWeatherMap allows up to 1000 API calls per day.
