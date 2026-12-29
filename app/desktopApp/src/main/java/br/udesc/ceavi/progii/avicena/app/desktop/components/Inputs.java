package br.udesc.ceavi.progii.avicena.app.desktop.components;

import br.udesc.ceavi.progii.avicena.app.Labels;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.IntStream;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;

public final class Inputs {

    private Inputs() {}

    public record Option(String id, String label) {}

    public static JTextField text(String placeholder) {
        return placeholder(new JTextField(24), placeholder);
    }

    public static JPasswordField password(String placeholder) {
        return placeholder(new JPasswordField(24), placeholder);
    }

    public static JButton button(String label, Runnable onClick) {
        JButton button = new JButton(label);
        button.addActionListener(event -> onClick.run());
        return button;
    }

    public static JScrollPane area(JTextArea area) {
        area.setRows(3);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return new JScrollPane(area);
    }

    public static <E extends Enum<E>> JComboBox<E> choice(E[] values, boolean optional) {
        return combo(Arrays.asList(values), optional, Labels::of);
    }

    public static JComboBox<Option> options(List<Option> options, boolean optional) {
        return combo(options, optional, Option::label);
    }

    public static void select(JComboBox<Option> combo, String id) {
        combo.setSelectedItem(IntStream.range(0, combo.getItemCount())
                .mapToObj(combo::getItemAt)
                .filter(Objects::nonNull)
                .filter(option -> option.id().equals(id))
                .findFirst()
                .orElse(null));
    }

    public static String selectedId(JComboBox<Option> combo) {
        return Optional.ofNullable((Option) combo.getSelectedItem())
                .map(Option::id)
                .orElse(null);
    }

    private static <T extends JTextField> T placeholder(T field, String placeholder) {
        field.putClientProperty("JTextField.placeholderText", placeholder);
        return field;
    }

    private static <T> JComboBox<T> combo(List<T> items, boolean optional, Function<T, String> label) {
        JComboBox<T> combo = new JComboBox<>();
        if (optional) combo.addItem(null);
        items.forEach(combo::addItem);
        combo.setRenderer(renderer(label));
        return combo;
    }

    private static <T> ListCellRenderer<T> renderer(Function<T, String> label) {
        DefaultListCellRenderer cells = new DefaultListCellRenderer();
        return (list, value, index, selected, focused) -> cells.getListCellRendererComponent(
                list, Optional.ofNullable(value).map(label).orElse("None"), index, selected, focused);
    }
}
