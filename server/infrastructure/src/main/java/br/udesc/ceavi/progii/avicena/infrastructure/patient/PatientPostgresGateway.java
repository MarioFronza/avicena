package br.udesc.ceavi.progii.avicena.infrastructure.patient;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.PATIENTS;

import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.infrastructure.person.People;
import br.udesc.ceavi.progii.avicena.infrastructure.person.PeoplePostgresGateway;
import java.util.Map;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;

public class PatientPostgresGateway extends PeoplePostgresGateway<Patient, PatientID> implements PatientGateway {

    public PatientPostgresGateway(DSLContext dsl) {
        super(dsl, Patient.class, PATIENTS, PATIENTS.EXTERNAL_ID, PATIENTS.PERSON_ID, PATIENTS.UPDATED_AT);
    }

    @Override
    protected Person personOf(Patient patient) {
        return patient.getPerson();
    }

    @Override
    protected Map<Field<?>, Object> columnsOf(DSLContext tx, Patient patient) {
        return Map.of();
    }

    @Override
    protected Patient toAggregate(Record row) {
        return Patient.with(new PatientID(row.get(PATIENTS.EXTERNAL_ID)), People.person(row));
    }
}
