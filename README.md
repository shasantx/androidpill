# AuraIsland — Dynamic Island for Android

A native Kotlin + Jetpack Compose Dynamic Island experience for Android with physics-based spring animations, responsive `DisplayCutout` adaptation, real system integrations, Nepali payment notifications, and a full Customization Studio.

## Features
- **Spring Physics Motion Engine (`IslandMotion`, `DynamicIslandHost`)**: Smooth, interruptible spring morphing across `IDLE`, `MINIMAL`, `COMPACT`, `EXPANDED`, and `Twin-Pill` split states, respecting system `ANIMATOR_DURATION_SCALE`.
- **Responsive Cutout Adaptation (`DeviceAdaptationEngine`)**: Automatically detects centered punch-holes, left/right offset punch-holes, notches, landscape mode, and tablets via `WindowMetrics` & `DisplayCutout` insets.
- **Real Android Integrations**:
  - **Media & Podcasts (`MediaSessionManager`)**: Live album art (`LruCache`), ambient color glow, animated waveform, play/pause/skip/seek controls.
  - **Notifications, Calls, Navigation & Downloads (`NotificationListenerService`)**: Real incoming calls, Google Maps/Waze turn-by-turn navigation, download progress, and notification dismissal (`cancelNotification`).
  - **Nepali Payment Pills (`NepaliPaymentParser`)**: Automatic brand-themed animations for **eSewa**, **Khalti**, **IME Pay**, **Fonepay**, and **connectIPS** (Paid & Received).
  - **System Events**: Battery charging + estimated time remaining (`BatteryManager`), low battery, ringer mode (Silent/Vibrate/Ring), Do Not Disturb, and Bluetooth accessories.
  - **Built-in Live Activities**: Timer, Stopwatch, Camera REC (with zoom ruler), Voice Memo, and Screen REC.
- **Customization Studio (`CompanionScreen`)**: Presets (`Classic`, `Minimal`, `Ultra Compact`, `Music Focus`, `Productivity`, `Custom` save/restore), themes, geometry/cutout sliders, and motion tuning.

## Build & Install
```bash
# Build Debug & Release APKs + run unit tests & lint
./gradle assembleDebug assembleRelease testDebugUnitTest lintDebug

# Install Debug APK on connected Android device via ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### APK Outputs
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`
- Release APK (unsigned): `app/build/outputs/apk/release/app-release-unsigned.apk`
