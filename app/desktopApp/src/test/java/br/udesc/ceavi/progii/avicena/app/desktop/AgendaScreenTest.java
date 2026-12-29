package br.udesc.ceavi.progii.avicena.app.desktop;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentRequest;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentResponse;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentSummary;
import br.udesc.ceavi.progii.avicena.api.appointment.Urgency;
import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisRequest;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorRequest;
import br.udesc.ceavi.progii.avicena.api.patient.PatientRequest;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.user.Role;
import br.udesc.ceavi.progii.avicena.api.user.UserRequest;
import br.udesc.ceavi.progii.avicena.app.Agenda;
import br.udesc.ceavi.progii.avicena.app.desktop.agenda.AgendaScreen;
import br.udesc.ceavi.progii.avicena.app.desktop.agenda.AppointmentForm;
import br.udesc.ceavi.progii.avicena.app.desktop.agenda.DiagnosisForm;
import br.udesc.ceavi.progii.avicena.e2e.E2E;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@IntegrationTest
class AgendaScreenTest {

    private static final DiagnosisRequest FLU =
            new DiagnosisRequest("12.8", "37.5", "170", "70", "Mild", "Flu", "Paracetamol 500mg", null, "Rest");

    @TempDir
    Path folder;

    private final AvicenaApi api = E2E.api();
    private final RecordingDialogs dialogs = new RecordingDialogs();
    private final Clock clock =
            Clock.fixed(E2E.MORNING.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault());
    private final String patient = api.patients().create(new PatientRequest(E2E.person("Ana Patient", "52998224725")));
    private final String doctor =
            api.doctors().create(new DoctorRequest(E2E.person("Bruno Doctor", "11144477735"), "CRM-42", "Cardiology"));

    @Test
    void aReceptionistSchedulesAnAppointmentForToday() {
        AgendaScreen screen = screen(Role.RECEPTIONIST);
        dialogs.onEdit(editing -> {
            ((AppointmentForm) editing.form())
                    .fill(new AppointmentResponse(
                            null,
                            E2E.MORNING.plusHours(1),
                            patient,
                            null,
                            doctor,
                            null,
                            null,
                            null,
                            Urgency.EMERGENCY,
                            "Chest pain"));
            assertTrue(editing.submit());
        });

        screen.create();

        AppointmentSummary scheduled = screen.table().rows().getFirst();
        assertEquals("Ana Patient", scheduled.patientName());
        assertEquals(E2E.MORNING.plusHours(1), scheduled.scheduledAt());
        assertEquals("Today · Wednesday, 5 August 2026", screen.day());
    }

    @Test
    void anAppointmentWithoutCareTeamStaysOnTheForm() {
        AgendaScreen screen = screen(Role.RECEPTIONIST);
        dialogs.onEdit(editing -> {
            AppointmentForm form = (AppointmentForm) editing.form();
            form.fill(new AppointmentResponse(
                    null, E2E.MORNING, patient, null, null, null, null, null, Urgency.URGENT, null));
            assertFalse(editing.submit());
            assertEquals("or a nurse must attend the appointment", form.form().errorOf("doctor"));
        });

        screen.create();

        assertEquals(List.of(), screen.table().rows());
    }

    @Test
    void aDoctorDiagnosesThenEditsTheDiagnosis() {
        String appointment = schedule();
        AgendaScreen screen = screen(Role.DOCTOR);
        dialogs.onEdit(editing -> {
            ((DiagnosisForm) editing.form()).fill(FLU);
            assertTrue(editing.submit());
        });

        screen.diagnose(appointment);
        screen.diagnose(appointment);

        assertNull(dialogs.edits.getFirst().delete());
        assertNotNull(dialogs.last().delete());
        assertEquals(
                "Flu",
                api.diagnoses()
                        .findByAppointment(appointment)
                        .orElseThrow()
                        .data()
                        .disease());
    }

    @Test
    void aDoctorSavesAndOpensThePrescription() throws IOException {
        String appointment = schedule();
        api.diagnoses().create(appointment, FLU);
        dialogs.savingTo(folder);

        screen(Role.DOCTOR).prescribe(appointment);

        Path file = dialogs.opened.getFirst();
        assertArrayEquals("%PDF".getBytes(), Arrays.copyOf(Files.readAllBytes(file), 4));
        assertEquals(List.of(), dialogs.errors);
    }

    @Test
    void prescribingWithoutADiagnosisExplainsWhy() {
        String appointment = schedule();
        dialogs.savingTo(folder);

        screen(Role.DOCTOR).prescribe(appointment);

        assertEquals(
                "The appointment has no diagnosis yet",
                dialogs.errors.getFirst().getMessage());
        assertEquals(List.of(), dialogs.opened);
    }

    @Test
    void deletingAnAppointmentClearsTheDay() {
        schedule();
        AgendaScreen screen = screen(Role.RECEPTIONIST);
        screen.refresh();

        screen.delete(screen.table().rows().getFirst().id());

        assertEquals(List.of(), screen.table().rows());
    }

    private String schedule() {
        return api.appointments()
                .create(new AppointmentRequest(E2E.MORNING, patient, doctor, null, Urgency.URGENT, "Fever"));
    }

    private AgendaScreen screen(Role role) {
        String username = role.name().toLowerCase();
        api.users().create(new UserRequest(username, "secret123", Set.of(role), true));
        Session session = api.sessions().signIn(username, "secret123");
        return new AgendaScreen(api, session, new Agenda(api.appointments(), clock), dialogs);
    }
}
