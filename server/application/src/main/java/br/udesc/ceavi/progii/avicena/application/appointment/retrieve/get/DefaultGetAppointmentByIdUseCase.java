package br.udesc.ceavi.progii.avicena.application.appointment.retrieve.get;

import br.udesc.ceavi.progii.avicena.application.appointment.Attendees;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import java.util.List;

public class DefaultGetAppointmentByIdUseCase extends GetAppointmentByIdUseCase {

    private final AppointmentGateway appointments;
    private final PatientGateway patients;
    private final DoctorGateway doctors;
    private final NurseGateway nurses;

    public DefaultGetAppointmentByIdUseCase(
            AppointmentGateway appointments, PatientGateway patients, DoctorGateway doctors, NurseGateway nurses) {
        this.appointments = appointments;
        this.patients = patients;
        this.doctors = doctors;
        this.nurses = nurses;
    }

    @Override
    public AppointmentOutput execute(AppointmentID id) {
        Appointment appointment =
                appointments.findById(id).orElseThrow(() -> NotFoundException.with(Appointment.class, id));
        return AppointmentOutput.from(appointment, Attendees.of(List.of(appointment), patients, doctors, nurses));
    }
}
