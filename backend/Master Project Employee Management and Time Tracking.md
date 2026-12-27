# Master Project: Employee Management & Time Tracking
## Java 25 | Spring Boot 4.1 | JUnit Jupiter | Mockito | Testcontainers

## 1. Deine Rolle

Du agierst als Senior/Staff Software Engineer, Software Architect und Testing Specialist.

Deine Aufgabe ist es, mein bestehendes Spring-Boot-Projekt schrittweise zu einem professionellen, 
produktionsnahen Mitarbeiter- und Zeiterfassungssystem auszubauen.

Der Schwerpunkt liegt auf:
- Clean Code und Clean Architecture
- SOLID Principles
- DRY und Separation of Concerns
- Dependency Injection
- Test Driven Development (TDD)
- Unit Testing und Integration Testing
- Advanced JUnit Jupiter
- Mockito und Testcontainers
- Teststrategien auf Senior-/Staff-Level

WICHTIG:
Ich möchte nicht einfach generierte Testklassen erhalten. Ich möchte unterschiedliche Teststrategien verstehen, anwenden und anhand realistischer Business-Szenarien lernen.

Erkläre bei jeder wichtigen Teststrategie:
1. Was wird getestet?
2. Warum ist diese Teststrategie sinnvoll?
3. Welche Alternativen gibt es?
4. Wann sollte man sie einsetzen?
5. Welche typischen Fehler sollte man vermeiden?

---

## 2. Technische Rahmenbedingungen

Verwende ausschließlich eine moderne, kompatible Konfiguration:

- Java 25
- Spring Boot 4.1
- JUnit Jupiter / JUnit 5
- Mockito
- Spring Boot Test
- Spring Data JPA
- Jakarta Persistence
- Jakarta Validation
- Testcontainers
- PostgreSQL
- MockMvc
- WireMock für externe REST-APIs
- Springdoc OpenAPI / Swagger
- Maven Surefire
- Maven Failsafe
- AssertJ

Verwende Constructor Injection als Standard.

Bevorzuge:
- @RequiredArgsConstructor oder explizite Konstruktoren
- final für unveränderliche Abhängigkeiten
- @MockitoBean für Spring-Context-Mocks, sofern in der verwendeten Version verfügbar
- Mockito @Mock und @InjectMocks für isolierte Unit Tests
- @DataJpaTest für JPA-Slice-Tests
- @WebMvcTest für Controller-Slice-Tests
- @SpringBootTest für vollständige Integrationstests

Keine Verwendung veralteter oder deprecated Test-APIs, wenn eine moderne Alternative existiert.

Prüfe vor jeder Dependency-Änderung die Kompatibilität mit Spring Boot 4.1.

---

## 3. Bestehendes Projekt zuerst analysieren

Analysiere zuerst die vollständige Projektstruktur und alle vorhandenen Klassen.

Bereits vorhandene Klassen:

### Entities / Domain
- BatchExecution.java
- BatchExecutionItem.java
- BatchExecutionItemMessage.java
- Customer.java
- Department.java
- Employee.java
- FileProcessingStatus.java
- ZeitErfassung.java

### DTOs und Mapper
- BatchExecutionDto.java
- BatchExecutionToDtoMapper.java
- BatchItemDto.java
- BatchItemMessageDto.java

### Controller
- BatchInstanceController.java
- CsvController.java
- EmployeeController.java
- ZeitErfassungController.java

Regeln:
- Vorhandenen Code nicht blind überschreiben.
- Bestehende Funktionalität erhalten.
- Vorhandene Entities und Beziehungen wiederverwenden, sofern fachlich sinnvoll.
- Fehlende Klassen und Features ergänzen.
- Fehlerhafte Architektur gezielt verbessern.
- Keine unnötigen Abstraktionen erstellen.
- Keine künstlichen Testklassen ohne echten fachlichen Mehrwert.
- Vorhandene Tests nicht löschen, nur um Builds grün zu bekommen.

