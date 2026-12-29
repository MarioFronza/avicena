package br.udesc.ceavi.progii.avicena.app.desktop.components;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public abstract class Screen extends JPanel {

    protected final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    protected final JLabel title = new JLabel();

    protected Screen(String heading) {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        title.setText(heading);
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize2D() + 8));
        JPanel header = new JPanel(new BorderLayout());
        header.add(title, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
    }

    public abstract void refresh();

    protected JButton action(String label, Runnable onClick) {
        JButton button = new JButton(label);
        button.addActionListener(event -> onClick.run());
        actions.add(button);
        return button;
    }

    protected static JButton primary(JButton button) {
        button.putClientProperty("JButton.buttonType", "default");
        button.putClientProperty("FlatLaf.styleClass", "default");
        return button;
    }
}
