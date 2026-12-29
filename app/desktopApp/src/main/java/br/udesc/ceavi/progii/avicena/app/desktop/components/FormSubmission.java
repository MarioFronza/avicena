package br.udesc.ceavi.progii.avicena.app.desktop.components;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.app.FieldErrors;
import java.util.Map;
import java.util.function.Consumer;

public final class FormSubmission {

    private FormSubmission() {}

    public static <REQUEST> boolean submit(EditorForm<REQUEST> form, Consumer<REQUEST> save, Dialogs dialogs) {
        form.showErrors(Map.of());
        try {
            save.accept(form.request());
            return true;
        } catch (ApiException exception) {
            if (exception.kind() == ApiException.Kind.INVALID
                    && !exception.errors().isEmpty()) form.showErrors(FieldErrors.of(exception));
            else dialogs.error(exception);
            return false;
        }
    }

    public static boolean run(Runnable action, Dialogs dialogs) {
        try {
            action.run();
            return true;
        } catch (ApiException exception) {
            dialogs.error(exception);
            return false;
        }
    }
}
