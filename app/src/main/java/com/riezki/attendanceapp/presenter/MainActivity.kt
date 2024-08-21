package com.riezki.attendanceapp.presenter

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerInfoWindowContent
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.riezki.attendanceapp.core.utils.hasLocationPermit
import com.riezki.attendanceapp.presenter.ui.theme.AttendanceAppTheme
import com.riezki.attendanceapp.presenter.viewmodel.LocationViewModel
import com.riezki.attendanceapp.presenter.viewmodel.PermissionEvent
import com.riezki.attendanceapp.presenter.viewmodel.ViewState
import dagger.hilt.android.AndroidEntryPoint

@OptIn(ExperimentalPermissionsApi::class)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val locationViewModel: LocationViewModel = hiltViewModel()

            val permissionState = rememberMultiplePermissionsState(
                permissions = listOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
            )

            val viewState by locationViewModel.viewState.collectAsStateWithLifecycle()

            AttendanceAppTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var pinLocation by remember {
                        mutableStateOf<LatLng?>(null)
                    }

                    val openAlertDialog = remember { mutableStateOf(false) }

                    var userInAreaAttendance by remember {
                        mutableStateOf(false)
                    }

                    LaunchedEffect(key1 = !hasLocationPermit()) {
                        permissionState.launchMultiplePermissionRequest()
                    }

                    when {
                        permissionState.allPermissionsGranted -> {
                            LaunchedEffect(key1 = Unit) {
                                locationViewModel.onEvent(PermissionEvent.PermissionGranted)
                            }
                        }

                        permissionState.shouldShowRationale -> {
                            RationalDialogALert(onDismiss = { }) {
                                permissionState.launchMultiplePermissionRequest()
                            }
                        }

                        !permissionState.allPermissionsGranted && !permissionState.shouldShowRationale -> {
                            LaunchedEffect(key1 = Unit) {
                                locationViewModel.onEvent(PermissionEvent.PermissionDenied)
                            }
                        }
                    }

                    when (val state = viewState) {
                        ViewState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        ViewState.RevokePermission -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally

                            ) {
                                Text(text = "You must allow permissions to use this app")
                                Button(
                                    onClick = {
                                        startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                                    },
                                    enabled = !hasLocationPermit()
                                ) {
                                    if (hasLocationPermit()) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = Color.White
                                        )
                                    } else {
                                        Text(text = "Settings")
                                    }
                                }
                            }
                        }

                        is ViewState.Success -> {
                            val currentLocation = LatLng(
                                state.data?.latitude ?: 0.0,
                                state.data?.longitude ?: 0.0
                            )

                            val cameraState = rememberCameraPositionState()

                            LaunchedEffect(key1 = currentLocation) {
                                cameraState.centerOnLocation(currentLocation)
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                            ) {
                                MainScreen(
                                    currentPosition = LatLng(
                                        currentLocation.latitude,
                                        currentLocation.longitude
                                    ),
                                    cameraState = cameraState,
                                ) {
                                    pinLocation = it
                                }
                                FloatingActionButton(
                                    modifier = Modifier
                                        .navigationBarsPadding()
                                        .padding(bottom = 12.dp, start = 10.dp)
                                        .align(Alignment.BottomStart),
                                    onClick = {
                                        if (pinLocation != null) {
                                            locationViewModel.getLastLocation { myLastLoc ->

                                                Log.i(
                                                    "MainActivity",
                                                    "MyLastLocation : lat ${myLastLoc.latitude} and lon ${myLastLoc.longitude}"
                                                )

                                                val distance = Calculate.haversine(
                                                    myLastLoc.latitude,
                                                    myLastLoc.longitude,
                                                    pinLocation!!.latitude,
                                                    pinLocation!!.longitude
                                                )

                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Jarak antara lokasi anda dengan pin lokasi adalah ${distance.toInt()} Meter",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                Log.i("MainActivity", "distance 1 dan 2: ${distance.toInt()}")
                                                userInAreaAttendance = if (distance <= 50) {
                                                    true
                                                } else {
                                                    false
                                                }
                                                openAlertDialog.value = true
                                            }
                                        }
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Create,
                                        contentDescription = "Add Attendance"
                                    )
                                }
                                when {
                                    openAlertDialog.value -> {
                                        ShowDialog(
                                            onDismissRequest = {
                                                openAlertDialog.value = false
                                            },
                                            onConfirmation = { openAlertDialog.value = false },
                                            dialogTitle = if (userInAreaAttendance) "Attendance Diterima" else "Attendance Ditolak",
                                            dialogText = if (userInAreaAttendance) {
                                                "Anda berada dalam kawasan dibawah 50 meter dari lokasi attendance"
                                            } else "Anda berada dalam kawasan lebih dari 50 meter dari lokasi attendance",
                                            icon = if (userInAreaAttendance) {
                                                Icons.Rounded.CheckCircle
                                            } else Icons.Rounded.Warning,
                                            isUserAttendance = userInAreaAttendance
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun ShowDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    dialogTitle: String,
    dialogText: String,
    icon: ImageVector,
    isUserAttendance: Boolean = false
) {
    AlertDialog(
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = "Icon",
                tint = if (isUserAttendance) Color.Green else Color.Red,
                modifier = Modifier
                    .size(100.dp)
            )
        },
        title = {
            Text(text = dialogTitle)
        },
        text = {
            Text(text = dialogText)
        },
        onDismissRequest = {
            onDismissRequest()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirmation()
                }
            ) {
                Text("Ok")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismissRequest()
                }
            ) {
                Text("Dismiss")
            }
        }
    )
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    currentPosition: LatLng,
    cameraState: CameraPositionState,
    pinLocation: (LatLng) -> Unit,
) {
//    val marker = LatLng(currentPosition.latitude, currentPosition.longitude)
    var latLng by remember {
        mutableStateOf<LatLng?>(null)
    }
    GoogleMap(
        modifier = modifier
            .safeContentPadding()
            .fillMaxSize(),
        cameraPositionState = cameraState,
        properties = MapProperties(
            isMyLocationEnabled = true,
            mapType = MapType.HYBRID,
            isTrafficEnabled = true,
        ),
        onMapLongClick = {
            latLng = it
            pinLocation(it)
        }
    ) {
        Marker(
            state = MarkerState(position = currentPosition),
            title = "My Position",
            snippet = "This is My Position",
            draggable = true
        )

        latLng?.let {
            Log.i("MainActivity", "Second Location: lat ${it.latitude} and long ${it.longitude}")
            MarkerInfoWindowContent(
                state = MarkerState(position = it),
                title = "Second Location",
                snippet = "This is pin Location attendance",
                draggable = true
            )
        }
    }
}

@Composable
fun RationalDialogALert(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties()
    ) {
        Surface(
            modifier = Modifier
                .wrapContentWidth()
                .wrapContentHeight(),
            shape = MaterialTheme.shapes.large,
            tonalElevation = AlertDialogDefaults.TonalElevation
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
            ) {
                Text(text = "We need location permissions to use this app")
                Spacer(modifier = Modifier.height(24.dp))
                TextButton(
                    onClick = {
                        onConfirm()
                        onDismiss()
                    },
                    modifier = Modifier
                        .align(Alignment.End)
                ) {
                    Text(text = "OK")
                }
            }
        }
    }
}

private suspend fun CameraPositionState.centerOnLocation(location: LatLng) = animate(
    update = CameraUpdateFactory.newLatLngZoom(
        location,
        15f
    ),
    durationMs = 3000
)

@Preview
@Composable
fun MainScreenPrev() {
    MainScreen(
        currentPosition = LatLng(0.0, 0.0),
        cameraState = rememberCameraPositionState(),
        pinLocation = {}
    )
}