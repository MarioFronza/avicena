package br.udesc.ceavi.progii.avicena.domain.diagnosis;

public interface PrescriptionPrinter {

    byte[] print(Prescription prescription);
}
