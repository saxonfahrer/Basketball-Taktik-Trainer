# Basketball Taktik Trainer

Eine Android-App für Kinder (ca. 9–11 Jahre), um Basketball-Taktik spielerisch zu üben.
Komplett auf Deutsch, ohne Werbung, offline nutzbar.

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

Sternesammlung über alle Runden als Motivation.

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
- `app/src/main/java/de/baskettaktik/trainer/game/` – Spiellogik (Szenarien, Bewertung)
- `app/src/main/java/de/baskettaktik/trainer/ui/` – Compose-Oberfläche (Spielfeld-Canvas, Screens)
