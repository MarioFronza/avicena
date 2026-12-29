package br.udesc.ceavi.progii.avicena.app;

import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentAPI;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentSummary;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public final class Agenda {

    private static final DateTimeFormatter TITLE = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);

    private final AppointmentAPI appointments;
    private final Clock clock;
    private LocalDate date;

    public Agenda(AppointmentAPI appointments, Clock clock) {
        this.appointments = appointments;
        this.clock = clock;
        this.date = LocalDate.now(clock);
    }

    public List<AppointmentSummary> on(LocalDate date) {
        this.date = date;
        return appointments.listByDate(date);
    }

    public List<AppointmentSummary> today() {
        return on(LocalDate.now(clock));
    }

    public List<AppointmentSummary> previousDay() {
        return on(date.minusDays(1));
    }

    public List<AppointmentSummary> nextDay() {
        return on(date.plusDays(1));
    }

    public List<AppointmentSummary> reload() {
        return on(date);
    }

    public LocalDate date() {
        return date;
    }

    public String title() {
        String title = TITLE.format(date);
        return date.equals(LocalDate.now(clock)) ? "Today · " + title : title;
    }
}
