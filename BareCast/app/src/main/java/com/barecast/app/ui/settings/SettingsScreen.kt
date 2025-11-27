package com.barecast.app.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.barecast.app.domain.model.AppSettings
import com.barecast.app.domain.model.TemperatureUnit
import com.barecast.app.domain.model.ThemeMode
import com.barecast.app.domain.model.TimeFormat
import com.barecast.app.domain.model.WindUnit
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()
    var showTempUnitSheet by remember { mutableStateOf(false) }
    var showWindUnitSheet by remember { mutableStateOf(false) }
    var showTimeFormatSheet by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            
            // Units section
            SectionHeader("Units")
            
            SettingsItem(
                icon = Icons.Outlined.Thermostat,
                title = "Temperature",
                subtitle = when (settings.temperatureUnit) {
                    TemperatureUnit.CELSIUS -> "Celsius (°C)"
                    TemperatureUnit.FAHRENHEIT -> "Fahrenheit (°F)"
                },
                onClick = { showTempUnitSheet = true }
            )
            
            SettingsItem(
                icon = Icons.Outlined.Speed,
                title = "Wind speed",
                subtitle = when (settings.windUnit) {
                    WindUnit.KMH -> "Kilometers per hour (km/h)"
                    WindUnit.MPH -> "Miles per hour (mph)"
                },
                onClick = { showWindUnitSheet = true }
            )
            
            SettingsItem(
                icon = Icons.Outlined.Schedule,
                title = "Time format",
                subtitle = when (settings.timeFormat) {
                    TimeFormat.HOUR_12 -> "12-hour"
                    TimeFormat.HOUR_24 -> "24-hour"
                },
                onClick = { showTimeFormatSheet = true }
            )
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            // Appearance section
            SectionHeader("Appearance")
            
            SettingsItem(
                icon = Icons.Outlined.DarkMode,
                title = "Theme",
                subtitle = when (settings.themeMode) {
                    ThemeMode.SYSTEM -> "System default"
                    ThemeMode.LIGHT -> "Light"
                    ThemeMode.DARK -> "Dark"
                },
                onClick = { showThemeSheet = true }
            )
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            // About section
            SectionHeader("About")
            
            SettingsInfoItem(
                title = "Version",
                value = "1.0.0"
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
    
    // Bottom sheets for selection
    if (showTempUnitSheet) {
        SelectionBottomSheet(
            title = "Temperature Unit",
            options = listOf(
                SelectionOption("Celsius (°C)", TemperatureUnit.CELSIUS),
                SelectionOption("Fahrenheit (°F)", TemperatureUnit.FAHRENHEIT)
            ),
            selectedValue = settings.temperatureUnit,
            onSelect = { viewModel.setTemperatureUnit(it) },
            onDismiss = { showTempUnitSheet = false }
        )
    }
    
    if (showWindUnitSheet) {
        SelectionBottomSheet(
            title = "Wind Speed Unit",
            options = listOf(
                SelectionOption("Kilometers per hour (km/h)", WindUnit.KMH),
                SelectionOption("Miles per hour (mph)", WindUnit.MPH)
            ),
            selectedValue = settings.windUnit,
            onSelect = { viewModel.setWindUnit(it) },
            onDismiss = { showWindUnitSheet = false }
        )
    }
    
    if (showTimeFormatSheet) {
        SelectionBottomSheet(
            title = "Time Format",
            options = listOf(
                SelectionOption("12-hour", TimeFormat.HOUR_12),
                SelectionOption("24-hour", TimeFormat.HOUR_24)
            ),
            selectedValue = settings.timeFormat,
            onSelect = { viewModel.setTimeFormat(it) },
            onDismiss = { showTimeFormatSheet = false }
        )
    }
    
    if (showThemeSheet) {
        SelectionBottomSheet(
            title = "Theme",
            options = listOf(
                SelectionOption("System default", ThemeMode.SYSTEM),
                SelectionOption("Light", ThemeMode.LIGHT),
                SelectionOption("Dark", ThemeMode.DARK)
            ),
            selectedValue = settings.themeMode,
            onSelect = { viewModel.setThemeMode(it) },
            onDismiss = { showThemeSheet = false }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun SettingsInfoItem(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

data class SelectionOption<T>(
    val label: String,
    val value: T
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> SelectionBottomSheet(
    title: String,
    options: List<SelectionOption<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )
            
            options.forEach { option ->
                Surface(
                    onClick = {
                        onSelect(option.value)
                        scope.launch {
                            sheetState.hide()
                            onDismiss()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (option.value == selectedValue) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
