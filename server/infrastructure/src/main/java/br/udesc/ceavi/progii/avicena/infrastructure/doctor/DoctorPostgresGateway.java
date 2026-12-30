package br.udesc.ceavi.progii.avicena.infrastructure.doctor;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.DOCTORS;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.SPECIALTIES;

import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.infrastructure.person.People;
import br.udesc.ceavi.progii.avicena.infrastructure.person.PeoplePostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.person.RoleTable;
import java.util.Map;
import org.jooq.DSLContext;

public final class DoctorPostgresGateway {

    private DoctorPostgresGateway() {}

    public static PeopleGateway<Doctor, DoctorID> using(DSLContext dsl) {
        return new PeoplePostgresGateway<>(
                dsl,
                new RoleTable<>(
                        Doctor.class,
                        DOCTORS,
                        DOCTORS.EXTERNAL_ID,
                        DOCTORS.PERSON_ID,
                        DOCTORS.UPDATED_AT,
                        (tx, doctor) -> Map.of(
                                DOCTORS.CRM, doctor.crm(), DOCTORS.SPECIALTY_ID, specialtyId(tx, doctor.specialty())),
                        row -> new Doctor(
                                new DoctorID(row.get(DOCTORS.EXTERNAL_ID)),
                                People.person(row),
                                row.get(DOCTORS.CRM),
                                row.get(SPECIALTIES.NAME)),
                        select -> select.leftJoin(SPECIALTIES).on(SPECIALTIES.ID.eq(DOCTORS.SPECIALTY_ID)),
                        Map.of("doctors_crm_key", new Error("crm", "is already registered"))));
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
