-- Dreht fuer ALLE Sprachen das Format '<Name>, <Code>' zurueck zu '<Code>, <Name>' um.
-- Beispiele: 'Deutsch, 333' -> '333, Deutsch', 'Arabisch, 111' -> '111, Arabisch'
-- Nur Werte im Format (Text, Komma, Ziffern) werden umgedreht; Werte im Format '333, Deutsch' bleiben unveraendert.
UPDATE employee
SET language = REGEXP_REPLACE(
        TRIM(language),
        '^([^,]+),[[:space:]]*([0-9]+)$',
        '\2, \1'
               )
WHERE REGEXP_LIKE(
              TRIM(language),
              '^[^,]+,[[:space:]]*[0-9]+$'
      )