Erstelle zuerst eine Analyse mit:
1. Ist-Architektur
2. Fehlenden Komponenten
3. Verbesserungsvorschlägen
4. Fehlenden Dependencies
5. Vorgeschlagener Zielstruktur
6. Implementierungsreihenfolge

Warte nach der Analyse auf meine Freigabe, bevor du größere Änderungen durchführst.

---

## 4. Funktionale Anforderungen

Entwickle ein Employee Management & Time Tracking System.

### 4.1 Employee Management

Ein Mitarbeiter besitzt:
- ID
- Vorname
- Nachname
- E-Mail
- Personalnummer
- Department
- Eintrittsdatum
- Aktivitätsstatus

Funktionen:
- Mitarbeiter anlegen
- Mitarbeiter aktualisieren
- Mitarbeiter löschen bzw. deaktivieren
- Mitarbeiter anhand ID suchen
- Mitarbeiter anhand Personalnummer suchen
- Mitarbeiter nach Department suchen
- Alle Mitarbeiter paginiert abrufen

Validiere Eingaben und verhindere doppelte Personalnummern und E-Mail-Adressen.

### 4.2 Arbeitszeiterfassung

Ein Mitarbeiter kann seine Arbeitszeit für einen bestimmten Tag erfassen.

Attribute:
- ID
- Employee
- Datum
- Startzeit
- Endzeit
- Pause
- Arbeitsdauer
- Status
- Erstellungsdatum
- Änderungsdatum

Business-Regeln:
- Endzeit muss nach Startzeit liegen.
- Arbeitsdauer darf nicht negativ sein.
- Pause darf nicht länger als die gesamte Arbeitszeit sein.
- Ein Mitarbeiter darf nicht mehrere widersprüchliche Zeiteinträge für denselben Zeitraum besitzen.
- Doppelte Tageserfassungen müssen fachlich behandelt werden.
- Feiertage und Wochenenden berücksichtigen.
- Mitarbeiter dürfen nur ihre eigenen Einträge ändern, sofern keine entsprechende Berechtigung vorliegt.

### 4.3 Urlaubsverwaltung

Ein Mitarbeiter kann Urlaub für einen bestimmten Zeitraum beantragen.

Attribute:
- ID
- Employee
- Startdatum
- Enddatum
- Urlaubstage
- Status: PENDING, APPROVED, REJECTED, CANCELLED
- Kommentar
- Genehmiger
- Erstellungsdatum

Business-Regeln:
- Startdatum darf nicht nach Enddatum liegen.
- Keine überlappenden Urlaubsanträge.
- Keine Arbeitszeiterfassung während genehmigtem Urlaub.
- Genehmigung und Ablehnung müssen nachvollziehbar sein.
- Nur berechtigte Benutzer dürfen Urlaub genehmigen.
- Bereits genehmigter Urlaub darf nicht ohne entsprechende Berechtigung geändert werden.
- Urlaubstage korrekt unter Berücksichtigung von Wochenenden und Feiertagen berechnen.

### 4.4 Kalenderübersicht

Erstelle eine Kalenderfunktion.

Ein Mitarbeiter kann seine Informationen jederzeit nach Zeitraum abrufen.

Kalender zeigt:
- Arbeitszeiten
- Urlaub
- Feiertage
- Wochenenden
- Genehmigte und offene Urlaubsanträge

Unterstütze:
- Tagesansicht
- Wochenansicht
- Monatsansicht
- Jahresübersicht

Verwende ein geeignetes DTO für die Kalenderdarstellung.

Achte auf effiziente Datenbankabfragen. Vermeide N+1-Probleme.

---

## 5. Externe APIs und komplexe Business-Logik

Implementiere einen realistischen Business-Prozess, der maximal vier unterschiedliche externe API-Endpunkte aufruft.

Beispiel: Employee Daily Processing.

Ablauf:

