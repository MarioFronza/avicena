package br.udesc.ceavi.progii.avicena.app.desktop.session;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.api.session.Session;
import br.udesc.ceavi.progii.avicena.app.Authentication;
import br.udesc.ceavi.progii.avicena.app.FieldErrors;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Form;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class SignInPanel extends JPanel {

    private final Authentication authentication;
    private final Consumer<Session> onSignIn;
    private final boolean setup;
    private final Form form = new Form();
    private final JTextField username;
    private final JPasswordField password;
    private final JPasswordField confirmation;
    private final JButton submit;

    public SignInPanel(Authentication authentication, boolean setup, Consumer<Session> onSignIn) {
        super(new GridBagLayout());
        this.authentication = authentication;
        this.setup = setup;
        this.onSignIn = onSignIn;
        username = form.field("username", "Username", Inputs.text(setup ? "Administrator username" : ""));
        password = form.field("password", "Password", Inputs.password(setup ? "At least 8 characters" : ""));
        confirmation = setup ? form.field("confirmation", "Confirm password", Inputs.password("")) : null;
        submit = new JButton(setup ? "Create administrator" : "Sign in");
        submit.putClientProperty("JButton.buttonType", "default");
        submit.addActionListener(event -> submit());

        JLabel title = new JLabel("Avicena", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize2D() + 14));
        JLabel subtitle = new JLabel(
                setup ? "Welcome! Create the first administrator to get started." : "Sign in to continue.",
                SwingConstants.CENTER);
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);
        header.setOpaque(false);
        form.setOpaque(false);
        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);
        card.add(submit, BorderLayout.SOUTH);
        card.putClientProperty("FlatLaf.style", "arc: 16; background: lighten(@background,3%)");
        add(card);
    }

    public void submit() {
        form.showErrors(Map.of());
        String secret = new String(password.getPassword());
        try {
            onSignIn.accept(
                    setup
                            ? authentication.setUp(username.getText(), secret, new String(confirmation.getPassword()))
                            : authentication.signIn(username.getText(), secret));
        } catch (ApiException exception) {
            Map<String, String> errors = FieldErrors.of(exception);
            if (errors.isEmpty()) form.alert(exception.getMessage());
            else form.showErrors(errors);
            password.setText("");
            if (confirmation != null) confirmation.setText("");
        }
    }

    public JButton submitButton() {
        return submit;
    }

    public JTextField username() {
        return username;
    }

    public JPasswordField password() {
        return password;
    }

    public JPasswordField confirmation() {
        return confirmation;
    }

    public String error() {
        return form.errorOf(null);
    }
}
