package br.udesc.ceavi.progii.avicena.infrastructure.person;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.ADDRESSES;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.MARITAL_STATUSES;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.PEOPLE;

import br.udesc.ceavi.progii.avicena.domain.person.Address;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.MaritalStatus;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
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
        Address address = row.get(ADDRESSES.ID) == null
                ? null
                : new Address(
                        row.get(ADDRESSES.STREET),
                        row.get(ADDRESSES.NUMBER),
                        row.get(ADDRESSES.COMPLEMENT),
                        row.get(ADDRESSES.NEIGHBORHOOD),
                        row.get(ADDRESSES.CITY),
                        row.get(ADDRESSES.ZIP_CODE));
        String maritalStatus = row.get(MARITAL_STATUSES.CODE);
        return new Person(
                row.get(PEOPLE.NAME),
                Cpf.of(row.get(PEOPLE.CPF)),
                row.get(PEOPLE.PHONE),
                address,
                maritalStatus == null ? null : MaritalStatus.valueOf(maritalStatus));
    }

    public static long insert(DSLContext tx, Person person) {
        return tx.insertInto(PEOPLE)
                .set(PEOPLE.NAME, person.name())
                .set(PEOPLE.CPF, person.cpf().value())
                .set(PEOPLE.PHONE, person.phone())
                .set(PEOPLE.ADDRESS_ID, person.address() == null ? null : insertAddress(tx, person.address()))
                .set(PEOPLE.MARITAL_STATUS_ID, maritalStatusId(person.maritalStatus()))
                .returning(PEOPLE.ID)
                .fetchSingle(PEOPLE.ID);
    }

    public static void update(DSLContext tx, long personId, Person person) {
        Long addressId = addressOf(tx, personId);
        Long keptAddressId = person.address() == null ? null : saveAddress(tx, addressId, person.address());
        tx.update(PEOPLE)
                .set(PEOPLE.NAME, person.name())
                .set(PEOPLE.CPF, person.cpf().value())
                .set(PEOPLE.PHONE, person.phone())
                .set(PEOPLE.ADDRESS_ID, keptAddressId)
                .set(PEOPLE.MARITAL_STATUS_ID, maritalStatusId(person.maritalStatus()))
                .set(PEOPLE.UPDATED_AT, DSL.currentLocalDateTime())
                .where(PEOPLE.ID.eq(personId))
                .execute();
        if (addressId != null && keptAddressId == null)
            tx.deleteFrom(ADDRESSES).where(ADDRESSES.ID.eq(addressId)).execute();
    }

    public static void delete(DSLContext tx, long personId) {
        Long addressId = addressOf(tx, personId);
        tx.deleteFrom(PEOPLE).where(PEOPLE.ID.eq(personId)).execute();
        if (addressId != null)
            tx.deleteFrom(ADDRESSES).where(ADDRESSES.ID.eq(addressId)).execute();
    }

    private static Long addressOf(DSLContext tx, long personId) {
        return tx.select(PEOPLE.ADDRESS_ID)
                .from(PEOPLE)
                .where(PEOPLE.ID.eq(personId))
                .fetchSingle(PEOPLE.ADDRESS_ID);
    }

    private static Long saveAddress(DSLContext tx, Long addressId, Address address) {
        if (addressId == null) return insertAddress(tx, address);
        tx.update(ADDRESSES)
                .set(ADDRESSES.STREET, address.street())
                .set(ADDRESSES.NUMBER, address.number())
                .set(ADDRESSES.COMPLEMENT, address.complement())
                .set(ADDRESSES.NEIGHBORHOOD, address.neighborhood())
                .set(ADDRESSES.CITY, address.city())
                .set(ADDRESSES.ZIP_CODE, address.zipCode())
                .set(ADDRESSES.UPDATED_AT, DSL.currentLocalDateTime())
                .where(ADDRESSES.ID.eq(addressId))
                .execute();
        return addressId;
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
        if (status == null) return DSL.val(null, Long.class);
        return DSL.field(
                DSL.select(MARITAL_STATUSES.ID).from(MARITAL_STATUSES).where(MARITAL_STATUSES.CODE.eq(status.name())));
    }
}
