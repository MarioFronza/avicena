package br.udesc.ceavi.progii.avicena.infrastructure.configuration.properties;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public record Settings(String databaseUrl, String databaseUser, String databasePassword) {

    public static Settings load(Path dotenv) {
        return load(Dotenv.load(dotenv), System::getProperty, System::getenv);
    }

    static Settings load(
            Map<String, String> dotenv, Function<String, String> properties, Function<String, String> environment) {
        List<Function<String, String>> sources = List.of(properties, environment, dotenv::get);
        Function<String, String> resolve = key -> sources.stream()
                .map(source -> source.apply(key))
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing required configuration: " + key));
        return new Settings(
                resolve.apply("AVICENA_DB_URL"),
                resolve.apply("AVICENA_DB_USER"),
                resolve.apply("AVICENA_DB_PASSWORD"));
    }
}
