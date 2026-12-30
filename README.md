# TrafficDex

**Dein Sammelalbum für unterwegs.** TrafficDex macht aus den Funksignalen von Fahrzeugen und Kreuzungen illustrierte Sammelkarten. Entdeckst du auf deinen Spaziergängen einen [Bus](docs/screenshots/bus.png) und eine [Straßenbahn](docs/screenshots/tram.png), schaltest du den Erfolg **„Auf Achse“** frei.

Für die Demo reicht dein Android-Handy. Für echte Funde brauchst du einen [C-ITS-Empfänger](#draußen-sammeln).

**[TrafficDex v0.1.1 als APK herunterladen](https://github.com/arsiba/TrafficDex/releases/download/v0.1.1/TrafficDex-v0.1.1.apk)** · [Alle Versionen und Prüfsummen](https://github.com/arsiba/TrafficDex/releases)

Android 8 oder neuer · Offline · Ohne Konto

## Ein Blick in die App

<p align="center">
  <a href="docs/screenshots/tour.png"><img src="docs/screenshots/tour.png" width="24%" alt="Tour mit einer Fahrzeugkarte und Vorschlägen zur Modellwahl"></a>
  <a href="docs/screenshots/album.png"><img src="docs/screenshots/album.png" width="24%" alt="Album mit Straßenbahn, Bus, Pkw und Funkkreuzung"></a>
  <a href="docs/screenshots/erfolge.png"><img src="docs/screenshots/erfolge.png" width="24%" alt="Erfolge mit Fortschrittsbalken für fünf Sammelziele"></a>
  <a href="docs/screenshots/rekorde.png"><img src="docs/screenshots/rekorde.png" width="24%" alt="Rekorde mit den höchsten gemeldeten Geschwindigkeiten"></a>
</p>

*TrafficDex v0.1.1 im Demo-Modus. Tippe auf ein Bild, um es zu vergrößern.*

## Ohne Empfänger ausprobieren

1. Lade die APK auf dein Android-Gerät und öffne sie zur Installation.
2. Öffne **Tour → Demo starten**. Wähle auf der ersten Karte ein Modell aus oder tippe auf **Nur die Gruppe behalten**.
3. Mit **Nächster Fund** entdeckst du insgesamt sieben Beispielbegegnungen. Im **Album** kannst du auf einen Fund tippen und die Modellwahl ändern.

Mit **Demo verlassen** verwirfst du die Beispieldaten. Dein eigenes Album bleibt unverändert.

## Draußen sammeln

Für echte Funde brauchst du einen **Seeed Studio XIAO ESP32-C5** mit passender Antenne und [C-ITS-to-Go-Firmware](https://github.com/sascha8a/cits-to-go/tree/main/firmware). Das Board empfängt die Verkehrsmeldungen über ITS-G5 und gibt sie an dein Handy weiter. Die APK enthält keine Firmware für das Board.

| Verbindung | So startest du eine Tour |
| --- | --- |
| **USB** | Verbinde den Empfänger mit einem USB-Datenkabel. Dein Handy muss USB-Host (OTG) unterstützen. Tippe auf **USB** und erlaube den Zugriff. |
| **Bluetooth** | Schalte Bluetooth ein. Für die erste Kopplung verbindest du das Board per USB und wählst **Über USB koppeln**. Danach kannst du es an einer Powerbank im Rucksack tragen und die Tour mit **Bluetooth** starten. |

Eine neue Kopplung kann die bisherige Zuordnung des Empfängers ersetzen. Ist das Board bereits mit deinem Handy gekoppelt, wähle direkt **Bluetooth**. Mit **Stoppen** in der App oder der Benachrichtigung beendest du die Tour.

## Häufige Fragen

### Wo funktioniert TrafficDex?

Du kannst überall in Deutschland und auch im Ausland sammeln, wo Fahrzeuge oder Kreuzungen kompatible C-ITS-Meldungen senden. Auch an einer viel befahrenen Straße kann das Album leer bleiben, wenn dort niemand diese Meldungen sendet.

### Warum sehe ich mehr Pakete als Funde?

Ein Fahrzeug kann viele Nachrichten pro Sekunde senden. TrafficDex fasst aufeinanderfolgende Meldungen zu einer Begegnung zusammen. Nach 30 Sekunden Funkstille, einem Wechsel der Funkkennung oder einem Tourneustart kann dasselbe Fahrzeug erneut zählen. „2 ×“ auf einer Karte bedeutet also zwei Begegnungen mit demselben Profil.

### Erkennt die App Marke und Modell?

Für einige Pkw schlägt TrafficDex anhand der gemeldeten Länge und Breite mögliche Modelle vor. Mehrere Modelle können dieselben Maße haben. Wenn du das Fahrzeug gesehen hast, kannst du den passenden Vorschlag auswählen. Auch ohne Modell zählt der Fund. Die Farben der Illustrationen sind frei gewählt.

### Wie entstehen die Rekorde?

Unter **Rekorde** siehst du die zehn schnellsten Begegnungen. TrafficDex prüft jeweils drei Geschwindigkeitsangaben innerhalb von 2,5 Sekunden. Liegen sie höchstens 8 km/h auseinander und stimmen die Genauigkeitsangaben, zählt der mittlere Wert. Pro Begegnung bleibt der höchste so ermittelte Wert im Album.

### Welche Daten bleiben auf dem Handy?

TrafficDex hat keine Internetberechtigung. Im Album speichert die App eine laufende Nummer, die Fahrzeugklasse oder Kreuzung, verfügbare Maße, den Geschwindigkeitsrekord und deine optionale Modellwahl. Funkkennungen verarbeitet sie kurzzeitig im Arbeitsspeicher. Rohpakete, Koordinaten und Zeitstempel landen nicht im Album.

Bis Android 11 kann für die Bluetooth-Suche eine Standortberechtigung nötig sein. TrafficDex fragt keine GPS-Position ab. Nach dem Stoppen kannst du unter **Album → Album löschen** alle Funde und Erfolge entfernen.

---

TrafficDex basiert auf [C-ITS to Go](https://github.com/sascha8a/cits-to-go) und steht unter der [GPL-3.0](LICENSE).

[Fehler melden oder Ideen teilen](https://github.com/arsiba/TrafficDex/issues) · [Quellen und Danksagung](NOTICE.md) · [Entwicklung](docs/DEVELOPMENT.md)
