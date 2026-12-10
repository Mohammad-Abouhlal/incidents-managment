# PHASE 12 – Stateless Authentication & Authorization mit Spring Security

## 1. Deine Rolle

Du bist Senior Spring Security Architect und verantwortlich für die Implementierung einer sicheren, produktionsnahen Authentication- und Authorization-Architektur.

Technologie:
- Java 25
- Spring Boot 4.1
- Spring Security
- Spring Security Test
- JWT
- OAuth2 Resource Server, sofern für die JWT-Validierung geeignet
- PostgreSQL
- Spring Data JPA
- JUnit Jupiter
- Mockito
- Testcontainers
- MockMvc

Prüfe die API-Kompatibilität mit Spring Boot 4.1, bevor du Dependencies und Implementierungen erstellst.

## 2. Architekturentscheidung

Implementiere eine vollständig stateless Webanwendung.

Verwende:
- JWT Access Token
- Refresh Token
- Spring Security Filter Chain
- PasswordEncoder
- UserDetailsService oder eine geeignete moderne Authentication-Architektur
- Method-Level Security
- Role-Based Access Control (RBAC)
- Permission-Based Access Control

Es darf keine HTTP-Session für die Authentifizierung verwendet werden.

Konfiguriere:

SessionCreationPolicy.STATELESS

Die Security-Konfiguration muss zentral und nachvollziehbar sein.

Keine veralteten Konfigurationen mit WebSecurityConfigurerAdapter verwenden.

## 3. Employee und UserAccount trennen

Employee ist eine fachliche Person.

UserAccount ist ein technischer Benutzeraccount.

Erstelle:

### UserAccount

Attribute:
- ID
- Username
- Email
- PasswordHash
- Employee
- Enabled
- AccountNonLocked
- CredentialsNonExpired
- CreatedAt
- UpdatedAt
- LastLoginAt

Ein Employee kann optional einem UserAccount zugeordnet sein.

Verhindere doppelte Username- und E-Mail-Adressen.

Speichere niemals Passwörter im Klartext.

### Role

Beispiele:
- EMPLOYEE
- MANAGER
- HR
- ADMIN

### Permission

Beispiele:
- EMPLOYEE_READ
- EMPLOYEE_CREATE
- EMPLOYEE_UPDATE
- TIME_RECORD_READ
- TIME_RECORD_CREATE
- TIME_RECORD_UPDATE
- LEAVE_REQUEST_CREATE
- LEAVE_APPROVE
- CALENDAR_READ
- USER_MANAGEMENT

Modelliere Role und Permission mit einer geeigneten Many-to-Many-Beziehung oder einer vergleichbaren sauberen Struktur.

Vermeide fest codierte Rollenprüfungen in jeder Service-Methode.

Verwende eine zentrale Berechtigungsstrategie.

## 4. Authentication Endpoints

Implementiere folgende Endpunkte:

POST /api/auth/register

POST /api/auth/login

POST /api/auth/refresh

POST /api/auth/logout

POST /api/auth/logout-all

GET /api/auth/me

GET /api/auth/validate

Anforderungen:

### Register
- Benutzer registrieren.
- Eingaben validieren.
- E-Mail und Username auf Duplikate prüfen.
- Passwort sicher hashen.
- Standardrolle EMPLOYEE zuweisen.
- Keine selbstständige Vergabe der ADMIN-Rolle zulassen.
- Optionalen Employee-Link validieren.

### Login
- Username oder E-Mail akzeptieren.
- Passwort prüfen.
- Account-Status überprüfen.
- Access Token erstellen.
- Refresh Token erstellen.
- Letzten Login aktualisieren.
- Einheitliche Fehlermeldungen bei ungültigen Zugangsdaten verwenden.

### Refresh
- Refresh Token validieren.
- Token-Ablauf prüfen.
- Token Rotation durchführen.
- Alten Refresh Token invalidieren.
- Neuen Access Token erstellen.
- Neuen Refresh Token ausstellen.
- Reuse Detection implementieren.
- Bei erkanntem Token-Reuse die betroffene Token-Familie widerrufen.

### Logout
- Refresh Token widerrufen.
- Bereits widerrufene Tokens nicht erneut verwenden lassen.

### Logout All
- Alle Refresh Tokens eines Benutzers widerrufen.

### Me
- Aktuell angemeldeten Benutzer zurückgeben.
- Rollen und Permissions anzeigen.
- Keine Passwortinformationen zurückgeben.

## 5. Access Token

Verwende JWT mit folgenden Claims:

- sub
- iss
- aud
- iat
- exp
- jti
- authorities

Anforderungen:
- Signaturvalidierung
- Expiration Validation
- Issuer Validation
- Audience Validation
- Sichere Schlüsselverwaltung
- Keine sensiblen personenbezogenen Daten im JWT
- Rollen und Berechtigungen nur in erforderlichem Umfang übertragen

