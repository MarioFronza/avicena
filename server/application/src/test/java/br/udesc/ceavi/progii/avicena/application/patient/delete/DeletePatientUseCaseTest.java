package br.udesc.ceavi.progii.avicena.application.patient.delete;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryAppointmentGateway;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryPatientGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import org.junit.jupiter.api.Test;

class DeletePatientUseCaseTest {

    private final InMemoryPatientGateway patients = new InMemoryPatientGateway();
    private final InMemoryAppointmentGateway appointments = new InMemoryAppointmentGateway();
    private final DeletePatientUseCase useCase = new DefaultDeletePatientUseCase(patients, appointments);

    @Test
    void deleteRemovesThePatient() {
        Patient patient = patients.create(Fixtures.patient());

        useCase.execute(patient.getId());

        assertTrue(patients.findById(patient.getId()).isEmpty());
    }

    @Test
    void deleteIgnoresAMissingPatient() {
        useCase.execute(PatientID.unique());

        assertEquals(0, patients.all().size());
    }

    @Test
    void deleteRefusesAPatientWithAppointments() {
        Patient patient = patients.create(Fixtures.patient());
        Appointment appointment = Fixtures.appointment(patient.getId(), DoctorID.unique());
        appointments.create(appointment);

        DomainException exception = assertThrows(DomainException.class, () -> useCase.execute(patient.getId()));

        assertEquals("The patient has appointments and cannot be deleted", exception.getMessage());
        assertTrue(patients.findById(patient.getId()).isPresent());
    }
}
