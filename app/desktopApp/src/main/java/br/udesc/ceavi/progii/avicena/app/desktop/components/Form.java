package br.udesc.ceavi.progii.avicena.app.desktop.components;

import br.udesc.ceavi.progii.avicena.app.Labels;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.UIManager;
import javax.swing.text.JTextComponent;

public final class Form {

    private final JPanel panel = new JPanel(new GridBagLayout());
    private final Map<String, JLabel> errors = new LinkedHashMap<>();
    private final Map<String, JComponent> fields = new LinkedHashMap<>();
    private final JLabel general = errorLabel();
    private int row;

    public Form() {
        panel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        panel.add(general, constraints(0, row++, 2));
    }

    public JComponent component() {
        return panel;
    }

    public void section(String title) {
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, label.getFont().getSize2D() + 1));
        GridBagConstraints header = constraints(0, row++, 2);
        header.insets = new Insets(row > 2 ? 14 : 4, 0, 2, 0);
        panel.add(label, header);
        panel.add(new JSeparator(), constraints(0, row++, 2));
    }

    public <C extends JComponent> C field(String key, String label, C component) {
        GridBagConstraints caption = constraints(0, row, 1);
        caption.weightx = 0;
        caption.insets = new Insets(6, 0, 0, 12);
        caption.anchor = component instanceof JScrollPane ? GridBagConstraints.NORTHWEST : GridBagConstraints.WEST;
        panel.add(new JLabel(label), caption);
        GridBagConstraints input = constraints(1, row++, 1);
        input.insets = new Insets(6, 0, 0, 0);
        panel.add(component, input);
        JLabel error = errorLabel();
        panel.add(error, constraints(1, row++, 1));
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
        fields.entrySet().stream()
                .filter(entry -> messages.containsKey(entry.getKey()))
                .findFirst()
                .ifPresent(entry -> entry.getValue().requestFocusInWindow());
    }

    public void alert(String message) {
        general.setText(message);
        general.setVisible(true);
    }

    public String errorOf(String key) {
        return Optional.ofNullable(key).map(errors::get).orElse(general).getText();
    }

    public void readOnly() {
        fields.values().forEach(Form::lock);
    }

    private static void lock(Component component) {
        switch (component) {
            case JScrollPane scroll -> lock(scroll.getViewport().getView());
            case JTextComponent text -> text.setEditable(false);
            case JPanel group -> Arrays.stream(group.getComponents()).forEach(Form::lock);
            default -> component.setEnabled(false);
        }
    }

    private static JLabel errorLabel() {
        JLabel label = new JLabel();
        label.setForeground(Optional.ofNullable(UIManager.getColor("Component.error.focusedBorderColor"))
                .orElse(new Color(0xC62828)));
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
