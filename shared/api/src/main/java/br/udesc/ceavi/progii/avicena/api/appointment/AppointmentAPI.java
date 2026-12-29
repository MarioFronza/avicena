package br.udesc.ceavi.progii.avicena.api.appointment;

import java.time.LocalDate;
import java.util.List;

public interface AppointmentAPI {

    String create(AppointmentRequest request);

    void update(String id, AppointmentRequest request);

    void delete(String id);

    AppointmentResponse get(String id);

    List<AppointmentSummary> listByDate(LocalDate date);

    List<AppointmentSummary> listByPatient(String patientId);
}
