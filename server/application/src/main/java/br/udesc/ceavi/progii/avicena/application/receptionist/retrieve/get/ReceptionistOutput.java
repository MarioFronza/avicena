package br.udesc.ceavi.progii.avicena.application.receptionist.retrieve.get;

import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Employment;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;

public record ReceptionistOutput(ReceptionistID id, Person person, Employment employment) {

    public static ReceptionistOutput from(Receptionist receptionist) {
        return new ReceptionistOutput(receptionist.getId(), receptionist.getPerson(), receptionist.getEmployment());
    }
}
