# Entwicklung und Freigabe

Mit JDK 17, Android SDK 35 und Build Tools 34 und 35 im Projektverzeichnis ausführen.

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

## Screenshots der Android-App

Der [Screenshot-Workflow](../.github/workflows/screenshots.yml) läuft bei Änderungen an der Aufnahme oder manuell über GitHub Actions. Er prüft die veröffentlichte APK, installiert sie auf einem frischen Android-14-Emulator und öffnet ausschließlich die Demo. [Das Skript](../ci/capture-demo.py) navigiert durch die sieben Funde und nimmt die sechs Ansichten auf.

Bei einem Versionswechsel die APK und ihren geprüften SHA-256-Wert im Workflow aktualisieren. Anschließend die PNGs aus dem Artefakt `android-demo` prüfen, nach [screenshots](screenshots/) übernehmen und Download sowie Bildunterschrift in der [README](../README.md) anpassen. Keine privaten Gerätescreenshots verwenden.

## Test-Builds

Test-Builds tragen die App-ID `io.github.trafficdex.app.debug`. CI-Runner verwenden kurzlebige Testschlüssel. Ein neuer Test-Build kann eine Deinstallation und damit den Verlust des Testalbums erfordern. Die Release-App hat einen eigenen Datenspeicher.

## Signierte Releases

Der [Workflow](../.github/workflows/android.yml) prüft Pull Requests, Pushes auf main und Versions-Tags. Der manuelle Start erzeugt ebenfalls eine Test-APK. Ein produktiver Release erfordert einmalig einen eigenen, gesicherten Android-Signaturschlüssel außerhalb des Repositories. Hinterlege unter **Settings → Secrets and variables → Actions** vier Repository-Secrets.

| Secret | Wert |
| --- | --- |
| CITS_RELEASE_STORE_BASE64 | Keystore als einzeiliges Base64 |
| CITS_RELEASE_STORE_PASSWORD | Keystore-Passwort |
| CITS_RELEASE_KEY_ALIAS | Alias des Signaturschlüssels |
| CITS_RELEASE_KEY_PASSWORD | Passwort des Schlüssels |

Für eine lokale Signatur setze statt des Base64-Wertes `CITS_RELEASE_STORE_FILE` auf den absoluten Dateipfad. Ohne Schlüssel erzeugt `./gradlew assembleRelease` nur eine unsignierte APK. Halte den Schlüssel für Updates dauerhaft verfügbar. Schütze die Versions-Tags vor unbefugten Änderungen.

Der erste Release ist bereits getaggt. Führe `ci/first-release.sh` für Updates nicht erneut aus. Erhöhe für spätere Freigaben versionCode und versionName in app/build.gradle. Ein passender Tag vom geprüften Stand startet die Tests, die Signaturprüfung und die Veröffentlichung von APK und SHA-256-Prüfsumme auf GitHub Releases. Fehlende Secrets stoppen den Release.

[Übernahme durch andere Agenten](../HANDOFF.md) · [Projektregeln](../AGENTS.md) · [Herkunft und Änderungen](../NOTICE.md) · [GPL-3.0](../LICENSE)
