package br.udesc.ceavi.progii.avicena.application.diagnosis.prescription;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GeneratePrescriptionOutputTest {

    @Test
    void outputsWithTheSameDocumentAreEqual() {
        assertEquals(
                new GeneratePrescriptionOutput("a.pdf", new byte[] {1, 2}),
                new GeneratePrescriptionOutput("a.pdf", new byte[] {1, 2}));
    }

    @Test
    void theDocumentCannotBeChangedFromOutside() {
        byte[] source = {1, 2};
        GeneratePrescriptionOutput output = new GeneratePrescriptionOutput("a.pdf", source);

        source[0] = 9;
        output.document()[1] = 9;

        assertArrayEquals(new byte[] {1, 2}, output.document());
    }
}
