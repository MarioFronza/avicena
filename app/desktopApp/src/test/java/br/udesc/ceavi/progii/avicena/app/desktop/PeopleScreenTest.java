package br.udesc.ceavi.progii.avicena.app.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentRequest;
import br.udesc.ceavi.progii.avicena.api.appointment.Urgency;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorRequest;
import br.udesc.ceavi.progii.avicena.api.patient.PatientRequest;
import br.udesc.ceavi.progii.avicena.api.patient.PatientResponse;
import br.udesc.ceavi.progii.avicena.api.person.PersonData;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PatientForm;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PeopleScreen;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PeopleSection;
import br.udesc.ceavi.progii.avicena.app.desktop.people.PersonForm;
import br.udesc.ceavi.progii.avicena.e2e.E2E;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

@IntegrationTest
class PeopleScreenTest {

    private final AvicenaApi api = E2E.api();
    private final RecordingDialogs dialogs = new RecordingDialogs();

    @Test
    void newPatientIsSavedFromTheFormAndListed() {
        PeopleScreen<PatientRequest, PatientResponse> screen = screen(true);
        dialogs.onEdit(editing -> {
            form(editing).fill(new PatientResponse(null, E2E.person("Ana Patient", "52998224725")));
            assertTrue(editing.submit());
        });

        screen.create();

        assertEquals(List.of("Ana Patient"), names(screen));
        assertEquals("529.982.247-25", screen.table().rows().getFirst().cpf());
        assertEquals("Page 1 of 1 · 1 record", screen.status());
        assertNull(dialogs.last().delete());
    }

    @Test
    void invalidInputStaysOnTheFormFieldByField() {
        PeopleScreen<PatientRequest, PatientResponse> screen = screen(true);
        PersonData invalid = new PersonData("", "111", "", null, null);
        dialogs.onEdit(editing -> {
            PersonForm<PatientRequest, PatientResponse> form = form(editing);
            form.fill(new PatientResponse(null, invalid));
            assertFalse(editing.submit());
            assertEquals("must not be blank", form.form().errorOf("name"));
            assertEquals("must be a valid CPF", form.form().errorOf("cpf"));
        });

        screen.create();

        assertEquals(List.of(), names(screen));
        assertEquals(List.of(), dialogs.errors);
    }

    @Test
    void editingUpdatesTheSelectedPatientAndSearchFilters() {
        api.patients().create(new PatientRequest(E2E.person("Ana Patient", "52998224725")));
        api.patients().create(new PatientRequest(E2E.person("Bia Patient", "11144477735")));
        PeopleScreen<PatientRequest, PatientResponse> screen = screen(true);
        screen.refresh();
        dialogs.onEdit(editing -> {
            form(editing).fill(new PatientResponse(null, E2E.person("Ana Maria", "52998224725")));
            assertTrue(editing.submit());
        });

        screen.open();
        screen.terms().setText("maria");
        screen.terms().postActionEvent();

        assertEquals(List.of("Ana Maria"), names(screen));
        assertEquals("Ana Patient", dialogs.last().title());
    }

    @Test
    void deleteAsksFirstAndReportsWhyItCannot() {
        String patient = api.patients().create(new PatientRequest(E2E.person("Ana Patient", "52998224725")));
        String doctor =
                api.doctors().create(new DoctorRequest(E2E.person("Bruno", "11144477735"), "CRM-1", "Cardiology"));
        api.appointments().create(new AppointmentRequest(E2E.MORNING, patient, doctor, null, Urgency.URGENT, null));
        PeopleScreen<PatientRequest, PatientResponse> screen = screen(true);
        screen.refresh();

        dialogs.confirming(false);
        screen.delete();
        dialogs.confirming(true);
        screen.delete();

        assertEquals(List.of("Ana Patient"), names(screen));
        assertEquals(
                "The patient has appointments and cannot be deleted",
                dialogs.errors.getFirst().getMessage());
    }

    @Test
    void aReadOnlyScreenOpensRecordsWithoutSaving() {
        api.patients().create(new PatientRequest(E2E.person("Ana Patient", "52998224725")));
        PeopleScreen<PatientRequest, PatientResponse> screen = screen(false);
        screen.refresh();

        screen.open();

        assertNull(dialogs.last().save());
        assertNull(dialogs.last().delete());
    }

    private PeopleScreen<PatientRequest, PatientResponse> screen(boolean editable) {
        return new PeopleScreen<>(
                new PeopleSection<>("Patients", "patient", api.patients(), PatientForm::create),
                editable,
                dialogs,
                Map.of());
    }

    @SuppressWarnings("unchecked")
    private static PersonForm<PatientRequest, PatientResponse> form(RecordingDialogs.Editing<?> editing) {
        return (PersonForm<PatientRequest, PatientResponse>) editing.form();
    }

    private static List<String> names(PeopleScreen<?, ?> screen) {
        return screen.table().rows().stream().map(PersonSummary::name).toList();
    }
}
