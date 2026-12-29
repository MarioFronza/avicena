package br.udesc.ceavi.progii.avicena.application.patient.delete;

import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;

public class DefaultDeletePatientUseCase extends DeletePatientUseCase {

    private final PatientGateway patients;
    private final AppointmentGateway appointments;

    public DefaultDeletePatientUseCase(PatientGateway patients, AppointmentGateway appointments) {
        this.patients = patients;
        this.appointments = appointments;
    }

    @Override
    public void execute(PatientID id) {
        if (appointments.existsByPatient(id))
            throw DomainException.with("The patient has appointments and cannot be deleted");
        patients.deleteById(id);
    }
}
