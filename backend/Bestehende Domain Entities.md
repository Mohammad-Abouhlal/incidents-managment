# Erweiterungsauftrag: Bestehende Domain Entities

Du erhältst folgende vorhandene Domain-Klassen:

- Employee
- Department
- Customer
- ZeitErfassung
- BatchExecution
- BatchExecutionItem
- BatchExecutionItemMessage
- FileProcessingStatus

Die Implementierung von Employee, BatchExecution, BatchExecutionItem, BatchExecutionItemMessage und FileProcessingStatus wurde bereits bereitgestellt.

Die übrigen Entities sind teilweise leer. Du darfst und sollst sie fachlich sinnvoll vervollständigen.

## 1. Verbindliche Regeln

1. Bestehende fachliche Felder nicht ohne Grund entfernen.
2. Bestehende Batch-Funktionalität vollständig erhalten.
3. Vorhandene Konstruktoren und öffentliche APIs berücksichtigen.
4. JPA-Beziehungen fachlich korrekt modellieren.
5. Keine bidirektionalen Beziehungen ohne konkreten Mehrwert.
6. Lazy Loading standardmäßig für Beziehungen verwenden, wo sinnvoll.
7. DTOs statt Entities in REST Responses verwenden.
8. Keine Lombok-Magie, die die JPA-Entity-Semantik beschädigt.
9. equals/hashCode bei JPA-Entities bewusst implementieren.
10. Datenbankmigrationen für Schemaänderungen erstellen.

## 2. Domain Model vervollständigen

Employee:
- Salary als BigDecimal prüfen.
- Status als EmployeeStatus Enum.
- Department als ManyToOne-Beziehung prüfen.
- Personalnummer eindeutig.
- E-Mail validieren.
- ID-Generierung festlegen.

Department:
- ID
- Name
- Description
- Active

Customer:
- Eigenständiges Modell für das bestehende Batch-System.
- Nur notwendige Beziehungen hinzufügen.

ZeitErfassung:
- Employee
- WorkDate
- StartTime
- EndTime
- BreakMinutes
- WorkedMinutes
- TimeRecordStatus
- CreatedAt
- UpdatedAt

LeaveRequest:
- Employee
- StartDate
- EndDate
- LeaveDays
- LeaveStatus
- Comment
- Approver
- CreatedAt
- UpdatedAt

Holiday:
- Date
- Name
- Region
- HolidayType

Calendar:
- Keine redundante Kalender-Entity erstellen.
- Kalenderdaten über einen CalendarService zusammenführen.
- CalendarEntryDto für die API-Antwort verwenden.

## 3. Batch-Modell erhalten

Überprüfe insbesondere:
- BatchExecution zu BatchExecutionItem
- Fremdschlüssel executionId
- Cascade-Verhalten
- orphanRemoval
- Embedded Error Messages
- Timestamp Lifecycle
- Statusübergänge

Überprüfe, ob BatchExecutionItem sowohl executionId als auch batchExecution benötigt.

Refaktorierung nur durchführen, wenn sie fachlich und technisch gerechtfertigt ist.

Bestehende CSV-Importe und Spring-Batch-Jobs müssen weiterhin funktionieren.

## 4. Testanforderungen

Jede Entity erhält geeignete Domain Tests.

Jedes Repository erhält JPA Tests mit PostgreSQL Testcontainers.

Jeder Service erhält isolierte Mockito Unit Tests.

Jeder Controller erhält MockMvc Unit Tests.

Zusätzlich:
- Service Integration Tests
- Controller Integration Tests
- Externe API Tests mit WireMock
- Batch Integration Tests

Namenskonvention:

Unit Tests: ClassNameTest.java

Integration Tests: ClassNameIT.java

## 5. Besonders wichtige fachliche Tests

Employee:
- Doppelte Personalnummer.
- Doppelte E-Mail.
- Inaktiver Mitarbeiter.

ZeitErfassung:
- Korrekte Arbeitszeitberechnung.
- Negative Arbeitszeit verhindern.
- Pause größer als Arbeitszeit.
- Doppelte Zeiterfassung.
- Überschneidende Zeitintervalle.
- Arbeitszeit während genehmigtem Urlaub.

LeaveRequest:
- Ungültiger Zeitraum.
- Überschneidende Anträge.
- Genehmigung.
- Ablehnung.
- Stornierung.
- Feiertage und Wochenenden bei Urlaubstagen.
- Parallele Genehmigungsanfragen.

Calendar:
- Tagesansicht.
- Wochenansicht.
- Monatsansicht.
- Jahresansicht.
- Arbeitszeit und Urlaub am selben Tag.
- Feiertage.
- Keine doppelten Kalendereinträge.

Batch:
- Erfolgreiche Verarbeitung.
- Fehlerhafte Datensätze.
- Teilweise erfolgreiche Verarbeitung.
- Fehlerhafte Statusübergänge.
- Mehrere BatchExecutionItems.
- Korrekte Fehlernachrichten.
- Transaktionsverhalten.

## 6. Vorgehensweise

Beginne mit der Analyse der vorhandenen Entities.

Erstelle zuerst ein Entity Relationship Diagram (ERD) und dokumentiere alle Beziehungen.

Zeige anschließend:
- Welche Entities unverändert bleiben.
- Welche Entities erweitert werden.
- Welche Entities neu erstellt werden.
- Welche Beziehungen ergänzt werden.
- Welche Datenbankmigrationen erforderlich sind.

Implementiere danach schrittweise und erstelle für jede Erweiterung die passenden Tests.

Keine vollständige Implementierung auf einmal.

Nach jeder Phase müssen die bisherigen Tests weiterhin erfolgreich sein.

Warte auf meine Freigabe vor der nächsten größeren Phase.