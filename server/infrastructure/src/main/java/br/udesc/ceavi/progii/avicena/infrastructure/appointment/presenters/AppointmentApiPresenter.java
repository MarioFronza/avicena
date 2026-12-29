package br.udesc.ceavi.progii.avicena.infrastructure.appointment.presenters;

import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentResponse;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentSummary;
import br.udesc.ceavi.progii.avicena.api.appointment.Urgency;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.get.AppointmentOutput;
import br.udesc.ceavi.progii.avicena.application.appointment.retrieve.list.AppointmentListOutput;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.appointment.Schedule;
import br.udesc.ceavi.progii.avicena.domain.appointment.UrgencyStatus;
import br.udesc.ceavi.progii.avicena.infrastructure.api.Values;

public final class AppointmentApiPresenter {

    private AppointmentApiPresenter() {}

    public static AppointmentResponse present(AppointmentOutput output) {
        Schedule schedule = output.schedule();
        return new AppointmentResponse(
                output.id().toString(),
                schedule.scheduledAt(),
                id(schedule.patientId()),
                output.patientName(),
                id(schedule.doctorId()),
                output.doctorName(),
                id(schedule.nurseId()),
                output.nurseName(),
                urgency(schedule.urgency()),
                schedule.symptoms());
    }

    public static AppointmentSummary present(AppointmentListOutput output) {
        return new AppointmentSummary(
                output.id().toString(),
                output.scheduledAt(),
                output.patientName(),
                output.doctorName(),
                output.nurseName(),
                urgency(output.urgency()),
                output.symptoms());
    }

    private static Urgency urgency(UrgencyStatus urgency) {
        return Values.convert(urgency, Urgency.class);
    }

    private static String id(Identifier id) {
        return Values.text(id);
    }
}
