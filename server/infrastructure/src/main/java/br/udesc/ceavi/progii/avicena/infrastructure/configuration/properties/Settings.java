package br.udesc.ceavi.progii.avicena.infrastructure.configuration.properties;

import java.nio.file.Path;
import java.util.Map;
import java.util.function.Function;

public record Settings(String databaseUrl, String databaseUser, String databasePassword) {

    public static Settings load(Path dotenv) {
        return load(Dotenv.load(dotenv), System::getProperty, System::getenv);
    }

    static Settings load(
            Map<String, String> dotenv, Function<String, String> properties, Function<String, String> environment) {
        Function<String, String> resolve = key -> {
            String value = properties.apply(key);
            if (value == null) value = environment.apply(key);
            if (value == null) value = dotenv.get(key);
            if (value == null) throw new IllegalStateException("Missing required configuration: " + key);
            return value;
        };
        return new Settings(
                resolve.apply("AVICENA_DB_URL"),
                resolve.apply("AVICENA_DB_USER"),
                resolve.apply("AVICENA_DB_PASSWORD"));
    }
}
