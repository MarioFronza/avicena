package br.udesc.ceavi.progii.avicena.app;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.api.FieldError;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.session.SessionAPI;
import br.udesc.ceavi.progii.avicena.api.user.UserAPI;
import java.util.List;

public final class Authentication {

    private final UserAPI users;
    private final SessionAPI sessions;

    public Authentication(UserAPI users, SessionAPI sessions) {
        this.users = users;
        this.sessions = sessions;
    }

    public boolean needsSetup() {
        return users.needsSetup();
    }

    public Session setUp(String username, String password, String confirmation) {
        if (!password.equals(confirmation))
            throw new ApiException(
                    ApiException.Kind.INVALID,
                    "Could not set up Avicena",
                    List.of(new FieldError("confirmation", "does not match the password")));
        users.setUp(username, password);
        return sessions.signIn(username, password);
    }

    public Session signIn(String username, String password) {
        return sessions.signIn(username, password);
    }
}
