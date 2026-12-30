package br.udesc.ceavi.progii.avicena.app.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.api.FieldError;
import br.udesc.ceavi.progii.avicena.app.desktop.components.EditorForm;
import br.udesc.ceavi.progii.avicena.app.desktop.components.Tasks;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import javax.swing.JComponent;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

class TasksTest {

    private final List<String> trail = new ArrayList<>();
    private final List<ApiException> failures = new ArrayList<>();
    private final Tasks tasks = new Tasks(on("background"), on("ui"), failures::add);

    @Test
    void workRunsInTheBackgroundAndItsResultOnTheUi() {
        tasks.load(() -> step("work", 1), value -> trail.add("done " + value));

        assertEquals(List.of("background", "work", "ui", "done 1"), trail);
    }

    @Test
    void anApiFailureReachesTheFailureHandlerOnTheUi() {
        ApiException rejected = new ApiException(ApiException.Kind.REJECTED, "No", List.of());

        tasks.run(
                () -> {
                    throw rejected;
                },
                () -> trail.add("done"));

        assertEquals(List.of("background", "ui"), trail);
        assertEquals(List.of(rejected), failures);
    }

    @Test
    void anUnexpectedFailureHidesItsDetails() {
        tasks.run(
                () -> {
                    throw new IllegalStateException("password authentication failed for user avicena");
                },
                () -> {});

        assertEquals(ApiException.Kind.UNEXPECTED, failures.getFirst().kind());
        assertEquals(
                "Something went wrong. Please try again.", failures.getFirst().getMessage());
    }

    @Test
    void submitReadsTheFormOnTheUiBeforeSavingInTheBackground() {
        tasks.submit(new Stub(), request -> trail.add("save " + request), saved -> trail.add("saved " + saved));

        assertEquals(List.of("request", "background", "save typed", "ui", "saved true"), trail);
    }

    @Test
    void submitShowsFieldErrorsOnTheFormAndReportsNothingSaved() {
        Stub form = new Stub();
        ApiException invalid = new ApiException(
                ApiException.Kind.INVALID, "Could not save", List.of(new FieldError("name", "is required")));

        tasks.submit(
                form,
                request -> {
                    throw invalid;
                },
                saved -> trail.add("saved " + saved));

        assertEquals(Map.of("name", "is required"), form.errors);
        assertEquals(List.of(), failures);
        assertEquals("saved false", trail.getLast());
    }

    private <T> T step(String name, T value) {
        trail.add(name);
        return value;
    }

    private Executor on(String thread) {
        return task -> {
            trail.add(thread);
            task.run();
        };
    }

    private final class Stub implements EditorForm<String> {

        private Map<String, String> errors = Map.of();

        @Override
        public JComponent component() {
            return new JPanel();
        }

        @Override
        public String request() {
            return step("request", "typed");
        }

        @Override
        public void showErrors(Map<String, String> errors) {
            this.errors = errors;
        }
    }
}
