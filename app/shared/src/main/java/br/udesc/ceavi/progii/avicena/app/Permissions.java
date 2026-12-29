package br.udesc.ceavi.progii.avicena.app;

import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.api.user.Role;
import java.util.Arrays;
import java.util.List;

public final class Permissions {

    private final Session session;

    public Permissions(Session session) {
        this.session = session;
    }

    public List<Section> sections() {
        return Arrays.stream(Section.values()).filter(this::canOpen).toList();
    }

    public boolean canOpen(Section section) {
        return switch (section) {
            case AGENDA, PATIENTS -> true;
            case DOCTORS, NURSES, RECEPTIONISTS, USERS -> admin();
        };
    }

    public boolean canEdit(Section section) {
        return switch (section) {
            case AGENDA, PATIENTS -> admin() || session.is(Role.RECEPTIONIST);
            case DOCTORS, NURSES, RECEPTIONISTS, USERS -> admin();
        };
    }

    public boolean canDiagnose() {
        return admin() || session.is(Role.DOCTOR) || session.is(Role.NURSE);
    }

    public boolean canPrescribe() {
        return session.is(Role.DOCTOR);
    }

    private boolean admin() {
        return session.is(Role.ADMIN);
    }
}
