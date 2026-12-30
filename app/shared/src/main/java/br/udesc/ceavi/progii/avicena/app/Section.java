package br.udesc.ceavi.progii.avicena.app;

public enum Section {
    AGENDA("Agenda"),
    PATIENTS("Patients"),
    DOCTORS("Doctors"),
    NURSES("Nurses"),
    RECEPTIONISTS("Receptionists"),
    USERS("Users");

    private final String label;

    Section(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
