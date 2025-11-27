/**
 * BareCast5 — Simple Weather App
 * Uses Open-Meteo API (no API key required)
 */

// === Application State ===
const appState = {
  locationName: null,
  coords: { lat: null, lon: null },
  current: null,
  hourly: [],
  daily: [],
  activeTab: 'now'
};

// === DOM Element References ===
const elements = {
  locationDisplay: null,
  geoBtn: null,
  cityInput: null,
  searchBtn: null,
  errorMsg: null,
  loadingIndicator: null,
  weatherContent: null,
  currentTemp: null,
  feelsLike: null,
  currentIcon: null,
  conditionText: null,
  windSpeed: null,
  humidity: null,
  precipitation: null,
  hourlyList: null,
  dailyList: null,
  nowSummary: null,
  tabs: null,
  tabPanels: null
};

// === Weather Code Mapping ===
// Maps Open-Meteo WMO weather codes to human-readable text and icons
const weatherCodes = {
  0: { text: 'Clear sky', icon: '☀️' },
  1: { text: 'Mainly clear', icon: '🌤️' },
  2: { text: 'Partly cloudy', icon: '⛅' },
  3: { text: 'Overcast', icon: '☁️' },
  45: { text: 'Foggy', icon: '🌫️' },
  48: { text: 'Depositing rime fog', icon: '🌫️' },
  51: { text: 'Light drizzle', icon: '🌦️' },
  53: { text: 'Moderate drizzle', icon: '🌦️' },
  55: { text: 'Dense drizzle', icon: '🌧️' },
  56: { text: 'Light freezing drizzle', icon: '🌨️' },
  57: { text: 'Dense freezing drizzle', icon: '🌨️' },
  61: { text: 'Slight rain', icon: '🌧️' },
  63: { text: 'Moderate rain', icon: '🌧️' },
  65: { text: 'Heavy rain', icon: '🌧️' },
  66: { text: 'Light freezing rain', icon: '🌨️' },
  67: { text: 'Heavy freezing rain', icon: '🌨️' },
  71: { text: 'Slight snow', icon: '🌨️' },
  73: { text: 'Moderate snow', icon: '❄️' },
  75: { text: 'Heavy snow', icon: '❄️' },
  77: { text: 'Snow grains', icon: '🌨️' },
  80: { text: 'Slight rain showers', icon: '🌦️' },
  81: { text: 'Moderate rain showers', icon: '🌧️' },
  82: { text: 'Violent rain showers', icon: '⛈️' },
  85: { text: 'Slight snow showers', icon: '🌨️' },
  86: { text: 'Heavy snow showers', icon: '❄️' },
  95: { text: 'Thunderstorm', icon: '⛈️' },
  96: { text: 'Thunderstorm with slight hail', icon: '⛈️' },
  99: { text: 'Thunderstorm with heavy hail', icon: '⛈️' }
};

// === Utility Functions ===

/**
 * Get weather description from code
 */
function getWeatherInfo(code) {
  return weatherCodes[code] || { text: 'Unknown', icon: '🌡️' };
}

/**
 * Format hour for display (e.g., "2 PM")
 */
function formatHour(isoString) {
  const date = new Date(isoString);
  return date.toLocaleTimeString('en-US', { 
    hour: 'numeric', 
    hour12: true 
  });
}

/**
 * Format day for display (e.g., "Thu")
 */
function formatDay(isoString, index) {
  if (index === 0) return 'Today';
  const date = new Date(isoString);
  return date.toLocaleDateString('en-US', { weekday: 'short' });
}

/**
 * Show error message
 */
function showError(message) {
  elements.errorMsg.textContent = message;
  elements.errorMsg.classList.add('visible');
}

/**
 * Hide error message
 */
function hideError() {
  elements.errorMsg.textContent = '';
  elements.errorMsg.classList.remove('visible');
}

/**
 * Show loading state
 */
