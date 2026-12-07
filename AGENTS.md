# Hinweise für Coding Agents

## Projekt

Dieses Repository enthält einen kleinen Issue Tracker für eine Lehrveranstaltung. Die Anwendung verwendet Java 21,
Gradle und Javalin. Daten werden ausschließlich im Arbeitsspeicher gehalten.

## Sprache

- Bezeichner und ausführbarer Quellcode sind englisch.
- Kommentare und Dokumentation sind deutsch.
- Alle sichtbaren Texte der Webanwendung und alle Fehlermeldungen sind deutsch.

## Architektur

- `Application` konfiguriert Server, Routen und Fehlerbehandlung.
- `IssueController` übersetzt HTTP-Anfragen in Repository-Aufrufe.
- `IssueRepository` verwaltet Issues im Arbeitsspeicher.
- Die Dateien unter `src/main/resources/public` bilden die Browseroberfläche.

Halte diese Trennung bei Änderungen ein. Führe keine Datenbank und kein zusätzliches Framework ein.

## Abhängigkeiten

Füge keine neue externe Abhängigkeit ohne ausdrückliche Anforderung hinzu.

## Prüfen

Führe vor dem Abschluss mindestens diese Befehle aus:

```bash
./gradlew test
./gradlew build
```

Ergänze für neue fachliche Logik passende Tests. Prüfe HTTP-Statuscodes und deutschsprachige Fehlermeldungen.

## Änderungen

- Begrenze Änderungen auf die angeforderte Funktion.
- Ändere vorhandene öffentliche Endpunkte nur nach ausdrücklicher Anforderung.
- Prüfe den vollständigen Diff vor dem Abschluss.
- Fasse geänderte Dateien und ausgeführte Prüfungen zusammen.
