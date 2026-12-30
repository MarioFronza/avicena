package br.udesc.ceavi.progii.avicena.infrastructure.patient;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.PATIENTS;

import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.person.People;
import br.udesc.ceavi.progii.avicena.infrastructure.person.PeoplePostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.person.RoleTable;
import java.util.Map;
import java.util.function.UnaryOperator;
import org.jooq.DSLContext;

public final class PatientPostgresGateway {

    private PatientPostgresGateway() {}

    public static PeopleGateway<Patient, PatientID> using(DSLContext dsl) {
        return new PeoplePostgresGateway<>(
                dsl,
                new RoleTable<>(
                        Patient.class,
                        PATIENTS,
                        PATIENTS.EXTERNAL_ID,
                        PATIENTS.PERSON_ID,
                        PATIENTS.UPDATED_AT,
                        (tx, patient) -> Map.of(),
                        row -> new Patient(new PatientID(row.get(PATIENTS.EXTERNAL_ID)), People.person(row)),
                        UnaryOperator.identity(),
                        Map.of()));
    }
}
