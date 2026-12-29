package br.udesc.ceavi.progii.avicena.domain.appointment;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import java.time.LocalDateTime;

public class Appointment extends AggregateRoot<AppointmentID> {

    private Schedule schedule;

    private Appointment(AppointmentID id, Schedule schedule) {
        super(id);
        this.schedule = schedule;
    }

    public static Appointment newAppointment(Schedule schedule) {
        return new Appointment(AppointmentID.unique(), schedule);
    }

    public static Appointment with(AppointmentID id, Schedule schedule) {
        return new Appointment(id, schedule);
    }

    public Appointment update(Schedule schedule) {
        this.schedule = schedule;
        return this;
    }

    @Override
    public void validate(ValidationHandler handler) {
        new AppointmentValidator(schedule, handler).validate();
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public LocalDateTime getScheduledAt() {
        return schedule.scheduledAt();
    }

    public PatientID getPatientId() {
        return schedule.patientId();
    }

    public DoctorID getDoctorId() {
        return schedule.doctorId();
    }

    public NurseID getNurseId() {
        return schedule.nurseId();
    }
}
