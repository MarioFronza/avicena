package br.udesc.ceavi.progii.avicena.infrastructure.appointment;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.APPOINTMENTS;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.DOCTORS;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.NURSES;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.PATIENTS;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.URGENCY_STATUSES;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.appointment.UrgencyStatus;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.SelectOnConditionStep;
import org.jooq.Table;
import org.jooq.TableField;
import org.jooq.impl.DSL;

public class AppointmentPostgresGateway implements AppointmentGateway {

    private final DSLContext dsl;

    public AppointmentPostgresGateway(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public Appointment create(Appointment appointment) {
        Schedule schedule = appointment.getSchedule();
        dsl.insertInto(APPOINTMENTS)
                .set(APPOINTMENTS.EXTERNAL_ID, appointment.getId().value())
                .set(APPOINTMENTS.APPOINTMENT_DATE, schedule.scheduledAt().toLocalDate())
                .set(APPOINTMENTS.APPOINTMENT_TIME, schedule.scheduledAt().toLocalTime())
                .set(APPOINTMENTS.PATIENT_ID, key(PATIENTS, PATIENTS.ID, PATIENTS.EXTERNAL_ID, schedule.patientId()))
                .set(APPOINTMENTS.DOCTOR_ID, key(DOCTORS, DOCTORS.ID, DOCTORS.EXTERNAL_ID, schedule.doctorId()))
                .set(APPOINTMENTS.NURSE_ID, key(NURSES, NURSES.ID, NURSES.EXTERNAL_ID, schedule.nurseId()))
                .set(APPOINTMENTS.URGENCY_STATUS_ID, urgencyId(schedule.urgency()))
                .set(APPOINTMENTS.SYMPTOMS, schedule.symptoms())
                .execute();
        return appointment;
    }

    @Override
    public Appointment update(Appointment appointment) {
        Schedule schedule = appointment.getSchedule();
        int updated = dsl.update(APPOINTMENTS)
                .set(APPOINTMENTS.APPOINTMENT_DATE, schedule.scheduledAt().toLocalDate())
                .set(APPOINTMENTS.APPOINTMENT_TIME, schedule.scheduledAt().toLocalTime())
                .set(APPOINTMENTS.PATIENT_ID, key(PATIENTS, PATIENTS.ID, PATIENTS.EXTERNAL_ID, schedule.patientId()))
                .set(APPOINTMENTS.DOCTOR_ID, key(DOCTORS, DOCTORS.ID, DOCTORS.EXTERNAL_ID, schedule.doctorId()))
                .set(APPOINTMENTS.NURSE_ID, key(NURSES, NURSES.ID, NURSES.EXTERNAL_ID, schedule.nurseId()))
                .set(APPOINTMENTS.URGENCY_STATUS_ID, urgencyId(schedule.urgency()))
                .set(APPOINTMENTS.SYMPTOMS, schedule.symptoms())
                .set(APPOINTMENTS.UPDATED_AT, DSL.currentLocalDateTime())
                .where(APPOINTMENTS.EXTERNAL_ID.eq(appointment.getId().value()))
                .execute();
        if (updated == 0) throw NotFoundException.with(Appointment.class, appointment.getId());
        return appointment;
    }

    @Override
    public void deleteById(AppointmentID id) {
        dsl.deleteFrom(APPOINTMENTS)
                .where(APPOINTMENTS.EXTERNAL_ID.eq(id.value()))
                .execute();
    }

    @Override
    public Optional<Appointment> findById(AppointmentID id) {
        return select().where(APPOINTMENTS.EXTERNAL_ID.eq(id.value())).fetchOptional(this::toAppointment);
    }

    @Override
    public List<Appointment> findByDate(LocalDate date) {
        return fetch(APPOINTMENTS.APPOINTMENT_DATE.eq(date));
    }

    @Override
    public List<Appointment> findByPatient(PatientID patientId) {
        return fetch(PATIENTS.EXTERNAL_ID.eq(patientId.value()));
    }

    @Override
    public boolean existsByPatient(PatientID patientId) {
        return dsl.fetchExists(select().where(PATIENTS.EXTERNAL_ID.eq(patientId.value())));
    }

    @Override
    public boolean existsByDoctor(DoctorID doctorId) {
        return dsl.fetchExists(select().where(DOCTORS.EXTERNAL_ID.eq(doctorId.value())));
    }

    @Override
    public boolean existsByNurse(NurseID nurseId) {
        return dsl.fetchExists(select().where(NURSES.EXTERNAL_ID.eq(nurseId.value())));
    }

    private List<Appointment> fetch(Condition condition) {
        return select().where(condition)
                .orderBy(APPOINTMENTS.APPOINTMENT_DATE, APPOINTMENTS.APPOINTMENT_TIME, APPOINTMENTS.ID)
                .fetch(this::toAppointment);
    }

    private SelectOnConditionStep<Record> select() {
        return dsl.select(List.of(
                        APPOINTMENTS.EXTERNAL_ID,
                        APPOINTMENTS.APPOINTMENT_DATE,
                        APPOINTMENTS.APPOINTMENT_TIME,
                        APPOINTMENTS.SYMPTOMS,
                        PATIENTS.EXTERNAL_ID,
                        DOCTORS.EXTERNAL_ID,
                        NURSES.EXTERNAL_ID,
                        URGENCY_STATUSES.CODE))
                .from(APPOINTMENTS)
                .join(PATIENTS)
                .on(PATIENTS.ID.eq(APPOINTMENTS.PATIENT_ID))
                .leftJoin(DOCTORS)
                .on(DOCTORS.ID.eq(APPOINTMENTS.DOCTOR_ID))
                .leftJoin(NURSES)
                .on(NURSES.ID.eq(APPOINTMENTS.NURSE_ID))
                .join(URGENCY_STATUSES)
                .on(URGENCY_STATUSES.ID.eq(APPOINTMENTS.URGENCY_STATUS_ID));
    }

    private Appointment toAppointment(Record row) {
        UUID doctor = row.get(DOCTORS.EXTERNAL_ID);
        UUID nurse = row.get(NURSES.EXTERNAL_ID);
        return Appointment.with(
                new AppointmentID(row.get(APPOINTMENTS.EXTERNAL_ID)),
                new Schedule(
                        row.get(APPOINTMENTS.APPOINTMENT_DATE).atTime(row.get(APPOINTMENTS.APPOINTMENT_TIME)),
                        new PatientID(row.get(PATIENTS.EXTERNAL_ID)),
                        doctor == null ? null : new DoctorID(doctor),
                        nurse == null ? null : new NurseID(nurse),
                        UrgencyStatus.valueOf(row.get(URGENCY_STATUSES.CODE)),
                        row.get(APPOINTMENTS.SYMPTOMS)));
    }

    private static Field<Long> key(
            Table<?> table, TableField<?, Long> id, TableField<?, UUID> externalId, Identifier identifier) {
        if (identifier == null) return DSL.val(null, Long.class);
        return DSL.field(DSL.select(id).from(table).where(externalId.eq(identifier.value())));
    }

    private static Field<Long> urgencyId(UrgencyStatus urgency) {
        return DSL.field(
                DSL.select(URGENCY_STATUSES.ID).from(URGENCY_STATUSES).where(URGENCY_STATUSES.CODE.eq(urgency.name())));
    }
}
