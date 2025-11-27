package com.barecast.app.ui.home

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.barecast.app.core.DateTimeUtils
import com.barecast.app.domain.model.AppSettings
import com.barecast.app.domain.model.CurrentWeather
import com.barecast.app.domain.model.DailyForecast
import com.barecast.app.domain.model.HourlyForecast
import com.barecast.app.domain.model.WeatherCondition
import com.barecast.app.domain.model.formatTemperature
import com.barecast.app.ui.components.WeatherIcon
import com.barecast.app.ui.components.getWeatherIconTint
import com.barecast.app.ui.theme.getWeatherGradient

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToLocation: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToDayDetails: (Long) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val isDarkTheme = isSystemInDarkTheme()
    
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.onPermissionGranted()
        } else {
            viewModel.onPermissionDenied()
        }
    }
    
    LaunchedEffect(uiState.showPermissionsWarning) {
        if (uiState.showPermissionsWarning && uiState.currentWeather == null) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
    
    val backgroundGradient = uiState.currentWeather?.let { 
        getWeatherGradient(it.condition, isDarkTheme) 
    } ?: Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surface
        )
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onNavigateToLocation() }
                    ) {
                        Icon(
                            imageVector = if (uiState.isCurrentLocation) Icons.Default.MyLocation else Icons.Default.LocationOn,
                            contentDescription = "Location",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = uiState.currentWeather?.locationName ?: "Select Location",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && uiState.currentWeather == null -> {
                    LoadingState()
                }
                uiState.errorMessage != null && uiState.currentWeather == null -> {
                    ErrorState(
                        message = uiState.errorMessage!!,
                        onRetry = { viewModel.refresh() }
                    )
                }
                uiState.showNoLocationWarning && uiState.currentWeather == null -> {
                    NoLocationState(onAddLocation = onNavigateToLocation)
                }
                uiState.currentWeather != null -> {
                    WeatherContent(
                        currentWeather = uiState.currentWeather!!,
                        hourlyForecasts = uiState.hourly,
                        dailyForecasts = uiState.daily,
                        weekSummary = uiState.weekSummary,
                        settings = settings,
                        isLoading = uiState.isLoading,
                        isDarkTheme = isDarkTheme,
                        onDayClick = onNavigateToDayDetails
                    )
                }
                else -> {
                    NoLocationState(onAddLocation = onNavigateToLocation)
                }
            }
            
            // Show warning banners
            AnimatedVisibility(
                visible = uiState.showLocationDisabledWarning,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                WarningBanner(
                    message = "Location disabled. Add a city or enable location.",
                    onAction = onNavigateToLocation,
                    actionText = "Add City"
                )
            }
        }
    }
}

