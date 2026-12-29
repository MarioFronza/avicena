package br.udesc.ceavi.progii.avicena.infrastructure.services.pdf;

import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.domain.diagnosis.Prescription;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import java.io.IOException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ITextPrescriptionPrinterTest {

    @Test
    void printsThePrescriptionAsAPdf() throws IOException {
        byte[] pdf = new ITextPrescriptionPrinter()
                .print(new Prescription(
                        LocalDate.of(2026, 8, 5),
                        "Ana Patient",
                        "529.982.247-25",
                        "Bruno Doctor",
                        "CRM-1",
                        "Flu",
                        "Paracetamol 500mg",
                        "Rest"));

        String text = PdfTextExtractor.getTextFromPage(new PdfReader(pdf), 1);
        for (String expected :
                new String[] {"Ana Patient", "529.982.247-25", "CRM-1", "05/08/2026", "Paracetamol 500mg"})
            assertTrue(text.contains(expected), () -> expected + " missing from: " + text);
    }
}
