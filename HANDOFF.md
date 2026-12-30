# Continuation brief

Read AGENTS.md first. The target is a location-neutral, offline, passive Android collecting game for walks anywhere in Germany and compatible ITS-G5 deployments abroad. This repository is a focused derivative of C-ITS to Go, built from the supplied upstream snapshot at 3d7ed6eea0f7eac356b2476941a7c86716d46ada. No original archive or developer path is needed.

## Start here

1. Inspect git status and the latest GitHub Actions run. Run ./gradlew testDebugUnitTest assembleDebug lintDebug with JDK 17 and Android SDK 35. Keep new changes small and test them. Use a disposable debug install for testing.
2. Inspect app/src/main/java/org/opentrafficmap/citstogo for upstream transport and protocol code. TrafficDex-owned classes are in io.github.trafficdex.app. Keep Android package and signing identity stable. Never add upstream RF send functionality.
3. Hardware validation is open. Use a flashed XIAO ESP32-C5. Check USB permission, USB-assisted BLE enrollment and a screen-off BLE walk, reconnects, stopping the service and revoking permissions. Record only aggregate observations. Do not attach live packet traces, hardware IDs or locations to issues.
4. Prioritize a verified foreground-service soak test, then synthetic decoder fixtures, new profiles and a richer card back. Distinguish user confirmation from a model suggestion. Keep bus and articulated tram artwork separate.
5. Regional enrichment is optional. For nationwide transit data evaluate GTFS.DE static (CC BY 4.0) and Traewelling/line-colors (CC0), date and attribute each pack, use no default region. GTFS alone cannot prove a vehicle identity. Keep map visits separate from reception. Future scope includes optional offline maps, known R09 dialects, SREM/SSEM and additional achievements.
6. Before a production tag, configure private signing credentials as documented in README.md, increase versionCode and versionName and verify plain and signed builds. Do not put keys in the repository or invent a new production key on every build.

## Copyable request for the next agent

Read AGENTS.md, HANDOFF.md and README.md. Inspect current CI, fix reproducible failures first, verify the Android build, then continue with the next unverified item above. Preserve offline operation and nationwide usability. Do not commit any private data. Leave a concise verified handoff.
