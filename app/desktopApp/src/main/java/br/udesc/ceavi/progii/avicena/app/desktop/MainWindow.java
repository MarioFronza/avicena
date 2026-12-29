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

public class MainWindow extends JFrame {

    private final AvicenaApi api;
    private final Authentication authentication;
    private final Clock clock;
    private final Dialogs dialogs;

    public MainWindow(AvicenaApi api, Clock clock, Function<JFrame, Dialogs> dialogs) {
        super("Avicena");
        this.api = api;
        this.authentication = new Authentication(api.users(), api.sessions());
        this.clock = clock;
        this.dialogs = dialogs.apply(this);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 640));
        setIconImage(new ImageIcon(MainWindow.class.getResource("/images/avicena.png")).getImage());
        signIn();
        setLocationRelativeTo(null);
    }

    public void signIn() {
        SignInPanel panel = new SignInPanel(authentication, authentication.needsSetup(), this::enter);
        show(panel);
        getRootPane().setDefaultButton(panel.submitButton());
    }

    public void enter(Session session) {
        getRootPane().setDefaultButton(null);
        show(new Workspace(api, session, clock, dialogs, this::signIn));
    }

    private void show(JComponent view) {
        setContentPane(view);
        revalidate();
        repaint();
    }
}
