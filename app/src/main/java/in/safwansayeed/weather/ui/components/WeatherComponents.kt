package `in`.safwansayeed.weather.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.safwansayeed.weather.data.WeatherInfo
import `in`.safwansayeed.weather.ui.theme.*
import java.util.*

@Composable
fun WeatherCard(weatherInfo: WeatherInfo) {
    // Animation for the entire card
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(weatherInfo) {
        isVisible = true
    }
    
    // Get gradient colors based on weather condition
    val gradientColors = getWeatherGradient(weatherInfo.weatherMain)
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(800, easing = EaseOutBounce)
        ) + fadeIn(animationSpec = tween(800))
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(gradientColors)
                    )
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Weather Icon with animation
                    WeatherIcon(
                        weatherMain = weatherInfo.weatherMain,
                        modifier = Modifier.size(80.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // City and Country with slide animation
                    AnimatedContent(
                        targetState = "${weatherInfo.cityName}, ${weatherInfo.country}",
                        transitionSpec = {
                            slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
                        }
                    ) { location ->
                        Text(
                            text = location,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = Color.White
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Temperature with scale animation
                    AnimatedTemperature(temperature = weatherInfo.temperature)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Feels like temperature
                    Text(
                        text = "Feels like ${weatherInfo.feelsLike}°C",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Weather description
                    Text(
                        text = weatherInfo.description,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Weather details with staggered animation
                    WeatherDetailsRow(
                        humidity = weatherInfo.humidity,
                        pressure = weatherInfo.pressure
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedTemperature(temperature: Int) {
    val animatedTemp = remember { Animatable(0f) }
    
    LaunchedEffect(temperature) {
        animatedTemp.animateTo(
            targetValue = temperature.toFloat(),
            animationSpec = tween(1000, easing = EaseOutBounce)
        )
    }
    
    Text(
        text = "${animatedTemp.value.toInt()}°C",
        style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp),
        fontWeight = FontWeight.Bold,
        color = Color.White
    )
}

@Composable
private fun WeatherIcon(
    weatherMain: String,
    modifier: Modifier = Modifier
) {
    val icon = getWeatherIcon(weatherMain)
    val rotation = remember { Animatable(0f) }
    val scale = remember { Animatable(0f) }
    
    LaunchedEffect(weatherMain) {
        scale.animateTo(1f, animationSpec = tween(600, easing = EaseOutBounce))
        if (weatherMain == "Clear") {
            rotation.animateTo(360f, animationSpec = infiniteRepeatable(
                animation = tween(4000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ))
        }
    }
    
    Icon(
        imageVector = icon,
        contentDescription = weatherMain,
        modifier = modifier
            .scale(scale.value)
            .rotate(if (weatherMain == "Clear") rotation.value else 0f),
        tint = Color.White
    )
}

@Composable
private fun WeatherDetailsRow(
    humidity: Int,
    pressure: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        AnimatedWeatherDetailItem(
            icon = Icons.Default.Info,
            label = "Humidity",
            value = "$humidity%",
            delay = 0
        )
        
        AnimatedWeatherDetailItem(
            icon = Icons.Default.Settings,
            label = "Pressure",
            value = "$pressure hPa",
            delay = 200
        )
    }
}

@Composable
private fun AnimatedWeatherDetailItem(
    icon: ImageVector,
    label: String,
    value: String,
    delay: Int
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(delay.toLong())
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(600, easing = EaseOutBack)
        ) + fadeIn()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(
                    Color.White.copy(alpha = 0.2f),
                    RoundedCornerShape(16.dp)
                )
                .padding(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

private fun getWeatherGradient(weatherMain: String): List<Color> {
    return when (weatherMain.lowercase()) {
        "clear" -> listOf(SunYellow80, SunOrange40)
        "clouds" -> listOf(CloudWhite80, CloudGray40)
        "rain", "drizzle" -> listOf(RainyBlue, Color(0xFF1E3A8A))
        "snow" -> listOf(SnowyWhite, Color(0xFF9CA3AF))
        "thunderstorm" -> listOf(Color(0xFF4B5563), Color(0xFF111827))
        "mist", "fog", "haze" -> listOf(Color(0xFF9CA3AF), Color(0xFF6B7280))
        else -> listOf(SkyBlue80, SkyBlue40)
    }
}

private fun getWeatherIcon(weatherMain: String): ImageVector {
    return when (weatherMain.lowercase()) {
        "clear" -> Icons.Default.Star
        else -> Icons.Default.Info
    }
}

@Composable
fun LoadingIndicator() {
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(SkyBlue80, SkyBlue40)
                        ),
                        shape = CircleShape
                    )
                    .scale(scale),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Loading",
                    modifier = Modifier
                        .size(40.dp)
                        .rotate(rotation),
                    tint = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Getting weather data...",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Animated dots
            AnimatedLoadingDots()
        }
    }
}

@Composable
private fun AnimatedLoadingDots() {
    val infiniteTransition = rememberInfiniteTransition()
    
    Row {
        repeat(3) { index ->
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, delayMillis = index * 200),
                    repeatMode = RepeatMode.Reverse
                )
            )
            
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .alpha(alpha)
                    .background(
                        MaterialTheme.colorScheme.primary,
                        CircleShape
                    )
            )
            
            if (index < 2) {
                Spacer(modifier = Modifier.width(4.dp))
            }
        }
    }
}

@Composable
fun ErrorCard(
    error: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(error) {
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = tween(500, easing = EaseOutBack)
        ) + fadeIn()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Error",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Oops!",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    ) {
                        Text("Dismiss")
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onErrorContainer,
                            contentColor = MaterialTheme.colorScheme.errorContainer
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Retry")
                    }
                }
            }
        }
    }
}
