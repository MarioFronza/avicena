package br.udesc.ceavi.progii.avicena.app;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentAPI;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentRequest;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentResponse;
import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentSummary;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class AgendaTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 8, 5);

    private final List<LocalDate> asked = new ArrayList<>();
    private final Agenda agenda =
            new Agenda(new DatesOnly(), Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC));

    @Test
    void movesDayByDayAndBackToToday() {
        agenda.today();
        agenda.nextDay();
        agenda.nextDay();
        agenda.previousDay();
        agenda.today();

        assertEquals(List.of(TODAY, TODAY.plusDays(1), TODAY.plusDays(2), TODAY.plusDays(1), TODAY), asked);
    }

    @Test
    void titleNamesTheDayAndMarksToday() {
        agenda.today();
        assertEquals("Today · Wednesday, 5 August 2026", agenda.title());

        agenda.nextDay();
        assertEquals("Thursday, 6 August 2026", agenda.title());
    }

    private class DatesOnly implements AppointmentAPI {

        @Override
        public List<AppointmentSummary> listByDate(LocalDate date) {
            asked.add(date);
            return List.of();
        }

        @Override
        public String create(AppointmentRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void update(String id, AppointmentRequest request) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void delete(String id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public AppointmentResponse get(String id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<AppointmentSummary> listByPatient(String patientId) {
            throw new UnsupportedOperationException();
        }
    }
}
