package br.udesc.ceavi.progii.avicena.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.application.appointment.Attendees;
import br.udesc.ceavi.progii.avicena.application.user.create.CreateUserCommand;
import br.udesc.ceavi.progii.avicena.application.user.update.UpdateUserCommand;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ImmutableRecordsTest {

    @Test
    void userCommandsKeepTheRolesTheyWereGiven() {
        Set<Role> roles = EnumSet.of(Role.NURSE);
        CreateUserCommand create = new CreateUserCommand("ana", "secret123", roles);
        UpdateUserCommand update = new UpdateUserCommand(UserID.unique(), roles, true, null);

        roles.add(Role.ADMIN);

        assertEquals(Set.of(Role.NURSE), create.roles());
        assertEquals(Set.of(Role.NURSE), update.roles());
    }

    @Test
    void attendeesKeepTheNamesTheyWereGiven() {
        PatientID ana = PatientID.unique();
        Map<PatientID, String> patients = new HashMap<>(Map.of(ana, "Ana"));
        Attendees attendees = new Attendees(patients, Map.of(), Map.of());

        patients.clear();

        assertEquals(Map.of(ana, "Ana"), attendees.patients());
    }
}
