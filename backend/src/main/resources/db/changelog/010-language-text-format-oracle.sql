-- Dreht fuer ALLE Sprachen das Format '<Code>, <Name>' zu '<Name>, <Code>' um.
-- Beispiele: '333, Deutsch' -> 'Deutsch, 333', '111, Arabisch' -> 'Arabisch, 111'
BEGIN
    EXECUTE IMMEDIATE 'ALTER TABLE employee DROP CONSTRAINT chk_employee_language';
EXCEPTION
    WHEN OTHERS THEN
        IF SQLCODE != -2443 THEN
            RAISE;
        END IF;
END;
/

-- Nur Werte im alten Format (Ziffern, Komma, Text) werden umgedreht.
-- Bereits umgedrehte Werte ('Deutsch, 333') passen nicht auf das Muster und bleiben unveraendert.
UPDATE employee
SET language = REGEXP_REPLACE(TRIM(language), '^([0-9]+)[[:space:]]*,[[:space:]]*(.+)$', '\2, \1')
WHERE REGEXP_LIKE(TRIM(language), '^[0-9]+[[:space:]]*,[[:space:]]*.+$')
/

ALTER TABLE employee MODIFY language VARCHAR2(100 CHAR) DEFAULT NULL NULL
/
