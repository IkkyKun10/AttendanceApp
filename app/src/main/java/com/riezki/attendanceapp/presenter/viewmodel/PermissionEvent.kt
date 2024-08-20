package com.riezki.attendanceapp.presenter.viewmodel

/**
 * @author riezky maisyar
 */

sealed interface PermissionEvent {
    data object PermissionGranted : PermissionEvent
    data object PermissionDenied : PermissionEvent
}