package br.udesc.ceavi.progii.avicena.api.appointment;

import java.time.LocalDateTime;

public record AppointmentRequest(
        LocalDateTime scheduledAt,
        String patientId,
        String doctorId,
        String nurseId,
        Urgency urgency,
        String symptoms) {}
