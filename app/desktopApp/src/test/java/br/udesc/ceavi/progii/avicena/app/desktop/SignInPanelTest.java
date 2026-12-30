package br.udesc.ceavi.progii.avicena.app.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.user.Role;
import br.udesc.ceavi.progii.avicena.app.Authentication;
import br.udesc.ceavi.progii.avicena.app.desktop.session.SignInPanel;
import br.udesc.ceavi.progii.avicena.e2e.E2E;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.IntegrationTest;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

@IntegrationTest
class SignInPanelTest {

    private final AvicenaApi api = E2E.api();
    private final Authentication authentication = new Authentication(api.users(), api.sessions());
    private final List<Session> sessions = new ArrayList<>();

    @Test
    void firstRunCreatesTheAdministratorAndEntersTheApp() {
        SignInPanel panel = new SignInPanel(authentication, true, new RecordingDialogs(), sessions::add);
        panel.username().setText("admin");
        panel.password().setText("secret123");
        panel.confirmation().setText("secret123");

        panel.submitButton().doClick();

        assertEquals(Set.of(Role.ADMIN), sessions.getFirst().roles());
    }

    @Test
    void setupShowsFieldErrorsAndClearsThePasswords() {
        SignInPanel panel = new SignInPanel(authentication, true, new RecordingDialogs(), sessions::add);
        panel.username().setText("admin");
        panel.password().setText("secret123");
        panel.confirmation().setText("other");

        panel.submit();

        assertEquals(List.of(), sessions);
        assertEquals("", new String(panel.password().getPassword()));
        assertEquals(true, api.users().needsSetup());
    }

    @Test
    void aWrongPasswordIsReportedWithoutSayingWhichPartFailed() {
        api.users().setUp("admin", "secret123");
        SignInPanel panel = new SignInPanel(authentication, false, new RecordingDialogs(), sessions::add);
        panel.username().setText("admin");
        panel.password().setText("wrong-password");

        panel.submit();

        assertEquals(List.of(), sessions);
        assertEquals("Invalid username or password", panel.error());
        assertNull(panel.confirmation().getParent());
    }
}
