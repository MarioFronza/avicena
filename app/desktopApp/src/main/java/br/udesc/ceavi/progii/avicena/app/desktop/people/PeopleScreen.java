package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.app.PagedSearch;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Dialogs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.DocumentChanges;
import br.udesc.ceavi.progii.avicena.app.desktop.components.FormSubmission;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable.Column;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Screen;
import br.udesc.ceavi.progii.avicena.app.desktop.components.ScreenFrame;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.Timer;

public final class PeopleScreen<REQUEST, RESPONSE> implements Screen {

    private static final int PAGE_SIZE = 20;

    private final PeopleSection<REQUEST, RESPONSE> people;
    private final boolean editable;
    private final Dialogs dialogs;
    private final Map<String, Consumer<PersonSummary>> extras;
    private final PagedSearch<PersonSummary> search;
    private final RecordTable<PersonSummary> table = new RecordTable<>(List.of(
            new Column<>("Name", PersonSummary::name),
            new Column<>("CPF", PersonSummary::cpf),
            new Column<>("Phone", PersonSummary::phone)));
    private final JTextField terms = Inputs.text("Search by name or CPF");
    private final JLabel status = new JLabel();
    private final JButton previous;
    private final JButton next;
    private final ScreenFrame frame;

    public PeopleScreen(
            PeopleSection<REQUEST, RESPONSE> people,
            boolean editable,
            Dialogs dialogs,
            Map<String, Consumer<PersonSummary>> extras) {
        this.people = people;
        this.editable = editable;
        this.dialogs = dialogs;
        this.extras = extras;
        this.search = new PagedSearch<>(people.api()::list, PAGE_SIZE);
        this.previous = Inputs.button("Previous", () -> show(search.previous()));
        this.next = Inputs.button("Next", () -> show(search.next()));
        this.frame = new ScreenFrame(people.heading(), body());
        extras.keySet().forEach(label -> frame.action(label, () -> runAction(label)));
        if (editable)
            frame.action("Delete", this::delete)
                    .action("Edit", this::open)
                    .primary("New " + people.noun(), this::create);
        else frame.action("View", this::open);
        table.onOpen(this::open);
        Timer debounce = new Timer(300, event -> show(search.search(terms.getText())));
        debounce.setRepeats(false);
        terms.getDocument().addDocumentListener(new DocumentChanges(debounce::restart));
        terms.addActionListener(event -> show(search.search(terms.getText())));
    }

    @Override
    public JComponent component() {
        return frame.component();
    }

    @Override
    public void refresh() {
        FormSubmission.run(() -> show(search.reload()), dialogs);
    }

    public void runAction(String label) {
        table.selected().ifPresent(extras.get(label));
    }

    public RecordTable<PersonSummary> table() {
        return table;
    }

    public JTextField terms() {
        return terms;
    }

    public String status() {
        return status.getText();
    }

    public void create() {
        dialogs.edit("New " + people.noun(), people.forms().get(), people.api()::create, null);
        refresh();
    }

    public void open() {
        table.selected().ifPresent(person -> FormSubmission.run(() -> open(person), dialogs));
    }

    public void delete() {
        table.selected()
                .filter(person -> dialogs.confirm("Delete " + person.name() + "? This cannot be undone."))
                .ifPresent(person -> {
                    FormSubmission.run(() -> people.api().delete(person.id()), dialogs);
                    refresh();
                });
    }

    private void open(PersonSummary person) {
        PersonForm<REQUEST, RESPONSE> form = people.forms().get();
        form.fill(people.api().get(person.id()));
        if (editable)
            dialogs.edit(
                    person.name(),
                    form,
                    request -> people.api().update(person.id(), request),
                    () -> people.api().delete(person.id()));
        else {
            form.form().readOnly();
            dialogs.edit(person.name(), form, null, null);
        }
        refresh();
    }

    private JComponent body() {
        JPanel pager = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pager.add(status);
        pager.add(previous);
        pager.add(next);
        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.add(terms, BorderLayout.NORTH);
        body.add(table.component(), BorderLayout.CENTER);
        body.add(pager, BorderLayout.SOUTH);
        return body;
    }

    private void show(Page<PersonSummary> page) {
        table.show(page.items());
        status.setText(search.status());
        previous.setEnabled(search.hasPrevious());
        next.setEnabled(search.hasNext());
    }
}