function showLoading() {
  elements.loadingIndicator.classList.add('visible');
  elements.weatherContent.classList.remove('visible');
}

/**
 * Hide loading state
 */
function hideLoading() {
  elements.loadingIndicator.classList.remove('visible');
}

/**
 * Show weather content
 */
function showWeatherContent() {
  elements.weatherContent.classList.add('visible');
}

// === API Functions ===

/**
 * Reverse geocode coordinates to location name using Open-Meteo geocoding
 */
async function reverseGeocode(lat, lon) {
  try {
    // Use Nominatim for reverse geocoding (free, no API key)
    const url = `https://nominatim.openstreetmap.org/reverse?lat=${lat}&lon=${lon}&format=json`;
    const response = await fetch(url, {
      headers: {
        'User-Agent': 'BareCast5 Weather App'
      }
    });
    
    if (!response.ok) {
      throw new Error('Reverse geocoding failed');
    }
    
    const data = await response.json();
    const address = data.address;
    
    // Build a readable location name
    const city = address.city || address.town || address.village || address.municipality || '';
    const state = address.state || '';
    const country = address.country_code?.toUpperCase() || '';
    
    const parts = [city, state, country].filter(Boolean);
    return parts.join(', ') || `${lat.toFixed(2)}°, ${lon.toFixed(2)}°`;
  } catch (error) {
    console.warn('Reverse geocoding failed:', error);
    return `${lat.toFixed(2)}°, ${lon.toFixed(2)}°`;
  }
}

/**
 * Geocode city name to coordinates using Open-Meteo geocoding
 */
async function geocodeCity(cityText) {
  const url = `https://geocoding-api.open-meteo.com/v1/search?name=${encodeURIComponent(cityText)}&count=1&language=en&format=json`;
  
  const response = await fetch(url);
  
  if (!response.ok) {
    throw new Error('Failed to search for city');
  }
  
  const data = await response.json();
  
  if (!data.results || data.results.length === 0) {
    throw new Error('City not found. Try a different search term.');
  }
  
  const result = data.results[0];
  return {
    lat: result.latitude,
    lon: result.longitude,
    name: [
      result.name,
      result.admin1,
      result.country_code?.toUpperCase()
    ].filter(Boolean).join(', ')
  };
}

/**
 * Fetch weather data from Open-Meteo
 */
async function fetchWeather(lat, lon) {
  const params = new URLSearchParams({
    latitude: lat,
    longitude: lon,
    current: 'temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m,precipitation',
    hourly: 'temperature_2m,weather_code',
    daily: 'weather_code,temperature_2m_max,temperature_2m_min',
    timezone: 'auto',
    forecast_days: 7
  });
  
  const url = `https://api.open-meteo.com/v1/forecast?${params}`;
  const response = await fetch(url);
  
  if (!response.ok) {
    throw new Error('Failed to fetch weather data');
  }
  
  return await response.json();
}

// === Rendering Functions ===

/**
 * Render current weather conditions
 */
function renderCurrent() {
  if (!appState.current) return;
  
  const { temperature, feelsLike, weatherCode, windSpeed, humidity, precipitation } = appState.current;
  const weather = getWeatherInfo(weatherCode);
  
  elements.currentTemp.textContent = `${Math.round(temperature)}°`;
  elements.feelsLike.textContent = `Feels like ${Math.round(feelsLike)}°`;
  elements.currentIcon.textContent = weather.icon;
  elements.conditionText.textContent = weather.text;
  elements.windSpeed.textContent = `${Math.round(windSpeed)} km/h`;
  elements.humidity.textContent = `${humidity}%`;
  elements.precipitation.textContent = `${precipitation} mm`;
  
  // Update now summary
  elements.nowSummary.textContent = `It's currently ${Math.round(temperature)}° and ${weather.text.toLowerCase()}. Wind at ${Math.round(windSpeed)} km/h with ${humidity}% humidity.`;
}

/**
 * Render hourly forecast (next 12 hours)
 */
