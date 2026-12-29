package br.udesc.ceavi.progii.avicena.app.desktop.agenda;

import br.udesc.ceavi.progii.avicena.api.appointment.AppointmentSummary;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable.Column;
import java.awt.Dimension;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JScrollPane;

public final class PatientHistory {

    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private PatientHistory() {}

    public static JComponent of(List<AppointmentSummary> appointments) {
        RecordTable<AppointmentSummary> table = new RecordTable<>(List.of(
                new Column<>("Date", appointment -> WHEN.format(appointment.scheduledAt())),
                new Column<>("Attended by", AgendaScreen::careTeam),
                new Column<>("Urgency", AppointmentSummary::urgency),
                new Column<>("Symptoms", AppointmentSummary::symptoms)));
        table.getColumnModel().getColumn(2).setCellRenderer(new UrgencyRenderer());
        table.show(appointments.reversed());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(640, 320));
        return scroll;
    }
}
