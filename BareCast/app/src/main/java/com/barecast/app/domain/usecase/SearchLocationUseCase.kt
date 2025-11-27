package com.barecast.app.domain.usecase

import com.barecast.app.core.Result
import com.barecast.app.data.repository.LocationRepository
import com.barecast.app.domain.model.CityResult
import javax.inject.Inject

/**
 * Use case for searching locations/cities
 */
class SearchLocationUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    suspend fun execute(query: String): Result<List<CityResult>> {
        if (query.isBlank() || query.length < 2) {
            return Result.Success(emptyList())
        }
        return locationRepository.searchCity(query.trim())
    }
}