function renderHourly() {
  if (!appState.hourly || appState.hourly.length === 0) return;
  
  elements.hourlyList.innerHTML = appState.hourly.slice(0, 12).map(hour => {
    const weather = getWeatherInfo(hour.weatherCode);
    return `
      <div class="hourly-item">
        <span class="hourly-time">${hour.time}</span>
        <span class="hourly-icon">${weather.icon}</span>
        <span class="hourly-temp">${Math.round(hour.temperature)}°</span>
      </div>
    `;
  }).join('');
}

/**
 * Render daily forecast (7 days)
 */
function renderDaily() {
  if (!appState.daily || appState.daily.length === 0) return;
  
  elements.dailyList.innerHTML = appState.daily.map((day, index) => {
    const weather = getWeatherInfo(day.weatherCode);
    return `
      <div class="daily-item">
        <span class="daily-day">${formatDay(day.date, index)}</span>
        <span class="daily-icon">${weather.icon}</span>
        <span class="daily-condition">${weather.text}</span>
        <div class="daily-temps">
          <span class="daily-high">${Math.round(day.maxTemp)}°</span>
          <span class="daily-low">${Math.round(day.minTemp)}°</span>
        </div>
      </div>
    `;
  }).join('');
}

/**
 * Update all weather displays
 */
function renderWeather() {
  renderCurrent();
  renderHourly();
  renderDaily();
  hideLoading();
  showWeatherContent();
}

/**
 * Update location display
 */
function renderLocation() {
  elements.locationDisplay.textContent = appState.locationName || '—';
}

// === Tab Management ===

/**
 * Switch to a specific tab
 */
function switchTab(tabId) {
  appState.activeTab = tabId;
  
  // Update tab buttons
  elements.tabs.forEach(tab => {
    tab.classList.toggle('active', tab.dataset.tab === tabId);
  });
  
  // Update tab panels
  elements.tabPanels.forEach(panel => {
    const panelId = panel.id.replace('panel-', '');
    panel.classList.toggle('active', panelId === tabId);
  });
}

// === Main Actions ===

/**
 * Process weather data from API response
 */
function processWeatherData(data) {
  // Process current weather
  appState.current = {
    temperature: data.current.temperature_2m,
    feelsLike: data.current.apparent_temperature,
    weatherCode: data.current.weather_code,
    windSpeed: data.current.wind_speed_10m,
    humidity: data.current.relative_humidity_2m,
    precipitation: data.current.precipitation
  };
  
  // Process hourly data - find current hour index and get next 12 hours
  const currentHour = new Date().getHours();
  const currentDate = new Date().toISOString().split('T')[0];
  
  // Find the index of the current hour in the hourly data
  let startIndex = 0;
  for (let i = 0; i < data.hourly.time.length; i++) {
    const hourDate = data.hourly.time[i].split('T')[0];
    const hourTime = parseInt(data.hourly.time[i].split('T')[1].split(':')[0]);
    if (hourDate === currentDate && hourTime >= currentHour) {
      startIndex = i;
      break;
    }
  }
  
  appState.hourly = [];
  for (let i = startIndex; i < Math.min(startIndex + 12, data.hourly.time.length); i++) {
    appState.hourly.push({
      time: formatHour(data.hourly.time[i]),
      temperature: data.hourly.temperature_2m[i],
      weatherCode: data.hourly.weather_code[i]
    });
  }
  
  // Process daily data
  appState.daily = [];
  for (let i = 0; i < data.daily.time.length; i++) {
    appState.daily.push({
      date: data.daily.time[i],
      maxTemp: data.daily.temperature_2m_max[i],
      minTemp: data.daily.temperature_2m_min[i],
      weatherCode: data.daily.weather_code[i]
    });
  }
}

/**
 * Use browser geolocation to get weather
 */
