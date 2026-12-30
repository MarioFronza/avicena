package br.udesc.ceavi.progii.avicena.domain;

import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.appointment.UrgencyStatus;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Conclusion;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.VitalSigns;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.Address;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Employment;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.validation.handler.Notification;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

public final class Fixtures {

    public static final LocalDateTime MORNING = LocalDateTime.of(2026, 8, 5, 9, 0);

    private static final AtomicInteger SEQUENCE = new AtomicInteger(100_000_000);

    private Fixtures() {}

    public static Cpf cpf() {
        String base = String.valueOf(SEQUENCE.incrementAndGet());
        String withFirst = base + checkDigit(base);
        return Cpf.of(withFirst + checkDigit(withFirst));
    }

    public static Address address() {
        return new Address("Main St", 100, "Apt 2", "Downtown", "Florianopolis", "88000-000");
    }

    public static Person person(String name) {
        return new Person(name, cpf(), "48999990000", address(), MaritalStatus.SINGLE);
    }

    public static Patient patient() {
        return Patient.newPatient(person("Ana Patient"));
    }

    public static Doctor doctor() {
        return Doctor.newDoctor(person("Bruno Doctor"), "CRM-" + SEQUENCE.incrementAndGet(), "Cardiology");
    }

    public static Nurse nurse() {
        return Nurse.newNurse(person("Carla Nurse"), "Technician", 100);
    }

    public static Receptionist receptionist() {
        return Receptionist.newReceptionist(person("Davi Receptionist"), employment());
    }

    public static Employment employment() {
        return new Employment(40, new BigDecimal("3000.00"), 5, "123456");
    }

    public static Schedule schedule(PatientID patient, DoctorID doctor) {
        return new Schedule(MORNING, patient, doctor, null, UrgencyStatus.NOT_URGENT, "Fever");
    }

    public static Appointment appointment(PatientID patient, DoctorID doctor) {
        return Appointment.newAppointment(schedule(patient, doctor));
    }

    public static VitalSigns vitalSigns() {
        return new VitalSigns(new BigDecimal("12.8"), new BigDecimal("36.5"), 170, 70);
    }

    public static Conclusion conclusion() {
        return new Conclusion("Flu", "Paracetamol 500mg", "Blood count", "Rest for three days");
    }

    public static Diagnosis diagnosis(Appointment appointment) {
        return Diagnosis.newDiagnosis(appointment.id(), vitalSigns(), "Mild fever", conclusion());
    }

    public static User user(Role... roles) {
        return User.newUser("user" + SEQUENCE.incrementAndGet(), "hash", Set.of(roles));
    }

    public static List<String> errorsOf(AggregateRoot<?> entity) {
        Notification notification = Notification.create();
        entity.validate(notification);
        return notification.getErrors().stream()
                .map(error -> error.field() + " " + error.message())
                .toList();
    }

    private static int checkDigit(String digits) {
        int sum = IntStream.range(0, digits.length())
                .map(index -> (digits.charAt(index) - '0') * (digits.length() + 1 - index))
                .sum();
        return sum * 10 % 11 % 10;
    }
}
