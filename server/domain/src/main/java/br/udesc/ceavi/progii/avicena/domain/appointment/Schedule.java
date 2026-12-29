package br.udesc.ceavi.progii.avicena.domain.appointment;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;
import java.time.LocalDateTime;

public record Schedule(
        LocalDateTime scheduledAt,
        PatientID patientId,
        DoctorID doctorId,
        NurseID nurseId,
        UrgencyStatus urgency,
        String symptoms)
        implements ValueObject {

    private static final int MAX_LENGTH = 255;

    void validate(Validator validator) {
        validator
                .notNull("scheduledAt", scheduledAt)
                .notNull("patient", patientId)
                .check(doctorId != null || nurseId != null, "doctor", "or a nurse must attend the appointment")
                .notNull("urgency", urgency)
                .atMost("symptoms", symptoms, MAX_LENGTH);
    }
}
