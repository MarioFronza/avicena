package br.udesc.ceavi.progii.avicena.application.appointment;

import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.doctor.DoctorGateway;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.patient.PatientGateway;
import br.udesc.ceavi.progii.avicena.domain.validation.ValidationHandler;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;

public class AttendeesValidator extends Validator {

    private final Schedule schedule;
    private final PatientGateway patients;
    private final DoctorGateway doctors;
    private final NurseGateway nurses;

    public AttendeesValidator(
            Schedule schedule,
            PatientGateway patients,
            DoctorGateway doctors,
            NurseGateway nurses,
            ValidationHandler handler) {
        super(handler);
        this.schedule = schedule;
        this.patients = patients;
        this.doctors = doctors;
        this.nurses = nurses;
    }

    @Override
    public void validate() {
        if (schedule.patientId() != null
                && patients.findById(schedule.patientId()).isEmpty()) error("patient", "was not found");
        if (schedule.doctorId() != null && doctors.findById(schedule.doctorId()).isEmpty())
            error("doctor", "was not found");
        if (schedule.nurseId() != null && nurses.findById(schedule.nurseId()).isEmpty())
            error("nurse", "was not found");
    }
}