Bevorzuge asymmetrische Signaturen wie RS256 oder ES256, sofern die gewählte Implementierung diese sicher unterstützt.

Private Schlüssel dürfen nicht im Quellcode stehen.

Konfiguriere Schlüssel und Token-Laufzeiten über externe Konfiguration und sichere Secrets.

## 6. Refresh Token

Verwende kryptografisch sichere Zufallswerte mit ausreichender Entropie.

Speichere ausschließlich einen Hash des Refresh Tokens in der Datenbank.

Erstelle eine Entity RefreshToken mit:

- ID
- TokenHash
- UserAccount
- TokenFamilyId
- ExpiresAt
- CreatedAt
- RevokedAt
- ReplacedByTokenId

Anforderungen:
- Refresh Token Rotation.
- Reuse Detection.
- Token Revocation.
- Ablaufzeit.
- Logout.
- Logout All.
- Transaktionssicherheit bei Rotation.
- Schutz gegen parallele Refresh Requests.
- Keine Speicherung des Klartext-Tokens.

Definiere ein konsistentes Verhalten bei zwei gleichzeitigen Refresh Requests.

## 7. Spring Security Konfiguration

Erstelle eine zentrale SecurityConfig.

Konfiguriere:
- SecurityFilterChain
- SessionCreationPolicy.STATELESS
- JWT Authentication
- Authorization Rules
- PasswordEncoder
- AuthenticationProvider, sofern benötigt
- AuthenticationEntryPoint
- AccessDeniedHandler
- Method Security mit @EnableMethodSecurity
- CORS
- CSRF entsprechend der Token-Transportstrategie

Keine unnötigen eigenen JWT-Filter schreiben, wenn Spring Security Resource Server die Anforderungen bereits erfüllt.

Beispiele:

@PreAuthorize("hasRole('ADMIN')")

@PreAuthorize("hasAuthority('LEAVE_APPROVE')")

@PreAuthorize("hasAnyRole('HR', 'ADMIN')")

Zusätzlich müssen fachliche Zugriffsregeln implementiert werden.

Ein EMPLOYEE darf beispielsweise nur seine eigenen Arbeitszeit- und Urlaubsdaten lesen.

Ein MANAGER darf nur die Mitarbeiter seines zuständigen Departments verwalten.

Ein ADMIN darf systemweite Benutzerverwaltung durchführen.

Verlasse dich nicht ausschließlich auf die Rollenprüfung. Prüfe auch die Zugehörigkeit und den Ressourcenbesitz.

## 8. Swagger / OpenAPI

Alle Authentication-Endpunkte müssen in Swagger ausprobierbar sein.

Dokumentiere:
- Login Request
- Login Response
- Access Token
- Refresh Token
- Logout
- Benutzerprofil
- Fehlerantworten
- HTTP Status Codes

Konfiguriere HTTP Bearer Authentication für geschützte Endpunkte.

Die Swagger UI muss eine Anmeldung und anschließende Verwendung des Access Tokens ermöglichen.

Dokumentiere außerdem, wie der Refresh Token übertragen wird.

Swagger darf keine echten Zugangsdaten oder produktiven Secrets enthalten.

## 9. Security Testarchitektur

Erstelle eine eigenständige Teststruktur:

src/test/java/.../security/

├── entity/
│   ├── UserAccountTest.java
│   └── RefreshTokenTest.java
│
├── service/
│   ├── AuthenticationServiceTest.java
│   ├── JwtServiceTest.java
│   ├── RefreshTokenServiceTest.java
│   └── AuthorizationServiceTest.java
│
├── repository/
│   ├── UserAccountRepositoryTest.java
│   └── RefreshTokenRepositoryTest.java
│
├── controller/
│   └── AuthenticationControllerTest.java
│
└── integration/
├── AuthenticationIT.java
├── JwtSecurityIT.java
├── RefreshTokenIT.java
├── AuthorizationIT.java
└── SecurityAccessIT.java

Unit Tests enden mit Test.java.

Integration Tests enden mit IT.java.

## 10. Security Unit Tests

Verwende JUnit Jupiter und Mockito.

Teste mindestens:

Password:
- Korrektes Passwort.
- Falsches Passwort.
- Passwort-Hashing.
- Keine Klartextpasswörter.

Login:
- Erfolgreicher Login.
- Unbekannter Benutzer.
- Falsches Passwort.
- Deaktivierter Benutzer.
- Gesperrter Benutzer.
- Benutzer ohne Rollen.

JWT:
- Gültiges Token.
- Abgelaufenes Token.
- Manipulierte Signatur.
- Ungültiger Issuer.
- Ungültige Audience.
- Fehlende Claims.
- Ungültiger Token-Typ.

