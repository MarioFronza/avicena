package br.udesc.ceavi.progii.avicena.e2e;

import br.udesc.ceavi.progii.avicena.api.AvicenaApi;
import br.udesc.ceavi.progii.avicena.api.person.AddressData;
import br.udesc.ceavi.progii.avicena.api.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.api.person.PersonData;
import br.udesc.ceavi.progii.avicena.infrastructure.configuration.AppConfig;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.TestDatabase;
import br.udesc.ceavi.progii.avicena.infrastructure.services.crypto.Pbkdf2PasswordHasher;
import br.udesc.ceavi.progii.avicena.infrastructure.services.pdf.ITextPrescriptionPrinter;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public final class E2E {

    public static final LocalDateTime MORNING = LocalDateTime.of(2026, 8, 5, 9, 0);

    private E2E() {}

    public static AvicenaApi api() {
        return AppConfig.api(
                TestDatabase.dsl(),
                new Pbkdf2PasswordHasher(1_000),
                new ITextPrescriptionPrinter(),
                Clock.fixed(MORNING.toInstant(ZoneOffset.UTC), ZoneOffset.UTC));
    }

    public static PersonData person(String name, String cpf) {
        return new PersonData(
                name,
                cpf,
                "(48) 99999-0000",
                MaritalStatus.MARRIED,
                new AddressData("Main St", "100", "", "Downtown", "Florianopolis", "88000-000"));
    }
}
