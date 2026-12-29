package br.udesc.ceavi.progii.avicena.application.diagnosis.update;

import br.udesc.ceavi.progii.avicena.domain.diagnosis.Conclusion;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisID;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.VitalSigns;

public record UpdateDiagnosisCommand(DiagnosisID id, VitalSigns vitalSigns, String notes, Conclusion conclusion) {}
