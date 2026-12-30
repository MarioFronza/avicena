package br.udesc.ceavi.progii.avicena.application.appointment;

import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.util.Map;

public record Attendees(Map<PatientID, String> patients, Map<DoctorID, String> doctors, Map<NurseID, String> nurses) {
    public Attendees {
        patients = Map.copyOf(patients);
        doctors = Map.copyOf(doctors);
        nurses = Map.copyOf(nurses);
    }

    public String patientOf(Schedule schedule) {
        return patients.get(schedule.patientId());
    }

    public String doctorOf(Schedule schedule) {
        return schedule.doctorId() == null ? null : doctors.get(schedule.doctorId());
    }

    public String nurseOf(Schedule schedule) {
        return schedule.nurseId() == null ? null : nurses.get(schedule.nurseId());
    }
}