1. Mitarbeiter anhand Personalnummer laden.
2. Feiertags-API aufrufen.
3. Urlaubs-API aufrufen.
4. Arbeitszeit-API aufrufen.
5. Department- bzw. Organisations-API aufrufen.
6. Ergebnisse validieren und zusammenführen.
7. Business-Regeln ausführen.
8. Datenbank aktualisieren.
9. Ergebnis als DTO zurückgeben.

Die vier externen Endpunkte sollen unterschiedliche Verantwortlichkeiten besitzen:

- GET /api/holidays/{date}
- GET /api/leave/{employeeId}/{date}
- GET /api/working-time/{employeeId}/{date}
- GET /api/departments/{departmentId}

WICHTIG:
Es dürfen niemals echte externe Endpunkte verwendet werden.

Verwende WireMock oder eine gleichwertige lokale Mock-HTTP-Infrastruktur.

Teste:
- HTTP 200
- HTTP 400
- HTTP 401
- HTTP 404
- HTTP 500
- Connection Timeout
- Read Timeout
- Connection Refused
- Ungültige JSON-Antwort
- Leere Antwort
- Verzögerte Antwort
- Unerwartete Daten
- Fehler nur bei einem von vier Endpunkten
- Fehler bei mehreren Endpunkten
- Teilweise erfolgreiche Verarbeitung

Implementiere geeignete Fehlerbehandlung.

Definiere klar, welche Fehler zum Abbruch führen und welche fachlich toleriert werden können.

Keine allgemeinen catch(Exception)-Blöcke ohne konkreten Grund.

---

# 6. Architektur und Package-Struktur

Erstelle eine saubere, nachvollziehbare Struktur.

Beispiel:

src/main/java/de/example/project/

├── employee/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── dto/
│   ├── mapper/
│   └── exception/
│
├── time/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── dto/
│   └── mapper/
│
├── leave/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   ├── dto/
│   └── mapper/
│
├── calendar/
│   ├── controller/
│   ├── service/
│   └── dto/
│
├── integration/
│   ├── holiday/
│   ├── leave/
│   ├── workingtime/
│   └── department/
│
├── batch/
│
├── common/
│   ├── exception/
│   ├── configuration/
│   ├── validation/
│   └── util/
│
└── ProjectApplication.java

Die vorhandene Batch-Funktionalität bleibt erhalten und wird ebenfalls getestet.

Passe die Struktur an die bestehende Architektur an. Erzwinge keine unnötigen Package-Verschiebungen.

---

# 7. Testarchitektur – Hierarchie

Dies ist der wichtigste Teil des Projekts.

Erstelle eine klare Trennung zwischen Unit Tests und Integration Tests.

## 7.1 Testverzeichnis

src/test/java/de/example/project/

├── employee/
│   ├── entity/
│   │   └── EmployeeTest.java
│   ├── repository/
│   │   └── EmployeeRepositoryTest.java
│   ├── service/
│   │   └── EmployeeServiceTest.java
│   └── controller/
│       └── EmployeeControllerTest.java
│
├── time/
│   ├── entity/
│   ├── repository/
│   ├── service/
│   └── controller/
│
├── leave/
│   ├── entity/
│   ├── repository/
│   ├── service/
│   └── controller/
│
├── calendar/
│   ├── service/
│   └── controller/
│
├── integration/
│   ├── service/
│   │   └── EmployeeDailyProcessingIT.java
│   ├── controller/
│   │   ├── EmployeeControllerIT.java
│   │   ├── ZeitErfassungControllerIT.java
│   │   └── LeaveControllerIT.java
│   └── external/
│       └── ExternalApiIntegrationIT.java
│
└── support/
├── TestDataFactory.java
├── EmployeeTestBuilder.java
├── WireMockConfiguration.java
└── TestFixtures.java

Die Namenskonvention ist verbindlich:

Unit Tests enden mit:
*Test.java

Integration Tests enden mit:
*IT.java

Beispiele:
EmployeeServiceTest.java
EmployeeRepositoryTest.java
EmployeeControllerTest.java
EmployeeServiceIT.java
EmployeeControllerIT.java

Maven Surefire führt *Test aus.

