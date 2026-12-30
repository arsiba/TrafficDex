# TrafficDex contributor guide

Start with HANDOFF.md and README.md. Keep the receiver compatible with C-ITS to Go and its CTG1 firmware. This is a GPL-3.0 Android derivative. Keep upstream attribution and document modifications.

## Non-negotiable project boundaries

- Support all of Germany and any other compatible reception area. No default city, coordinates, local transit identifiers, map pins or region-specific fixtures. Use synthetic data only in the public tree, tests, screenshots and CI logs.
- Do not commit paths from developer machines, captures, station IDs, BLE addresses, precise locations, secrets, keystores or personal profiles. Inspect the staged diff and generated files before pushing.
- Receive only. Keep the album on device. No traffic transmission, telemetry, account, live data uploads or network permissions. Maintain separate replay and live state.
- Count encounters, not unique private vehicles. Expire temporary identities in memory. Confirm models only through user choice. Never reward speed or hazard chasing.
- Keep the tram recognizable by rails, pantograph and articulated body. Never reuse the bus drawing for rail vehicles.

## Work cycle

Use JDK 17, the checked-in Gradle wrapper, Kotlin and Compose. Prefer small changes. Separate decoding, state and UI. Test each changed rule with deterministic inputs. Run ./gradlew testDebugUnitTest assembleDebug lintDebug before declaring success. Report untested hardware behavior explicitly.
Never publish or tag a release without user intent. Keep release credentials restricted to the release job. Update HANDOFF.md with current verification and the next concrete task.
