<div align="center">

<img src="https://github.com/user-attachments/assets/68c41b0f-2298-420b-b847-31165faaa502" alt="QazSmartVision.AI" width="480">

# Vehicle and License Plate Recognition SDK — Android sample

Everything runs on the device, with no network connection.

![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)
![ABI](https://img.shields.io/badge/ABI-arm64--v8a%20%7C%20armeabi--v7a%20%7C%20x86__64%20%7C%20x86-blue)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![On-device](https://img.shields.io/badge/runs-100%25%20on--device-success)

[Sample app](#sample-app) · [Requirements](#requirements) · [Build and run](#build-and-run) · [Using the SDK](#using-the-sdk-in-the-demo) · [Licenses](#licenses)

</div>

## Sample app

This repository contains the prebuilt Vehicle Recognition SDK (`libs/alprsdk-release.aar`) and one sample app, **Vehicle Recognition Demo**
(`demo` module). Use the live camera or choose a photo to detect vehicles and read license plates.

<p align="center">
  <img src="https://raw.githubusercontent.com/QazSmartVision-AI/ALPR-SDK-Android-iOS/91f0c14d40bf54bc3733f134b49e3fbed6494c8a/docs/videos/ios-preview.gif" width="640" alt="iOS demo detecting vehicles and reading license plates in highway traffic"><br>
  <em>Recorded in the sample app’s Live Camera mode.</em>
</p>

The sample apps share the same interface. In the gallery example below, the app detects three vehicles and reads one license plate.

<p align="center">
  <a href="https://raw.githubusercontent.com/QazSmartVision-AI/ALPR-SDK-Android-iOS/91f0c14d40bf54bc3733f134b49e3fbed6494c8a/docs/screenshots/ios-home.png"><img src="https://raw.githubusercontent.com/QazSmartVision-AI/ALPR-SDK-Android-iOS/91f0c14d40bf54bc3733f134b49e3fbed6494c8a/docs/screenshots/ios-home.png" width="24%" alt="ALPR Demo home screen with live camera and gallery options"></a>
  <a href="https://raw.githubusercontent.com/QazSmartVision-AI/ALPR-SDK-Android-iOS/91f0c14d40bf54bc3733f134b49e3fbed6494c8a/docs/screenshots/ios-gallery.png"><img src="https://raw.githubusercontent.com/QazSmartVision-AI/ALPR-SDK-Android-iOS/91f0c14d40bf54bc3733f134b49e3fbed6494c8a/docs/screenshots/ios-gallery.png" width="24%" alt="Gallery result showing three vehicles and plate 7497"></a>
  <a href="https://raw.githubusercontent.com/QazSmartVision-AI/ALPR-SDK-Android-iOS/91f0c14d40bf54bc3733f134b49e3fbed6494c8a/docs/screenshots/ios-settings.png"><img src="https://raw.githubusercontent.com/QazSmartVision-AI/ALPR-SDK-Android-iOS/91f0c14d40bf54bc3733f134b49e3fbed6494c8a/docs/screenshots/ios-settings.png" width="24%" alt="Vehicle and plate settings with confidence thresholds"></a>
  <a href="https://raw.githubusercontent.com/QazSmartVision-AI/ALPR-SDK-Android-iOS/91f0c14d40bf54bc3733f134b49e3fbed6494c8a/docs/screenshots/ios-quickstart.png"><img src="https://raw.githubusercontent.com/QazSmartVision-AI/ALPR-SDK-Android-iOS/91f0c14d40bf54bc3733f134b49e3fbed6494c8a/docs/screenshots/ios-quickstart.png" width="24%" alt="Quickstart guide with Swift integration code"></a>
</p>

## Requirements

- Android Studio with JDK 17, Android SDK 34 and Build Tools 35.0.0
- An Android 7.0 (API 24) or later device or emulator

The demo is written in Kotlin 2.4.0 and uses CameraX 1.4.2. The emulator's virtual camera shows a test scene, not
vehicles, so test the live camera on a device.

## Build and run

1. Clone the repository and open it in Android Studio. `local.properties` must point at your Android SDK
   (`sdk.dir=...`); it is not committed.
2. Run the `demo` configuration on a device or emulator.

From a terminal:

```sh
./gradlew --no-daemon :demo:assembleDebug
adb install -r demo/build/outputs/apk/debug/demo-debug.apk
```

## Using the SDK in the demo

The demo uses the AAR in `libs/`.

- **One engine.** `Recognizer.get(context)` creates the engine once, and every screen shares it. The SDK checks the
  license when the engine is created. A failed check leaves no engine, so the next call checks again.
- **Off the main thread.** `recognize` is called from worker threads: the camera analyser and the gallery's
  background executor.
- **Settings.** `AppSettings` reads and writes the settings. The live camera reads them on every frame, and the
  gallery reads its photo again when a setting has changed.

## Licenses

The SDK needs a license to run. Get a license for your app (below), then pass it to `Alpr.create(context, license)`
as a string that starts with `QSVL1.`. The license is for your app's application ID. The sample apps include a
development license, so they run as soon as you build them.

**Free 30-day trial (self-service).** Sign up at [lic.qazsmartvision.com](https://lic.qazsmartvision.com/)
with your company name and work email. The sign-in code arrives by email. Then:

1. Choose **ALPR SDK**, and **Android**.
2. Enter your application ID, for example `com.yourcompany.yourapp`. You can enter several, one per line or
   separated by commas, or a prefix ending in `.*` to cover every ID under it.
3. Click **Generate trial license**. The key appears in a dialog. Copy it, and it stays under
   **License history**. Download the `.txt` file if you prefer.

**Perpetual license (paid).** For a license with no expiry date, or for longer terms, email
[info@qazsmartvision.com](mailto:info@qazsmartvision.com) with your company, the platforms you need, and your application
IDs. Our team issues the license after payment.

### Licenses in the samples

The demo reads its license in three steps:

1. `demo/src/main/assets/licenses.properties` holds one line per application ID:

   ```properties
   ai.qazsmartvision.alpr.demo=QSVL1.…
   ```

2. `Licenses.forApp(context)` reads the entry for the app's package name.

3. `Recognizer.get(context)` passes it to `Alpr.create` the first time the engine is needed, on a worker thread.

## Support

Questions about the SDK, licenses or the samples: [info@qazsmartvision.com](mailto:info@qazsmartvision.com).
