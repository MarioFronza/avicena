package br.udesc.ceavi.progii.avicena.application.support;

import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentID;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class InMemoryAppointmentGateway extends InMemoryGateway<Appointment, AppointmentID>
        implements AppointmentGateway {

    public InMemoryAppointmentGateway() {
        super(row -> Appointment.with(row.getId(), row.getSchedule()));
    }

    @Override
    public List<Appointment> findByDate(LocalDate date) {
        return sorted(where(row -> row.getScheduledAt().toLocalDate().equals(date)));
    }

    @Override
    public List<Appointment> findByPatient(PatientID patientId) {
        return sorted(where(row -> row.getPatientId().equals(patientId)));
    }

    @Override
    public boolean existsByPatient(PatientID patientId) {
        return first(row -> patientId.equals(row.getPatientId())).isPresent();
    }

    @Override
    public boolean existsByDoctor(DoctorID doctorId) {
        return first(row -> doctorId.equals(row.getDoctorId())).isPresent();
    }

    @Override
    public boolean existsByNurse(NurseID nurseId) {
        return first(row -> nurseId.equals(row.getNurseId())).isPresent();
    }

    private static List<Appointment> sorted(List<Appointment> appointments) {
        return appointments.stream()
                .sorted(Comparator.comparing(Appointment::getScheduledAt))
                .toList();
    }
}
