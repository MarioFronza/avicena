package br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list;

import br.udesc.ceavi.progii.avicena.application.appointment.Attendees;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import java.util.List;

public class DefaultListAppointmentsUseCase extends ListAppointmentsUseCase {

    private final AppointmentGateway appointments;
    private final PatientGateway patients;
    private final DoctorGateway doctors;
    private final NurseGateway nurses;

    public DefaultListAppointmentsUseCase(
            AppointmentGateway appointments, PatientGateway patients, DoctorGateway doctors, NurseGateway nurses) {
        this.appointments = appointments;
        this.patients = patients;
        this.doctors = doctors;
        this.nurses = nurses;
    }

    @Override
    public List<AppointmentListOutput> execute(ListAppointmentsCommand command) {
        List<Appointment> found = command.patientId() == null
                ? appointments.findByDate(command.date())
                : appointments.findByPatient(command.patientId());
        Attendees attendees = Attendees.of(found, patients, doctors, nurses);
        return found.stream()
                .map(appointment -> AppointmentListOutput.from(appointment, attendees))
                .toList();
    }
}