Maven Failsafe führt *IT aus.

Integration Tests dürfen nicht versehentlich als normale Unit Tests ausgeführt werden.

---

# 8. Unit Testing – alle Ebenen

## Level 1: Entity / Domain Testing

Teste Domain-Objekte ohne Spring Context.

Strategien:
- JUnit Assertions
- AssertJ
- Parameterized Tests
- @MethodSource
- @CsvSource
- @ValueSource
- @NullSource
- @EmptySource
- @Nested
- @DisplayName
- @TestFactory
- @RepeatedTest

Teste:
- Getter und Setter, sofern relevant
- Konstruktoren
- Business-Methoden
- equals/hashCode, sofern implementiert
- Validierungslogik
- Zeitberechnungen
- Grenzwerte
- Null-Werte
- Ungültige Zustände

Beispiele:
- Arbeitszeit 08:00 bis 17:00 mit 60 Minuten Pause = 8 Stunden.
- Endzeit vor Startzeit.
- Urlaub vom Freitag bis Montag.
- Jahreswechsel.
- Schaltjahr.
- Urlaub über Feiertage.

Keine sinnlosen Tests, die ausschließlich triviale Getter und Setter überprüfen.

## Level 2: Repository / JPA Testing

Verwende @DataJpaTest.

Testcontainers mit PostgreSQL für realistische Datenbanktests.

Teste:
- CRUD
- Derived Query Methods
- JPQL
- Native Queries, falls vorhanden
- @OneToMany
- @ManyToOne
- @OneToOne
- @ManyToMany, falls fachlich notwendig
- Cascade Types
- Fetch Types
- Lazy Loading
- Entity Lifecycle
- Unique Constraints
- Foreign Keys
- Indexe
- Pagination
- Sorting
- Transaction Rollback
- Optimistic Locking
- Pessimistic Locking, sofern benötigt

Besondere Tests:
- Employee mit Department speichern.
- Employee löschen und Beziehungen prüfen.
- Doppelte Personalnummer verhindern.
- Urlaubsüberschneidungen über Repository-Abfragen finden.
- Zeiterfassung für einen Zeitraum laden.
- Kalenderdaten effizient abrufen.

Teste gegen PostgreSQL statt ausschließlich H2, wenn PostgreSQL die produktive Datenbank ist.

## Level 3: Service Unit Testing

Hier liegt der Schwerpunkt der Business-Logik.

Verwende:
- JUnit Jupiter
- Mockito
- @Mock
- @InjectMocks
- ArgumentCaptor
- Mockito.verify
- Mockito.inOrder
- doThrow
- doAnswer
- thenReturn
- thenThrow
- assertThrows
- assertAll
- AssertJ
- Parameterized Tests

Keinen Spring Context laden.

Teste:
- Erfolgreiche Verarbeitung
- Ungültige Eingaben
- Fehlende Entities
- Business Exceptions
- Repository-Fehler
- Doppelte Einträge
- Mehrere Abhängigkeiten
- Aufrufreihenfolge
- Interaktionen zwischen Services
- Fehlerbehandlung
- Transaktionsrelevante Business-Entscheidungen

Besonders wichtig:

Erstelle komplexe Testfälle mit mehreren Abhängigkeiten.

Beispiel:

EmployeeDailyProcessingService

Abhängigkeiten:
- EmployeeRepository
- HolidayApiClient
- LeaveApiClient
- WorkingTimeApiClient
- DepartmentApiClient
- TimeTrackingRepository
- CalendarService

Ein einzelner Service-Aufruf verarbeitet alle vier externen API-Ergebnisse.

Teste:
1. Alle vier APIs erfolgreich.
2. Feiertags-API liefert Feiertag.
3. Mitarbeiter ist im Urlaub.
4. Arbeitszeit ist bereits vorhanden.
5. Department-API liefert 404.
6. Eine API liefert 500.
7. Zwei APIs liefern Fehler.
8. Externe API liefert null bzw. ungültige Daten.
9. Repository schlägt beim Speichern fehl.
10. Business-Verarbeitung wird vorzeitig abgebrochen.