@Composable
private fun WeatherContent(
    currentWeather: CurrentWeather,
    hourlyForecasts: List<HourlyForecast>,
    dailyForecasts: List<DailyForecast>,
    weekSummary: String,
    settings: AppSettings,
    isLoading: Boolean,
    isDarkTheme: Boolean,
    onDayClick: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Current Weather Header
        CurrentWeatherHeader(
            currentWeather = currentWeather,
            settings = settings,
            isDarkTheme = isDarkTheme
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Hourly Forecast
        if (hourlyForecasts.isNotEmpty()) {
            SectionTitle("Hourly Forecast")
            Spacer(modifier = Modifier.height(8.dp))
            HourlyForecastRow(
                forecasts = hourlyForecasts,
                settings = settings,
                isDarkTheme = isDarkTheme
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Daily Forecast
        if (dailyForecasts.isNotEmpty()) {
            SectionTitle("10-Day Forecast")
            Spacer(modifier = Modifier.height(8.dp))
            DailyForecastList(
                forecasts = dailyForecasts,
                settings = settings,
                isDarkTheme = isDarkTheme,
                onDayClick = onDayClick
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Week Summary
        if (weekSummary.isNotEmpty()) {
            SectionTitle("Week Summary")
            Spacer(modifier = Modifier.height(8.dp))
            WeekSummaryCard(summary = weekSummary)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Last updated
        Text(
            text = "Last updated: ${DateTimeUtils.formatRelativeTime(currentWeather.lastUpdated)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun CurrentWeatherHeader(
    currentWeather: CurrentWeather,
    settings: AppSettings,
    isDarkTheme: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Weather Icon
        WeatherIcon(
            condition = currentWeather.condition,
            modifier = Modifier.size(80.dp),
            tint = getWeatherIconTint(currentWeather.condition, isDarkTheme)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Temperature
        Text(
            text = currentWeather.temperature.formatTemperature(settings.temperatureUnit),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Light,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        // Condition description
        Text(
            text = currentWeather.conditionDescription,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        // Feels like
        Text(
            text = "Feels like ${currentWeather.feelsLike.formatTemperature(settings.temperatureUnit)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Additional info row
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WeatherInfoChip(
                icon = { Icon(Icons.Outlined.WaterDrop, "Humidity", Modifier.size(16.dp)) },
                value = "${currentWeather.humidity}%"
            )
            WeatherInfoChip(
                icon = { Text("💨", style = MaterialTheme.typography.bodyMedium) },
                value = "${currentWeather.windSpeed.toInt()} km/h"
            )
            WeatherInfoChip(
                icon = { Text("☀️", style = MaterialTheme.typography.bodyMedium) },
                value = "UV ${currentWeather.uvIndex}"
            )
        }
    }
}

@Composable
private fun WeatherInfoChip(
    icon: @Composable () -> Unit,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        icon()
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun HourlyForecastRow(
    forecasts: List<HourlyForecast>,
    settings: AppSettings,
    isDarkTheme: Boolean
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        items(forecasts) { forecast ->
            HourlyForecastItem(
                forecast = forecast,
                settings = settings,
                isDarkTheme = isDarkTheme
            )
        }
    }
}

@Composable
private fun HourlyForecastItem(
    forecast: HourlyForecast,
    settings: AppSettings,
    isDarkTheme: Boolean
) {
    Card(
        modifier = Modifier.width(70.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = DateTimeUtils.formatHourOnly(forecast.time, settings.timeFormat),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            WeatherIcon(
                condition = forecast.condition,
                modifier = Modifier.size(28.dp),
                tint = getWeatherIconTint(forecast.condition, isDarkTheme)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = forecast.temperature.formatTemperature(settings.temperatureUnit),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            
            if (forecast.precipProbability > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${forecast.precipProbability}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun DailyForecastList(
    forecasts: List<DailyForecast>,
    settings: AppSettings,
    isDarkTheme: Boolean,
    onDayClick: (Long) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            forecasts.forEach { forecast ->
                DailyForecastItem(
                    forecast = forecast,
                    settings = settings,
                    isDarkTheme = isDarkTheme,
                    onClick = { onDayClick(forecast.date) }
                )
            }
        }
    }
}

@Composable
private fun DailyForecastItem(
    forecast: DailyForecast,
    settings: AppSettings,
    isDarkTheme: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            // Day name
            Text(
                text = DateTimeUtils.getShortDayName(forecast.date),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.width(60.dp)
            )
            
            // Weather icon and rain chance
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                WeatherIcon(
                    condition = forecast.condition,
                    modifier = Modifier.size(28.dp),
                    tint = getWeatherIconTint(forecast.condition, isDarkTheme)
                )
                
                if (forecast.precipProbability > 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${forecast.precipProbability}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                }
            }
            
            // High/Low temperatures
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = forecast.high.formatTemperature(settings.temperatureUnit),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.End
                )
                Text(
                    text = forecast.low.formatTemperature(settings.temperatureUnit),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.width(40.dp),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun WeekSummaryCard(summary: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = summary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator()
            Text(
                text = "Loading weather...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "😕",
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
            Button(onClick = onRetry) {
                Text("Try Again")
            }
        }
    }
}

@Composable
private fun NoLocationState(onAddLocation: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            )
            Text(
                text = "No location selected",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Add a city or enable location access to see weather",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Button(onClick = onAddLocation) {
                Text("Add Location")
            }
        }
    }
}

@Composable
private fun WarningBanner(
    message: String,
    onAction: () -> Unit,
    actionText: String
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onAction,
                modifier = Modifier.height(32.dp)
            ) {
                Text(actionText, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
