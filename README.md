<div align="center">

# 📍 AttendanceApp

**A modern Android location-based attendance verification app built with Jetpack Compose, Google Maps Compose, Dagger Hilt, and the Haversine distance formula.**

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.04.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material%203-Dynamic%20Color-6650A4?style=for-the-badge&logo=materialdesign&logoColor=white)
![Hilt](https://img.shields.io/badge/Dagger%20Hilt-2.50-2496ED?style=for-the-badge&logo=android&logoColor=white)
![Google Maps](https://img.shields.io/badge/Maps%20Compose-6.0.1-34A853?style=for-the-badge&logo=googlemaps&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-3DDC84?style=for-the-badge&logo=android&logoColor=white)

</div>

---

## 📱 UI Preview

> *UI illustrations generated directly from the Jetpack Compose layouts and Material 3 components in [`MainActivity.kt`](app/src/main/java/com/riezki/attendanceapp/presenter/MainActivity.kt).*

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/images/screen_map_pinning.png" alt="Map Pinning Screen" width="260"/>
      <br/>
      <b>1. Hybrid Map &amp; Pinning</b>
      <br/>
      <sub>Long-press on the map to drop the attendance pin (<code>Second Location</code>) and tap the FAB to verify distance.</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/screen_attendance_accepted.png" alt="Attendance Accepted Dialog" width="260"/>
      <br/>
      <b>2. Attendance Accepted (&le; 50m)</b>
      <br/>
      <sub>Displays a green confirmation dialog and Toast distance when within the 50-meter radius.</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/images/screen_attendance_rejected.png" alt="Attendance Rejected Dialog" width="260"/>
      <br/>
      <b>3. Attendance Rejected (&gt; 50m)</b>
      <br/>
      <sub>Displays a red warning dialog and Toast distance when outside the 50-meter radius.</sub>
    </td>
  </tr>
</table>

---

## ✨ Key Features

- **Real-Time Location Tracking** — Uses Google Play Services `FusedLocationProviderClient` with `PRIORITY_HIGH_ACCURACY` (5-second interval) wrapped in reactive Kotlin `Flow`s via `callbackFlow`.
- **Interactive Google Maps (`MapType.HYBRID`)** — Displays satellite + street hybrid tiles with live traffic enabled, smooth camera animation (`15f` zoom over `3000ms`), and a draggable **My Position** marker.
- **Long-Press Attendance Pinning** — Long-press anywhere on the map (`onMapLongClick`) to drop a draggable **Second Location** marker with a custom `MarkerInfoWindowContent` popup.
- **50-Meter Geofence Validation** — Tapping the bottom-left `FloatingActionButton` computes the exact great-circle distance between the user's current GPS coordinates and the pinned attendance location using the **Haversine formula**, showing a Toast with the exact distance in meters and a Material 3 `AlertDialog` result.
- **Graceful Permission Handling** — Handles `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION` runtime permissions using Accompanist Permissions, complete with a rationale dialog (`RationalDialogALert`) and a fallback screen with a direct shortcut to Android Location Settings.
- **Material 3 & Edge-to-Edge UI** — Supports dynamic color on Android 12+ (`Build.VERSION_CODES.S`) alongside light/dark color schemes and `enableEdgeToEdge()`.

---

## 📐 How Distance Calculation Works

Attendance eligibility is calculated in [`Calculate.kt`](app/src/main/java/com/riezki/attendanceapp/presenter/Calculate.kt) using the **Haversine formula**, which determines the shortest distance over the Earth's surface between two `(latitude, longitude)` coordinates:

$$a = \sin^2\left(\frac{\Delta\varphi}{2}\right) + \cos(\varphi_1) \cdot \cos(\varphi_2) \cdot \sin^2\left(\frac{\Delta\lambda}{2}\right)$$

$$c = 2 \cdot \operatorname{atan2}\left(\sqrt{a}, \sqrt{1 - a}\right), \quad d = R \cdot c$$

Where $R = 6{,}371{,}000\text{ m}$ (Earth's mean radius).

| Distance (`d`) | Result | UI Feedback |
| :--- | :--- | :--- |
| **`d <= 50` meters** | ✅ **Attendance Diterima** | Green `CheckCircle` dialog: *"Anda berada dalam kawasan dibawah 50 meter dari lokasi attendance"* |
| **`d > 50` meters** | ⚠️ **Attendance Ditolak** | Red `Warning` dialog: *"Anda berada dalam kawasan lebih dari 50 meter dari lokasi attendance"* |

---

## 🏗️ Architecture & Project Structure

The project follows **MVVM** combined with **Clean Architecture** separation (`core` → `domain` → `presenter`) and dependency injection via **Dagger Hilt**:

```text
app/src/main/java/com/riezki/attendanceapp/
├── MyApp.kt                                  # @HiltAndroidApp application entry point
├── core/
│   ├── data/
│   │   ├── LocationService.kt                # Location service interface
│   │   └── LocationServiceImpl.kt            # FusedLocationProviderClient + callbackFlow implementation
│   ├── di/
│   │   └── AppModule.kt                      # Hilt Singleton module providing location & use-case bindings
│   └── utils/
│       └── ContextExt.kt                     # Context.hasLocationPermit() extension helper
├── domain/
│   ├── GetCurrentLocationUseCase.kt          # Streams high-accuracy current location updates
│   ├── GetLastLocationUseCase.kt             # Fetches last known location on demand
│   └── GetLocationsUpdateUseCase.kt          # Streams continuous location updates
└── presenter/
    ├── Calculate.kt                          # Haversine distance calculation utility
    ├── MainActivity.kt                       # Compose UI: permissions, GoogleMap, FAB, & AlertDialogs
    ├── ui/theme/
    │   ├── Color.kt                          # Material 3 color palette
    │   ├── Theme.kt                          # AttendanceAppTheme with dynamic color support
    │   └── Type.kt                           # Material 3 typography
    └── viewmodel/
        ├── LocationViewModel.kt              # @HiltViewModel managing ViewState & PermissionEvent
        ├── PermissionEvent.kt                # PermissionGranted / PermissionDenied events
        └── ViewState.kt                      # Loading / RevokePermission / Success states
```

---

## 🛠️ Tech Stack

| Category | Technology / Library | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin | `1.9.22` |
| **UI Toolkit** | Jetpack Compose (BOM) & Material 3 | `2024.04.01` |
| **Maps & Location** | Maps Compose / Play Services Maps / Location | `6.0.1` / `19.0.0` / `21.3.0` |
| **Dependency Injection** | Dagger Hilt & Hilt Navigation Compose | `2.50` / `1.2.0` |
| **Permissions** | Accompanist Permissions | `0.31.3-beta` |
| **Image Loading** | Coil Compose | `2.5.0` |
| **Build System** | Android Gradle Plugin / Secrets Gradle Plugin | `8.5.1` / `2.0.1` |
| **Target SDK** | Compile & Target SDK `34` (Min SDK `24`) | Java `17` |

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio** Iguana or newer
- **JDK 17**
- **Android SDK 34**
- A valid **Google Maps SDK for Android API Key** from the [Google Cloud Console](https://console.cloud.google.com/)

### Setup & Installation

1. **Clone the repository**

   ```bash
   git clone https://github.com/IkkyKun10/AttendanceApp.git
   cd AttendanceApp
   ```

2. **Configure your Google Maps API Key**

   Create or edit the `local.properties` file in the root project directory and add your Maps API key (required by [`app/build.gradle.kts`](app/build.gradle.kts)):

   ```properties
   sdk.dir=/path/to/your/Android/sdk
   MAPS_API_KEY=your_google_maps_api_key_here
   ```

3. **Build and Run**

   Open the project in Android Studio, sync Gradle, and run on a physical device or emulator with Google Play Services and location enabled:

   ```bash
   ./gradlew assembleDebug
   ```

---

## 👤 Author

**Riezky Maisyar**
- GitHub: [@IkkyKun10](https://github.com/IkkyKun10)