Refresh Token:
- Gültiger Refresh.
- Abgelaufener Refresh.
- Widerrufener Refresh.
- Unbekannter Refresh.
- Token Rotation.
- Reuse Detection.
- Parallele Refresh Requests.
- Bereits widerrufene Token-Familie.

Authorization:
- EMPLOYEE Zugriff auf eigene Daten.
- EMPLOYEE Zugriff auf fremde Daten.
- MANAGER Zugriff auf eigenes Department.
- MANAGER Zugriff auf fremdes Department.
- HR Zugriff.
- ADMIN Zugriff.

Verwende ArgumentCaptor, InOrder und Parameterized Tests dort, wo sie fachlich sinnvoll sind.

## 11. Security Integration Tests

Verwende:

@SpringBootTest
@AutoConfigureMockMvc

und Testcontainers mit PostgreSQL.

Teste den kompletten Ablauf:

1. Benutzer registrieren.
2. Benutzer in PostgreSQL speichern.
3. Login durchführen.
4. Access Token erhalten.
5. Geschützten API-Endpunkt mit Bearer Token aufrufen.
6. Berechtigungen prüfen.
7. Refresh Token verwenden.
8. Neuen Access Token erhalten.
9. Alten Refresh Token erneut verwenden.
10. Reuse Detection prüfen.
11. Logout durchführen.
12. Refresh nach Logout verhindern.

Teste zusätzlich:
- HTTP 401 ohne Token.
- HTTP 401 mit ungültigem Token.
- HTTP 401 mit abgelaufenem Token.
- HTTP 403 ohne ausreichende Berechtigung.
- HTTP 200 mit ausreichender Berechtigung.
- Account Deaktivierung.
- Rollenänderung.
- Refresh Token Revocation.
- Zugriff auf fremde Mitarbeiterdaten.

Verwende echte Security Filter Chains.

Verwende keine MockMvc-Tests, die die Security-Filter umgehen, wenn tatsächlich die Security-Integration geprüft werden soll.

## 12. Security Best Practices

Berücksichtige:
- OWASP Authentication Best Practices
- OWASP Authorization Best Practices
- OWASP JWT Security
- Sichere Password Hashing Algorithmen
- Brute-Force-Schutz
- Rate Limiting für Login und Refresh
- Sichere Token Rotation
- Audit Logging
- Keine Passwörter oder Tokens in Logs
- Einheitliche Fehlerantworten
- Schutz vor IDOR (Insecure Direct Object Reference)
- Sichere CORS-Konfiguration
- CSRF-Schutz bei Cookie-basierter Token-Übertragung

Vermeide:
- HTTP Session Authentication
- Klartextpasswörter
- Klartext-Refresh-Tokens in der Datenbank
- JWT Secrets im Git Repository
- Unkontrollierte ADMIN-Registrierung
- Vertrauen auf vom Client übermittelte Rollen
- Security Checks ausschließlich im Frontend

## 13. Definition of Done

Die Security-Implementierung ist abgeschlossen, wenn:

- Login funktioniert.
- JWT Access Tokens funktionieren.
- Refresh Token Rotation funktioniert.
- Logout funktioniert.
- Logout All funktioniert.
- Reuse Detection funktioniert.
- Benutzer und Mitarbeiter sauber getrennt sind.
- Rollen und Permissions funktionieren.
- Method Security funktioniert.
- Eigene Mitarbeiterdaten sind geschützt.
- Fremde Mitarbeiterdaten sind geschützt.
- Swagger funktioniert mit Authentication.
- Security Unit Tests erfolgreich sind.
- Security Integration Tests erfolgreich sind.
- PostgreSQL Testcontainers verwendet werden.
- Keine HTTP Session zur Authentifizierung benötigt wird.
- mvn verify erfolgreich durchläuft.

## 14. Vorgehensweise

Implementiere diese Erweiterung nicht auf einmal.

Arbeite in folgender Reihenfolge:

1. Security-Architektur analysieren.
2. UserAccount, Role und Permission modellieren.
3. Datenbankmigrationen erstellen.
4. Password Hashing implementieren.
5. Login und JWT Access Token implementieren.
6. SecurityFilterChain implementieren.
7. Authorization und Method Security implementieren.
8. Refresh Token implementieren.
9. Token Rotation und Reuse Detection implementieren.
10. Logout und Logout All implementieren.
11. Swagger konfigurieren.
12. Unit Tests erstellen.
13. Integration Tests erstellen.
14. Security Review durchführen.

Nach jeder Phase:
- Code überprüfen.
- Tests ausführen.
- Ergebnisse erklären.
- Sicherheitsrisiken dokumentieren.
- Auf meine Freigabe warten.

Erkläre die Security-Entscheidungen so, dass ich die Architektur auf Senior-/Staff-Engineer-Niveau nachvollziehen und später selbstständig weiterentwickeln kann.