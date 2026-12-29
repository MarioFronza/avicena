package br.udesc.ceavi.progii.avicena.app.desktop.components;

import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import javax.swing.Box;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;

public class DateTimeInput extends JPanel {

    private final JSpinner date = spinner("dd/MM/yyyy", Calendar.DAY_OF_MONTH);
    private final JSpinner time = spinner("HH:mm", Calendar.MINUTE);

    public DateTimeInput() {
        super(new FlowLayout(FlowLayout.LEFT, 0, 0));
        add(date);
        add(Box.createHorizontalStrut(8));
        add(time);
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

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        date.setEnabled(enabled);
        time.setEnabled(enabled);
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
