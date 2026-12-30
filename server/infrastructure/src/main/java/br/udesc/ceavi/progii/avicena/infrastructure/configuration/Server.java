package br.udesc.ceavi.progii.avicena.infrastructure.configuration;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.properties.Settings;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.Database;
import br.udesc.ceavi.progii.avicena.infrastructure.services.crypto.Pbkdf2PasswordHasher;
import br.udesc.ceavi.progii.avicena.infrastructure.services.pdf.ITextPrescriptionPrinter;
import com.zaxxer.hikari.HikariDataSource;
import java.time.Clock;

public final class Server {

    private static final int PASSWORD_ITERATIONS = 210_000;

    private Server() {}

    public static AvicenaApi start(Settings settings) {
        HikariDataSource dataSource =
                Database.dataSource(settings.databaseUrl(), settings.databaseUser(), settings.databasePassword());
        try {
            Database.migrate(dataSource);
        } catch (RuntimeException e) {
            dataSource.close();
            throw e;
        }
        Runtime.getRuntime().addShutdownHook(new Thread(dataSource::close));
        return AppConfig.api(
                Database.dsl(dataSource),
                new Pbkdf2PasswordHasher(PASSWORD_ITERATIONS),
                new ITextPrescriptionPrinter(),
                Clock.systemDefaultZone());
    }
}