async function useBrowserLocation() {
  if (!navigator.geolocation) {
    showError('Geolocation is not supported by your browser.');
    return;
  }
  
  hideError();
  showLoading();
  
  try {
    const position = await new Promise((resolve, reject) => {
      navigator.geolocation.getCurrentPosition(resolve, reject, {
        enableHighAccuracy: false,
        timeout: 10000,
        maximumAge: 300000 // 5 minutes
      });
    });
    
    const { latitude, longitude } = position.coords;
    appState.coords = { lat: latitude, lon: longitude };
    
    // Get location name
    appState.locationName = await reverseGeocode(latitude, longitude);
    renderLocation();
    
    // Fetch weather
    const weatherData = await fetchWeather(latitude, longitude);
    processWeatherData(weatherData);
    renderWeather();
    
  } catch (error) {
    hideLoading();
    
    if (error.code === 1) {
      showError('Location access denied. Please search by city name instead.');
    } else if (error.code === 2) {
      showError('Unable to determine your location. Please try searching by city.');
    } else if (error.code === 3) {
      showError('Location request timed out. Please try again or search by city.');
    } else {
      showError('Failed to get weather. Please try again.');
    }
    console.error('Geolocation error:', error);
  }
}

/**
 * Search weather by city name
 */
async function searchByCity(cityText) {
  if (!cityText.trim()) {
    showError('Please enter a city name.');
    return;
  }
  
  hideError();
  showLoading();
  
  try {
    // Geocode city
    const location = await geocodeCity(cityText);
    appState.coords = { lat: location.lat, lon: location.lon };
    appState.locationName = location.name;
    renderLocation();
    
    // Fetch weather
    const weatherData = await fetchWeather(location.lat, location.lon);
    processWeatherData(weatherData);
    renderWeather();
    
  } catch (error) {
    hideLoading();
    showError(error.message || 'Failed to find city. Please try again.');
    console.error('Search error:', error);
  }
}

// === Initialization ===

/**
 * Cache DOM element references
 */
function cacheElements() {
  elements.locationDisplay = document.getElementById('locationDisplay');
  elements.geoBtn = document.getElementById('geoBtn');
  elements.cityInput = document.getElementById('cityInput');
  elements.searchBtn = document.getElementById('searchBtn');
  elements.errorMsg = document.getElementById('errorMsg');
  elements.loadingIndicator = document.getElementById('loadingIndicator');
  elements.weatherContent = document.getElementById('weatherContent');
  elements.currentTemp = document.getElementById('currentTemp');
  elements.feelsLike = document.getElementById('feelsLike');
  elements.currentIcon = document.getElementById('currentIcon');
  elements.conditionText = document.getElementById('conditionText');
  elements.windSpeed = document.getElementById('windSpeed');
  elements.humidity = document.getElementById('humidity');
  elements.precipitation = document.getElementById('precipitation');
  elements.hourlyList = document.getElementById('hourlyList');
  elements.dailyList = document.getElementById('dailyList');
  elements.nowSummary = document.getElementById('nowSummary');
  elements.tabs = document.querySelectorAll('.tab');
  elements.tabPanels = document.querySelectorAll('.tab-panel');
}

/**
 * Set up event listeners
 */
function setupEventListeners() {
  // Geolocation button
  elements.geoBtn.addEventListener('click', useBrowserLocation);
  
  // Search button
  elements.searchBtn.addEventListener('click', () => {
    searchByCity(elements.cityInput.value);
  });
  
  // Search on Enter key
  elements.cityInput.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') {
      searchByCity(elements.cityInput.value);
    }
  });
  
  // Tab switching
  elements.tabs.forEach(tab => {
    tab.addEventListener('click', () => {
      switchTab(tab.dataset.tab);
    });
  });
}

/**
 * Initialize the app
 */
function initApp() {
  cacheElements();
  setupEventListeners();
  
  // Try to auto-detect location on load
  useBrowserLocation();
}

// Start the app when DOM is ready
document.addEventListener('DOMContentLoaded', initApp);
