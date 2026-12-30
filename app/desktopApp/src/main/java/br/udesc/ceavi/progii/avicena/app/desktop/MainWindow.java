package br.udesc.ceavi.progii.avicena.app.desktop;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.app.Authentication;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Dialogs;
import br.udesc.ceavi.progii.avicena.app.desktop.session.SignInPanel;
import java.awt.Dimension;
import java.time.Clock;
import java.util.function.Function;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.WindowConstants;

public final class MainWindow {

    private final JFrame frame = new JFrame("Avicena");
    private final AvicenaApi api;
    private final Authentication authentication;
    private final Clock clock;
    private final Dialogs dialogs;

    public MainWindow(AvicenaApi api, Clock clock, Function<JFrame, Dialogs> dialogs) {
        this.api = api;
        this.authentication = new Authentication(api.users(), api.sessions());
        this.clock = clock;
        this.dialogs = dialogs.apply(frame);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(960, 640));
        frame.setIconImage(new ImageIcon(MainWindow.class.getResource("/images/avicena.png")).getImage());
        signIn();
        frame.setLocationRelativeTo(null);
    }

    public void open() {
        frame.setVisible(true);
    }

    public void signIn() {
        dialogs.load(authentication::needsSetup, setup -> {
            SignInPanel panel = new SignInPanel(authentication, setup, dialogs, this::enter);
            show(panel.component());
            frame.getRootPane().setDefaultButton(panel.submitButton());
        });
    }

    public void enter(Session session) {
        frame.getRootPane().setDefaultButton(null);
        show(new Workspace(api, session, clock, dialogs, this::signIn).component());
    }

    private void show(JComponent view) {
        frame.setContentPane(view);
        frame.revalidate();
        frame.repaint();
    }
}
