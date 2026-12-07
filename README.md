# Mini Issue Tracker

Der Mini Issue Tracker ist ein bewusst kleines Java-21-Beispielprojekt für die Vorlesung „Software Engineering“. Die
Anwendung startet einen eingebetteten Webserver und stellt eine deutschsprachige Oberfläche zur Verwaltung einfacher
Issues bereit.

## Voraussetzungen

- Java 21
- eine Internetverbindung beim ersten Build, damit Gradle die Abhängigkeiten laden kann

Eine lokale Gradle-Installation ist nicht erforderlich. Das Projekt enthält den Gradle Wrapper.

## Starten

```bash
./gradlew run
```

Danach ist die Anwendung unter <http://localhost:7070> erreichbar.

Unter Windows wird stattdessen dieser Befehl verwendet:

```powershell
.\gradlew.bat run
```

## Tests

```bash
./gradlew test
```

## Direkte Abhängigkeiten

Das Projekt verwendet zwei direkte externe Abhängigkeiten:

- `io.javalin:javalin-bundle` für Webserver, Routing, JSON und Logging
- `org.junit.jupiter:junit-jupiter` für Tests

Gradle lädt dafür weitere transitive Abhängigkeiten. Dazu gehören unter anderem Jetty als eingebetteter HTTP-Server und
Jackson für die JSON-Verarbeitung.

Die Abhängigkeitsstruktur kann mit diesem Befehl untersucht werden:

```bash
./gradlew dependencies
```

## Funktionen im Ausgangsstand

- Issues anzeigen
- Issues anlegen
- Status eines Issues ändern
- Daten im Arbeitsspeicher halten

## Projektstruktur

```text
src/main/java/de/hawhamburg/se/issuetracker/
├── Application.java
├── CreateIssueRequest.java
├── Issue.java
├── IssueController.java
├── IssueRepository.java
├── IssueStatus.java
└── UpdateIssueStatusRequest.java

src/main/resources/public/
├── app.js
├── index.html
└── style.css
```

Die Bezeichner im Quellcode sind englisch. Kommentare, Dokumentation, Fehlermeldungen und sichtbare Texte der Anwendung sind deutsch.
