# BareCast 🌤️

A clean, minimal, ad-free weather app for Android built with modern Android development practices.

## Features

- **Clean, minimal UI** - No ads, no clutter, just weather
- **Current conditions** - Temperature, feels-like, humidity, wind, UV index
- **Hourly forecast** - Next 24 hours with precipitation probability
- **10-day forecast** - Daily high/low with weather conditions
- **Week summary** - Natural language overview of the upcoming week
- **Multiple locations** - Save and switch between locations
- **Auto-detect location** - Uses device GPS for current location weather
- **Offline support** - Cached data available when offline
- **Customizable units** - °C/°F, km/h/mph, 12/24 hour time
- **Theme support** - System default, light, or dark theme
- **Weather-based theming** - Subtle background gradients based on conditions

## Tech Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose (Material 3)
- **Architecture**: MVVM with Clean Architecture principles
- **Navigation**: Navigation Compose (single-activity)
- **Dependency Injection**: Hilt
- **Networking**: Retrofit + OkHttp + Moshi
- **Local Storage**: Room + DataStore Preferences
- **Async**: Kotlin Coroutines + Flow
- **Location**: Google Play Services Location

## Project Structure

```
com.barecast.app/
├── core/               # Utilities, constants, result wrappers
├── data/
│   ├── api/            # Retrofit service, DTOs, mappers
│   ├── local/          # Room database, DAOs, DataStore
│   ├── mock/           # Mock data for testing/demo
│   └── repository/     # Repository implementations
├── di/                 # Hilt modules
├── domain/
│   ├── model/          # Domain models
│   └── usecase/        # Business logic use cases
└── ui/
    ├── components/     # Reusable composables
    ├── details/        # Day details screen
    ├── home/           # Main weather screen
    ├── location/       # Location management
    ├── settings/       # App settings
    └── theme/          # Theme, colors, typography
```

## Setup

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34

### API Key Configuration

1. Get a free API key from [OpenWeatherMap](https://openweathermap.org/api)
2. Open `app/build.gradle.kts`
3. Replace `"YOUR_API_KEY_HERE"` with your actual API key:

```kotlin
buildConfigField("String", "WEATHER_API_KEY", "\"your_actual_api_key\"")
```

### Running the App

1. Clone the repository
2. Open the project in Android Studio
3. Sync Gradle files
4. Run on a device or emulator (min SDK 26)

### Demo Mode

If no API key is configured, the app automatically uses **mock data** for demonstration purposes. This allows you to explore all features without an API key.

## Building

```bash
# Debug build
./gradlew assembleDebug

# Release build (requires signing configuration)
./gradlew assembleRelease
```

## Architecture

### Data Flow

```
UI (Compose) 
    ↓ observe StateFlow
ViewModel 
    ↓ call
UseCase 
    ↓ call
Repository 
    ↓ fetch/cache
API Service / Local Database
```

### Key Components

- **ViewModels** expose `StateFlow<UiState>` for reactive UI updates
- **Use Cases** encapsulate single business operations
- **Repositories** abstract data sources and handle caching
- **Mappers** transform API DTOs to clean domain models

## Screenshots

*Coming soon*

## Screens

### Home Screen
- Current weather with large temperature display
- Weather condition icon and description
- Feels-like, humidity, wind, UV info
- Horizontal hourly forecast strip (24h)
- Vertical daily forecast list (10 days)
- Week summary card

### Location Screen
- Current location option (with permission handling)
- Search field for finding cities
- List of saved locations
- Set default location
- Delete saved locations

### Day Details Screen
- Full date and condition display
- High/low temperatures
- Weather details (humidity, wind, UV)
- Sunrise/sunset times
- Hourly breakdown for that day

### Settings Screen
- Temperature units (°C / °F)
- Wind speed units (km/h / mph)
- Time format (12h / 24h)
- Theme (System / Light / Dark)

## Permissions

- `INTERNET` - For fetching weather data
- `ACCESS_NETWORK_STATE` - For checking connectivity
- `ACCESS_FINE_LOCATION` - For auto-detecting location (optional)
- `ACCESS_COARSE_LOCATION` - Fallback location permission

## License

This project is for educational/personal use.

## Contributing

This is a demonstration project. Feel free to fork and modify for your own use.

---

Built with ❤️ using Jetpack Compose
