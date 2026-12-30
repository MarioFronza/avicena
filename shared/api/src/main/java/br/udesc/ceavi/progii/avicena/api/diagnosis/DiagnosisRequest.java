package br.udesc.ceavi.progii.avicena.api.diagnosis;

public record DiagnosisRequest(
        String bloodPressure,
        String temperature,
        String height,
        String weight,
        String notes,
        String disease,
        String medications,
        String examNotes,
        String description) {}
