package com.barecast.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.barecast.app.domain.model.ThemeMode
import com.barecast.app.domain.model.WeatherCondition

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    inversePrimary = LightInversePrimary
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    inversePrimary = DarkInversePrimary
)

@Composable
fun BareCastTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

/**
 * Returns a gradient brush based on the weather condition
 */
fun getWeatherGradient(condition: WeatherCondition, isDarkTheme: Boolean): Brush {
    val (startColor, endColor) = when (condition) {
        WeatherCondition.CLEAR -> {
            if (isDarkTheme) ClearNightStart to ClearNightEnd
            else ClearDayStart to ClearDayEnd
        }
        WeatherCondition.PARTLY_CLOUDY -> {
            if (isDarkTheme) CloudyStart.copy(alpha = 0.8f) to CloudyEnd.copy(alpha = 0.6f)
            else SkyBlue to CloudyEnd
        }
        WeatherCondition.CLOUDY -> CloudyStart to CloudyEnd
        WeatherCondition.RAIN -> RainyStart to RainyEnd
        WeatherCondition.THUNDERSTORM -> ThunderstormStart to ThunderstormEnd
        WeatherCondition.SNOW -> {
            if (isDarkTheme) Color(0xFF37474F) to Color(0xFF546E7A)
            else SnowyStart to SnowyEnd
        }
        WeatherCondition.FOG -> FoggyStart to FoggyEnd
        WeatherCondition.OTHER -> {
            if (isDarkTheme) DarkBackground to DarkSurface
            else LightBackground to LightSurface
        }
    }
    
    return Brush.verticalGradient(
        colors = listOf(startColor, endColor)
    )
}

/**
 * Returns a color based on temperature for charts/indicators
 */
fun getTemperatureColor(tempCelsius: Double): Color {
    return when {
        tempCelsius >= 35 -> HotColor
        tempCelsius >= 25 -> WarmColor
        tempCelsius >= 15 -> MildColor
        tempCelsius >= 5 -> CoolColor
        tempCelsius >= -5 -> ColdColor
        else -> FreezingColor
    }
}
