package br.udesc.ceavi.progii.avicena.app.desktop.components;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.function.Consumer;
import javax.swing.JComponent;

public interface Dialogs {

    <REQUEST> void edit(String title, EditorForm<REQUEST> form, Consumer<REQUEST> save, Runnable delete);

    void show(String title, JComponent content);

    boolean confirm(String message);

    void error(ApiException exception);

    Optional<Path> saveFile(String suggestedName);

    void open(Path file);
}