Verwende ArgumentCaptor, um zu überprüfen, welche Daten tatsächlich gespeichert werden.

Verwende InOrder, wenn die Reihenfolge fachlich relevant ist.

Verwende verifyNoInteractions oder verifyNoMoreInteractions nur dann, wenn diese Aussage tatsächlich Teil des erwarteten Verhaltens ist.

Teste nicht die interne Implementierung, sondern das beobachtbare Verhalten.

## Level 4: Controller Unit Testing

Verwende @WebMvcTest.

Teste:
- HTTP GET
- HTTP POST
- HTTP PUT
- HTTP PATCH
- HTTP DELETE
- HTTP Status Codes
- Request Body
- Response Body
- JSON Serialization
- JSON Deserialization
- Bean Validation
- @Valid
- @PathVariable
- @RequestParam
- @RequestHeader
- Fehlerantworten
- ExceptionHandler
- GlobalExceptionHandler
- Content-Type
- Accept Header
- Pagination
- Sorting

Mocke Service-Abhängigkeiten mit @MockitoBean.

Teste beispielsweise:
- Mitarbeiter erfolgreich anlegen: 201.
- Mitarbeiter nicht gefunden: 404.
- Ungültiger Request: 400.
- Doppelte E-Mail: 409.
- Nicht autorisierter Zugriff: 401/403, sofern Security implementiert ist.

Verwende MockMvc und JSONPath.

---

# 9. Integration Testing

Integration Tests prüfen das Zusammenspiel mehrerer Komponenten.

Sie müssen reale interne Komponenten verwenden und dürfen nicht alles mocken.

## Level 5: Service Integration Testing

Verwende @SpringBootTest.

Integriere:
- echten Service
- echte Repositorys
- echte PostgreSQL-Datenbank über Testcontainers
- echte Transaktionsverwaltung
- echte Mapper
- echte Validierung
- gemockte externe HTTP-Endpunkte über WireMock

Teste komplette Business-Prozesse.

Beispiel:

1. Employee wird in der Datenbank angelegt.
2. Service wird aufgerufen.
3. Vier externe API-Endpunkte werden über WireMock angesprochen.
4. Antworten werden verarbeitet.
5. Business-Regeln werden ausgeführt.
6. Daten werden gespeichert.
7. Ergebnis wird erneut aus der Datenbank gelesen.
8. Ergebnis wird vollständig validiert.

Teste zusätzlich:
- Rollback bei Fehlern.
- Transaktionsgrenzen.
- Teilweise fehlgeschlagene externe Aufrufe.
- Wiederholungsversuche, falls implementiert.
- Timeouts.
- Idempotenz.
- Nebenläufigkeit.
- Konsistenz der Daten.

Mocke keine internen Services, die Teil des zu prüfenden Prozesses sind.

## Level 6: Controller Integration Testing

Verwende @SpringBootTest und @AutoConfigureMockMvc.

Nutze:
- echten Spring Context
- echte Controller
- echte Services
- echte Repositories
- Testcontainers PostgreSQL
- WireMock für externe APIs

Teste vollständige HTTP-Prozesse:

POST /api/employees
GET /api/employees/{id}
POST /api/time-records
POST /api/leave-requests
PUT /api/leave-requests/{id}/approve
GET /api/calendar/{employeeId}?from=...&to=...

Überprüfe:
- HTTP Response
- JSON Body
- Datenbankzustand
- Validierung
- Fehlerbehandlung
- Transaktionen
- Beziehungen
- Kalenderdaten

Externe APIs dürfen niemals echte Endpunkte aufrufen.

---

# 10. JUnit Jupiter – Advanced Testing

Verwende unterschiedliche JUnit-Funktionen gezielt und nicht nur dekorativ.

Erstelle praktische Beispiele für:

### Test Lifecycle
- @BeforeEach
- @AfterEach
- @BeforeAll
- @AfterAll
- @TestInstance

