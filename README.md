# Basketball Taktik Trainer

Eine Android-App für Kinder (ca. 9–11 Jahre), um Basketball-Taktik spielerisch zu üben.
Komplett auf Deutsch, ohne Werbung, offline nutzbar. Spielform: **4 gegen 4**.

## Spielmodi

### Modus 1: „Wohin laufe ich?" (Laufwege ohne Ball)
- Ansicht von oben auf einen Korb (2D-Halbfeld).
- Der Ballführende und Mitspieler sind blau, Verteidiger rot, dein eigener Spieler türkis.
- Das Kind zieht seinen Spieler mit dem Finger an die Stelle, an der es frei angespielt werden kann.
- Bewertung (0–3 Sterne) nach einfachen Taktikregeln:
  - Ist ein Verteidiger in der Nähe? → nicht frei
  - Ist der Passweg vom Ball zum Spieler frei?
  - Bonus: Bewegung in Richtung Korb („dem Korb näher kommen")

### Modus 2: „Ich habe den Ball!" (Entscheidungen mit Ball)
- Das Kind hat den Ball und wählt: Pass zu Mitspieler A/B/C, zum Korb dribbeln oder Wurf.
- Bewertung vergleicht die gewählte Option mit der taktisch besten:
  - Offener Mitspieler mit freiem Passweg (und näher am Korb) → guter Pass
  - Freier Weg zum Korb → Dribbling zum Korb
  - Nah am Korb, kein Verteidiger stört → guter Wurf
- Bei Fehlentscheidung wird die bessere Option samt Begründung erklärt.

## Feste Übungen (jederzeit per Chip-Auswahl wählbar)

| Modus 1 (ohne Ball) | Modus 2 (mit Ball) |
| --- | --- |
| **Pass & Geh** – nach dem Pass zum Korb schneiden | **Drive & Kick** – Weg zum Korb zu → Pass zur freien Ecke |
| **Backdoor-Cut** – hinter dem Verteidiger zum Korb | **Offener Wurf** – nah am Korb, niemand stört → Wurf |
| **Ecke besetzen** – die freie Ecke als Anspielstation | **Freier Mitspieler** – den offenen Mitspieler finden und passen |

Zusätzlich gibt es in beiden Modi den Modus **Zufall** mit unendlich vielen zufälligen Situationen.

## Fortschritt & Einstellungen
- Gesammelte Sterne werden dauerhaft gespeichert (geräteintern, keine Berechtigungen nötig)
- Pro Übung wird die beste Sternanzahl gemerkt
- Der animierte Laufweg-Pfeil (gestrichelte Linie beim Ziehen) lässt sich auf dem Startbildschirm abschalten

## Technik
- Kotlin + Jetpack Compose (Material 3), Mindestversion Android 8.0 (minSdk 26)
- Keine Abhängigkeiten außer AndroidX/Compose, keine Berechtigungen nötig

## Bauen
```bash
gradle wrapper --gradle-version 8.5
./gradlew :app:assembleDebug
```
Die APK liegt danach unter `app/build/outputs/apk/debug/`.

## Projektstruktur
- `app/src/main/java/de/baskettaktik/trainer/game/` – Spiellogik (Szenarien, Übungen, Bewertung, Fortschritt)
- `app/src/main/java/de/baskettaktik/trainer/ui/` – Compose-Oberfläche (Spielfeld-Canvas, Screens)
