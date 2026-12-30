package br.udesc.ceavi.progii.avicena.api.diagnosis;

public record DiagnosisResponse(String id, String appointmentId, DiagnosisRequest data) {}
