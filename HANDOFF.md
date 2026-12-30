# Continuation brief

Read AGENTS.md first. The target is a location-neutral, offline, passive Android collecting game for walks anywhere in Germany and compatible ITS-G5 deployments abroad. This repository is a focused derivative of C-ITS to Go, built from the supplied upstream snapshot at 3d7ed6eea0f7eac356b2476941a7c86716d46ada. No original archive or developer path is needed.

## Current implementation

TrafficDex 0.1.1 (versionCode 2) is a receiver-only native Android app. The original HTML concept and any prior chat are unnecessary. The app builds from the root of this repository. Kotlin code specific to TrafficDex lives under app/src/main/java/io/github/trafficdex/app.

| Area | Entry points |
| --- | --- |
| USB permission, Bluetooth enrollment and capture | MainActivity.kt, WalkService.kt |
| Framing, ITS-G5, CAM, MAPEM, SPATEM | org/opentrafficmap/citstogo under app/src/main/java |
| Session deduplication, model suggestions, speed filters, demo and awards | Collection.kt |
| Local SQLite v1 and observable album | Album.kt |
| Four tabs, model selection, independent bus and tram graphics | DexScreen.kt, Artwork.kt and res/values/strings.xml |
| Offline unit tests | CollectionTest.kt and TransportTest.kt under app/src/test |
| Signing and automated permissions audit | app/build.gradle, .github/workflows/android.yml and ci/verify-apk.sh |

## Verified baseline

- [v0.1.1](https://github.com/arsiba/TrafficDex/releases/tag/v0.1.1) passed [CI and signed release](https://github.com/arsiba/TrafficDex/actions/runs/52780464476). Both published APKs passed SHA-256 and signature verification. The signer and package match v0.1.0, and the version code increased from 1 to 2. Use the existing signing identity for all updates.
- Local tests passed (10 JVM tests, assembleDebug, lintDebug and ci/verify-apk.sh). Lint reported zero errors and 24 warnings, mostly dependency and target version notices. Review explicit Android 12+ backup exclusions and German plural resources alongside the SDK upgrade.
- No physical receiver or Android device was available for acceptance testing. Verify the bottom bar on a phone. Debug and release installs have different IDs. Do not mix artifacts signed by different debug keys when testing upgrades.

## Public documentation

The [README](README.md) targets Android users. Keep signing and build instructions in [the developer guide](docs/DEVELOPMENT.md). The [v0.1.1 capture run](https://github.com/arsiba/TrafficDex/actions/runs/52786861093) exercised all seven demo encounters and the four navigation destinations on Android 14 using the signed release APK. On the next release, update the download and regenerate screenshots as described in the guide. Physical hardware and live reception still need verification.

## Acceptance checks for the next contributor

- Start the demo. Select a car variant, undo the choice from the album, and advance through all seven cards. Confirm that encounter six shows the articulated tram. There should be seven encounters, five profiles, five ranked speeds and four unlocked achievements without model selections. Exit and check the live album is unchanged.
- Start a real USB walk. Confirm board permission, streaming packet count, collection updates and a clean stop after disconnect. Relaunch the app to verify persistence. Test stop from the notification, then delete test data from the album.
- Test pairing on a spare board first. Compare a plugged-in walk with a battery-powered Bluetooth walk. Check lost connections, screen lock and restoration, notification denial, rotation and a second start after stopping. Note only Android version, firmware revision, aggregate counts and pass/fail.
- Before a larger field trial, measure database load. Album.kt currently reads all rows per coalesced update. Consider paging and SQL aggregates if large collections cause UI stalls. Test migrations before changing the schema.
- The model catalogue covers a few reported dimension pairs only. Keep an unclassified fallback and never infer identity from a match. Geographic add-ons, operator or route matching, cloud sync and live maps are not implemented.

## Navigation and updates

DexScreen.kt uses Material 3 Scaffold and NavigationBar. Icons live in res/drawable/nav_*.xml. Test all four destinations, reselect-to-top, separate live and demo scroll positions, and Android Back with and without a sheet open. Check gesture and three-button navigation on a small phone. The signing bootstrap ci/first-release.sh is for initial setup only. Check Actions and GitHub Releases before tagging another version.

## Next steps

1. Inspect git status and the latest GitHub Actions run. Run ./gradlew testDebugUnitTest assembleDebug lintDebug with JDK 17 and Android SDK 35. Keep new changes small and test them. Use a disposable debug install for testing.
2. Inspect app/src/main/java/org/opentrafficmap/citstogo for upstream transport and protocol code. TrafficDex-owned classes are in io.github.trafficdex.app. Keep Android package and signing identity stable. Never add upstream RF send functionality.
3. Hardware validation is open. Use a flashed XIAO ESP32-C5. Check USB permission, USB-assisted BLE enrollment and a screen-off BLE walk, reconnects, stopping the service and revoking permissions. Record only aggregate observations. Do not attach live packet traces, hardware IDs or locations to issues.
4. Prioritize a verified foreground-service soak test, then additional synthetic MAPEM/SPATEM fixtures, new profiles and a richer card back. Distinguish user confirmation from a model suggestion. Keep bus and articulated tram artwork separate.
5. Regional enrichment is optional. For nationwide transit data evaluate GTFS.DE static (CC BY 4.0) and Traewelling/line-colors (CC0), date and attribute each pack, use no default region. GTFS alone cannot prove a vehicle identity. Keep map visits separate from reception. Future scope includes optional offline maps, known R09 dialects, SREM/SSEM and additional achievements.
6. Before the next release, bump versionCode and versionName, verify the build and use the existing signing credentials. Do not put keys in the repository or invent a new production key on every build.

## Copyable request for the next agent

Read AGENTS.md, HANDOFF.md and README.md. Inspect current CI, fix reproducible failures first, verify the Android build, then continue with the next unverified item above. Preserve offline operation and nationwide usability. Do not commit any private data. Leave a concise verified handoff.
