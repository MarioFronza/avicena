package br.udesc.ceavi.progii.avicena.api.receptionist;

import br.udesc.ceavi.progii.avicena.api.person.PersonData;

public record ReceptionistResponse(
        String id, PersonData person, String workHours, String salary, String overtimeHours, String laborCardNumber) {}
