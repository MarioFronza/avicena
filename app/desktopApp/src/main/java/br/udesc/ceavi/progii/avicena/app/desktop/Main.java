package br.udesc.ceavi.progii.avicena.app.desktop;

import br.udesc.ceavi.progii.avicena.app.desktop.components.SwingDialogs;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.Server;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.properties.Settings;
import com.formdev.flatlaf.FlatLightLaf;
import java.nio.file.Path;
import java.time.Clock;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class Main {

    private Main() {}

    public static void main(String[] args) {
        FlatLightLaf.setup();
        try {
            var api = Server.start(Settings.load(Path.of(".env")));
            SwingUtilities.invokeLater(
                    () -> new MainWindow(api, Clock.systemDefaultZone(), SwingDialogs::new).setVisible(true));
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(
                    null, "Avicena could not start:\n" + e.getMessage(), "Avicena", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
