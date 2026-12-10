# Oracle XE und Liquibase

## Schema `INSURANCE` (Standard der Anwendung)

Die Anwendung verbindet sich standardmäßig als Oracle-Benutzer/Schema **`INSURANCE`**
(`jdbc:oracle:thin:@//localhost:1521/XEPDB1`). Das lokale Demo-Passwort ist
`Insurance2026!`; für andere Umgebungen `DB_PASSWORD` setzen.

Einmalig als SYSDBA anlegen:

```powershell
sqlplus / as sysdba @db-setup-insurance.sql
```

Beim Start legt Liquibase alle Tabellen, Rollen (`ADMIN`, `MANAGER`, `EMPLOYEE`), die 16 Abteilungen und – im
Kontext `demo` – 80 Demo-Benutzer an (`008-demo-users-oracle.sql`, Liste siehe `USERS.md`).
In Produktion `LIQUIBASE_CONTEXTS=prod` setzen, dann entfallen die Demo-Benutzer.

Die Anwendung verwendet Oracle XE 21c (`XEPDB1`). Das Schema wird beim Start von
Liquibase angelegt bzw. aktualisiert; Hibernate prüft es nur (`ddl-auto: validate`).
Bereits vorhandene MySQL-Daten werden **nicht** automatisch nach Oracle migriert.
Das Changelog ist für ein **leeres Oracle-Schema** vorgesehen.

## Lokale Einrichtung (Windows)

1. Oracle-Listener als Administrator starten, falls er nicht läuft:
   `sc start OracleOraDB21Home1TNSListener`. Mit `lsnrctl status` prüfen,
   ob `XEPDB1` auf Port 1521 erreichbar ist.
2. In `sqlplus / as sysdba` einen **separaten Testbenutzer** in der PDB erstellen:

   ```sql
   ALTER SESSION SET CONTAINER = XEPDB1;
   CREATE USER CSVIMPORT_TEST IDENTIFIED BY "<eigenes starkes Passwort>";
   GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO CSVIMPORT_TEST;
   ALTER USER CSVIMPORT_TEST QUOTA UNLIMITED ON USERS;
   ```

   Für die Anwendung einen **anderen** Benutzer mit denselben Rechten anlegen.
   Niemals `SYS`, `SYSTEM` oder ein produktiv genutztes Schema für den Test verwenden.

3. Im Terminal für den Migrationstest (Passwörter nicht ins Repository schreiben):

   ```cmd
   set "ORACLE_TEST_URL=jdbc:oracle:thin:@//localhost:1521/XEPDB1"
   set "ORACLE_TEST_USER=CSVIMPORT_TEST"
   set "ORACLE_TEST_PASSWORD=<Testpasswort>"
   mvnw.cmd -Dtest=OracleMigrationIT test
   ```

   Der Test lässt nur eine lokale `XEPDB1`-URL und Benutzernamen mit Endung `_TEST`
   zu. Er führt das echte Changelog zweimal aus und prüft Tabellen sowie den
   Liquibase-Migrationsstand. Er ist absichtlich nicht Teil des Standard-Testlaufs.
   Verwende dafür ein **frisches Test-Schema**, damit vorhandene Objekte nicht
   mit der Initialmigration kollidieren.

4. Für den Anwendungsstart entsprechend `DB_URL`, `DB_USER` und `DB_PASSWORD` setzen. Bewährte lokale Oracle-XE-SID-Verbindung:

   ```text
   jdbc:oracle:thin:@localhost:1521:xe
   ```

   Den JDBC-SID-Datenbanknamen nicht mit einem Schema wie `timetracking` verwechseln. Das Schema wird durch den Oracle-Benutzer bestimmt.

`mvnw.cmd test` führt weiterhin die H2-Tests und zusätzlich einen Offline-Test
aus, der das Oracle-Changelog lädt und Oracle-SQL generiert. **Nur**
`OracleMigrationIT` lässt Oracle die DDL wirklich ausführen und kann Oracle-
Syntaxfehler zuverlässig finden.

## Sichere Anwendung starten

Kein Passwort ins Repository oder in IDE-Konfigurationen schreiben. Im Projektordner ausführen:

```powershell
.\run-oracle.ps1
```

Optional Benutzer oder URL beim Start übergeben:

```powershell
.\run-oracle.ps1 -DbUser "CSVIMPORT" -DbUrl "jdbc:oracle:thin:@//localhost:1521/XEPDB1"
```

Das Skript fragt das Passwort maskiert ab, setzt `DB_URL`, `DB_USER` und `DB_PASSWORD` nur für den Kindprozess und entfernt die Variablen nach dem Beenden wieder.

## Oracle-Service und Schema unterscheiden

`timetracking` ist hier das Datenbankschema bzw. der Benutzerkontext und nicht der Oracle-Listener-Service.
Die JDBC-Verbindung verwendet daher den Oracle-Service:

```text
jdbc:oracle:thin:@//localhost:1521/XEPDB1
```

Bei einer anderen Listener-Konfiguration den tatsächlich registrierten Service verwenden. `lsnrctl status` zeigt die registrierten Services an.

## Recovery nach einem abgebrochenen Oracle-Migrationslauf

Oracle-Changesets werden bei mehreren DDL-Anweisungen nicht atomar zurückgerollt. Wenn `003-domain-and-security` teilweise ausgeführt wurde, zuerst das Recovery-Skript ausführen:

```powershell
sqlplus jpakurs@localhost:1521:xe
@src/main/resources/db/changelog/003-oracle-recovery.sql
.\run-oracle.ps1
```

Das Recovery-Skript entfernt nur Tabellen und Employee-Erweiterungen der Domain-/Security-Migration. Anschließend wird der korrigierte Liquibase-Changeset-Block sauber erneut ausgeführt.

## OpenTelemetry Server (Docker)

Der OpenTelemetry Collector und die Jaeger-Oberfläche können separat gestartet werden:

```powershell
docker compose up -d otel-collector jaeger
```

- OTLP/HTTP: `http://localhost:4318`
- OTLP/gRPC: `localhost:4317`
- Jaeger UI: `http://localhost:16686`

Der Export ist in `application.yaml` standardmäßig deaktiviert und kann per IntelliJ-Umgebungsvariable aktiviert werden:

```text
OTLP_METRICS_ENABLED=true
OTLP_METRICS_URL=http://localhost:4318/v1/metrics
OTLP_TRACING_ENABLED=true
OTLP_TRACING_ENDPOINT=http://localhost:4318/v1/traces
```

Ohne OTEL-Server werden keine Verbindungsversuche gestartet, wenn beide Werte `false` bleiben.
