package br.udesc.ceavi.progii.avicena.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.user.Role;
import br.udesc.ceavi.progii.avicena.api.user.UserRequest;
import br.udesc.ceavi.progii.avicena.api.user.UserResponse;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ImmutableRecordsTest {

    @Test
    void aPageKeepsTheItemsItWasGiven() {
        List<String> items = new ArrayList<>(List.of("a"));
        Page<String> page = new Page<>(0, 1, 1, items);

        items.add("b");

        assertEquals(List.of("a"), page.items());
        assertThrows(UnsupportedOperationException.class, () -> page.items().add("c"));
    }

    @Test
    void rolesAreCopiedIntoSessionsRequestsAndResponses() {
        Set<Role> roles = EnumSet.of(Role.DOCTOR);
        Session session = new Session("id", "ana", roles);
        UserRequest request = new UserRequest("ana", "secret123", roles, true);
        UserResponse response = new UserResponse("id", "ana", roles, true);

        roles.add(Role.ADMIN);

        assertEquals(Set.of(Role.DOCTOR), session.roles());
        assertEquals(Set.of(Role.DOCTOR), request.roles());
        assertEquals(Set.of(Role.DOCTOR), response.roles());
    }
}
