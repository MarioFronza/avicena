package br.udesc.ceavi.progii.avicena.app.desktop.users;

import br.udesc.ceavi.progii.avicena.api.user.Role;
import br.udesc.ceavi.progii.avicena.api.user.UserRequest;
import br.udesc.ceavi.progii.avicena.api.user.UserResponse;
import br.udesc.ceavi.progii.avicena.app.Labels;
import br.udesc.ceavi.progii.avicena.app.desktop.components.EditorForm;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Form;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import java.awt.FlowLayout;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public final class UserForm implements EditorForm<UserRequest> {

    private final Form form = new Form();
    private final JTextField username;
    private final JPasswordField password;
    private final Map<Role, JCheckBox> roles = new EnumMap<>(Role.class);
    private final JCheckBox active = new JCheckBox("Can sign in", true);

    public UserForm(boolean existing) {
        form.section("Account");
        username = form.field("username", "Username", Inputs.text("No spaces"));
        password = form.field(
                "password",
                "Password",
                Inputs.password(existing ? "Leave blank to keep the current password" : "At least 8 characters"));
        JPanel boxes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        Arrays.stream(Role.values())
                .forEach(role -> boxes.add(roles.computeIfAbsent(role, key -> new JCheckBox(Labels.of(key)))));
        form.section("Access");
        form.field("roles", "Roles", boxes);
        form.field("active", "Status", active);
        if (existing) username.setEditable(false);
    }

    public void fill(UserResponse user) {
        username.setText(user.username());
        roles.forEach((role, box) -> box.setSelected(user.roles().contains(role)));
        active.setSelected(user.active());
    }

    public void check(Role role) {
        roles.get(role).setSelected(true);
    }

    @Override
    public UserRequest request() {
        Set<Role> selected = roles.entrySet().stream()
                .filter(entry -> entry.getValue().isSelected())
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Role.class)));
        return new UserRequest(username.getText(), new String(password.getPassword()), selected, active.isSelected());
    }

    @Override
    public JComponent component() {
        return form.component();
    }

    @Override
    public void showErrors(Map<String, String> errors) {
        form.showErrors(errors);
    }
}
