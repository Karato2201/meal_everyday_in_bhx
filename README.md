# Mâm Cơm Android

Native Android app built with Kotlin + Jetpack Compose. The original web demo remains in the project root.

## Run

Open this `android-app` folder in Android Studio (JDK 17 and Android SDK 35), then run the `app` configuration on an Android device or emulator. A debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

The GitHub Actions workflow builds that APK on push and makes it downloadable as a build artifact. When a GitHub Release is published, it attaches the APK to the release.

## Repositories used

- `intuit/sdp` and `intuit/ssp`: Android resource dimensions are used for layout and type scaling in Compose.
- `fornewid/material-motion-compose`: Material Shared Axis and Fade Through screen transitions.
- `androidx/androidx`: consumed through official AndroidX / Compose Maven artifacts; the upstream monorepo is not cloned into the app.

The app carries the demo's 65 food ingredients and 35 recipes in `app/src/main/assets/meal-data.json`. BHX categories and prices are fetched online from the same BHX gateway used by the web demo. The app falls back to this sample food catalog if the network request is unavailable.

Tap feedback uses a short scale + Material ripple on interactive surfaces and chips; native Material controls keep their built-in press indication. Motion is reduced when Android's animator scale is disabled.