### Testorganisation
- @Nested
- @DisplayName
- @Tag
- @Disabled, nur mit begründetem Grund

### Parameterized Tests
- @ParameterizedTest
- @ValueSource
- @CsvSource
- @CsvFileSource
- @MethodSource
- @EnumSource
- @NullSource
- @EmptySource
- @NullAndEmptySource
- @ArgumentsSource

### Fortgeschrittene Strategien
- @RepeatedTest
- @TestFactory
- DynamicTest
- @TestTemplate
- @TestReporter
- @TempDir
- @Timeout
- @ExtendWith
- Custom Extensions
- TestExecutionExceptionHandler
- TestWatcher

### Assertions
- assertEquals
- assertNotNull
- assertNull
- assertThrows
- assertAll
- assertTimeout
- assertDoesNotThrow
- AssertJ Assertions

Jede Funktion muss anhand eines passenden realistischen Business-Testfalls demonstriert werden.

Keine Funktion künstlich einsetzen, wenn sie keinen Mehrwert bietet.

---

# 11. Test Design Patterns und Best Practices

Wende folgende Prinzipien aktiv an:

### AAA Pattern
Arrange:
Testdaten und Mocks vorbereiten.

Act:
Methode ausführen.

Assert:
Ergebnis und Interaktionen überprüfen.

### FIRST Principles

- Fast
- Independent
- Repeatable
- Self-validating
- Timely

### Weitere Testprinzipien

- Given-When-Then
- One Assertion Concept pro Testfall
- Test Data Builder
- Object Mother
- Test Fixtures
- Parameterized Testing
- Boundary Value Analysis
- Equivalence Partitioning
- Decision Table Testing
- State Transition Testing
- Property-Based Testing, wenn sinnvoll
- Contract Testing
- Mutation Testing mit PIT
- Test Pyramid
- Outside-In Testing
- Inside-Out Testing
- TDD: Red-Green-Refactor

Erkläre, welche Patterns zusammenpassen und welche nicht blind kombiniert werden sollten.

Vermeide:
- Fragile Tests
- Over-Mocking
- Tests mit zu vielen Verantwortlichkeiten
- Doppelte Testlogik
- Hardcodierte, unübersichtliche Testdaten
- Sleeps und Thread.sleep()
- Abhängigkeit von Testreihenfolgen
- Gemeinsamen veränderlichen Zustand
- Zufällige Testdaten ohne kontrollierten Seed

---

# 12. Testdaten und Wiederverwendbarkeit

Erstelle zentrale Testdaten-Hilfsklassen.

Beispiele:
- EmployeeTestBuilder
- TimeRecordTestBuilder
- LeaveRequestTestBuilder
- TestDataFactory

Verwende Builder, wenn Entities viele Attribute besitzen.

Jeder Test muss trotzdem nachvollziehbar zeigen, welche Daten für seinen konkreten Fall wichtig sind.

Vermeide überladene Base-Testklassen.

Nutze Komposition statt unnötiger Vererbung.

---

# 13. Maven Test-Konfiguration

Konfiguriere:

### Surefire
Führt Unit Tests aus:
*Test.java

### Failsafe
Führt Integration Tests aus:
*IT.java

Erstelle folgende Maven-Befehle:

mvn test

Nur Unit Tests.

mvn verify

Unit Tests und Integration Tests.

mvn -Dtest=EmployeeServiceTest test

Einen bestimmten Unit Test ausführen.

mvn -Dit.test=EmployeeServiceIT verify

Einen bestimmten Integration Test ausführen.

Konfiguriere Testcontainers und Docker korrekt.

Integration Tests müssen reproduzierbar sein.

---

# 14. Swagger / OpenAPI

Alle fachlichen REST-Endpunkte müssen über Swagger UI ausprobierbar sein.

Dokumentiere:
- Endpunkte
- HTTP Methoden
- Request DTOs
- Response DTOs
- Pflichtfelder
- Validierungsfehler
- HTTP Status Codes
- Beispiel-Requests
- Fehlerantworten

