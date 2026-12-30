package br.udesc.ceavi.progii.avicena.app.desktop.users;

import br.udesc.ceavi.progii.avicena.api.user.UserAPI;
import br.udesc.ceavi.progii.avicena.api.user.UserResponse;
import br.udesc.ceavi.progii.avicena.app.Labels;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Dialogs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable.Column;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Screen;
import br.udesc.ceavi.progii.avicena.app.desktop.components.ScreenFrame;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JComponent;

public final class UsersScreen implements Screen {

    private static final int ALL = 500;

    private final UserAPI users;
    private final Dialogs dialogs;
    private final RecordTable<UserResponse> table = new RecordTable<>(List.of(
            new Column<>("Username", UserResponse::username),
            new Column<>(
                    "Roles",
                    user -> user.roles().stream().sorted().map(Labels::of).collect(Collectors.joining(", "))),
            new Column<>("Status", user -> user.active() ? "Active" : "Disabled")));
    private final ScreenFrame frame = new ScreenFrame("Users", table.component());

    public UsersScreen(UserAPI users, Dialogs dialogs) {
        this.users = users;
        this.dialogs = dialogs;
        frame.action("Delete", this::delete).action("Edit", this::edit).primary("New user", this::create);
        table.onOpen(this::edit);
    }

    @Override
    public JComponent component() {
        return frame.component();
    }

    @Override
    public void refresh() {
        dialogs.load(() -> users.list(0, ALL, ""), page -> table.show(page.items()));
    }

    public RecordTable<UserResponse> table() {
        return table;
    }

    public void create() {
        dialogs.edit("New user", new UserForm(false), users::create, null);
        refresh();
    }

    public void edit() {
        table.selected().ifPresent(user -> {
            UserForm form = new UserForm(true);
            form.fill(user);
            dialogs.edit(user.username(), form, request -> users.update(user.id(), request), null);
            refresh();
        });
    }

    public void delete() {
        table.selected()
                .filter(user -> dialogs.confirm("Delete the user " + user.username() + "?"))
                .ifPresent(user -> dialogs.run(() -> users.delete(user.id()), this::refresh));
    }
}
