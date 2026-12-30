package br.udesc.ceavi.progii.avicena.application.diagnosis.prescription;

import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentStatus;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentStatus.Action;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Prescription;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.PrescriptionPrinter;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorID;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientID;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

public final class DefaultGeneratePrescriptionUseCase implements GeneratePrescriptionUseCase {

    private final UserGateway users;
    private final AppointmentGateway appointments;
    private final DiagnosisGateway diagnoses;
    private final PeopleGateway<Patient, PatientID> patients;
    private final PeopleGateway<Doctor, DoctorID> doctors;
    private final PrescriptionPrinter printer;
    private final Clock clock;

    public DefaultGeneratePrescriptionUseCase(
            UserGateway users,
            AppointmentGateway appointments,
            DiagnosisGateway diagnoses,
            PeopleGateway<Patient, PatientID> patients,
            PeopleGateway<Doctor, DoctorID> doctors,
            PrescriptionPrinter printer,
            Clock clock) {
        this.users = users;
        this.appointments = appointments;
        this.diagnoses = diagnoses;
        this.patients = patients;
        this.doctors = doctors;
        this.printer = printer;
        this.clock = clock;
    }

    @Override
    public GeneratePrescriptionOutput execute(GeneratePrescriptionCommand command) {
        requireDoctor(command.requestedBy());
        Appointment appointment = appointments
                .findById(command.appointmentId())
                .orElseThrow(() -> NotFoundException.with(Appointment.class, command.appointmentId()));
        Diagnosis diagnosis = diagnosisOf(appointment);
        Prescription prescription = prescription(appointment, diagnosis);
        return new GeneratePrescriptionOutput("prescription-" + appointment.id() + ".pdf", printer.print(prescription));
    }

    private void requireDoctor(UserID id) {
        User requester = users.findById(id).orElseThrow(() -> NotFoundException.with(User.class, id));
        if (!requester.can(Role.DOCTOR)) throw DomainException.with("Only a doctor can generate a prescription");
    }

    private Diagnosis diagnosisOf(Appointment appointment) {
        Optional<Diagnosis> diagnosis = diagnoses.findByAppointment(appointment.id());
        AppointmentStatus.of(diagnosis.isPresent()).require(Action.PRESCRIBE);
        return diagnosis
                .filter(found -> found.conclusion().prescribesMedication())
                .orElseThrow(() -> DomainException.with("The diagnosis prescribes no medication"));
    }

    private Prescription prescription(Appointment appointment, Diagnosis diagnosis) {
        PatientID patientId = appointment.schedule().patientId();
        DoctorID doctorId = Optional.ofNullable(appointment.schedule().doctorId())
                .orElseThrow(() -> DomainException.with("A prescription needs the doctor of the appointment"));
        Patient patient =
                patients.findById(patientId).orElseThrow(() -> NotFoundException.with(Patient.class, patientId));
        Doctor doctor = doctors.findById(doctorId).orElseThrow(() -> NotFoundException.with(Doctor.class, doctorId));
        return new Prescription(
                LocalDate.now(clock),
                patient.person().name(),
                patient.person().cpf().formatted(),
                doctor.person().name(),
                doctor.crm(),
                diagnosis.conclusion().disease(),
                diagnosis.conclusion().medications(),
                diagnosis.notes());
    }
}
