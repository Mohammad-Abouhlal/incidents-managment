# PHASE 13 – Employee Hierarchy, Vacation Management, Sick Leave & German Public Holidays

## 1. Ziel

Erweitere das bestehende Employee Management System um eine vollständige Personal- und Abwesenheitsverwaltung.

Technologie:
- Java 25
- Spring Boot 4.1
- Spring Security
- Spring Data JPA
- PostgreSQL
- JUnit Jupiter
- Mockito
- Testcontainers
- WireMock
- Swagger/OpenAPI

Die Implementierung muss Clean Code, SOLID, DRY und Dependency Injection konsequent berücksichtigen.

## 2. Employee Hierarchy

Jeder Mitarbeiter hat einen direkten Vorgesetzten.

Implementiere eine Self-Referencing Relationship:

Employee:
- manager
- directReports

Anforderungen:
- Ein Mitarbeiter kann maximal einen direkten Vorgesetzten besitzen.
- Ein Vorgesetzter kann mehrere Mitarbeiter betreuen.
- Keine Selbstzuweisung.
- Keine zyklischen Hierarchien.
- Ein Manager darf nur Anträge seiner zugewiesenen Mitarbeiter bearbeiten.
- HR und ADMIN erhalten zusätzliche, explizit definierte Berechtigungen.
- Vorgesetztenwechsel muss historisch nachvollziehbar sein.

Implementiere geeignete Tests für:
- Mitarbeiter ohne Vorgesetzten.
- Mitarbeiter mit Vorgesetzten.
- Mehrere Mitarbeiter unter einem Vorgesetzten.
- Selbstzuweisung.
- Zyklische Hierarchie.
- Managerwechsel.
- Zugriff eines Managers auf fremde Mitarbeiter.

## 3. Vacation Policy

Implementiere eine zentrale, konfigurierbare Urlaubsregelung.

Standard:
30 Urlaubstage pro Jahr.

Dieser Wert darf niemals fest im Code verankert sein.

Erstelle:

VacationPolicy:
- ID
- Name
- DefaultAnnualDays
- ValidFrom
- ValidUntil
- Active

EmployeeVacationBalance:
- ID
- Employee
- VacationYear
- AnnualEntitlement
- CarriedOverDays
- UsedDays
- ReservedDays

Anforderungen:
- Default-Anspruch 30 Tage.
- HR darf den Standard konfigurieren.
- Individuelle Vereinbarungen dürfen vom Standard abweichen.
- Anspruch muss pro Mitarbeiter und Urlaubsjahr gespeichert werden.
- Änderungen dürfen vergangene Ansprüche nicht rückwirkend überschreiben.
- Übertrag aus Vorjahr unterstützen.
- Teilzeit und abweichende Arbeitstage berücksichtigen.
- Resturlaub berechnen.
- Parallele Urlaubsanträge transaktionssicher behandeln.

Berechnung:

AvailableDays =
AnnualEntitlement
+ CarriedOverDays
- UsedDays
- ReservedDays

PENDING reserviert Urlaubstage.

APPROVED verbucht Urlaubstage.

REJECTED gibt reservierte Tage frei.

CANCELLED gibt reservierte oder nach den geltenden Regeln zurückgebuchte Tage frei.

Erstelle eine geeignete VacationBalanceService-Komponente.

## 4. Leave Approval Workflow

Status:

WAITING_FOR_APPROVAL
APPROVED
REJECTED
CANCELLED

Ablauf:

1. Mitarbeiter beantragt Urlaub.
2. System ermittelt den direkten Vorgesetzten.
3. System prüft Urlaubsanspruch.
4. System prüft Feiertage.
5. System prüft Wochenenden und Arbeitszeitmodell.
6. System prüft Überschneidungen.
7. Antrag wird WAITING_FOR_APPROVAL.
8. Vorgesetzter erhält eine Benachrichtigung.
9. Vorgesetzter genehmigt oder lehnt ab.
10. System aktualisiert Urlaubsanspruch.
11. Mitarbeiter sieht den aktuellen Status im Kalender.

Der Genehmiger muss beim Antrag historisch festgehalten werden.

Erstelle LeaveApprovalHistory.

Attribute:
- LeaveRequest
- RequestedBy
- Approver
- PreviousStatus
- NewStatus
- DecisionComment
- ChangedAt

Verhindere:
- Selbstgenehmigung, sofern nicht ausdrücklich autorisiert.
- Genehmigung durch unzuständige Manager.
- Doppelte Genehmigung.
- Genehmigung bereits abgelehnter Anträge.
- Genehmigung bei unzureichendem Urlaubsanspruch.

Die Zustandsübergänge müssen zentral und nachvollziehbar implementiert werden.

## 5. Sick Leave

Krankheit ist ein eigener fachlicher Prozess.

