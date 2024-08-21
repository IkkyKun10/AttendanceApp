package com.riezki.attendanceapp.core.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.riezki.attendanceapp.core.utils.hasLocationPermit
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * @author riezky maisyar
 */

@SuppressLint("MissingPermission")
class LocationServiceImpl(
    private val context: Context,
    private val locationFusedClient: FusedLocationProviderClient
) : LocationService {

    override fun getLocation(onSuccess: (Location) -> Unit) {
        if (!context.hasLocationPermit()) {
            return
        }
        locationFusedClient
            .lastLocation
            .addOnSuccessListener { location ->
                onSuccess(location)
            }
    }

    override fun getCurrentLocation(): Flow<Location> {
        return callbackFlow {
            if (!context.hasLocationPermit()) {
                Toast.makeText(
                    context,
                    "You must give permission location for this app",
                    Toast.LENGTH_SHORT
                ).show()
                return@callbackFlow
            }

            val request = LocationRequest.Builder(5000L)
                .setIntervalMillis(5000L)
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .build()

            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(location: LocationResult) {
                    super.onLocationResult(location)
                    location.locations.lastOrNull()?.let {
                        trySend(it)
                        Log.i(
                            "CurrentLocation", "onLocationResult: lat ${it.latitude}, lon ${it.longitude}"
                        )
                    }
                }
            }

            locationFusedClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )

            awaitClose {
                locationFusedClient.removeLocationUpdates(locationCallback)
            }
        }
    }

    override fun requestGetLocationUpdates(): Flow<Location> {
        return callbackFlow {
            if (!context.hasLocationPermit()) {
                Toast.makeText(
                    context,
                    "You must give permission location for this app",
                    Toast.LENGTH_SHORT
                ).show()
                return@callbackFlow
            }

            val request = LocationRequest
                .Builder(5000L)
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .build()

            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(location: LocationResult) {
                    super.onLocationResult(location)
                    location.lastLocation?.let {
                        trySend(it)
                        Log.i(
                            "locationUpdates", "onLocationResult: lat ${it.latitude}, lon ${it.longitude}"
                        )
                    }
                }
            }

            locationFusedClient.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )

            awaitClose {
                locationFusedClient.removeLocationUpdates(locationCallback)
            }
        }
    }
}