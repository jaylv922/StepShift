# StepShift

StepShift is an Android movement and location simulation tool that uses root (SU) privileges. It supports route planning, realistic cadence simulation, subtle GPS drift, and background operation while the screen is off.

This project aims to provide Android developers with an open-source, transparent movement, health, and location simulation solution that does not rely on proprietary closed-source SDKs. It can simulate walking/running routes and sensor data on a physical device.

---

## Features

- **Multiple map tile sources**: Rendered with osmdroid. Includes Amap street and satellite maps, as well as the official OpenStreetMap source. Sources can be switched dynamically, with automatic WGS-84 / GCJ-02 coordinate calibration.
- **Road networks and route planning**: Uses the public OSRM walking network API for street-level route planning, with automatic fallback to a great-circle route when offline or on a weak connection.
- **Place search and coordinate lookup**: Integrates the Photon (OSM) geocoding service. Search for place names in Chinese or English, or paste latitude and longitude coordinates directly.
- **Movement and cadence simulation**: Calculates cadence (100–190 steps per minute) and stride length (0.55–0.85 m) from the selected pace. Includes a Box–Muller Gaussian drift model to simulate natural GPS variation.
- **1 Hz camera tracking**: Smoothly follows the moving route. Manually dragging the map disables tracking; tap the control to resume it.
- **Three-channel root location mocking**: Uses a persistent `su` session to inject simulated locations into the system `gps`, `network`, and, on Android 12+, `fused` location providers.
- **Background operation and screen-off support**: Uses a foreground service with the `location` service type and a `PARTIAL_WAKE_LOCK`. Root is used to add the app to the system Doze battery-optimization allowlist.
- **Independent step override**: Set a virtual step total independently of route simulation and send it through one or more supported channels:
  - **Health Connect**: Writes `StepsRecord` entries to Health Connect so they appear in the system health dashboard and apps that read Health Connect. Existing StepShift records are replaced rather than repeatedly accumulated.
  - **Zepp cloud sync**: Uploads step data through a Zepp account. Apps that support Zepp as a data source may receive the synchronized records.
  - **LSPosed sensor integration**: The companion `:xposed` module hooks step-counter sensor readings in selected apps. Module installation and activation status can be checked in the app's Settings screen.
- **Independent location override**: Set a virtual location using a map point, manually entered coordinates, or the current device location. When fixed-location injection is enabled, the system location is continuously held at the selected virtual point. The virtual location, step value, and injection setting persist across launches.
- **Activity and health data broadcasts**: Broadcasts step, distance, and calorie increments to Android once per second, including compatibility broadcasts for supported activity apps.

---

## System and permission requirements

- **Operating system**: Android 9.0–Android 16 (API 28–36)
- **Device**: Root access is required. KernelSU / SukiSU Ultra, Magisk, and APatch are supported options.
- **Development environment**: JDK 17 / 21 and Android Studio

---

## Build and install

```bash
# Clone the repository
git clone https://github.com/jaylv922/StepShift.git
cd StepShift

# Build the debug APK (Windows)
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug

# Build the debug APK (Linux / macOS)
./gradlew assembleDebug

# Install on a device
adb install -r app/build/outputs/apk/debug/app-debug.apk

# (Optional) Build the LSPosed step-sensor integration APK
# Output: xposed/build/outputs/apk/debug/xposed-debug.apk
./gradlew :xposed:assembleDebug
```

---

## Usage

1. **Grant root access**: On first launch, tap the `NO ROOT` badge in the top status bar or open **Settings → Grant permissions**. The app requests root and configures mock-location AppOps, the system location switch, and the background battery allowlist.
2. **Choose a route**:
   - Enter a place name in the top search bar, then select **Set as start** or **Set as destination** from the suggestions.
   - Or tap two points directly on the map.
   - You can also tap the route icon in the upper-right corner to load a preset example route.
3. **Adjust parameters**: Expand the bottom control panel and set the pace (1.0–25.0 km/h). GPS drift can also be enabled or disabled.
4. **Start simulation**: Tap **Start movement simulation**. The persistent notification displays the current pace, steps, elapsed time, and remaining time. You can switch to the background or lock the screen.
5. **Control the map view**: Tap the navigation control on the right to switch between **Auto-follow** and **Free view**.
6. **Manage step data**: In the status card, tap **Edit steps**, enter a value, and select the data destinations. Health Connect requires StepShift to be added under **Health Connect → Data and access → Data sources and priority**. Zepp account credentials are stored locally by the app. Availability and synchronization behavior depend on the receiving service.
7. **Manage the location override**: In the status card, tap **Edit location** to use the current location, select a point on the map, or enter coordinates. Fixed-location injection holds the system location at the selected virtual point.

---

## Optional: LSPosed integration

The optional LSPosed component is a separate APK in this project. Its availability depends on the installed LSPosed framework and the target app's sensor access path. Use it only for authorized development and testing; third-party apps and services may reject simulated activity data.

```bash
# Build the companion module
./gradlew :xposed:assembleDebug

# Install the resulting APK
adb install xposed/build/outputs/apk/debug/xposed-debug.apk
```

Enable the module in the LSPosed manager and configure its scope only for apps you own or are authorized to test. Restart the selected test app after changing the scope.

---

## Project structure

```
app/src/main/java/com/example/stepshift/
├── engine/             # Movement simulation engine, kinematics, drift, and interpolation
├── health/             # Step broadcasts and Health Connect record management
├── model/              # Data models and simulation state
├── network/            # OSRM routing, Photon geocoding, and Zepp client
├── root/               # Persistent su shell and LocationManager integration
├── service/            # Foreground service, WakeLock, and notifications
├── ui/                 # Jetpack Compose UI, map, controls, and status panels
└── utils/              # Coordinate conversion and LSPosed status checks

xposed/                 # Optional LSPosed companion module
└── src/main/java/com/example/stepshift/xposed/
    └── StepSpoofHook.kt
```

---

## Disclaimer

This project is intended for Android developer testing, sensor-simulation education, and technical research. Do not use it to violate laws or third-party service terms.

---

## License

This project is licensed under the [Apache-2.0 License](LICENSE).

---

## Automated build

Every push to `main` runs the GitHub Actions APK build. Open the repository's **Actions** tab and download the `StepShift-debug-apk` artifact from a successful run.
