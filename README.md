# 🌤️ Weather App - Android

A beautiful, modern Android weather application built with Jetpack Compose that provides real-time weather information for your current location.

## 📱 Screenshots

![Weather App Demo](https://img.shields.io/badge/Platform-Android-brightgreen)
![API Level](https://img.shields.io/badge/API-24+-blue)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-orange)

## ✨ Features

### 🎨 **Beautiful Design**
- **Material Design 3** UI components
- **Animated weather cards** with smooth transitions
- **Weather-specific gradients** that change based on conditions
- **Dynamic background animations** for visual appeal
- **Smooth button interactions** with scale and bounce effects

### 🌍 **Weather Functionality**
- **Current location weather** using GPS
- **Real-time weather data** from OpenWeatherMap API
- **Detailed weather information** including:
  - Current temperature and "feels like"
  - Weather description
  - Humidity percentage
  - Atmospheric pressure
  - City and country information

### 🎭 **Animations & Interactions**
- **Slide-in animations** for weather cards
- **Animated temperature counter** that counts up to the actual value
- **Rotating weather icons** for clear weather conditions
- **Staggered animations** for weather details
- **Custom loading indicators** with animated sun and dots
- **Bounce effects** on card and button interactions

### 🔧 **Technical Features**
- **Location permission handling** with user-friendly UI
- **Error handling** with retry functionality
- **Network status monitoring**
- **Offline-first approach** with proper error messages
- **Testing mode** with fallback coordinates

## 🛠️ Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Architecture:** MVVM with ViewModel
- **Location Services:** Google Play Services Location API
- **Networking:** OkHttp3 with coroutines
- **JSON Parsing:** Kotlinx Serialization
- **Weather API:** OpenWeatherMap
- **Animations:** Compose Animation APIs
- **Target SDK:** Android 14 (API 34)
- **Min SDK:** Android 7.0 (API 24)

## 📦 Installation

### Method 1: Download APK
1. Download the latest APK from the [releases](./releases/) folder
2. Enable "Install from Unknown Sources" in your Android settings
3. Install the APK file

### Method 2: Build from Source
1. Clone this repository
2. Open in Android Studio
3. Get your free API key from [OpenWeatherMap](https://openweathermap.org/api)
4. Replace the API key in `WeatherApiService.kt`
5. Build and run the project

## 🔑 Setup Instructions

### Getting OpenWeatherMap API Key

1. Visit [OpenWeatherMap](https://openweathermap.org/)
2. Sign up for a free account
3. Navigate to API Keys section in your dashboard
4. Copy your API key
5. Replace `"your_api_key_here"`

```kotlin
class WeatherApiService {
    private val apiKey = "YOUR_API_KEY_HERE" // Replace with your actual API key
    // ...
}
```

### Running the Project

1. **Clone the repository:**

2. **Open in Android Studio:**
   - Launch Android Studio
   - Select "Open an existing project"
   - Navigate to the cloned directory

3. **Add your API key:**
   - Replace the placeholder API key with your actual key

4. **Build and run:**
   ```bash
   ./gradlew installDebug
   ```

## 🎯 Usage

1. **Launch the app**
2. **Grant location permission** when prompted
3. **View weather data** for your current location
4. **Use refresh button** to update weather information
5. **Test with sample data** using the "Test API" button

## 🔒 Permissions

The app requires the following permissions:

- **`ACCESS_FINE_LOCATION`** - For precise GPS location
- **`ACCESS_COARSE_LOCATION`** - For approximate location
- **`INTERNET`** - For fetching weather data

## 🌐 API Usage

This app uses the [OpenWeatherMap API](https://openweathermap.org/api):
- **Free tier:** 1,000 API calls per day
- **Rate limit:** 60 calls per minute
- **Data:** Current weather conditions

## 🎨 Design Philosophy

The app follows **Material Design 3** principles with:
- **Dynamic color theming** based on weather conditions
- **Smooth animations** for better user experience  
- **Accessibility** considerations with proper contrast and touch targets
- **Responsive design** for different screen sizes

## 🐛 Troubleshooting

### Location Issues
- Ensure location services are enabled
- Try going outdoors for better GPS signal
- Check app permissions in device settings

### API Issues
- Verify your API key is correct and active
- Check internet connectivity
- Ensure you haven't exceeded API limits


## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request. For major changes, please open an issue first to discuss what you would like to change.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [OpenWeatherMap](https://openweathermap.org/) for the weather API
- [Material Design 3](https://m3.material.io/) for design guidelines
- [Jetpack Compose](https://developer.android.com/jetpack/compose) for the modern UI toolkit
- [Google Play Services](https://developers.google.com/android/guides/overview) for location services

## 📱 Contact

**Developer:** [Safwan Sayeed](https://safwansayeed.in/)

---

⭐ **Star this repo if you found it helpful!**
