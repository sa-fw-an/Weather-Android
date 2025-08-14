## Troubleshooting Location Issues

If you're still getting "Unable to get location" errors, try these steps:

### 1. Device Settings Check
- **Enable Location Services**: Go to Settings > Privacy & Security > Location Services and turn it ON
- **Enable High Accuracy Mode**: Go to Settings > Location > Mode and select "High accuracy"
- **Allow App Permissions**: Go to Settings > Apps > Weather > Permissions > Location and select "Allow all the time" or "Allow only while using app"

### 2. Physical Environment
- **Go outdoors**: GPS works better with clear sky view
- **Move away from buildings**: Tall buildings can block GPS signals
- **Wait a moment**: Sometimes it takes 10-30 seconds to get a GPS fix

### 3. Device Issues
- **Restart your device**: This can refresh location services
- **Check if other apps can get location**: Try Google Maps or similar apps
- **Clear cache**: Go to Settings > Apps > Weather > Storage > Clear Cache

### 4. Emulator Issues (if using Android emulator)
- **Set location in emulator**: Use Extended Controls (... button) > Location
- **Enable location services in emulator**: Go to Settings > Security & location > Location
- **Use mock location apps**: Install a GPS testing app

### 5. Network Issues
- **Check internet connection**: Weather data needs internet
- **Try different network**: Switch between WiFi and mobile data
- **API key issues**: Make sure your OpenWeatherMap API key is valid

### 6. Debug Information
The app now provides more specific error messages:
- "Location services are disabled" - Enable location in device settings
- "Location permission denied" - Grant location permission to the app
- "Could not determine your location" - Try going outdoors or near a window

### Recent Improvements Made:
1. **Active Location Request**: App now actively requests current location instead of just relying on cached location
2. **Better Error Messages**: More specific error descriptions to help troubleshoot
3. **Fallback Mechanism**: Tries last known location first, then requests fresh location
4. **Improved Permission Handling**: Better handling of permission states
