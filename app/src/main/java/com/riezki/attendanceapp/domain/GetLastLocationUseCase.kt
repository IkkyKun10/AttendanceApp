package com.riezki.attendanceapp.domain

import android.location.Location
import com.riezki.attendanceapp.core.data.LocationService

/**
 * @author riezkymaisyar
 */

class GetLastLocationUseCase(
    private val locationService: LocationService
) {
    fun getLocation(
        onSuccess: (Location) -> Unit
    ) {
        locationService.getLocation(onSuccess)
    }
}