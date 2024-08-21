package com.riezki.attendanceapp.presenter.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.riezki.attendanceapp.domain.GetCurrentLocationUseCase
import com.riezki.attendanceapp.domain.GetLastLocationUseCase
import com.riezki.attendanceapp.domain.GetLocationsUpdateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * @author riezky maisyar
 */

@HiltViewModel
class LocationViewModel @Inject constructor(
    private val currentLocationUseCase: GetCurrentLocationUseCase,
    private val locationUpdateUseCase: GetLocationsUpdateUseCase,
    private val lastLocationUseCase: GetLastLocationUseCase
) : ViewModel() {

    private val _viewState: MutableStateFlow<ViewState> = MutableStateFlow(ViewState.Loading)
    val viewState = _viewState.asStateFlow()

    fun onEvent(event: PermissionEvent) {
        when (event) {
            PermissionEvent.PermissionGranted -> {
                viewModelScope.launch {
                    currentLocationUseCase().collectLatest {
                        _viewState.value = ViewState.Success(it)
                    }
                }
            }

            PermissionEvent.PermissionDenied -> {
                _viewState.value = ViewState.RevokePermission
            }
        }
    }

    fun getLastLocation(
        onSuccess: (Location) -> Unit
    ) {
        lastLocationUseCase.getLocation {
            onSuccess(it)
        }

    }
}