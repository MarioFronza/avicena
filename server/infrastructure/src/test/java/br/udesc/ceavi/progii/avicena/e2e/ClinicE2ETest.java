package br.udesc.ceavi.progii.avicena.e2e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.api.ApiException.Kind;
import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentRequest;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentResponse;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentSummary;
import br.udesc.ceavi.progii.avicena.api.appointment.Urgency;
import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisRequest;
import br.udesc.ceavi.progii.avicena.api.diagnosis.PrescriptionDocument;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorRequest;
import br.udesc.ceavi.progii.avicena.api.nurse.NurseRequest;
import br.udesc.ceavi.progii.avicena.api.patient.PatientRequest;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.user.Role;
import br.udesc.ceavi.progii.avicena.api.user.UserRequest;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

@IntegrationTest
class ClinicE2ETest {

    private final AvicenaApi api = E2E.api();

    @Test
    void firstRunSetsUpTheAdministratorWhoCanSignIn() {
        assertTrue(api.users().needsSetup());

        api.users().setUp("admin", "secret123");

        assertFalse(api.users().needsSetup());
        Session session = api.sessions().signIn("admin", "secret123");
        assertEquals(Set.of(Role.ADMIN), session.roles());
        ApiException again = assertThrows(ApiException.class, () -> api.users().setUp("other", "secret123"));
        assertEquals(Kind.REJECTED, again.kind());
        ApiException wrong =
                assertThrows(ApiException.class, () -> api.sessions().signIn("admin", "nope"));
        assertEquals("Invalid username or password", wrong.getMessage());
    }

    @Test
    void anAppointmentIsScheduledDiagnosedAndPrescribed() {
        String patient = api.patients().create(new PatientRequest(E2E.person("Ana Patient", "52998224725")));
        String doctor = api.doctors()
                .create(new DoctorRequest(E2E.person("Bruno Doctor", "11144477735"), "CRM-42", "Cardiology"));
        String nurse =
                api.nurses().create(new NurseRequest(E2E.person("Carla Nurse", "39053344705"), "Technician", "120"));
        api.users().create(new UserRequest("bruno", "secret123", Set.of(Role.DOCTOR), true));
        api.users().create(new UserRequest("carla", "secret123", Set.of(Role.NURSE), true));

        String appointment = api.appointments()
                .create(new AppointmentRequest(E2E.MORNING, patient, doctor, nurse, Urgency.URGENT, "Fever"));

        AppointmentResponse scheduled = api.appointments().get(appointment);
        assertEquals("Ana Patient", scheduled.patientName());
        assertEquals("Bruno Doctor", scheduled.doctorName());
        assertEquals("Carla Nurse", scheduled.nurseName());
        List<AppointmentSummary> today = api.appointments().listByDate(E2E.MORNING.toLocalDate());
        assertEquals(
                List.of(appointment), today.stream().map(AppointmentSummary::id).toList());
        assertEquals(1, api.appointments().listByPatient(patient).size());

        String diagnosis = api.diagnoses()
                .create(
                        appointment,
                        new DiagnosisRequest(
                                "12.8", "37,5", "170", "70", "Mild", "Flu", "Paracetamol 500mg", null, "Rest"));
        assertEquals(
                "37.5",
                api.diagnoses()
                        .findByAppointment(appointment)
                        .orElseThrow()
                        .data()
                        .temperature());

        String nurseUser = api.sessions().signIn("carla", "secret123").userId();
        ApiException refused =
                assertThrows(ApiException.class, () -> api.diagnoses().prescribe(appointment, nurseUser));
        assertEquals("Only a doctor can generate a prescription", refused.getMessage());

        String doctorUser = api.sessions().signIn("bruno", "secret123").userId();
        PrescriptionDocument prescription = api.diagnoses().prescribe(appointment, doctorUser);
        assertTrue(new String(prescription.content(), 0, 4, StandardCharsets.US_ASCII).startsWith("%PDF"));

        ApiException blocked =
                assertThrows(ApiException.class, () -> api.appointments().delete(appointment));
        assertEquals(Kind.REJECTED, blocked.kind());
        ApiException patientBlocked =
                assertThrows(ApiException.class, () -> api.patients().delete(patient));
        assertEquals("The patient has appointments and cannot be deleted", patientBlocked.getMessage());

        api.diagnoses().delete(diagnosis);
        api.appointments().delete(appointment);
        api.patients().delete(patient);
        assertEquals(List.of(), api.appointments().listByDate(E2E.MORNING.toLocalDate()));
    }

    @Test
    void anAppointmentNeedsKnownPeople() {
        ApiException invalid = assertThrows(
                ApiException.class,
                () -> api.appointments()
                        .create(new AppointmentRequest(E2E.MORNING, "not-an-id", null, null, Urgency.URGENT, null)));

        assertEquals(Kind.INVALID, invalid.kind());
        assertEquals("patient", invalid.errors().getFirst().field());
    }

    @Test
    void usersAreListedAndUpdated() {
        String id = api.users().create(new UserRequest("ana", "secret123", Set.of(Role.RECEPTIONIST), true));

        api.users().update(id, new UserRequest("ana", "", Set.of(Role.RECEPTIONIST, Role.ADMIN), false));

        var user = api.users().list(0, 10, "").items().getFirst();
        assertEquals(Set.of(Role.RECEPTIONIST, Role.ADMIN), user.roles());
        assertFalse(user.active());
        assertThrows(ApiException.class, () -> api.sessions().signIn("ana", "secret123"));
    }
}
