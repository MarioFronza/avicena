package br.udesc.ceavi.progii.avicena.application.appointment;

import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class Attendees {

    private final Map<PatientID, String> patients;
    private final Map<DoctorID, String> doctors;
    private final Map<NurseID, String> nurses;

    private Attendees(Map<PatientID, String> patients, Map<DoctorID, String> doctors, Map<NurseID, String> nurses) {
        this.patients = patients;
        this.doctors = doctors;
        this.nurses = nurses;
    }

    public static Attendees of(
            Collection<Appointment> appointments,
            PatientGateway patientGateway,
            DoctorGateway doctorGateway,
            NurseGateway nurseGateway) {
        return new Attendees(
                names(
                        patientGateway.findAllById(ids(appointments, Appointment::getPatientId)),
                        Patient::getId,
                        p -> p.getPerson().name()),
                names(
                        doctorGateway.findAllById(ids(appointments, Appointment::getDoctorId)),
                        Doctor::getId,
                        d -> d.getPerson().name()),
                names(
                        nurseGateway.findAllById(ids(appointments, Appointment::getNurseId)),
                        Nurse::getId,
                        n -> n.getPerson().name()));
    }

    public String patient(PatientID id) {
        return patients.get(id);
    }

    public String doctor(DoctorID id) {
        return id == null ? null : doctors.get(id);
    }

    public String nurse(NurseID id) {
        return id == null ? null : nurses.get(id);
    }

    private static <ID> Set<ID> ids(Collection<Appointment> appointments, Function<Appointment, ID> id) {
        return appointments.stream().map(id).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    private static <T, ID> Map<ID, String> names(Collection<T> people, Function<T, ID> id, Function<T, String> name) {
        return people.stream().collect(Collectors.toMap(id, name));
    }
}
