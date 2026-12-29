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
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public final class SignInPanel {

    private final Consumer<Session> onSignIn;
    private final Form form = new Form();
    private final JPanel panel = new JPanel(new GridBagLayout());
    private final JPasswordField confirmation = Inputs.password("");
    private final JTextField username;
    private final JPasswordField password;
    private final JButton submit;
    private final Supplier<Session> attempt;

    public SignInPanel(Authentication authentication, boolean setup, Consumer<Session> onSignIn) {
        this.onSignIn = onSignIn;
        username = form.field("username", "Username", Inputs.text(setup ? "Administrator username" : ""));
        password = form.field("password", "Password", Inputs.password(setup ? "At least 8 characters" : ""));
        if (setup) form.field("confirmation", "Confirm password", confirmation);
        attempt = setup
                ? () -> authentication.setUp(username.getText(), secret(password), secret(confirmation))
                : () -> authentication.signIn(username.getText(), secret(password));
        submit = Inputs.button(setup ? "Create administrator" : "Sign in", this::submit);
        submit.putClientProperty("JButton.buttonType", "default");
        panel.add(card(setup ? "Welcome! Create the first administrator to get started." : "Sign in to continue."));
    }

    public JComponent component() {
        return panel;
    }

    public void submit() {
        form.showErrors(Map.of());
        try {
            onSignIn.accept(attempt.get());
        } catch (ApiException exception) {
            reject(exception);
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

    private void reject(ApiException exception) {
        Map<String, String> errors = FieldErrors.of(exception);
        if (errors.isEmpty()) form.alert(exception.getMessage());
        else form.showErrors(errors);
        password.setText("");
        confirmation.setText("");
    }

    private JPanel card(String subtitle) {
        JLabel title = new JLabel("Avicena", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, title.getFont().getSize2D() + 14));
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.add(title, BorderLayout.NORTH);
        header.add(new JLabel(subtitle, SwingConstants.CENTER), BorderLayout.SOUTH);
        header.setOpaque(false);
        form.component().setOpaque(false);
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        card.add(header, BorderLayout.NORTH);
        card.add(form.component(), BorderLayout.CENTER);
        card.add(submit, BorderLayout.SOUTH);
        card.putClientProperty("FlatLaf.style", "arc: 16; background: lighten(@background,3%)");
        return card;
    }

    private static String secret(JPasswordField field) {
        return new String(field.getPassword());
    }
}
