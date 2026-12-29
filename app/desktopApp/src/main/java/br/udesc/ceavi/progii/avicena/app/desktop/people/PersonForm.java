package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.api.person.PersonData;
import br.udesc.ceavi.progii.avicena.app.desktop.components.EditorForm;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Form;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.swing.JComponent;

public final class PersonForm<REQUEST, RESPONSE> implements EditorForm<REQUEST> {

    public record Fields<REQUEST, RESPONSE>(Function<PersonData, REQUEST> request, Consumer<RESPONSE> fill) {}

    private final Form form = new Form();
    private final PersonFields person = new PersonFields(form);
    private final Function<RESPONSE, PersonData> personOf;
    private final Fields<REQUEST, RESPONSE> fields;

    public PersonForm(Function<RESPONSE, PersonData> personOf, Function<Form, Fields<REQUEST, RESPONSE>> fields) {
        this.personOf = personOf;
        this.fields = fields.apply(form);
    }

    @Override
    public REQUEST request() {
        return fields.request().apply(person.data());
    }

    public void fill(RESPONSE response) {
        person.fill(personOf.apply(response));
        fields.fill().accept(response);
    }

    @Override
    public JComponent component() {
        return form.component();
    }

    @Override
    public void showErrors(Map<String, String> errors) {
        form.showErrors(errors);
    }

    public Form form() {
        return form;
    }
}
