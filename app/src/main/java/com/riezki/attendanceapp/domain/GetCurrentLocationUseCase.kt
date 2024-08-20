package com.riezki.attendanceapp.domain

import com.riezki.attendanceapp.core.data.LocationService

/**
 * @author riezky maisyar
 */

class GetCurrentLocationUseCase (
    private val locationService: LocationService
) {
    operator fun invoke() = locationService.getCurrentLocation()
}