# DualFrame Pro — Android

Dual camera recording app for Android. Records simultaneously from front and rear cameras.

## Setup

1. Add `app/google-services.json` from your Firebase project (required for Crashlytics)
2. Set up a Google Play in-app product with ID `dualframe_pro_unlock` at price 5.99€
3. Open the `android/` directory in Android Studio
4. Build & run on a physical device (API 26+)

## Architecture

- **Kotlin** + **Jetpack Compose** (Material 3)
- **CameraX** for dual camera preview and recording
- **Clean Architecture** — domain / data / features layers
- **Hilt** for DI, **Room** for DB, **DataStore** for preferences
- **Google Play Billing 6.2+** for one-time purchase unlock

## Free vs PRO

| Feature | Free | PRO (5.99€ one-time) |
|---|---|---|
| Max resolution | 720p | 1080p / 4K |
| Duration | 5 min | Unlimited |
| Watermark | Yes | No |
| Display modes | PiP + Split | All modes + Custom Split |
| Manual controls | No | Yes |
| Overlays | No | Yes |

## Building

```bash
cd android
./gradlew assembleDebug        # debug APK
./gradlew assembleRelease      # release APK (requires keystore)
```
