package br.udesc.ceavi.progii.avicena.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.api.FieldError;
import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.user.Role;
import br.udesc.ceavi.progii.avicena.api.user.UserAPI;
import br.udesc.ceavi.progii.avicena.api.user.UserRequest;
import br.udesc.ceavi.progii.avicena.api.user.UserResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AuthenticationTest {

    private final List<String> setUps = new ArrayList<>();
    private final Authentication authentication = new Authentication(
            new SetupOnly(), (username, password) -> new Session("id", username, Set.of(Role.ADMIN)));

    @Test
    void setUpCreatesTheAdministratorAndSignsIn() {
        Session session = authentication.setUp("admin", "secret123", "secret123");

        assertEquals(List.of("admin:secret123"), setUps);
        assertEquals("admin", session.username());
    }

    @Test
    void setUpRejectsAConfirmationThatDoesNotMatch() {
        ApiException exception =
                assertThrows(ApiException.class, () -> authentication.setUp("admin", "secret123", "secret321"));

        assertEquals(List.of(new FieldError("confirmation", "does not match the password")), exception.errors());
        assertEquals(List.of(), setUps);
    }

    @Test
    void describeListsEveryFieldError() {
        ApiException exception = new ApiException(
                ApiException.Kind.INVALID,
                "Could not create the patient",
                List.of(new FieldError("cpf", "must be a valid CPF"), new FieldError("name", "must not be blank")));

        assertEquals(
                "Could not create the patient\n• CPF must be a valid CPF\n• Name must not be blank",
                FieldErrors.describe(exception));
        assertEquals("Slightly urgent", Labels.of(Urgency.SLIGHTLY_URGENT));
    }

    private enum Urgency {
        SLIGHTLY_URGENT
    }

    private class SetupOnly implements UserAPI {

        @Override
        public String setUp(String username, String password) {
            setUps.add(username + ":" + password);
            return "id";
        }

        @Override
        public boolean needsSetup() {
            return setUps.isEmpty();
        }

        @Override
        public String create(UserRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void update(String id, UserRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void delete(String id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Page<UserResponse> list(int page, int perPage, String terms) {
            throw new UnsupportedOperationException();
        }
    }
}
