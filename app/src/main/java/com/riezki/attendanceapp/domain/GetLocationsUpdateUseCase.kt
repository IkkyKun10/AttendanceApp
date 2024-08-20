package com.riezki.attendanceapp.domain

import com.riezki.attendanceapp.core.data.LocationService

/**
 * @author riezky maisyar
 */

class GetLocationsUpdateUseCase(
    private val locationService: LocationService
) {
    operator fun invoke() = locationService.requestGetLocationUpdates()
}