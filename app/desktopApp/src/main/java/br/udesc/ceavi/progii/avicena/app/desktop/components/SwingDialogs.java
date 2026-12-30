package br.udesc.ceavi.progii.avicena.app.desktop.components;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.app.FieldErrors;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class SwingDialogs implements Dialogs {

    private final Component owner;
    private final Tasks tasks;

    public SwingDialogs(Component owner) {
        this.owner = owner;
        this.tasks = Tasks.swing(this::error);
    }

    @Override
    public <T> void load(Supplier<T> work, Consumer<T> done) {
        tasks.load(work, done);
    }

    @Override
    public void run(Runnable work, Runnable done) {
        tasks.run(work, done);
    }

    @Override
    public <T> void attempt(Supplier<T> work, Consumer<T> done, Consumer<ApiException> failed) {
        tasks.attempt(work, done, failed);
    }

    @Override
    public <REQUEST> void edit(String title, EditorForm<REQUEST> form, Consumer<REQUEST> save, Runnable delete) {
        JDialog dialog = dialog(title);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        Optional.ofNullable(delete).map(remove -> deleteButton(dialog, remove)).ifPresent(buttons::add);
        buttons.add(Inputs.button(save == null ? "Close" : "Cancel", dialog::dispose));
        Optional.ofNullable(save).map(store -> saveButton(dialog, form, store)).ifPresent(buttons::add);
        open(dialog, form.component(), buttons);
    }

    @Override
    public void show(String title, JComponent content) {
        JDialog dialog = dialog(title);
        JButton close = Inputs.button("Close", dialog::dispose);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(close);
        dialog.getRootPane().setDefaultButton(close);
        open(dialog, content, buttons);
    }

    @Override
    public boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(owner, message, "Avicena", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    @Override
    public void error(ApiException exception) {
        JOptionPane.showMessageDialog(owner, FieldErrors.describe(exception), "Avicena", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public Optional<Path> saveFile(String suggestedName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(suggestedName));
        chooser.setFileFilter(new FileNameExtensionFilter("PDF document", "pdf"));
        return chooser.showSaveDialog(owner) == JFileChooser.APPROVE_OPTION
                ? Optional.of(chooser.getSelectedFile().toPath())
                : Optional.empty();
    }

    @Override
    public void open(Path file) {
        if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) return;
        try {
            Desktop.getDesktop().open(file.toFile());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(owner, "Saved to " + file, "Avicena", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private JDialog dialog(String title) {
        Window window = owner instanceof Window self ? self : SwingUtilities.getWindowAncestor(owner);
        JDialog dialog = new JDialog(window, title);
        dialog.setModal(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        return dialog;
    }

    private JButton deleteButton(JDialog dialog, Runnable delete) {
        JButton remove = Inputs.button("Delete", () -> {
            if (confirm("Delete this record? This cannot be undone.")) tasks.run(delete, dialog::dispose);
        });
        remove.putClientProperty("JButton.buttonType", "borderless");
        return remove;
    }

    private <REQUEST> JButton saveButton(JDialog dialog, EditorForm<REQUEST> form, Consumer<REQUEST> save) {
        JButton confirm = new JButton("Save");
        confirm.addActionListener(event -> {
            confirm.setEnabled(false);
            tasks.submit(form, save, saved -> {
                if (saved) dialog.dispose();
                else confirm.setEnabled(true);
            });
        });
        dialog.getRootPane().setDefaultButton(confirm);
        return confirm;
    }

    private void open(JDialog dialog, JComponent content, JPanel buttons) {
        buttons.setBorder(BorderFactory.createEmptyBorder(8, 16, 12, 16));
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        dialog.getContentPane().setLayout(new BorderLayout());
        dialog.getContentPane().add(scroll, BorderLayout.CENTER);
        dialog.getContentPane().add(buttons, BorderLayout.SOUTH);
        dialog.pack();
        dialog.setSize(Math.max(dialog.getWidth(), 520), Math.min(dialog.getHeight(), 720));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }
}
