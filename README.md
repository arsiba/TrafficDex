# TrafficDex

[![Android](https://github.com/arsiba/TrafficDex/actions/workflows/android.yml/badge.svg)](https://github.com/arsiba/TrafficDex/actions/workflows/android.yml)

Sammle unterwegs Funkbegegnungen mit Fahrzeugen und Kreuzungen. TrafficDex ist ein eigenständiger Android-Fork von [C-ITS to Go](https://github.com/sascha8a/cits-to-go). Dein Album bleibt auf dem Gerät.

## Loslegen

1. **Ausprobieren** – Öffne den letzten erfolgreichen Lauf unter [Actions](https://github.com/arsiba/TrafficDex/actions/workflows/android.yml), lade das Artefakt `TrafficDex-debug` herunter, entpacke es und installiere die APK auf Android 8 oder neuer. GitHub verlangt für Artefakte eine Anmeldung. Für dauerhaft signierte Versionen ist [Releases](https://github.com/arsiba/TrafficDex/releases) vorgesehen.
2. **Ohne Hardware** – Tippe auf „Demo starten“ und „Nächster Fund“. Die sieben synthetischen Begegnungen bleiben vom echten Album getrennt. Beim sechsten Fund siehst du die Gelenkstraßenbahn. Mit „Demo verlassen“ verwirfst du die Vorschau.
3. **Mit Empfänger** – Verwende einen mit passender CTG1-Firmware geflashten XIAO ESP32-C5 aus dem [Hardwareprojekt](https://github.com/sascha8a/cits-to-go). Verbinde genau einen Empfänger per USB-Datenkabel und wähle „USB“. Das Handy allein empfängt keine ITS-G5-Pakete.
4. **Im Rucksack** – Schalte Bluetooth ein. Für die erstmalige Einrichtung wähle „Über USB koppeln“ und bestätige die Berechtigungen. Die Kopplung kann eine bisherige Zuordnung des Boards ersetzen. Versorge das Board danach separat mit Strom und starte „Bluetooth“. Eine bestehende Kopplung kannst du direkt ausprobieren. Beende die Tour in der App oder über die Benachrichtigung.

Test-Builds tragen die App-ID `io.github.trafficdex.app.debug`. CI-Runner verwenden kurzlebige Testschlüssel. Ein neuer Test-Build kann eine Deinstallation und damit den Verlust des Testalbums erfordern. Die Release-App hat einen eigenen Datenspeicher.

## Was zählt?

- **Tour** empfängt CAM v2 für Fahrzeugtypen 3 bis 11 sowie MAPEM und SPATEM für Kreuzungen. Das funktioniert in ganz Deutschland und in anderen kompatiblen Netzen ohne Stadtvorgabe. Die Funkabdeckung und die gesendeten Nachrichtentypen unterscheiden sich regional. Nur tatsächlich empfangene kompatible Meldungen zählen.
- **Album** gruppiert nach Klasse, verfügbaren Maßen und freiwillig bestätigtem Modell. Tippe auf eine Begegnung, um das Modell zu wählen oder die Zuordnung zurückzunehmen. Die kleine lokale [Vorschlagsliste](NOTICE.md) nutzt typische gemeldete Maße. Modell, Farbe, Linie und die Identität einzelner Fahrzeuge lassen sich so nicht sicher bestimmen. Die Grafiken sind Illustrationen.
- **Erfolge** zeigen deinen Fortschritt bei fünf Sammelzielen. Eine erneute Begegnung nach mindestens 30 Sekunden Funkstille, einem Pseudonymwechsel oder einem Tourneustart kann erneut zählen.
- **Rekorde** zeigt die zehn höchsten gemeldeten Geschwindigkeiten. Gewertet wird pro Begegnung der höchste Median aus drei Meldungen innerhalb von 2,5 Sekunden mit maximal 8 km/h Spannweite und verwertbarer Genauigkeitsangabe. Das ist keine geeichte Messung.

## Datenschutz

Kein Internetzugriff, kein Konto, keine Übermittlung an Kartenprojekte und kein Senden von Verkehrsereignissen. Die Kopplung nutzt Steuerbefehle an das Board. Ältere Android-Versionen bis einschließlich Android 11 verlangen für BLE-Scans die Standortberechtigung. Die App fragt keine GPS-Position ab. Das Betriebssystem verwaltet die Bluetooth-Kopplung.

Die lokale SQLite-Datenbank enthält nur laufende Nummer, Klasse, Maße, gefilterte Spitzengeschwindigkeit und optionale Modellauswahl. Kurzlebige Empfangskennungen bleiben im Arbeitsspeicher. Rohpakete, Koordinaten und Zeitstempel landen nicht im Album. Nach dem Stoppen kannst du unter „Album“ die Sammlung löschen.

## Entwicklung und Freigabe

Mit JDK 17, Android SDK 35 und Build Tools 34 und 35 im Projektverzeichnis ausführen.

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

### Einmalig v0.1.0 veröffentlichen

Auf einem vertrauenswürdigen Linux-Rechner mit Git, JDK 17, GitHub CLI und GNU Coreutils in einem aktuellen, unveränderten Checkout von main ausführen. Für die Ersteinrichtung brauchst du Zugriff auf die Actions-Secrets und Schreibzugriff auf Tags.

```bash
bash ci/first-release.sh
```

Der [Assistent](ci/first-release.sh) startet bei Bedarf den GitHub-Login. Wähle im Passwortmanager ein zufälliges Passwort mit mindestens 20 druckbaren ASCII-Zeichen ohne Leerzeichen und gib es zweimal verdeckt ein. Das Skript erzeugt lokal `~/.keystores/trafficdex.jks`, setzt die vier Actions-Secrets und **veröffentlicht den Tag v0.1.0**. Der Tag startet den öffentlichen Release. Sichere anschließend den Keystore und das Passwort getrennt.

Bei einem abgebrochenen Upload denselben Befehl auf demselben Rechner mit demselben Passwort wiederholen. Bereits vorhandene Secrets bleiben unverändert. Nach dem Tagging den [Workflow](https://github.com/arsiba/TrafficDex/actions) prüfen und einen fehlgeschlagenen Lauf dort erneut starten. Für weitere Versionen bleibt der Schlüssel bestehen.

### Manuelle Einrichtung und weitere Releases

Der [Workflow](.github/workflows/android.yml) prüft Pull Requests, Pushes auf main und Versions-Tags. Der manuelle Start erzeugt ebenfalls eine Test-APK. Ein produktiver Release erfordert einmalig einen eigenen, gesicherten Android-Signaturschlüssel außerhalb des Repositories. Hinterlege unter **Settings → Secrets and variables → Actions** vier Repository-Secrets.

| Secret | Wert |
| --- | --- |
| CITS_RELEASE_STORE_BASE64 | Keystore als einzeiliges Base64 |
| CITS_RELEASE_STORE_PASSWORD | Keystore-Passwort |
| CITS_RELEASE_KEY_ALIAS | Alias des Signaturschlüssels |
| CITS_RELEASE_KEY_PASSWORD | Passwort des Schlüssels |

Für eine lokale Signatur setze statt des Base64-Wertes `CITS_RELEASE_STORE_FILE` auf den absoluten Dateipfad. Ohne Schlüssel erzeugt `./gradlew assembleRelease` nur eine unsignierte APK. Halte den Schlüssel für Updates dauerhaft verfügbar. Schütze die Versions-Tags vor unbefugten Änderungen.

Für die erste Freigabe passt der Tag `v0.1.0` zum aktuellen Build. Erhöhe für spätere Freigaben versionCode und versionName in app/build.gradle. Ein passender Tag vom geprüften Stand startet die Tests, die Signaturprüfung und die Veröffentlichung von APK und SHA-256-Prüfsumme auf GitHub Releases. Fehlende Secrets stoppen den Release.

[Übernahme durch andere Agenten](HANDOFF.md) · [Projektregeln](AGENTS.md) · [Herkunft und Änderungen](NOTICE.md) · [GPL-3.0](LICENSE)
