# Corolla OBD Reader — alpha source package

A standalone Android app project for the user's 1997 Toyota Corolla and Vgate iCar Pro BT 3.0 adapter. It is an independent reader; it does not alter Car Scanner or unlock paid functions. The app has no network permission and sends no vehicle data to a server.

## Current features in this source

- Connect to an Android-paired Bluetooth Classic OBD adapter using the standard serial profile. Pair the adapter in Android Settings first; its listed name may be `ANDROID-VLINK`.
- Ask the adapter to auto-detect the car's protocol. If that fails, try common standard protocols, including J1850 VPW and ISO 9141-2.
- Main menu with separate screens for Dashboard, Live Data & Graph, Trouble Codes, Emission Tests, ECU Identifiers, Data Recording & Reports, Acceleration & Statistics, All Sensors, Toyota Module Scan, and Connection Help.
- Show a plain-language live dashboard: RPM, road speed, coolant and intake temperature, throttle, calculated engine load, mass airflow, short-term fuel trim, and adapter voltage when reported.
- Draw a short rolling trend for RPM and speed while the vehicle is safely parked.
- Read stored, pending, and permanent engine/emissions trouble codes. Show offline plain-language descriptions for common codes, including a caution that they identify a condition and do not diagnose a failed part. Toyota-specific diagnostic notes are included only where a year/engine reference was located, with the scope and source displayed.
- Request freeze-frame data, inspection-readiness status, Mode 05 oxygen-sensor test data, Mode 06 onboard monitor test data, VIN, calibration ID, and calibration verification number. Test results are raw when the ECU provides them; older ECUs may not support these services.
- Save a text scan report using Android's file picker.
- Offer a guarded clear-code command with an explicit warning that clearing can erase diagnostic evidence and reset readiness.
- Explain that codes and readings are clues, not confirmed diagnoses.

## Known limits — not green yet

This is **alpha source**, not a built or installed APK. It has not been compiled, reviewed, tested on a phone, connected to the adapter, or tested on the Corolla. The local workspace has no Android SDK, Gradle, or ADB available, so an installable APK cannot be produced here. Muse's review is required before claiming the build works.

This version reads standard OBD-II engine/emissions only. BlueDriver and OBD Fusion publish broader feature sets; this project independently implements a limited subset and does not copy their paid databases, reports, videos, or proprietary Toyota data. The menu groups features into separate screens, but some screens are explanatory placeholders rather than working scanner functions. It does not promise ABS, SRS/airbag, transmission, body, key, bidirectional control, service resets, custom manufacturer PIDs, maintenance prediction, or repair instructions. The built-in code reference is a starter set, not every DTC or a full dealer database. Acceleration tests/statistics, selectable/custom dashboard gauges, CSV logging/playback, trips/maps, an in-app scan-history database, repair databases/videos, battery/service resets, and OEM module scanning are not implemented; save each report to a location you choose. The Toyota screen lists dealer systems as not scanned. Toyota Techstream functions require compatible Toyota-specific tools and are not provided by this generic ELM adapter app. The graph is relative-scaled and intended to show change, not compare values against a specification.

Whether the 1997 Corolla exposes generic OBD-II depends on its actual market/configuration and the condition/pinout of its diagnostic connector. The adapter lists J1850 VPW and ISO 9141-2 support, but actual car communication remains **UNVERIFIED** until tested. The country where the car was built alone does not establish the market it was sold for.

## Build environment

- Android Studio / Android Gradle Plugin 8.7.3
- JDK 17
- Android SDK Platform 35
- Minimum Android API 26; target API 35
- No third-party libraries

Open this folder as a Gradle project in Android Studio and build the `app` debug variant. The project currently omits the Gradle wrapper JAR; use a locally installed compatible Gradle or add a wrapper in the review/build environment. Do not report a successful APK build until the APK exists and launches.

## Safe first use

1. Pair `ANDROID-VLINK` using Android Bluetooth settings.
2. Park safely; do not use this app while driving.
3. Connect with ignition ON. Start the engine only for live running readings.
4. Read codes and save a report before considering code clearing.
5. Do not clear codes during review/testing on the user's real car.
6. Treat a missing value as “not reported,” not as a failure or proof the vehicle is healthy.
