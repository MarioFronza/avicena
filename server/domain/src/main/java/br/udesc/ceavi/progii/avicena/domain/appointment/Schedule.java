package br.udesc.ceavi.progii.avicena.domain.appointment;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.time.LocalDateTime;

public record Schedule(
        LocalDateTime scheduledAt,
        PatientID patientId,
        DoctorID doctorId,
        NurseID nurseId,
        UrgencyStatus urgency,
        String symptoms)
        implements ValueObject {}
