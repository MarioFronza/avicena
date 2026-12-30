package br.udesc.ceavi.progii.avicena.app.desktop.components;

import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

public final class DateTimeInput {

    private final JSpinner date = spinner("dd/MM/yyyy", Calendar.DAY_OF_MONTH);
    private final JSpinner time = spinner("HH:mm", Calendar.MINUTE);
    private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));

    public DateTimeInput() {
        panel.add(date);
        panel.add(Box.createHorizontalStrut(8));
        panel.add(time);
    }

    public JComponent component() {
        return panel;
    }

    public void set(LocalDateTime value) {
        Date instant = Date.from(value.atZone(ZoneId.systemDefault()).toInstant());
        date.setValue(instant);
        time.setValue(instant);
    }

    public LocalDateTime get() {
        LocalDate day = toLocal((Date) date.getValue()).toLocalDate();
        LocalTime hour =
                toLocal((Date) time.getValue()).toLocalTime().withSecond(0).withNano(0);
        return day.atTime(hour);
    }

    private static LocalDateTime toLocal(Date value) {
        return LocalDateTime.ofInstant(value.toInstant(), ZoneId.systemDefault());
    }

    private static JSpinner spinner(String pattern, int step) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, step));
        spinner.setEditor(new JSpinner.DateEditor(spinner, pattern));
        return spinner;
    }
}
