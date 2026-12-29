package br.udesc.ceavi.progii.avicena.application.doctor.delete;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.udesc.ceavi.progii.avicena.application.support.InMemoryAppointmentGateway;
import br.udesc.ceavi.progii.avicena.application.support.InMemoryDoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.Fixtures;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import org.junit.jupiter.api.Test;

class DeleteDoctorUseCaseTest {

    private final InMemoryDoctorGateway doctors = new InMemoryDoctorGateway();
    private final InMemoryAppointmentGateway appointments = new InMemoryAppointmentGateway();
    private final DeleteDoctorUseCase useCase = new DefaultDeleteDoctorUseCase(doctors, appointments);

    @Test
    void deleteRemovesTheDoctor() {
        Doctor doctor = doctors.create(Fixtures.doctor());

        useCase.execute(doctor.getId());

        assertTrue(doctors.findById(doctor.getId()).isEmpty());
    }

    @Test
    void deleteIgnoresAMissingDoctor() {
        useCase.execute(DoctorID.unique());

        assertEquals(0, doctors.all().size());
    }

    @Test
    void deleteRefusesADoctorWithAppointments() {
        Doctor doctor = doctors.create(Fixtures.doctor());
        Appointment appointment = Fixtures.appointment(PatientID.unique(), doctor.getId());
        appointments.create(appointment);

        DomainException exception = assertThrows(DomainException.class, () -> useCase.execute(doctor.getId()));

        assertEquals("The doctor has appointments and cannot be deleted", exception.getMessage());
        assertTrue(doctors.findById(doctor.getId()).isPresent());
    }
}
