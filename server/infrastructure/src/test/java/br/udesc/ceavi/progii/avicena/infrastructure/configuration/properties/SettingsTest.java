package br.udesc.ceavi.progii.avicena.infrastructure.configuration.properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsTest {

    @TempDir
    Path folder;

    @Test
    void dotenvSkipsCommentsAndStripsQuotes() throws IOException {
        Path file = folder.resolve(".env");
        Files.writeString(file, "# comment\nA=plain\nB=\"double quoted\"\nC='single'\nnot a pair\n");

        assertEquals(Map.of("A", "plain", "B", "double quoted", "C", "single"), Dotenv.load(file));
    }

    @Test
    void aMissingDotenvIsEmpty() {
        assertEquals(Map.of(), Dotenv.load(folder.resolve("missing")));
    }

    @Test
    void propertiesWinOverEnvironmentWhichWinsOverDotenv() {
        Map<String, String> dotenv =
                Map.of("AVICENA_DB_URL", "dotenv-url", "AVICENA_DB_USER", "dotenv-user", "AVICENA_DB_PASSWORD", "x");
        Map<String, String> environment = Map.of("AVICENA_DB_USER", "env-user");
        Map<String, String> properties = Map.of("AVICENA_DB_URL", "property-url");

        Settings settings = Settings.load(dotenv, properties::get, environment::get);

        assertEquals(new Settings("property-url", "env-user", "x"), settings);
    }

    @Test
    void aMissingValueFailsWithItsName() {
        IllegalStateException error =
                assertThrows(IllegalStateException.class, () -> Settings.load(Map.of(), key -> null, key -> null));

        assertEquals("Missing required configuration: AVICENA_DB_URL", error.getMessage());
    }
}
