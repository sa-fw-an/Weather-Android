package `in`.safwansayeed.weather

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import `in`.safwansayeed.weather.ui.components.ErrorCard
import `in`.safwansayeed.weather.ui.components.LoadingIndicator
import `in`.safwansayeed.weather.ui.components.WeatherCard
import `in`.safwansayeed.weather.ui.theme.*
import `in`.safwansayeed.weather.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherTheme {
                WeatherApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherApp() {
    val context = LocalContext.current
    val viewModel = remember { WeatherViewModel(context) }
    val weatherState = viewModel.weatherState
    
    // Background gradient animation
    val infiniteTransition = rememberInfiniteTransition()
    val gradientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    
    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        
        if (granted) {
            viewModel.checkLocationPermission()
            viewModel.loadWeatherData()
        }
    }
    
    // Launch weather data loading on first composition if permission is granted
    LaunchedEffect(weatherState.hasLocationPermission) {
        if (weatherState.hasLocationPermission && weatherState.weatherInfo == null && !weatherState.isLoading) {
            viewModel.loadWeatherData()
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MorningStart,
                        MorningEnd,
                        EveningStart.copy(alpha = 0.3f)
                    ),
                    start = androidx.compose.ui.geometry.Offset(gradientOffset, 0f),
                    end = androidx.compose.ui.geometry.Offset(gradientOffset + 500f, 500f)
                )
            )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { 
                        Text(
                            "Weather App",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        AnimatedRefreshButton(
                            onClick = {
                                if (weatherState.hasLocationPermission) {
                                    viewModel.loadWeatherData()
                                } else {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            }
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            containerColor = Color.Transparent
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                when {
                    !weatherState.hasLocationPermission -> {
                        PermissionCard(
                            onGrantPermission = {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        )
                    }
                    
                    weatherState.isLoading -> {
                        LoadingIndicator()
                    }
                    
                    weatherState.error != null -> {
                        ErrorCard(
                            error = weatherState.error,
                            onRetry = { viewModel.loadWeatherData() },
                            onDismiss = { viewModel.clearError() }
                        )
                    }
                    
                    weatherState.weatherInfo != null -> {
                        WeatherCard(weatherInfo = weatherState.weatherInfo)
                    }
                    
                    else -> {
                        InitialStateButtons(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedRefreshButton(onClick: () -> Unit) {
    var isClicked by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isClicked) 0.9f else 1f,
        animationSpec = tween(100)
    )
    
    IconButton(
        onClick = {
            isClicked = true
            onClick()
        },
        modifier = Modifier.scale(scale)
    ) {
        Icon(
            Icons.Default.Refresh,
            contentDescription = "Refresh",
            tint = MaterialTheme.colorScheme.onBackground
        )
    }
    
    LaunchedEffect(isClicked) {
        if (isClicked) {
            kotlinx.coroutines.delay(100)
            isClicked = false
        }
    }
}

@Composable
private fun PermissionCard(onGrantPermission: () -> Unit) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(600, easing = EaseOutBack)
        ) + fadeIn()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Location Permission Required",
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "We need location access to get weather data for your current location. Your location data is only used for weather forecasting.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Button(
                    onClick = onGrantPermission,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Grant Permission")
                }
            }
        }
    }
}

@Composable
private fun InitialStateButtons(viewModel: WeatherViewModel) {
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(800, easing = EaseOutBounce)
        ) + fadeIn()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            AnimatedButton(
                onClick = { viewModel.loadWeatherData() },
                text = "Get Weather (with Location)",
                icon = Icons.Default.LocationOn,
                isPrimary = true,
                delay = 0
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            AnimatedButton(
                onClick = { viewModel.testApiDirectly() },
                text = "Test API (New York)",
                icon = Icons.Default.Place,
                isPrimary = false,
                delay = 200
            )
        }
    }
}

@Composable
private fun AnimatedButton(
    onClick: () -> Unit,
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isPrimary: Boolean,
    delay: Int
) {
    var isVisible by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    
    val scale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.95f
            else -> 1f
        },
        animationSpec = tween(100)
    )
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(delay.toLong())
        isVisible = true
    }
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInHorizontally(
            initialOffsetX = { if (isPrimary) -it else it },
            animationSpec = tween(500, easing = EaseOutBack)
        ) + fadeIn()
    ) {
        Button(
            onClick = {
                isPressed = true
                onClick()
            },
            modifier = Modifier
                .fillMaxWidth()
                .scale(scale),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPrimary) 
                    MaterialTheme.colorScheme.primary 
                else 
                    MaterialTheme.colorScheme.secondary
            ),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 6.dp,
                pressedElevation = 2.dp
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                fontWeight = FontWeight.Medium
            )
        }
    }
    
    LaunchedEffect(isPressed) {
        if (isPressed) {
            kotlinx.coroutines.delay(100)
            isPressed = false
        }
    }
}