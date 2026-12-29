package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.Page;
import br.udesc.ceavi.progii.avicena.api.person.PeopleAPI;
import br.udesc.ceavi.progii.avicena.api.person.PersonSummary;
import br.udesc.ceavi.progii.avicena.app.PagedSearch;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Dialogs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.DocumentChanges;
import br.udesc.ceavi.progii.avicena.app.desktop.components.FormSubmission;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Inputs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable;
import br.udesc.ceavi.progii.avicena.app.desktop.components.RecordTable.Column;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Screen;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.Timer;

public class PeopleScreen<REQUEST, RESPONSE> extends Screen {

    private static final int PAGE_SIZE = 20;

    private final String noun;
    private final PeopleAPI<REQUEST, RESPONSE> api;
    private final Supplier<PersonForm<REQUEST, RESPONSE>> forms;
    private final boolean editable;
    private final Dialogs dialogs;
    private final PagedSearch<PersonSummary> search;
    private final RecordTable<PersonSummary> table = new RecordTable<>(List.of(
            new Column<>("Name", PersonSummary::name),
            new Column<>("CPF", PersonSummary::cpf),
            new Column<>("Phone", PersonSummary::phone)));
    private final JTextField terms = Inputs.text("Search by name or CPF");
    private final JLabel status = new JLabel();
    private final JButton previous = new JButton("Previous");
    private final JButton next = new JButton("Next");
    private final Map<String, Consumer<PersonSummary>> extra = new HashMap<>();

    public PeopleScreen(
            String heading,
            String noun,
            PeopleAPI<REQUEST, RESPONSE> api,
            Supplier<PersonForm<REQUEST, RESPONSE>> forms,
            boolean editable,
            Dialogs dialogs) {
        super(heading);
        this.noun = noun;
        this.api = api;
        this.forms = forms;
        this.editable = editable;
        this.dialogs = dialogs;
        this.search = new PagedSearch<>(api::list, PAGE_SIZE);
        if (editable) {
            action("Delete", this::delete);
            action("Edit", this::open);
            primary(action("New " + noun, this::create));
        } else action("View", this::open);
        table.onOpen(this::open);

        Timer debounce = new Timer(300, event -> show(search.search(terms.getText())));
        debounce.setRepeats(false);
        terms.getDocument().addDocumentListener(new DocumentChanges(debounce::restart));
        terms.addActionListener(event -> show(search.search(terms.getText())));
        previous.addActionListener(event -> show(search.previous()));
        next.addActionListener(event -> show(search.next()));

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(terms, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel pager = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pager.add(status);
        pager.add(previous);
        pager.add(next);
        center.add(pager, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    public void addAction(String label, Consumer<PersonSummary> action) {
        extra.put(label, action);
        JButton button = new JButton(label);
        button.addActionListener(event -> runAction(label));
        actions.add(button, 0);
    }

    public void runAction(String label) {
        table.selected().ifPresent(extra.get(label));
    }

    @Override
    public void refresh() {
        FormSubmission.run(() -> show(search.reload()), dialogs);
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
        PersonForm<REQUEST, RESPONSE> form = forms.get();
        dialogs.edit("New " + noun, form, request -> api.create(request), null);
        refresh();
    }

    public void open() {
        table.selected()
                .ifPresent(person -> FormSubmission.run(
                        () -> {
                            PersonForm<REQUEST, RESPONSE> form = forms.get();
                            form.fill(api.get(person.id()));
                            if (!editable) form.form().readOnly();
                            dialogs.edit(
                                    person.name(),
                                    form,
                                    editable ? request -> api.update(person.id(), request) : null,
                                    editable ? () -> api.delete(person.id()) : null);
                            refresh();
                        },
                        dialogs));
    }

    public void delete() {
        table.selected()
                .filter(person -> dialogs.confirm("Delete " + person.name() + "? This cannot be undone."))
                .ifPresent(person -> {
                    FormSubmission.run(() -> api.delete(person.id()), dialogs);
                    refresh();
                });
    }

    private void show(Page<PersonSummary> page) {
        table.show(page.items());
        status.setText(search.status());
        previous.setEnabled(search.hasPrevious());
        next.setEnabled(search.hasNext());
    }
}
