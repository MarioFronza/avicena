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
import java.math.BigDecimal;
import java.util.Optional;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.impl.DSL;

public class DiagnosisPostgresGateway implements DiagnosisGateway {

    private final DSLContext dsl;

    public DiagnosisPostgresGateway(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public Diagnosis create(Diagnosis diagnosis) {
        dsl.transaction(configuration -> {
            DSLContext tx = DSL.using(configuration);
            Conclusion conclusion = diagnosis.getConclusion();
            long finalDiagnosisId = tx.insertInto(FINAL_DIAGNOSES)
                    .set(FINAL_DIAGNOSES.DISEASE, conclusion.disease())
                    .set(FINAL_DIAGNOSES.MEDICATIONS, conclusion.medications())
                    .set(FINAL_DIAGNOSES.EXAM_NOTES, conclusion.examNotes())
                    .set(FINAL_DIAGNOSES.FINAL_DESCRIPTION, conclusion.description())
                    .returning(FINAL_DIAGNOSES.ID)
                    .fetchSingle(FINAL_DIAGNOSES.ID);
            VitalSigns vitalSigns = diagnosis.getVitalSigns();
            tx.insertInto(DIAGNOSES)
                    .set(DIAGNOSES.EXTERNAL_ID, diagnosis.getId().value())
                    .set(
                            DIAGNOSES.APPOINTMENT_ID,
                            DSL.field(DSL.select(APPOINTMENTS.ID)
                                    .from(APPOINTMENTS)
                                    .where(APPOINTMENTS.EXTERNAL_ID.eq(
                                            diagnosis.getAppointmentId().value()))))
                    .set(DIAGNOSES.FINAL_DIAGNOSIS_ID, finalDiagnosisId)
                    .set(DIAGNOSES.BLOOD_PRESSURE, toFloat(vitalSigns.bloodPressure()))
                    .set(DIAGNOSES.TEMPERATURE, vitalSigns.temperature())
                    .set(DIAGNOSES.HEIGHT, vitalSigns.height())
                    .set(DIAGNOSES.WEIGHT, vitalSigns.weight())
                    .set(DIAGNOSES.NOTES, diagnosis.getNotes())
                    .execute();
        });
        return diagnosis;
    }

    @Override
    public Diagnosis update(Diagnosis diagnosis) {
        dsl.transaction(configuration -> {
            DSLContext tx = DSL.using(configuration);
            VitalSigns vitalSigns = diagnosis.getVitalSigns();
            Long finalDiagnosisId = tx.update(DIAGNOSES)
                    .set(DIAGNOSES.BLOOD_PRESSURE, toFloat(vitalSigns.bloodPressure()))
                    .set(DIAGNOSES.TEMPERATURE, vitalSigns.temperature())
                    .set(DIAGNOSES.HEIGHT, vitalSigns.height())
                    .set(DIAGNOSES.WEIGHT, vitalSigns.weight())
                    .set(DIAGNOSES.NOTES, diagnosis.getNotes())
                    .set(DIAGNOSES.UPDATED_AT, DSL.currentLocalDateTime())
                    .where(DIAGNOSES.EXTERNAL_ID.eq(diagnosis.getId().value()))
                    .returning(DIAGNOSES.FINAL_DIAGNOSIS_ID)
                    .fetchOptional(DIAGNOSES.FINAL_DIAGNOSIS_ID)
                    .orElseThrow(() -> NotFoundException.with(Diagnosis.class, diagnosis.getId()));
            Conclusion conclusion = diagnosis.getConclusion();
            tx.update(FINAL_DIAGNOSES)
                    .set(FINAL_DIAGNOSES.DISEASE, conclusion.disease())
                    .set(FINAL_DIAGNOSES.MEDICATIONS, conclusion.medications())
                    .set(FINAL_DIAGNOSES.EXAM_NOTES, conclusion.examNotes())
                    .set(FINAL_DIAGNOSES.FINAL_DESCRIPTION, conclusion.description())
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

    private static Diagnosis toDiagnosis(Record row) {
        Float bloodPressure = row.get(DIAGNOSES.BLOOD_PRESSURE);
        return Diagnosis.with(
                new DiagnosisID(row.get(DIAGNOSES.EXTERNAL_ID)),
                new AppointmentID(row.get(APPOINTMENTS.EXTERNAL_ID)),
                new VitalSigns(
                        bloodPressure == null ? null : new BigDecimal(bloodPressure.toString()),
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

    private static Float toFloat(BigDecimal value) {
        return value == null ? null : value.floatValue();
    }
}
