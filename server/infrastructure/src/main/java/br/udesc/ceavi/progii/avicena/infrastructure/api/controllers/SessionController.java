package br.udesc.ceavi.progii.avicena.infrastructure.api.controllers;

import static br.udesc.ceavi.progii.avicena.infrastructure.api.GlobalExceptionHandler.handle;

import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.session.SessionAPI;
import br.udesc.ceavi.progii.avicena.application.session.create.CreateSessionCommand;
import br.udesc.ceavi.progii.avicena.application.session.create.CreateSessionUseCase;
import br.udesc.ceavi.progii.avicena.infrastructure.user.presenters.UserApiPresenter;

public final class SessionController implements SessionAPI {

    private final CreateSessionUseCase createSession;

    public SessionController(CreateSessionUseCase createSession) {
        this.createSession = createSession;
    }

    @Override
    public Session signIn(String username, String password) {
        return handle(
                () -> UserApiPresenter.present(createSession.execute(new CreateSessionCommand(username, password))));
    }
}
