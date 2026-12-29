package br.udesc.ceavi.progii.avicena.infrastructure.configuration.properties;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class Dotenv {

    private Dotenv() {}

    public static Map<String, String> load(Path path) {
        if (!Files.isRegularFile(path)) return Map.of();
        try {
            Map<String, String> entries = new HashMap<>();
            for (String line : Files.readAllLines(path)) {
                String trimmed = line.strip();
                int separator = trimmed.indexOf('=');
                if (trimmed.startsWith("#") || separator < 0) continue;
                entries.put(
                        trimmed.substring(0, separator).strip(),
                        unquote(trimmed.substring(separator + 1).strip()));
            }
            return entries;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String unquote(String value) {
        boolean quoted = value.length() >= 2
                && (value.startsWith("\"") && value.endsWith("\"") || value.startsWith("'") && value.endsWith("'"));
        return quoted ? value.substring(1, value.length() - 1) : value;
    }
}
