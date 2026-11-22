# Oracle XE und Liquibase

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

4. Für den Anwendungsstart entsprechend `DB_URL`, `DB_USER` und `DB_PASSWORD`
   setzen; `DB_URL` ist optional, solange Oracle XE auf localhost:1521/XEPDB1 läuft.

`mvnw.cmd test` führt weiterhin die H2-Tests und zusätzlich einen Offline-Test
aus, der das Oracle-Changelog lädt und Oracle-SQL generiert. **Nur**
`OracleMigrationIT` lässt Oracle die DDL wirklich ausführen und kann Oracle-
Syntaxfehler zuverlässig finden.
