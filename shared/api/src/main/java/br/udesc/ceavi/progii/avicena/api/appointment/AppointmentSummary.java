package br.udesc.ceavi.progii.avicena.api.appointment;

import java.time.LocalDateTime;

public record AppointmentSummary(
        String id,
        LocalDateTime scheduledAt,
        String patientName,
        String doctorName,
        String nurseName,
        Urgency urgency,
        String symptoms) {}
