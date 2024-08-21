package com.riezki.attendanceapp.presenter

import kotlin.math.*

object Calculate {

    fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371e3 // Radius Bumi dalam meter

        // Mengubah derajat ke radian
        val phi1 = lat1 * (Math.PI / 180)
        val phi2 = lat2 * (Math.PI / 180)
        val deltaPhi = (lat2 - lat1) * (Math.PI / 180)
        val deltaLambda = (lon2 - lon1) * (Math.PI / 180)

        // Haversine formula
        val a = sin(deltaPhi / 2) * sin(deltaPhi / 2) +
                cos(phi1) * cos(phi2) *
                sin(deltaLambda / 2) * sin(deltaLambda / 2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        val distance = R * c // Jarak dalam meter

        return distance
    }
}