package com.riezki.attendanceapp.core.data

import android.location.Location
import kotlinx.coroutines.flow.Flow

/**
 * @author riezky maisyar
 */

interface LocationService {

    fun getCurrentLocation(): Flow<Location>

    fun requestGetLocationUpdates() : Flow<Location>

    fun getLocation(onSuccess: (Location) -> Unit)
}