package br.udesc.ceavi.progii.avicena.app.desktop.people;

import br.udesc.ceavi.progii.avicena.app.desktop.components.EditorForm;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Form;
import java.util.Map;
import javax.swing.JComponent;

public abstract class PersonForm<REQUEST, RESPONSE> implements EditorForm<REQUEST> {

    protected final Form form = new Form();
    protected final PersonFields person = new PersonFields(form);

    public abstract void fill(RESPONSE response);

    @Override
    public JComponent component() {
        return form;
    }

    @Override
    public void showErrors(Map<String, String> errors) {
        form.showErrors(errors);
    }

    public Form form() {
        return form;
    }
}
