package br.udesc.ceavi.progii.avicena.api.diagnosis;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PrescriptionDocumentTest {

    @Test
    void documentsWithTheSameContentAreEqual() {
        assertEquals(
                new PrescriptionDocument("a.pdf", new byte[] {1, 2}),
                new PrescriptionDocument("a.pdf", new byte[] {1, 2}));
        assertEquals(
                new PrescriptionDocument("a.pdf", new byte[] {1, 2}).hashCode(),
                new PrescriptionDocument("a.pdf", new byte[] {1, 2}).hashCode());
    }

    @Test
    void theContentCannotBeChangedFromOutside() {
        byte[] source = {1, 2};
        PrescriptionDocument document = new PrescriptionDocument("a.pdf", source);

        source[0] = 9;
        document.content()[1] = 9;

        assertArrayEquals(new byte[] {1, 2}, document.content());
    }
}
