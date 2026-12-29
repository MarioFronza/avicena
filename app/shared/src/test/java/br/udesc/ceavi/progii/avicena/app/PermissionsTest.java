package br.udesc.ceavi.progii.avicena.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.user.Role;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PermissionsTest {

    @Test
    void anAdministratorOpensAndEditsEverySection() {
        Permissions admin = permissions(Role.ADMIN);

        assertEquals(List.of(Section.values()), admin.sections());
        for (Section section : Section.values()) assertTrue(admin.canEdit(section));
        assertTrue(admin.canDiagnose());
        assertFalse(admin.canPrescribe());
    }

    @Test
    void aReceptionistSchedulesAndRegistersPatients() {
        Permissions receptionist = permissions(Role.RECEPTIONIST);

        assertEquals(List.of(Section.AGENDA, Section.PATIENTS), receptionist.sections());
        assertTrue(receptionist.canEdit(Section.AGENDA));
        assertTrue(receptionist.canEdit(Section.PATIENTS));
        assertFalse(receptionist.canDiagnose());
    }

    @Test
    void aDoctorDiagnosesAndPrescribesButDoesNotSchedule() {
        Permissions doctor = permissions(Role.DOCTOR);

        assertEquals(List.of(Section.AGENDA, Section.PATIENTS), doctor.sections());
        assertFalse(doctor.canEdit(Section.AGENDA));
        assertFalse(doctor.canEdit(Section.PATIENTS));
        assertTrue(doctor.canDiagnose());
        assertTrue(doctor.canPrescribe());
    }

    @Test
    void aNurseDiagnosesButDoesNotPrescribe() {
        Permissions nurse = permissions(Role.NURSE);

        assertTrue(nurse.canDiagnose());
        assertFalse(nurse.canPrescribe());
        assertFalse(nurse.canOpen(Section.USERS));
    }

    private static Permissions permissions(Role... roles) {
        return new Permissions(new Session("id", "user", Set.of(roles)));
    }
}
