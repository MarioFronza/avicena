package br.udesc.ceavi.progii.avicena.domain.diagnosis;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;
import java.time.LocalDate;

public record Prescription(
        LocalDate issuedOn,
        String patientName,
        String patientCpf,
        String doctorName,
        String doctorCrm,
        String disease,
        String medications,
        String notes)
        implements ValueObject {}
