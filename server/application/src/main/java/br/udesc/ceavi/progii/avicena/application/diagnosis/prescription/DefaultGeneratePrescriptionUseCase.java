package br.udesc.ceavi.progii.avicena.application.diagnosis.prescription;

import br.udesc.ceavi.progii.avicena.domain.appointment.Appointment;
import br.udesc.ceavi.progii.avicena.domain.appointment.AppointmentGateway;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Diagnosis;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.DiagnosisGateway;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.Prescription;
import br.udesc.ceavi.progii.avicena.domain.diagnosis.PrescriptionPrinter;
import br.udesc.ceavi.progii.avicena.domain.doctor.Doctor;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.exceptions.DomainException;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.patient.Patient;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import java.time.Clock;
import java.time.LocalDate;

public class DefaultGeneratePrescriptionUseCase extends GeneratePrescriptionUseCase {

    private final UserGateway users;
    private final AppointmentGateway appointments;
    private final DiagnosisGateway diagnoses;
    private final PatientGateway patients;
    private final DoctorGateway doctors;
    private final PrescriptionPrinter printer;
    private final Clock clock;

    public DefaultGeneratePrescriptionUseCase(
            UserGateway users,
            AppointmentGateway appointments,
            DiagnosisGateway diagnoses,
            PatientGateway patients,
            DoctorGateway doctors,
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
        User requester = users.findById(command.requestedBy())
                .orElseThrow(() -> NotFoundException.with(User.class, command.requestedBy()));
        if (!requester.can(Role.DOCTOR)) throw DomainException.with("Only a doctor can generate a prescription");
        Appointment appointment = appointments
                .findById(command.appointmentId())
                .orElseThrow(() -> NotFoundException.with(Appointment.class, command.appointmentId()));
        Diagnosis diagnosis = diagnoses
                .findByAppointment(appointment.getId())
                .orElseThrow(() -> DomainException.with("The appointment has no diagnosis yet"));
        if (!diagnosis.getConclusion().prescribesMedication())
            throw DomainException.with("The diagnosis prescribes no medication");
        if (appointment.getDoctorId() == null)
            throw DomainException.with("A prescription needs the doctor of the appointment");
        Patient patient = patients.findById(appointment.getPatientId())
                .orElseThrow(() -> NotFoundException.with(Patient.class, appointment.getPatientId()));
        Doctor doctor = doctors.findById(appointment.getDoctorId())
                .orElseThrow(() -> NotFoundException.with(Doctor.class, appointment.getDoctorId()));
        Prescription prescription = new Prescription(
                LocalDate.now(clock),
                patient.getPerson().name(),
                patient.getPerson().cpf().formatted(),
                doctor.getPerson().name(),
                doctor.getCrm(),
                diagnosis.getConclusion().disease(),
                diagnosis.getConclusion().medications(),
                diagnosis.getNotes());
        return new GeneratePrescriptionOutput(
                "prescription-" + appointment.getId() + ".pdf", printer.print(prescription));
    }
}
