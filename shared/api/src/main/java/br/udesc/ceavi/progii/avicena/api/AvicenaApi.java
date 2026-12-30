package br.udesc.ceavi.progii.avicena.api;

import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentAPI;
import br.udesc.ceavi.progii.avicena.api.diagnosis.DiagnosisAPI;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorRequest;
import br.udesc.ceavi.progii.avicena.api.doctor.DoctorResponse;
import br.udesc.ceavi.progii.avicena.api.nurse.NurseRequest;
import br.udesc.ceavi.progii.avicena.api.nurse.NurseResponse;
import br.udesc.ceavi.progii.avicena.api.patient.PatientRequest;
import br.udesc.ceavi.progii.avicena.api.patient.PatientResponse;
import br.udesc.ceavi.progii.avicena.api.person.PeopleAPI;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistRequest;
import br.udesc.ceavi.progii.avicena.api.receptionist.ReceptionistResponse;
import br.udesc.ceavi.progii.avicena.api.session.SessionAPI;
import br.udesc.ceavi.progii.avicena.api.user.UserAPI;

public record AvicenaApi(
        SessionAPI sessions,
        UserAPI users,
        PeopleAPI<PatientRequest, PatientResponse> patients,
        PeopleAPI<DoctorRequest, DoctorResponse> doctors,
        PeopleAPI<NurseRequest, NurseResponse> nurses,
        PeopleAPI<ReceptionistRequest, ReceptionistResponse> receptionists,
        AppointmentAPI appointments,
        DiagnosisAPI diagnoses) {}
