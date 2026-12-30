package br.udesc.ceavi.progii.avicena.api.diagnosis;

import java.util.Arrays;
import java.util.Objects;

public record PrescriptionDocument(String fileName, byte[] content) {

    public PrescriptionDocument {
        content = content.clone();
    }

    @Override
    public byte[] content() {
        return content.clone();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof PrescriptionDocument that
                && fileName.equals(that.fileName)
                && Arrays.equals(content, that.content);
    }

    @Override
    public int hashCode() {
        return Objects.hash(fileName, Arrays.hashCode(content));
    }

    @Override
    public String toString() {
        return "PrescriptionDocument[fileName=" + fileName + ", " + content.length + " bytes]";
    }
}
