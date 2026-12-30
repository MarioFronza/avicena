package br.udesc.ceavi.progii.avicena.infrastructure.services.pdf;

import br.udesc.ceavi.progii.avicena.domain.diagnosis.Prescription;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.PrescriptionPrinter;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class ITextPrescriptionPrinter implements PrescriptionPrinter {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String RULE = "______________________________________________________________";

    @Override
    public byte[] print(Prescription prescription) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document();
        try {
            PdfWriter.getInstance(document, output);
            document.open();
            document.add(new Paragraph(
                    "Avicena - Medical Prescription", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
            document.add(new Paragraph(RULE));
            line(document, "Doctor", "Dr. " + prescription.doctorName() + "  (CRM " + prescription.doctorCrm() + ")");
            line(document, "Patient", prescription.patientName() + "  (CPF " + prescription.patientCpf() + ")");
            line(document, "Date", DATE.format(prescription.issuedOn()));
            document.add(new Paragraph(RULE));
            line(document, "Diagnosis", Objects.requireNonNullElse(prescription.disease(), "-"));
            line(document, "Medications", prescription.medications());
            if (prescription.notes() != null && !prescription.notes().isBlank())
                line(document, "Notes", prescription.notes());
            document.add(new Paragraph("\n\n\n" + RULE));
            document.add(new Paragraph("Dr. " + prescription.doctorName()));
        } catch (DocumentException e) {
            throw new IllegalStateException("Could not print the prescription", e);
        } finally {
            document.close();
        }
        return output.toByteArray();
    }

    private static void line(Document document, String label, String value) throws DocumentException {
        Paragraph paragraph = new Paragraph();
        paragraph.add(new Chunk(label + ": ", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)));
        paragraph.add(new Chunk(value, FontFactory.getFont(FontFactory.HELVETICA, 12, Font.NORMAL)));
        paragraph.setSpacingBefore(6);
        document.add(paragraph);
    }
}
