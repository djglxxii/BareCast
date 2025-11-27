package com.barecast.app.data.api

import com.barecast.app.data.api.dto.GeocodingResultDto
import com.barecast.app.data.api.dto.OneCallResponseDto
import com.barecast.app.data.api.dto.ReverseGeocodingResultDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * OpenWeatherMap API service interface
 */
interface WeatherApiService {
    
    /**
     * One Call API 3.0 - Get current weather, hourly and daily forecast
     */
    @GET("onecall")
    suspend fun getOneCallWeather(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String = "metric",
        @Query("exclude") exclude: String = "minutely,alerts"
    ): OneCallResponseDto
    
    /**
     * Geocoding API - Search for city by name
     */
    @GET("geo/1.0/direct")
    suspend fun searchCity(
        @Query("q") query: String,
        @Query("limit") limit: Int = 5,
        @Query("appid") apiKey: String
    ): List<GeocodingResultDto>
    
    /**
     * Reverse Geocoding API - Get location name from coordinates
     */
    @GET("geo/1.0/reverse")
    suspend fun reverseGeocode(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("limit") limit: Int = 1,
        @Query("appid") apiKey: String
    ): List<ReverseGeocodingResultDto>
}
