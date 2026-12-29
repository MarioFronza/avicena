package br.udesc.ceavi.progii.avicena.app.desktop.agenda;

import br.udesc.ceavi.progii.avicena.api.appointment.Urgency;
import br.udesc.ceavi.progii.avicena.app.Labels;
import java.awt.Color;
import javax.swing.JLabel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

public final class UrgencyRenderer {

    private UrgencyRenderer() {}

    public static TableCellRenderer create() {
        DefaultTableCellRenderer cells = new DefaultTableCellRenderer();
        return (table, value, selected, focused, row, column) -> {
            Urgency urgency = (Urgency) value;
            JLabel label = (JLabel) cells.getTableCellRendererComponent(
                    table, "● " + Labels.of(urgency), selected, focused, row, column);
            if (!selected) label.setForeground(color(urgency));
            return label;
        };
    }

    static Color color(Urgency urgency) {
        return switch (urgency) {
            case EMERGENCY -> new Color(0xC62828);
            case URGENT -> new Color(0xEF6C00);
            case SLIGHTLY_URGENT -> new Color(0xF9A825);
            case NOT_URGENT -> new Color(0x2E7D32);
        };
    }
}
