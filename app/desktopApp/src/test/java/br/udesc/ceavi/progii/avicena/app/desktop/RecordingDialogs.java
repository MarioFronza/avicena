package br.udesc.ceavi.progii.avicena.app.desktop;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Dialogs;
import br.udesc.ceavi.progii.avicena.app.desktop.components.EditorForm;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Tasks;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JComponent;

public class RecordingDialogs implements Dialogs {

    public record Editing<REQUEST>(
            String title, EditorForm<REQUEST> form, Consumer<REQUEST> save, Runnable delete, Tasks tasks) {

        public boolean submit() {
            AtomicBoolean saved = new AtomicBoolean();
            tasks.submit(form, save, saved::set);
            return saved.get();
        }

        public boolean remove() {
            AtomicBoolean removed = new AtomicBoolean();
            tasks.run(delete, () -> removed.set(true));
            return removed.get();
        }
    }

    public final List<Editing<?>> edits = new ArrayList<>();
    public final List<ApiException> errors = new ArrayList<>();
    public final List<String> shown = new ArrayList<>();
    public final List<Path> opened = new ArrayList<>();
    private final Tasks tasks = Tasks.inline(this::error);
    private Consumer<Editing<?>> script = editing -> {};
    private boolean confirm = true;
    private Path saveTo;

    public RecordingDialogs onEdit(Consumer<Editing<?>> script) {
        this.script = script;
        return this;
    }

    public RecordingDialogs confirming(boolean confirm) {
        this.confirm = confirm;
        return this;
    }

    public RecordingDialogs savingTo(Path file) {
        this.saveTo = file;
        return this;
    }

    @Override
    public <REQUEST> void edit(String title, EditorForm<REQUEST> form, Consumer<REQUEST> save, Runnable delete) {
        Editing<REQUEST> editing = new Editing<>(title, form, save, delete, tasks);
        edits.add(editing);
        script.accept(editing);
    }

    @Override
    public void show(String title, JComponent content) {
        shown.add(title);
    }

    @Override
    public <T> void load(Supplier<T> work, Consumer<T> done) {
        tasks.load(work, done);
    }

    @Override
    public void run(Runnable work, Runnable done) {
        tasks.run(work, done);
    }

    @Override
    public <T> void attempt(Supplier<T> work, Consumer<T> done, Consumer<ApiException> failed) {
        tasks.attempt(work, done, failed);
    }

    @Override
    public boolean confirm(String message) {
        return confirm;
    }

    @Override
    public void error(ApiException exception) {
        errors.add(exception);
    }

    @Override
    public Optional<Path> saveFile(String suggestedName) {
        return Optional.ofNullable(saveTo).map(folder -> folder.resolve(suggestedName));
    }

    @Override
    public void open(Path file) {
        opened.add(file);
    }

    public Editing<?> last() {
        return edits.getLast();
    }
}
