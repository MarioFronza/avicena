package br.udesc.ceavi.progii.avicena.app.desktop.components;

import br.udesc.ceavi.progii.avicena.app.Labels;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.UIManager;
import javax.swing.text.JTextComponent;

public class Form extends JPanel {

    private final Map<String, JLabel> errors = new LinkedHashMap<>();
    private final Map<String, JComponent> fields = new LinkedHashMap<>();
    private final JLabel general = errorLabel();
    private int row;

    public Form() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        add(general, constraints(0, row++, 2));
    }

    public void section(String title) {
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, label.getFont().getSize2D() + 1));
        GridBagConstraints header = constraints(0, row++, 2);
        header.insets = new Insets(row > 2 ? 14 : 4, 0, 2, 0);
        add(label, header);
        add(new JSeparator(), constraints(0, row++, 2));
    }

    public <C extends JComponent> C field(String key, String label, C component) {
        GridBagConstraints caption = constraints(0, row, 1);
        caption.weightx = 0;
        caption.insets = new Insets(6, 0, 0, 12);
        caption.anchor = component instanceof JScrollPane ? GridBagConstraints.NORTHWEST : GridBagConstraints.WEST;
        add(new JLabel(label), caption);
        GridBagConstraints input = constraints(1, row++, 1);
        input.insets = new Insets(6, 0, 0, 0);
        add(component, input);
        JLabel error = errorLabel();
        add(error, constraints(1, row++, 1));
        errors.put(key, error);
        fields.put(key, component);
        return component;
    }

    public void showErrors(Map<String, String> messages) {
        errors.forEach((key, label) -> label.setText(messages.getOrDefault(key, "")));
        String others = messages.entrySet().stream()
                .filter(entry -> !errors.containsKey(entry.getKey()))
                .map(entry -> Labels.of(entry.getKey()) + " " + entry.getValue())
                .collect(Collectors.joining("; "));
        general.setText(others);
        general.setVisible(!others.isEmpty());
        if (!messages.isEmpty()) {
            fields.entrySet().stream()
                    .filter(entry -> messages.containsKey(entry.getKey()))
                    .findFirst()
                    .ifPresent(entry -> entry.getValue().requestFocusInWindow());
        }
    }

    public void alert(String message) {
        general.setText(message);
        general.setVisible(true);
    }

    public String errorOf(String key) {
        return key == null ? general.getText() : errors.get(key).getText();
    }

    public void readOnly() {
        fields.values().forEach(Form::lock);
    }

    private static void lock(JComponent component) {
        if (component instanceof JScrollPane scroll)
            lock((JComponent) scroll.getViewport().getView());
        else if (component instanceof JTextComponent text) text.setEditable(false);
        else component.setEnabled(false);
    }

    private static JLabel errorLabel() {
        JLabel label = new JLabel();
        Color color = UIManager.getColor("Component.error.focusedBorderColor");
        label.setForeground(color == null ? new Color(0xC62828) : color);
        label.setFont(label.getFont().deriveFont(label.getFont().getSize2D() - 1));
        return label;
    }

    private static GridBagConstraints constraints(int x, int y, int width) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = x;
        constraints.gridy = y;
        constraints.gridwidth = width;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
        return constraints;
    }
}
