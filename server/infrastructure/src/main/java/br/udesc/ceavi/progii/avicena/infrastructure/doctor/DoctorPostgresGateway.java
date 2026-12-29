package br.udesc.ceavi.progii.avicena.infrastructure.doctor;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.DOCTORS;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.SPECIALTIES;

import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.infrastructure.person.People;
import br.udesc.ceavi.progii.avicena.infrastructure.person.PeoplePostgresGateway;
import java.util.Map;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.SelectJoinStep;

public class DoctorPostgresGateway extends PeoplePostgresGateway<Doctor, DoctorID> implements DoctorGateway {

    private static final Map<String, Error> VIOLATIONS = Map.of(
            "people_cpf_key", new Error("cpf", "is already registered"),
            "doctors_crm_key", new Error("crm", "is already registered"));

    public DoctorPostgresGateway(DSLContext dsl) {
        super(dsl, Doctor.class, DOCTORS, DOCTORS.EXTERNAL_ID, DOCTORS.PERSON_ID, DOCTORS.UPDATED_AT);
    }

    @Override
    protected Person personOf(Doctor doctor) {
        return doctor.getPerson();
    }

    @Override
    protected Map<Field<?>, Object> columnsOf(DSLContext tx, Doctor doctor) {
        return Map.of(DOCTORS.CRM, doctor.getCrm(), DOCTORS.SPECIALTY_ID, specialtyId(tx, doctor.getSpecialty()));
    }

    @Override
    protected Map<String, Error> violations() {
        return VIOLATIONS;
    }

    @Override
    protected SelectJoinStep<Record> select() {
        return super.select().leftJoin(SPECIALTIES).on(SPECIALTIES.ID.eq(DOCTORS.SPECIALTY_ID));
    }

    @Override
    protected Doctor toAggregate(Record row) {
        return Doctor.with(
                new DoctorID(row.get(DOCTORS.EXTERNAL_ID)),
                People.person(row),
                row.get(DOCTORS.CRM),
                row.get(SPECIALTIES.NAME));
    }

    private static long specialtyId(DSLContext tx, String name) {
        tx.insertInto(SPECIALTIES)
                .set(SPECIALTIES.NAME, name)
                .onConflict(SPECIALTIES.NAME)
                .doNothing()
                .execute();
        return tx.select(SPECIALTIES.ID)
                .from(SPECIALTIES)
                .where(SPECIALTIES.NAME.eq(name))
                .fetchSingle(SPECIALTIES.ID);
    }
}
