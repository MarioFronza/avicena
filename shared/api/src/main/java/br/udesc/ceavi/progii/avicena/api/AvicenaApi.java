package br.udesc.ceavi.progii.avicena.api;

import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentAPI;
import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisAPI;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorAPI;
import br.udesc.ceavi.progii.avicena.api.nurse.NurseAPI;
import br.udesc.ceavi.progii.avicena.api.patient.PatientAPI;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistAPI;
import br.udesc.ceavi.progii.avicena.api.session.SessionAPI;
import br.udesc.ceavi.progii.avicena.api.user.UserAPI;

public record AvicenaApi(
        SessionAPI sessions,
        UserAPI users,
        PatientAPI patients,
        DoctorAPI doctors,
        NurseAPI nurses,
        ReceptionistAPI receptionists,
        AppointmentAPI appointments,
        DiagnosisAPI diagnoses) {}
