package br.udesc.ceavi.progii.avicena.infrastructure.persistence;

import com.zaxxer.hikari.HikariDataSource;
import java.util.List;
import java.util.Set;
import org.jooq.DSLContext;
import org.testcontainers.postgresql.PostgreSQLContainer;

public final class TestDatabase {

    private static final Set<String> SEEDED =
            Set.of("marital_statuses", "urgency_statuses", "departments", "roles", "flyway_schema_history");

    private static DSLContext dsl;

    private TestDatabase() {}

    public static synchronized DSLContext dsl() {
        if (dsl == null) {
            PostgreSQLContainer container = new PostgreSQLContainer("postgres:16-alpine");
            container.start();
            HikariDataSource dataSource =
                    Database.dataSource(container.getJdbcUrl(), container.getUsername(), container.getPassword());
            Database.migrate(dataSource);
            dsl = Database.dsl(dataSource);
        }
        return dsl;
    }

    public static void truncate() {
        List<String> tables = dsl()
                .fetch("SELECT tablename FROM pg_tables WHERE schemaname = 'public'")
                .getValues(0, String.class)
                .stream()
                .filter(table -> !SEEDED.contains(table))
                .toList();
        dsl().execute("TRUNCATE TABLE " + String.join(", ", tables) + " RESTART IDENTITY CASCADE");
    }
}
