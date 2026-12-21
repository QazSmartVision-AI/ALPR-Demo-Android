<div align="center">

<img src="https://github.com/user-attachments/assets/68c41b0f-2298-420b-b847-31165faaa502" alt="QazSmartVision.AI" width="480">

# Vehicle Recognition SDK — Android sample

Everything runs on the device, with no network connection.

![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)
![ABI](https://img.shields.io/badge/ABI-arm64--v8a%20%7C%20armeabi--v7a%20%7C%20x86__64%20%7C%20x86-blue)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)
![On-device](https://img.shields.io/badge/runs-100%25%20on--device-success)

[Sample app](#sample-app) · [Requirements](#requirements) · [Build and run](#build-and-run) · [Using the SDK](#using-the-sdk-in-the-demo) · [Licenses](#licenses)

</div>

## Sample app

This repository contains the prebuilt Vehicle Recognition SDK (`libs/qsvalpr.aar`) and one sample app, **ALPR Demo**
(`demo` module). Use the live camera or choose a photo to detect vehicles and read license plates.

<p align="center">
  <a href="https://github.com/user-attachments/assets/62a6afdd-3490-4a59-b95b-03ffbf43e574"><img src="https://github.com/user-attachments/assets/62a6afdd-3490-4a59-b95b-03ffbf43e574" width="640" alt="Live Camera mode detecting vehicles and reading license plates in highway traffic"></a><br>
  <em>Recorded in the sample app’s Live Camera mode.</em>
</p>

<p align="center">
  <a href="https://github.com/user-attachments/assets/3ea1dfca-6fab-4c61-8358-170954630c66"><img src="https://github.com/user-attachments/assets/3ea1dfca-6fab-4c61-8358-170954630c66" width="24%" alt="ALPR Demo home screen with live camera and gallery options"></a>
  <a href="https://github.com/user-attachments/assets/7126ef1e-97a5-4157-a2dd-5fd7d959c130"><img src="https://github.com/user-attachments/assets/7126ef1e-97a5-4157-a2dd-5fd7d959c130" width="24%" alt="Gallery result showing three vehicles and plate 7497"></a>
  <a href="https://github.com/user-attachments/assets/639e7b2e-a6b6-441c-80f9-9356434dc7e5"><img src="https://github.com/user-attachments/assets/639e7b2e-a6b6-441c-80f9-9356434dc7e5" width="24%" alt="Vehicle and plate settings with confidence thresholds"></a>
  <a href="https://github.com/user-attachments/assets/bbc2896d-34e2-47ff-9ee7-43f50241f29e"><img src="https://github.com/user-attachments/assets/bbc2896d-34e2-47ff-9ee7-43f50241f29e" width="24%" alt="Quickstart guide with Swift integration code"></a><br>
  <em>The sample app’s Home, Gallery, Settings, and Quickstart screens.</em>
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

- **One engine.** The app creates the engine once, and every screen shares it.
- **Off the main thread.** `recognize` is called from worker threads: the camera analyser and the gallery's
  background executor.
- **Live camera.** Frames go to the SDK as YUV 4:2:0 from CameraX (`recognizeYuv420`). The SDK converts them natively, so the screen does not build a bitmap.
- **Settings.** `AppSettings` reads and writes the settings. The live camera reads them on every frame, and the
  gallery reads its photo again when a setting has changed.

For the full API (options, thresholds, regions, results), see the [SDK README](https://github.com/QazSmartVision-AI/ALPR-SDK-Android-iOS#readme).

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

## Support

Questions about the SDK, licenses or the samples: [info@qazsmartvision.com](mailto:info@qazsmartvision.com).