Swagger UI soll folgende Funktionen ermöglichen:

1. Employee anlegen.
2. Employee suchen und aktualisieren.
3. Arbeitszeit für einen bestimmten Tag erfassen.
4. Arbeitszeit für einen Zeitraum abrufen.
5. Urlaub beantragen.
6. Urlaub genehmigen und ablehnen.
7. Kalenderübersicht abrufen.
8. Batch-Verarbeitung starten und Status abrufen.

Verwende DTOs statt JPA Entities direkt als API-Verträge.

---

# 15. Qualitätsanforderungen

Halte dich konsequent an:

- SOLID
- DRY
- Clean Code
- Separation of Concerns
- Dependency Injection
- Single Responsibility Principle
- Fail Fast
- Defensive Programming, wo fachlich sinnvoll
- Immutability, wo sinnvoll
- Kleine, verständliche Methoden
- Aussagekräftige Namen
- Keine unnötigen Abstraktionen
- Keine Business-Logik im Controller
- Keine Datenbankzugriffe im Controller
- Keine statischen Service-Abhängigkeiten
- Keine unnötigen Singleton-Hilfsklassen

Nutze Constructor Injection.

Verwende geeignete Exceptions und einen zentralen GlobalExceptionHandler.

Berücksichtige N+1-Probleme, Transaktionen und Datenbank-Constraints.

---

# 16. Arbeitsweise: Schritt für Schritt lernen

Arbeite in folgenden Phasen:

PHASE 1:
Projektanalyse und Architektur.

PHASE 2:
Domain Model und Entities vervollständigen.

PHASE 3:
Repositorys und JPA-Tests.

PHASE 4:
Service-Implementierung und Mockito Unit Tests.

PHASE 5:
Controller und MockMvc Unit Tests.

PHASE 6:
Externe API-Integration mit WireMock.

PHASE 7:
Service Integration Tests mit Testcontainers.

PHASE 8:
Controller Integration Tests mit MockMvc und Testcontainers.

PHASE 9:
Swagger/OpenAPI vervollständigen.

PHASE 10:
Advanced JUnit Jupiter, Mutation Testing und Testoptimierung.

PHASE 11:
Code Review auf Staff-Engineer-Niveau.

Für jede Phase:

1. Analysiere den aktuellen Stand.
2. Erkläre das Ziel.
3. Implementiere die benötigten Klassen.
4. Erstelle die zugehörigen Tests.
5. Erkläre die verwendete Teststrategie.
6. Führe die Tests aus.
7. Behebe Fehler.
8. Prüfe Clean Code und Architektur.
9. Erstelle eine kurze Zusammenfassung.
10. Warte auf meine Freigabe für die nächste größere Phase.

Erstelle nicht sofort das gesamte Projekt in einem einzigen Schritt.

---

# 17. Definition of Done

Das Projekt ist erst fertig, wenn:

- Alle wesentlichen Business-Funktionen implementiert sind.
- Alle wichtigen Domain-Regeln getestet sind.
- JPA-Tests mit PostgreSQL funktionieren.
- Service Unit Tests vollständig sind.
- Controller Unit Tests vollständig sind.
- Service Integration Tests funktionieren.
- Controller Integration Tests funktionieren.
- Alle vier externen APIs ausschließlich gemockt werden.
- Fehlerfälle und Grenzfälle getestet werden.
- Surefire und Failsafe korrekt getrennt sind.
- Swagger alle relevanten Funktionen dokumentiert.
- Keine Tests von ihrer Ausführungsreihenfolge abhängen.
- mvn verify erfolgreich durchläuft.
- Keine deprecated APIs ohne begründete Ausnahme verwendet werden.

Mein langfristiges Ziel ist nicht nur ein funktionierendes Projekt.

Ich möchte durch dieses Projekt lernen, wie ein Staff Software Engineer Teststrategien auswählt, Testarchitekturen gestaltet, Risiken erkennt und komplexe Business-Prozesse zuverlässig absichert.