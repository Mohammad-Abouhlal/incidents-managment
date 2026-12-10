ALTER TABLE employee ADD language VARCHAR2(100 CHAR) DEFAULT '333, Deutsch';

UPDATE employee
SET language = CASE MOD(id, 3)
    WHEN 0 THEN '111, Arabisch'
    WHEN 1 THEN '222, Englisch'
    ELSE '333, Deutsch'
END
WHERE language IS NULL;

ALTER TABLE employee MODIFY language NOT NULL;

ALTER TABLE employee ADD CONSTRAINT chk_employee_language CHECK (
    language IN ('111, Arabisch', '222, Englisch', '333, Deutsch')
);

