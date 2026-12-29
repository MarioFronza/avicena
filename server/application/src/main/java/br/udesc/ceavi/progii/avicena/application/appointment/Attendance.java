package br.udesc.ceavi.progii.avicena.application.appointment;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

public record Attendance(
        PeopleGateway<Patient, PatientID> patients,
        PeopleGateway<Doctor, DoctorID> doctors,
        PeopleGateway<Nurse, NurseID> nurses) {

    public void validate(Schedule schedule, ValidationHandler handler) {
        Validator.on(handler)
                .check(exists(schedule.patientId(), patients), "patient", "was not found")
                .check(exists(schedule.doctorId(), doctors), "doctor", "was not found")
                .check(exists(schedule.nurseId(), nurses), "nurse", "was not found");
    }

    public Attendees of(Collection<Appointment> appointments) {
        return new Attendees(
                names(appointments, Schedule::patientId, patients),
                names(appointments, Schedule::doctorId, doctors),
                names(appointments, Schedule::nurseId, nurses));
    }

    private static <T extends PersonRole<ID>, ID extends Identifier> boolean exists(
            ID id, PeopleGateway<T, ID> gateway) {
        return id == null || gateway.findById(id).isPresent();
    }

    private static <T extends PersonRole<ID>, ID extends Identifier> Map<ID, String> names(
            Collection<Appointment> appointments, Function<Schedule, ID> id, PeopleGateway<T, ID> gateway) {
        Set<ID> ids = appointments.stream()
                .map(Appointment::schedule)
                .map(id)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        return gateway.findAllById(ids).stream()
                .collect(Collectors.toMap(T::id, role -> role.person().name()));
    }
}
