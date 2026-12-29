package br.udesc.ceavi.progii.avicena.app;

import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentAPI;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentSummary;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public record Agenda(AppointmentAPI api, Clock clock, LocalDate date, List<AppointmentSummary> appointments) {

    private static final DateTimeFormatter TITLE = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH);

    public Agenda {
        appointments = List.copyOf(appointments);
    }

    public static Agenda of(AppointmentAPI api, Clock clock) {
        return new Agenda(api, clock, LocalDate.now(clock), List.of());
    }

    public Agenda on(LocalDate day) {
        return new Agenda(api, clock, day, api.listByDate(day));
    }

    public Agenda today() {
        return on(LocalDate.now(clock));
    }

    public Agenda previousDay() {
        return on(date.minusDays(1));
    }

    public Agenda nextDay() {
        return on(date.plusDays(1));
    }

    public Agenda reload() {
        return on(date);
    }

    public String title() {
        String title = TITLE.format(date);
        return date.equals(LocalDate.now(clock)) ? "Today · " + title : title;
    }
}
