package br.udesc.ceavi.progii.avicena.app.desktop.users;

import br.udesc.ceavi.progii.avicena.api.user.UserAPI;
import br.udesc.ceavi.progii.avicena.api.user.UserResponse;
import br.udesc.ceavi.progii.avicena.app.Labels;
import br.udesc.ceavi.progii.avicena.app.PagedSearch;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Dialogs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.FormSubmission;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable.Column;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Screen;
import java.awt.BorderLayout;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JScrollPane;

public class UsersScreen extends Screen {

    private final UserAPI users;
    private final Dialogs dialogs;
    private final PagedSearch<UserResponse> search;
    private final RecordTable<UserResponse> table = new RecordTable<>(List.of(
            new Column<>("Username", UserResponse::username),
            new Column<>(
                    "Roles",
                    user -> user.roles().stream().sorted().map(Labels::of).collect(Collectors.joining(", "))),
            new Column<>("Status", user -> user.active() ? "Active" : "Disabled")));

    public UsersScreen(UserAPI users, Dialogs dialogs) {
        super("Users");
        this.users = users;
        this.dialogs = dialogs;
        this.search = new PagedSearch<>(users::list, 500);
        action("Delete", this::delete);
        action("Edit", this::edit);
        primary(action("New user", this::create));
        table.onOpen(this::edit);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        FormSubmission.run(() -> table.show(search.search("").items()), dialogs);
    }

    public RecordTable<UserResponse> table() {
        return table;
    }

    public void create() {
        dialogs.edit("New user", new UserForm(false), request -> users.create(request), null);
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
                .ifPresent(user -> {
                    FormSubmission.run(() -> users.delete(user.id()), dialogs);
                    refresh();
                });
    }
}