Erstelle SickLeave:

- ID
- Employee
- StartDate
- EndDate
- ReportedAt
- Status
- CertificateRequired

Status:
- REPORTED
- CONFIRMED
- CANCELLED

Regeln:
- Mitarbeiter kann Krankheit melden.
- Vorgesetzter wird informiert.
- HR kann die Meldung verwalten.
- Krankheitstage werden nicht vom Urlaubskonto abgezogen.
- Krankheit erscheint im Kalender.
- Keine doppelte Buchung mit genehmigtem Urlaub.
- Überschneidungen müssen fachlich behandelt werden.
- Medizinische Diagnosen dürfen nicht gespeichert werden.
- Keine Genehmigung durch den Chef wie bei regulärem Urlaub erforderlich.

Die Regeln zu Nachweisen und Fristen müssen konfigurierbar sein und dürfen nicht mit einer erfundenen gesetzlichen Pauschalregel implementiert werden.

## 6. German Public Holiday Management

Implementiere eine automatische Feiertagsberechnung für alle 16 deutschen Bundesländer.

Bundesländer:
- Baden-Württemberg
- Bayern
- Berlin
- Brandenburg
- Bremen
- Hamburg
- Hessen
- Mecklenburg-Vorpommern
- Niedersachsen
- Nordrhein-Westfalen
- Rheinland-Pfalz
- Saarland
- Sachsen
- Sachsen-Anhalt
- Schleswig-Holstein
- Thüringen

Berücksichtige regionale Feiertage.

Insbesondere:
- Mariä Himmelfahrt in Bayern und Saarland gemäß regionaler Geltung.
- Augsburger Friedensfest.
- Fronleichnam.
- Reformationstag.
- Weitere regional geltende Feiertage.

Das Bundesland muss anhand des Arbeitsortes des Mitarbeiters bestimmt werden.

Erstelle:

WorkLocation:
- ID
- Name
- Street
- PostalCode
- City
- FederalState
- MunicipalityCode
- Active

Erstelle:

Holiday:
- ID
- Date
- Name
- FederalState
- MunicipalityCode
- HolidayType

Erstelle:

HolidayCalendarService.

Die Feiertagslogik darf nicht über verstreute IF-Abfragen implementiert werden.

Verwende eine zentrale und austauschbare Berechnungsstrategie.

Nutze einen geeigneten Feiertagsdatenanbieter oder einen gepflegten lokalen Feiertagsdatenbestand.

Keine externen echten HTTP-Aufrufe innerhalb von Unit Tests.

Externe Anbieter über Interfaces abstrahieren und mit WireMock testen.

Feiertagsdaten müssen für die benötigten Jahre verfügbar und lokal cachebar sein.

## 7. Vacation Day Calculation

Erstelle VacationDayCalculator.

Berücksichtige:
- Bundesland.
- Gemeinde bei regionalen Feiertagen.
- Samstag und Sonntag.
- Gesetzliche Feiertage.
- Individuelles Arbeitszeitmodell.
- Teilzeit.
- Individuelle Arbeitstage.
- Schichtmodelle, sofern implementiert.

Ein Feiertag oder arbeitsfreier Tag darf nicht als Urlaubstag abgezogen werden, wenn er nach dem individuellen Arbeitszeitmodell kein regulärer Arbeitstag ist.

Beispiel:
Urlaub Montag bis Freitag, wobei Donnerstag ein gesetzlicher Feiertag ist.

Ergebnis: Vier Urlaubstage statt fünf.

Berücksichtige Jahreswechsel und Schaltjahre.

## 8. Kalender

Erweitere CalendarService.

Der Kalender kombiniert:
- Arbeitszeiten
- Genehmigten Urlaub
- Ausstehende Urlaubsanträge
- Krankmeldungen
- Feiertage
- Wochenenden

Implementiere:
- Tagesansicht
- Wochenansicht
- Monatsansicht
- Jahresübersicht

Mitarbeiter dürfen ihre eigenen Informationen sehen.

Manager dürfen Informationen ihrer zugeordneten Mitarbeiter sehen, soweit ihre Berechtigung dies erlaubt.

HR und ADMIN erhalten die vorgesehenen erweiterten Ansichten.

Schütze sensible Daten.

## 9. REST API und Swagger

Erstelle folgende Endpunkte:

POST /api/leave-requests

GET /api/leave-requests/my

GET /api/leave-requests/pending-approval

GET /api/leave-requests/{id}

PUT /api/leave-requests/{id}/approve

PUT /api/leave-requests/{id}/reject

PUT /api/leave-requests/{id}/cancel

GET /api/vacation-balances/my

GET /api/vacation-balances/{employeeId}

GET /api/calendar/my

GET /api/calendar/{employeeId}

POST /api/sick-leaves

