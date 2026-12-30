package br.udesc.ceavi.progii.avicena.app.desktop.components;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

public final class ScreenFrame {

    private final JPanel panel = new JPanel(new BorderLayout(0, 12));
    private final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    public ScreenFrame(String heading, JComponent body) {
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel title = new JLabel(heading);
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize2D() + 8));
        JPanel header = new JPanel(new BorderLayout());
        header.add(title, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
    }

    public ScreenFrame action(String label, Runnable onClick) {
        actions.add(Inputs.button(label, onClick));
        return this;
    }

    public ScreenFrame primary(String label, Runnable onClick) {
        JButton button = Inputs.button(label, onClick);
        button.putClientProperty("JButton.buttonType", "default");
        button.putClientProperty("FlatLaf.styleClass", "default");
        actions.add(button);
        return this;
    }

    public JComponent component() {
        return panel;
    }
}
