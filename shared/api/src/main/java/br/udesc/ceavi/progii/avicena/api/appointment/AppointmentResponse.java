package br.udesc.ceavi.progii.avicena.api.appointment;

import java.time.LocalDateTime;

public record AppointmentResponse(
        String id,
        LocalDateTime scheduledAt,
        String patientId,
        String patientName,
        String doctorId,
        String doctorName,
        String nurseId,
        String nurseName,
        Urgency urgency,
        String symptoms) {}
