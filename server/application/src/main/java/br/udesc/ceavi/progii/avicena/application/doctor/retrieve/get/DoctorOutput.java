package br.udesc.ceavi.progii.avicena.application.doctor.retrieve.get;

import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;

public record DoctorOutput(DoctorID id, Person person, String crm, String specialty) {

    public static DoctorOutput from(Doctor doctor) {
        return new DoctorOutput(doctor.getId(), doctor.getPerson(), doctor.getCrm(), doctor.getSpecialty());
    }
}
