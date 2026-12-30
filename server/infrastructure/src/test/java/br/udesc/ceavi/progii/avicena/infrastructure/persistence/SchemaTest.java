package br.udesc.ceavi.progii.avicena.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.jooq.DSLContext;
import org.jooq.exception.DataAccessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@IntegrationTest
class SchemaTest {

    private final DSLContext dsl = TestDatabase.dsl();

    @Test
    void cpfIsUniqueAcrossPeople() {
        insertPerson("52998224725");

        assertRejectedBy("people_cpf_key", () -> insertPerson("52998224725"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"patients", "doctors", "nurses", "receptionists", "appointments", "diagnoses", "users"})
    void everyAggregateTableHasAUniqueExternalId(String table) {
        List<String> constraints = dsl.fetch(
                        "SELECT conname FROM pg_constraint WHERE conrelid = ?::regclass AND contype = 'u'", table)
                .getValues(0, String.class);

        assertTrue(constraints.contains(table + "_external_id_key"), () -> constraints.toString());
    }

    @Test
    void idsDefaultToTheirSequence() {
        long id = insertPerson("52998224725");

        assertTrue(id > 0);
    }

    @Test
    void everyForeignKeyIsIndexed() {
        List<String> unindexed = dsl.fetch("""
                        SELECT c.conrelid::regclass || '.' || a.attname
                        FROM pg_constraint c
                        JOIN pg_attribute a ON a.attrelid = c.conrelid AND a.attnum = c.conkey[1]
                        WHERE c.contype = 'f' AND c.connamespace = 'public'::regnamespace
                          AND NOT EXISTS (
                              SELECT 1 FROM pg_index i
                              WHERE i.indrelid = c.conrelid AND i.indkey[0] = c.conkey[1])
                        ORDER BY 1
                        """).getValues(0, String.class);

        assertEquals(List.of(), unindexed);
    }

    @Test
    void everySequenceBelongsToATable() {
        List<String> orphans = dsl.fetch("""
                        SELECT s.sequencename FROM pg_sequences s
                        WHERE s.schemaname = 'public'
                          AND NOT EXISTS (
                              SELECT 1 FROM pg_tables t
                              WHERE t.schemaname = 'public' AND t.tablename || '_seq' = s.sequencename)
                        ORDER BY 1
                        """).getValues(0, String.class);

        assertEquals(List.of(), orphans);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "UPDATE nurses SET training_hours = -1",
                "UPDATE receptionists SET salary = -1",
                "UPDATE diagnoses SET temperature = -1"
            })
    void numbersCannotBeNegative(String update) {
        long nurse = insertPerson("52998224725");
        long receptionist = insertPerson("11144477735");
        long patient = insertPerson("39053344705");
        dsl.execute("INSERT INTO nurses (person_id, qualification, training_hours) VALUES (?, 'Tech', 10)", nurse);
        dsl.execute(
                "INSERT INTO receptionists (person_id, work_hours, salary, overtime_hours, labor_card_number)"
                        + " VALUES (?, 40, 3000, 5, '123')",
                receptionist);
        dsl.execute("INSERT INTO patients (person_id) VALUES (?)", patient);
        dsl.execute("INSERT INTO appointments (patient_id, urgency_status_id, appointment_date, appointment_time)"
                + " SELECT id, 1, DATE '2026-08-05', TIME '14:00' FROM patients");
        dsl.execute("INSERT INTO diagnoses (appointment_id, temperature) SELECT id, 37 FROM appointments");

        assertRejectedBy("_check", () -> dsl.execute(update));
    }

    private long insertPerson(String cpf) {
        return dsl.fetchSingle(
                        "INSERT INTO people (name, cpf, phone) VALUES ('Person', ?, '48999990000') RETURNING id", cpf)
                .get(0, Long.class);
    }

    private static void assertRejectedBy(String constraint, Runnable statement) {
        DataAccessException error = assertThrows(DataAccessException.class, statement::run);
        assertTrue(error.getMessage().contains(constraint), error::getMessage);
    }
}
