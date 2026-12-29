package br.udesc.ceavi.progii.avicena.app.desktop.agenda;

import br.udesc.ceavi.progii.avicena.api.appointment.Urgency;
import br.udesc.ceavi.progii.avicena.app.Labels;
import java.awt.Color;
import java.awt.Component;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class UrgencyRenderer extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object value, boolean selected, boolean focused, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, focused, row, column);
        if (value instanceof Urgency urgency) {
            label.setText("● " + Labels.of(urgency));
            if (!selected) label.setForeground(color(urgency));
        }
        return label;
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
