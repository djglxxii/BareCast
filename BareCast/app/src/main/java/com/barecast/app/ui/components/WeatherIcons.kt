package com.barecast.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.QuestionMark
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.barecast.app.domain.model.WeatherCondition

/**
 * Get the appropriate weather icon for a condition
 */
fun getWeatherIcon(condition: WeatherCondition): ImageVector {
    return when (condition) {
        WeatherCondition.CLEAR -> Icons.Default.WbSunny
        WeatherCondition.PARTLY_CLOUDY -> Icons.Default.WbCloudy
        WeatherCondition.CLOUDY -> Icons.Default.Cloud
        WeatherCondition.RAIN -> Icons.Default.WaterDrop
        WeatherCondition.THUNDERSTORM -> Icons.Default.Thunderstorm
        WeatherCondition.SNOW -> Icons.Outlined.AcUnit
        WeatherCondition.FOG -> Icons.Outlined.Grain
        WeatherCondition.OTHER -> Icons.Outlined.QuestionMark
    }
}

/**
 * Get the tint color for a weather icon
 */
fun getWeatherIconTint(condition: WeatherCondition, isDarkTheme: Boolean): Color {
    return when (condition) {
        WeatherCondition.CLEAR -> if (isDarkTheme) Color(0xFFFFD54F) else Color(0xFFFFA000)
        WeatherCondition.PARTLY_CLOUDY -> if (isDarkTheme) Color(0xFF90CAF9) else Color(0xFF1976D2)
        WeatherCondition.CLOUDY -> if (isDarkTheme) Color(0xFFB0BEC5) else Color(0xFF607D8B)
        WeatherCondition.RAIN -> if (isDarkTheme) Color(0xFF64B5F6) else Color(0xFF1565C0)
        WeatherCondition.THUNDERSTORM -> if (isDarkTheme) Color(0xFFFFCA28) else Color(0xFFFF8F00)
        WeatherCondition.SNOW -> if (isDarkTheme) Color(0xFFE1F5FE) else Color(0xFF81D4FA)
        WeatherCondition.FOG -> if (isDarkTheme) Color(0xFFCFD8DC) else Color(0xFF90A4AE)
        WeatherCondition.OTHER -> if (isDarkTheme) Color(0xFF9E9E9E) else Color(0xFF757575)
    }
}

/**
 * Composable weather icon with appropriate styling
 */
@Composable
fun WeatherIcon(
    condition: WeatherCondition,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    contentDescription: String? = null
) {
    Icon(
        imageVector = getWeatherIcon(condition),
        contentDescription = contentDescription ?: condition.name,
        modifier = modifier,
        tint = tint
    )
}
