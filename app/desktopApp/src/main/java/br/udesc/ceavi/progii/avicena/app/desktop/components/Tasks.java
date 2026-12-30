package br.udesc.ceavi.progii.avicena.app.desktop.components;

import br.udesc.ceavi.progii.avicena.api.ApiException;
import br.udesc.ceavi.progii.avicena.app.FieldErrors;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.SwingUtilities;

public final class Tasks {

    private static final String UNEXPECTED = "Something went wrong. Please try again.";

    private final Executor background;
    private final Executor ui;
    private final Consumer<ApiException> failure;

    public Tasks(Executor background, Executor ui, Consumer<ApiException> failure) {
        this.background = background;
        this.ui = ui;
        this.failure = failure;
    }

    public static Tasks inline(Consumer<ApiException> failure) {
        return new Tasks(Runnable::run, Runnable::run, failure);
    }

    public static Tasks swing(Consumer<ApiException> failure) {
        return new Tasks(
                Executors.newSingleThreadExecutor(Thread.ofVirtual().factory()), SwingUtilities::invokeLater, failure);
    }

    public <T> void load(Supplier<T> work, Consumer<T> done) {
        attempt(work, done, failure);
    }

    public void run(Runnable work, Runnable done) {
        load(
                () -> {
                    work.run();
                    return true;
                },
                ignored -> done.run());
    }

    public <T> void attempt(Supplier<T> work, Consumer<T> done, Consumer<ApiException> failed) {
        CompletableFuture.supplyAsync(work, background)
                .whenCompleteAsync(
                        (value, error) -> {
                            if (error == null) done.accept(value);
                            else failed.accept(problem(error));
                        },
                        ui);
    }

    public <REQUEST> void submit(EditorForm<REQUEST> form, Consumer<REQUEST> save, Consumer<Boolean> finished) {
        form.showErrors(Map.of());
        REQUEST request = form.request();
        attempt(
                () -> {
                    save.accept(request);
                    return true;
                },
                finished,
                exception -> {
                    reject(form, exception);
                    finished.accept(false);
                });
    }

    private void reject(EditorForm<?> form, ApiException exception) {
        Map<String, String> errors = FieldErrors.of(exception);
        if (exception.kind() == ApiException.Kind.INVALID && !errors.isEmpty()) form.showErrors(errors);
        else failure.accept(exception);
    }

    private static ApiException problem(Throwable error) {
        return switch (error instanceof CompletionException wrapped ? wrapped.getCause() : error) {
            case ApiException api -> api;
            default -> new ApiException(ApiException.Kind.UNEXPECTED, UNEXPECTED, List.of());
        };
    }
}
