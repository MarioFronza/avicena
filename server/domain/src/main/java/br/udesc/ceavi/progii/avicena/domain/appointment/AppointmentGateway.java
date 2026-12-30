package br.udesc.ceavi.progii.avicena.domain.appointment;

import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AppointmentGateway {

    Appointment create(Appointment appointment);

    Appointment update(Appointment appointment);

    void deleteById(AppointmentID id);

    Optional<Appointment> findById(AppointmentID id);

    List<Appointment> findByDate(LocalDate date);

    List<Appointment> findByPatient(PatientID patientId);

    boolean existsByPatient(PatientID patientId);

    boolean existsByDoctor(DoctorID doctorId);

    boolean existsByNurse(NurseID nurseId);
}
