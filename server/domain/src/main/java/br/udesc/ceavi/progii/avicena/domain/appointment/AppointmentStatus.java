package br.udesc.ceavi.progii.avicena.domain.appointment;

import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import java.util.Set;

public enum AppointmentStatus {
    SCHEDULED(Set.of(Action.DIAGNOSE, Action.DELETE)),
    DIAGNOSED(Set.of(Action.PRESCRIBE));

    public enum Action {
        DIAGNOSE("The appointment already has a diagnosis"),
        PRESCRIBE("The appointment has no diagnosis yet"),
        DELETE("The appointment has a diagnosis; delete the diagnosis first");

        private final String refusal;

        Action(String refusal) {
            this.refusal = refusal;
        }
    }

    private final Set<Action> allowed;

    AppointmentStatus(Set<Action> allowed) {
        this.allowed = allowed;
    }

    public static AppointmentStatus of(boolean diagnosed) {
        return diagnosed ? DIAGNOSED : SCHEDULED;
    }

    public boolean allows(Action action) {
        return allowed.contains(action);
    }

    public void require(Action action) {
        if (!allows(action)) throw DomainException.with(action.refusal);
    }
}
