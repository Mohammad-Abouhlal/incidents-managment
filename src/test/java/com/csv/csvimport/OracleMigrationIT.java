package com.csv.csvimport;

import java.util.Locale;
import liquibase.integration.spring.SpringLiquibase;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Run explicitly with -Dtest=OracleMigrationIT; never against a production schema. */
class OracleMigrationIT {

    @Test
    void appliesRealOracleMigrationsAndCanRunAgain() throws Exception {
        String url = required("ORACLE_TEST_URL");
        String user = required("ORACLE_TEST_USER");
        String password = required("ORACLE_TEST_PASSWORD");
        assertTrue(url.matches("jdbc:oracle:thin:@//(localhost|127\\.0\\.0\\.1):[0-9]+/XEPDB1"),
                "Nur die lokale Oracle-XE-Test-PDB XEPDB1 ist erlaubt");
        assertTrue(user.toUpperCase(Locale.ROOT).endsWith("_TEST"),
                "Nur ein isolierter Oracle-Benutzer mit Endung _TEST ist erlaubt");

        DriverManagerDataSource dataSource = new DriverManagerDataSource(url, user, password);
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        assertEquals("XEPDB1", jdbc.queryForObject("select sys_context('USERENV', 'CON_NAME') from dual", String.class));

        SpringLiquibase liquibase = new SpringLiquibase();
        liquibase.setDataSource(dataSource);
        liquibase.setChangeLog("classpath:db/changelog/db.changelog-master.yaml");
        liquibase.afterPropertiesSet();
        // A second update must not re-execute any DDL.
        liquibase.afterPropertiesSet();

        Integer tableCount = jdbc.queryForObject("select count(*) from user_tables where table_name in "
                + "('EMPLOYEE', 'BATCH_EXECUTION', 'BATCH_EXECUTION_ITEM', "
                + "'BATCH_JOB_INSTANCE', 'BATCH_JOB_EXECUTION', 'BATCH_JOB_EXECUTION_PARAMS', "
                + "'BATCH_STEP_EXECUTION', 'BATCH_STEP_EXECUTION_CONTEXT', 'BATCH_JOB_EXECUTION_CONTEXT')",
                Integer.class);
        assertNotNull(tableCount);
        assertEquals(9, tableCount);
        assertEquals(2, jdbc.queryForObject("select count(*) from databasechangelog", Integer.class));
    }

    private static String required(String name) {
        String value = System.getenv(name);
        assertNotNull(value, name + " muss für den Oracle-Migrationstest gesetzt sein");
        assertTrue(!value.isBlank(), name + " darf nicht leer sein");
        return value;
    }
}
