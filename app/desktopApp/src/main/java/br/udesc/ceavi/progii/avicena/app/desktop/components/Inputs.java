package br.udesc.ceavi.progii.avicena.app.desktop.components;

import br.udesc.ceavi.progii.avicena.app.Labels;
import java.awt.Component;
import java.util.List;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public final class Inputs {

    private Inputs() {}

    public static JTextField text(String placeholder) {
        JTextField field = new JTextField(24);
        field.putClientProperty("JTextField.placeholderText", placeholder);
        return field;
    }

    public static JPasswordField password(String placeholder) {
        JPasswordField field = new JPasswordField(24);
        field.putClientProperty("JTextField.placeholderText", placeholder);
        return field;
    }

    public static JScrollPane area(JTextArea area) {
        area.setRows(3);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return new JScrollPane(area);
    }

    public static <E extends Enum<E>> JComboBox<E> choice(E[] values, boolean optional) {
        JComboBox<E> combo = new JComboBox<>();
        if (optional) combo.addItem(null);
        for (E value : values) combo.addItem(value);
        combo.setRenderer(renderer(value -> Labels.of((Enum<?>) value)));
        return combo;
    }

    public static JComboBox<Option> options(List<Option> options, boolean optional) {
        JComboBox<Option> combo = new JComboBox<>();
        if (optional) combo.addItem(null);
        options.forEach(combo::addItem);
        combo.setRenderer(renderer(value -> ((Option) value).label()));
        return combo;
    }

    public static void select(JComboBox<Option> combo, String id) {
        combo.setSelectedItem(null);
        for (int i = 0; i < combo.getItemCount(); i++) {
            Option option = combo.getItemAt(i);
            if (option != null && option.id().equals(id)) combo.setSelectedIndex(i);
        }
    }

    public static String selectedId(JComboBox<Option> combo) {
        Option option = (Option) combo.getSelectedItem();
        return option == null ? null : option.id();
    }

    public static String value(JTextField field) {
        return field.getText();
    }

    private static DefaultListCellRenderer renderer(java.util.function.Function<Object, String> label) {
        return new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index, boolean selected, boolean focused) {
                return super.getListCellRendererComponent(
                        list, value == null ? "None" : label.apply(value), index, selected, focused);
            }
        };
    }

    public record Option(String id, String label) {}
}
