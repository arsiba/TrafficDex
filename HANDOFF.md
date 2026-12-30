# Continuation brief

Read AGENTS.md first. The target is a location-neutral, offline, passive Android collecting game for walks anywhere in Germany and compatible ITS-G5 deployments abroad. This repository is a focused derivative of C-ITS to Go, built from the supplied upstream snapshot at 3d7ed6eea0f7eac356b2476941a7c86716d46ada. No original archive or developer path is needed.

## Current implementation

TrafficDex 0.1.0 is a receiver-only native Android app. The original HTML concept and any prior chat are unnecessary. The app builds from the root of this repository. Kotlin code specific to TrafficDex lives under app/src/main/java/io/github/trafficdex/app.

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

- Commit [81402d2](https://github.com/arsiba/TrafficDex/commit/81402d23defc100d150666b9dabb9aaf58d99fa9) passed [GitHub Actions](https://github.com/arsiba/TrafficDex/actions/runs/52776296289). The run uploaded TrafficDex-debug with a checksum and Android-reports. These artifacts expire after 14 and 7 days respectively. Use the latest successful run when available.
- Local verification passed 10 JVM tests, assembleDebug, lintDebug and ci/verify-apk.sh. The manifest contains no internet permission. Lint reported zero errors and 24 warnings, mostly dependency and target version notices. Review explicit Android 12+ backup exclusions and German plural resources alongside the SDK upgrade.
- No physical receiver or Android device was available for acceptance testing. No production key, public version tag or signed production release was created. Debug and release installs have different IDs. Do not mix artifacts signed by different debug keys when testing upgrades.

## Acceptance checks for the next contributor

- Start the demo. Select a car variant, undo the choice from the album, and advance through all seven cards. Confirm that encounter six shows the articulated tram. There should be seven encounters, five profiles, five ranked speeds and four unlocked achievements without model selections. Exit and check the live album is unchanged.
- Start a real USB walk. Confirm board permission, streaming packet count, collection updates and a clean stop after disconnect. Relaunch the app to verify persistence. Test stop from the notification, then delete test data from the album.
- Test pairing on a spare board first. Compare a plugged-in walk with a battery-powered Bluetooth walk. Check lost connections, screen lock and restoration, notification denial, rotation and a second start after stopping. Note only Android version, firmware revision, aggregate counts and pass/fail.
- Before a larger field trial, measure database load. Album.kt currently reads all rows per coalesced update. Consider paging and SQL aggregates if large collections cause UI stalls. Test migrations before changing the schema.
- The model catalogue covers a few reported dimension pairs only. Keep an unclassified fallback and never infer identity from a match. Geographic add-ons, operator or route matching, cloud sync and live maps are not implemented.

## Release bootstrap

Run `bash ci/first-release.sh` only on the maintainer’s persistent machine with explicit intent to publish v0.1.0. It generates a key outside the checkout, writes four repository secrets using the local GitHub CLI and creates a public tag. A local rehearsal with a disposable key and simulated GitHub calls verified existing-secret protection, interrupted upload recovery, password verification, Base64 round trip and repeat-tag prevention. Check actual secrets by name and release status in GitHub before proceeding. Never ask for a password or key in chat.

## Next steps

1. Inspect git status and the latest GitHub Actions run. Run ./gradlew testDebugUnitTest assembleDebug lintDebug with JDK 17 and Android SDK 35. Keep new changes small and test them. Use a disposable debug install for testing.
2. Inspect app/src/main/java/org/opentrafficmap/citstogo for upstream transport and protocol code. TrafficDex-owned classes are in io.github.trafficdex.app. Keep Android package and signing identity stable. Never add upstream RF send functionality.
3. Hardware validation is open. Use a flashed XIAO ESP32-C5. Check USB permission, USB-assisted BLE enrollment and a screen-off BLE walk, reconnects, stopping the service and revoking permissions. Record only aggregate observations. Do not attach live packet traces, hardware IDs or locations to issues.
4. Prioritize a verified foreground-service soak test, then additional synthetic MAPEM/SPATEM fixtures, new profiles and a richer card back. Distinguish user confirmation from a model suggestion. Keep bus and articulated tram artwork separate.
5. Regional enrichment is optional. For nationwide transit data evaluate GTFS.DE static (CC BY 4.0) and Traewelling/line-colors (CC0), date and attribute each pack, use no default region. GTFS alone cannot prove a vehicle identity. Keep map visits separate from reception. Future scope includes optional offline maps, known R09 dialects, SREM/SSEM and additional achievements.
6. Before a production tag, configure private signing credentials as documented in README.md, keep the first tag aligned with 0.1.0, bump versionCode and versionName for future releases and verify plain and signed builds. Do not put keys in the repository or invent a new production key on every build.

## Copyable request for the next agent

Read AGENTS.md, HANDOFF.md and README.md. Inspect current CI, fix reproducible failures first, verify the Android build, then continue with the next unverified item above. Preserve offline operation and nationwide usability. Do not commit any private data. Leave a concise verified handoff.