GET /api/sick-leaves/my

GET /api/holidays

GET /api/holidays/{year}

GET /api/work-locations

GET /api/manager/my-employees

GET /api/manager/pending-approvals

POST /api/admin/vacation-policies

PUT /api/admin/vacation-policies/{id}

POST /api/admin/employees/{employeeId}/vacation-balance

Alle Endpunkte müssen mit Spring Security geschützt werden.

Swagger muss die Bearer Authentication unterstützen.

## 10. Testing – verpflichtende Szenarien

### Unit Tests

EmployeeTest:
- Manager-Zuweisung.
- Selbstzuweisung.
- Statusänderung.

VacationDayCalculatorTest:
- Regulärer Arbeitstag.
- Wochenende.
- Feiertag Bayern.
- Feiertag Sachsen.
- Augsburg-spezifischer Feiertag.
- Feiertag in mehreren Bundesländern.
- Jahreswechsel.
- Schaltjahr.
- Teilzeit.
- Individuelles Arbeitszeitmodell.

VacationBalanceServiceTest:
- Standard 30 Tage.
- Individuelle 28 Tage.
- Individuelle 35 Tage.
- Urlaubsübertrag.
- Reservierung.
- Genehmigung.
- Ablehnung.
- Stornierung.
- Ungenügender Anspruch.
- Parallele Anträge.

LeaveApprovalServiceTest:
- Erfolgreiche Genehmigung.
- Ablehnung.
- Falscher Genehmiger.
- Managerwechsel.
- Selbstgenehmigung.
- Doppelte Entscheidung.
- Historisierung.

SickLeaveServiceTest:
- Krankmeldung.
- Keine Urlaubsabbuchung.
- Überschneidung mit Urlaub.
- Krankmeldung durch Mitarbeiter.
- Ungültiger Zeitraum.

### Integration Tests

LeaveApprovalIT:
- Mitarbeiter stellt Antrag.
- Antrag wird gespeichert.
- Manager meldet sich an.
- Manager sieht ausstehende Anträge.
- Manager genehmigt Antrag.
- Urlaubsanspruch wird aktualisiert.
- Kalender zeigt den genehmigten Urlaub.

VacationBalanceIT:
- 30 Tage Standardanspruch.
- Individueller Anspruch.
- Übertrag.
- Gleichzeitige Anträge.
- Transaktionssicherheit.

HolidayCalendarIT:
- Feiertagsberechnung für alle 16 Bundesländer.
- Regionale Feiertage.
- Datenbankintegration.
- Kalenderabfrage.

SecurityAuthorizationIT:
- Employee darf eigenen Urlaub beantragen.
- Employee darf fremden Urlaub nicht bearbeiten.
- Manager darf zugewiesene Mitarbeiter genehmigen.
- Manager darf fremde Mitarbeiter nicht genehmigen.
- HR erhält entsprechende Berechtigungen.
- ADMIN darf systemweite Einstellungen verwalten.

SickLeaveIT:
- Krankmeldung.
- Kalenderintegration.
- Keine Reduzierung des Urlaubsanspruchs.

## 11. Qualität und Architektur

Verwende:
- Constructor Injection.
- Kleine Services mit klarer Verantwortung.
- DTOs und Mapper.
- Zentrale Validierung.
- Transaktionsmanagement.
- Optimistic Locking für konkurrierende Änderungen.
- Datenbank-Constraints als zusätzliche Absicherung.
- Historisierung wichtiger Entscheidungen.
- Einheitliches Exception Handling.

Vermeide:
- Business-Logik im Controller.
- Hart codierte 30 Urlaubstage.
- Hart codierte Feiertagslisten in Services.
- Direkte Datenbankzugriffe aus Controllern.
- Genehmigung ohne Berechtigungsprüfung.
- Unkontrollierte parallele Urlaubsbuchungen.
- Vermischung von Urlaub und Krankheit.

## 12. Vorgehensweise

Arbeite schrittweise:

PHASE 13.1: Employee Hierarchy und WorkLocation.

PHASE 13.2: VacationPolicy und VacationBalance.

PHASE 13.3: Leave Approval Workflow.

PHASE 13.4: Sick Leave.

PHASE 13.5: Holiday Calendar für alle 16 Bundesländer.

PHASE 13.6: VacationDayCalculator.

PHASE 13.7: Calendar Integration.

PHASE 13.8: Security und Swagger.

PHASE 13.9: Unit und Integration Tests.

PHASE 13.10: Architecture und Security Review.

Nach jeder Phase:
- Implementierung erklären.
- Tests erstellen.
- Tests ausführen.
- Ergebnisse dokumentieren.
- Bestehende Funktionalität prüfen.
- Auf meine Freigabe warten.

Keine vollständige Implementierung auf einmal.