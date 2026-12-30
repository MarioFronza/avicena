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
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.Columns;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.SelectOnConditionStep;
import org.jooq.Table;
import org.jooq.TableField;
import org.jooq.impl.DSL;

public final class AppointmentPostgresGateway implements AppointmentGateway {

    private final DSLContext dsl;

    public AppointmentPostgresGateway(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public Appointment create(Appointment appointment) {
        dsl.insertInto(APPOINTMENTS)
                .set(columns(appointment.schedule()))
                .set(APPOINTMENTS.EXTERNAL_ID, appointment.id().value())
                .execute();
        return appointment;
    }

    @Override
    public Appointment update(Appointment appointment) {
        int updated = dsl.update(APPOINTMENTS)
                .set(columns(appointment.schedule()))
                .set(APPOINTMENTS.UPDATED_AT, DSL.currentLocalDateTime())
                .where(APPOINTMENTS.EXTERNAL_ID.eq(appointment.id().value()))
                .execute();
        if (updated == 0) throw NotFoundException.with(Appointment.class, appointment.id());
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

    private static Map<Field<?>, Object> columns(Schedule schedule) {
        return Columns.with(
                        APPOINTMENTS.APPOINTMENT_DATE, schedule.scheduledAt().toLocalDate())
                .and(APPOINTMENTS.APPOINTMENT_TIME, schedule.scheduledAt().toLocalTime())
                .and(APPOINTMENTS.PATIENT_ID, key(PATIENTS, PATIENTS.ID, PATIENTS.EXTERNAL_ID, schedule.patientId()))
                .and(APPOINTMENTS.DOCTOR_ID, key(DOCTORS, DOCTORS.ID, DOCTORS.EXTERNAL_ID, schedule.doctorId()))
                .and(APPOINTMENTS.NURSE_ID, key(NURSES, NURSES.ID, NURSES.EXTERNAL_ID, schedule.nurseId()))
                .and(APPOINTMENTS.URGENCY_STATUS_ID, urgencyId(schedule.urgency()))
                .and(APPOINTMENTS.SYMPTOMS, schedule.symptoms())
                .map();
    }

    private Appointment toAppointment(Record row) {
        return new Appointment(
                new AppointmentID(row.get(APPOINTMENTS.EXTERNAL_ID)),
                new Schedule(
                        row.get(APPOINTMENTS.APPOINTMENT_DATE).atTime(row.get(APPOINTMENTS.APPOINTMENT_TIME)),
                        new PatientID(row.get(PATIENTS.EXTERNAL_ID)),
                        optional(row.get(DOCTORS.EXTERNAL_ID), DoctorID::new),
                        optional(row.get(NURSES.EXTERNAL_ID), NurseID::new),
                        UrgencyStatus.valueOf(row.get(URGENCY_STATUSES.CODE)),
                        row.get(APPOINTMENTS.SYMPTOMS)));
    }

    private static Field<Long> key(
            Table<?> table, TableField<?, Long> id, TableField<?, UUID> externalId, Identifier identifier) {
        return Optional.ofNullable(identifier)
                .map(present -> DSL.field(DSL.select(id).from(table).where(externalId.eq(present.value()))))
                .orElse(DSL.val(null, Long.class));
    }

    private static <ID> ID optional(UUID value, Function<UUID, ID> id) {
        return Optional.ofNullable(value).map(id).orElse(null);
    }

    private static Field<Long> urgencyId(UrgencyStatus urgency) {
        return DSL.field(
                DSL.select(URGENCY_STATUSES.ID).from(URGENCY_STATUSES).where(URGENCY_STATUSES.CODE.eq(urgency.name())));
    }
}
