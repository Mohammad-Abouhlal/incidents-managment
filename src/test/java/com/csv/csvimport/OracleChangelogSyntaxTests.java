package com.csv.csvimport;

import java.io.StringWriter;
import java.util.UUID;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.OfflineConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class OracleChangelogSyntaxTests {

    @Test
    void changelogLoadsAndGeneratesOracleSqlWithoutConnectingToAnyDatabase() throws Exception {
        try (ClassLoaderResourceAccessor resources = new ClassLoaderResourceAccessor();
                OfflineConnection connection = new OfflineConnection(
                        "offline:oracle?changeLogFile=target/oracle-offline-" + UUID.randomUUID() + ".csv", resources)) {
            Database database = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(connection);
            try (Liquibase liquibase = new Liquibase("db/changelog/db.changelog-master.yaml", resources, database)) {
                liquibase.validate();
                StringWriter sql = new StringWriter();
                liquibase.update(new Contexts(), new LabelExpression(), sql);
                assertTrue(sql.toString().contains("CREATE TABLE employee"));
                assertTrue(sql.toString().contains("CREATE TABLE BATCH_JOB_INSTANCE"));
            }
        }
    }
}
