package br.udesc.ceavi.progii.avicena.infrastructure.diagnosis;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.APPOINTMENTS;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.DIAGNOSES;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.FINAL_DIAGNOSES;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Conclusion;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.VitalSigns;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.Columns;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.impl.DSL;

public final class DiagnosisPostgresGateway implements DiagnosisGateway {

    private final DSLContext dsl;

    public DiagnosisPostgresGateway(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public Diagnosis create(Diagnosis diagnosis) {
        dsl.transaction(configuration -> {
            DSLContext tx = DSL.using(configuration);
            long finalDiagnosisId = tx.insertInto(FINAL_DIAGNOSES)
                    .set(conclusionColumns(diagnosis.conclusion()))
                    .returning(FINAL_DIAGNOSES.ID)
                    .fetchSingle(FINAL_DIAGNOSES.ID);
            tx.insertInto(DIAGNOSES)
                    .set(diagnosisColumns(diagnosis))
                    .set(DIAGNOSES.EXTERNAL_ID, diagnosis.id().value())
                    .set(DIAGNOSES.APPOINTMENT_ID, appointmentKey(diagnosis.appointmentId()))
                    .set(DIAGNOSES.FINAL_DIAGNOSIS_ID, finalDiagnosisId)
                    .execute();
        });
        return diagnosis;
    }

    @Override
    public Diagnosis update(Diagnosis diagnosis) {
        dsl.transaction(configuration -> {
            DSLContext tx = DSL.using(configuration);
            long finalDiagnosisId = tx.update(DIAGNOSES)
                    .set(diagnosisColumns(diagnosis))
                    .set(DIAGNOSES.UPDATED_AT, DSL.currentLocalDateTime())
                    .where(DIAGNOSES.EXTERNAL_ID.eq(diagnosis.id().value()))
                    .returning(DIAGNOSES.FINAL_DIAGNOSIS_ID)
                    .fetchOptional(DIAGNOSES.FINAL_DIAGNOSIS_ID)
                    .orElseThrow(() -> NotFoundException.with(Diagnosis.class, diagnosis.id()));
            tx.update(FINAL_DIAGNOSES)
                    .set(conclusionColumns(diagnosis.conclusion()))
                    .set(FINAL_DIAGNOSES.UPDATED_AT, DSL.currentLocalDateTime())
                    .where(FINAL_DIAGNOSES.ID.eq(finalDiagnosisId))
                    .execute();
        });
        return diagnosis;
    }

    @Override
    public void deleteById(DiagnosisID id) {
        dsl.transaction(configuration -> {
            DSLContext tx = DSL.using(configuration);
            tx.deleteFrom(DIAGNOSES)
                    .where(DIAGNOSES.EXTERNAL_ID.eq(id.value()))
                    .returning(DIAGNOSES.FINAL_DIAGNOSIS_ID)
                    .fetchOptional(DIAGNOSES.FINAL_DIAGNOSIS_ID)
                    .ifPresent(finalDiagnosisId -> tx.deleteFrom(FINAL_DIAGNOSES)
                            .where(FINAL_DIAGNOSES.ID.eq(finalDiagnosisId))
                            .execute());
        });
    }

    @Override
    public Optional<Diagnosis> findById(DiagnosisID id) {
        return find(DIAGNOSES.EXTERNAL_ID.eq(id.value()));
    }

    @Override
    public Optional<Diagnosis> findByAppointment(AppointmentID appointmentId) {
        return find(APPOINTMENTS.EXTERNAL_ID.eq(appointmentId.value()));
    }

    private Optional<Diagnosis> find(Condition condition) {
        return dsl.select()
                .from(DIAGNOSES)
                .join(APPOINTMENTS)
                .on(APPOINTMENTS.ID.eq(DIAGNOSES.APPOINTMENT_ID))
                .leftJoin(FINAL_DIAGNOSES)
                .on(FINAL_DIAGNOSES.ID.eq(DIAGNOSES.FINAL_DIAGNOSIS_ID))
                .where(condition)
                .orderBy(DIAGNOSES.ID)
                .limit(1)
                .fetchOptional(DiagnosisPostgresGateway::toDiagnosis);
    }

    private static Map<Field<?>, Object> diagnosisColumns(Diagnosis diagnosis) {
        VitalSigns vitalSigns = diagnosis.vitalSigns();
        return Columns.with(
                        DIAGNOSES.BLOOD_PRESSURE,
                        Optional.ofNullable(vitalSigns.bloodPressure())
                                .map(BigDecimal::floatValue)
                                .orElse(null))
                .and(DIAGNOSES.TEMPERATURE, vitalSigns.temperature())
                .and(DIAGNOSES.HEIGHT, vitalSigns.height())
                .and(DIAGNOSES.WEIGHT, vitalSigns.weight())
                .and(DIAGNOSES.NOTES, diagnosis.notes())
                .map();
    }

    private static Map<Field<?>, Object> conclusionColumns(Conclusion conclusion) {
        return Columns.with(FINAL_DIAGNOSES.DISEASE, conclusion.disease())
                .and(FINAL_DIAGNOSES.MEDICATIONS, conclusion.medications())
                .and(FINAL_DIAGNOSES.EXAM_NOTES, conclusion.examNotes())
                .and(FINAL_DIAGNOSES.FINAL_DESCRIPTION, conclusion.description())
                .map();
    }

    private static Field<Long> appointmentKey(AppointmentID id) {
        return DSL.field(DSL.select(APPOINTMENTS.ID).from(APPOINTMENTS).where(APPOINTMENTS.EXTERNAL_ID.eq(id.value())));
    }

    private static Diagnosis toDiagnosis(Record row) {
        return new Diagnosis(
                new DiagnosisID(row.get(DIAGNOSES.EXTERNAL_ID)),
                new AppointmentID(row.get(APPOINTMENTS.EXTERNAL_ID)),
                new VitalSigns(
                        Optional.ofNullable(row.get(DIAGNOSES.BLOOD_PRESSURE))
                                .map(value -> new BigDecimal(value.toString()))
                                .orElse(null),
                        row.get(DIAGNOSES.TEMPERATURE),
                        row.get(DIAGNOSES.HEIGHT),
                        row.get(DIAGNOSES.WEIGHT)),
                row.get(DIAGNOSES.NOTES),
                new Conclusion(
                        row.get(FINAL_DIAGNOSES.DISEASE),
                        row.get(FINAL_DIAGNOSES.MEDICATIONS),
                        row.get(FINAL_DIAGNOSES.EXAM_NOTES),
                        row.get(FINAL_DIAGNOSES.FINAL_DESCRIPTION)));
    }
}
