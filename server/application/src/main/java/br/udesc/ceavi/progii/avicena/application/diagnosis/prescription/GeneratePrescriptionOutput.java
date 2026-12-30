package br.udesc.ceavi.progii.avicena.application.diagnosis.prescription;

import java.util.Arrays;
import java.util.Objects;

public record GeneratePrescriptionOutput(String fileName, byte[] document) {

    public GeneratePrescriptionOutput {
        document = document.clone();
    }

    @Override
    public byte[] document() {
        return document.clone();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof GeneratePrescriptionOutput that
                && fileName.equals(that.fileName)
                && Arrays.equals(document, that.document);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fileName, Arrays.hashCode(document));
    }

    @Override
    public String toString() {
        return "GeneratePrescriptionOutput[fileName=" + fileName + ", " + document.length + " bytes]";
    }
}
