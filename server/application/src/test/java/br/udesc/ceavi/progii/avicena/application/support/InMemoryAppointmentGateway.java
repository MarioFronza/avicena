package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public final class InMemoryAppointmentGateway implements AppointmentGateway {

    private final Rows<Appointment, AppointmentID> rows = new Rows<>();

    @Override
    public Appointment create(Appointment appointment) {
        return rows.create(appointment);
    }

    @Override
    public Appointment update(Appointment appointment) {
        return rows.update(appointment);
    }

    @Override
    public void deleteById(AppointmentID id) {
        rows.delete(id);
    }

    @Override
    public Optional<Appointment> findById(AppointmentID id) {
        return rows.find(id);
    }

    @Override
    public List<Appointment> findByDate(LocalDate date) {
        return where(schedule -> schedule.scheduledAt().toLocalDate().equals(date));
    }

    @Override
    public List<Appointment> findByPatient(PatientID patientId) {
        return where(schedule -> patientId.equals(schedule.patientId()));
    }

    @Override
    public boolean existsByPatient(PatientID patientId) {
        return !findByPatient(patientId).isEmpty();
    }

    @Override
    public boolean existsByDoctor(DoctorID doctorId) {
        return !where(schedule -> doctorId.equals(schedule.doctorId())).isEmpty();
    }

    @Override
    public boolean existsByNurse(NurseID nurseId) {
        return !where(schedule -> nurseId.equals(schedule.nurseId())).isEmpty();
    }

    private List<Appointment> where(Predicate<Schedule> matches) {
        return rows.where(
                row -> matches.test(row.schedule()), row -> row.schedule().scheduledAt());
    }
}
