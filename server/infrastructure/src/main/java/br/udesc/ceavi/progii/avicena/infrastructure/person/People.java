package br.udesc.ceavi.progii.avicena.infrastructure.person;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.ADDRESSES;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.MARITAL_STATUSES;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.PEOPLE;

import br.udesc.ceavi.progii.avicena.domain.person.Address;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.SelectJoinStep;
import org.jooq.Table;
import org.jooq.impl.DSL;

public final class People {

    private People() {}

    public static SelectJoinStep<Record> select(DSLContext dsl, Table<?> role, Field<Long> personId) {
        return dsl.select()
                .from(role)
                .join(PEOPLE)
                .on(PEOPLE.ID.eq(personId))
                .leftJoin(ADDRESSES)
                .on(ADDRESSES.ID.eq(PEOPLE.ADDRESS_ID))
                .leftJoin(MARITAL_STATUSES)
                .on(MARITAL_STATUSES.ID.eq(PEOPLE.MARITAL_STATUS_ID));
    }

    public static Person person(Record row) {
        return new Person(
                row.get(PEOPLE.NAME),
                Cpf.of(row.get(PEOPLE.CPF)),
                row.get(PEOPLE.PHONE),
                Optional.ofNullable(row.get(ADDRESSES.ID))
                        .map(id -> address(row))
                        .orElse(null),
                Optional.ofNullable(row.get(MARITAL_STATUSES.CODE))
                        .map(MaritalStatus::valueOf)
                        .orElse(null));
    }

    public static long insert(DSLContext tx, Person person) {
        return tx.insertInto(PEOPLE)
                .set(columns(tx, person))
                .returning(PEOPLE.ID)
                .fetchSingle(PEOPLE.ID);
    }

    public static void update(DSLContext tx, long personId, Person person) {
        Optional<Long> previousAddress = addressOf(tx, personId);
        tx.update(PEOPLE)
                .set(columns(tx, person))
                .set(PEOPLE.UPDATED_AT, DSL.currentLocalDateTime())
                .where(PEOPLE.ID.eq(personId))
                .execute();
        previousAddress.ifPresent(addressId -> deleteAddress(tx, addressId));
    }

    public static void delete(DSLContext tx, long personId) {
        Optional<Long> address = addressOf(tx, personId);
        tx.deleteFrom(PEOPLE).where(PEOPLE.ID.eq(personId)).execute();
        address.ifPresent(addressId -> deleteAddress(tx, addressId));
    }

    private static Map<Field<?>, Object> columns(DSLContext tx, Person person) {
        Map<Field<?>, Object> columns = new HashMap<>();
        columns.put(PEOPLE.NAME, person.name());
        columns.put(PEOPLE.CPF, person.cpf().value());
        columns.put(PEOPLE.PHONE, person.phone());
        columns.put(
                PEOPLE.ADDRESS_ID,
                Optional.ofNullable(person.address())
                        .map(address -> insertAddress(tx, address))
                        .orElse(null));
        columns.put(PEOPLE.MARITAL_STATUS_ID, maritalStatusId(person.maritalStatus()));
        return columns;
    }

    private static Address address(Record row) {
        return new Address(
                row.get(ADDRESSES.STREET),
                row.get(ADDRESSES.NUMBER),
                row.get(ADDRESSES.COMPLEMENT),
                row.get(ADDRESSES.NEIGHBORHOOD),
                row.get(ADDRESSES.CITY),
                row.get(ADDRESSES.ZIP_CODE));
    }

    private static Optional<Long> addressOf(DSLContext tx, long personId) {
        return tx.select(PEOPLE.ADDRESS_ID)
                .from(PEOPLE)
                .where(PEOPLE.ID.eq(personId))
                .fetchOptional(PEOPLE.ADDRESS_ID);
    }

    private static void deleteAddress(DSLContext tx, long addressId) {
        tx.deleteFrom(ADDRESSES).where(ADDRESSES.ID.eq(addressId)).execute();
    }

    private static long insertAddress(DSLContext tx, Address address) {
        return tx.insertInto(ADDRESSES)
                .set(ADDRESSES.STREET, address.street())
                .set(ADDRESSES.NUMBER, address.number())
                .set(ADDRESSES.COMPLEMENT, address.complement())
                .set(ADDRESSES.NEIGHBORHOOD, address.neighborhood())
                .set(ADDRESSES.CITY, address.city())
                .set(ADDRESSES.ZIP_CODE, address.zipCode())
                .returning(ADDRESSES.ID)
                .fetchSingle(ADDRESSES.ID);
    }

    private static Field<Long> maritalStatusId(MaritalStatus status) {
        return Optional.ofNullable(status)
                .map(present -> DSL.field(DSL.select(MARITAL_STATUSES.ID)
                        .from(MARITAL_STATUSES)
                        .where(MARITAL_STATUSES.CODE.eq(present.name()))))
                .orElse(DSL.val(null, Long.class));
    }
}
