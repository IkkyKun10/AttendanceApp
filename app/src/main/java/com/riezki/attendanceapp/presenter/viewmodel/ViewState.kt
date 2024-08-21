package com.riezki.attendanceapp.presenter.viewmodel

import android.location.Location

/**
 * @author riezky maisyar
 */

sealed interface ViewState {
    data object Loading : ViewState
    data class Success(val data: Location?) : ViewState
    data object RevokePermission : ViewState

}