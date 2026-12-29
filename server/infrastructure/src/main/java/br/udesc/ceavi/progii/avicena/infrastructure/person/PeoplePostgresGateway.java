package br.udesc.ceavi.progii.avicena.infrastructure.person;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.PEOPLE;

import br.udesc.ceavi.progii.avicena.domain.AggregateRoot;
import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.Constraints;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.SelectJoinStep;
import org.jooq.Table;
import org.jooq.TableField;
import org.jooq.impl.DSL;

public abstract class PeoplePostgresGateway<T extends AggregateRoot<ID>, ID extends Identifier> {

    private static final Map<String, Error> VIOLATIONS =
            Map.of("people_cpf_key", new Error("cpf", "is already registered"));

    protected final DSLContext dsl;
    private final Class<T> type;
    private final Table<?> table;
    private final TableField<?, UUID> externalId;
    private final TableField<?, Long> personId;
    private final TableField<?, LocalDateTime> updatedAt;

    protected PeoplePostgresGateway(
            DSLContext dsl,
            Class<T> type,
            Table<?> table,
            TableField<?, UUID> externalId,
            TableField<?, Long> personId,
            TableField<?, LocalDateTime> updatedAt) {
        this.dsl = dsl;
        this.type = type;
        this.table = table;
        this.externalId = externalId;
        this.personId = personId;
        this.updatedAt = updatedAt;
    }

    protected abstract Person personOf(T aggregate);

    protected abstract Map<Field<?>, Object> columnsOf(DSLContext tx, T aggregate);

    protected abstract T toAggregate(Record row);

    protected Map<String, Error> violations() {
        return VIOLATIONS;
    }

    protected SelectJoinStep<Record> select() {
        return People.select(dsl, table, personId);
    }

    public T create(T aggregate) {
        return write(() -> dsl.transactionResult(configuration -> {
            DSLContext tx = DSL.using(configuration);
            Map<Field<?>, Object> columns = new HashMap<>(columnsOf(tx, aggregate));
            columns.put(externalId, aggregate.getId().value());
            columns.put(personId, People.insert(tx, personOf(aggregate)));
            tx.insertInto(table).set(columns).execute();
            return aggregate;
        }));
    }

    public T update(T aggregate) {
        return write(() -> dsl.transactionResult(configuration -> {
            DSLContext tx = DSL.using(configuration);
            Long person = tx.select(personId)
                    .from(table)
                    .where(externalId.eq(aggregate.getId().value()))
                    .fetchOptional(personId)
                    .orElseThrow(() -> NotFoundException.with(type, aggregate.getId()));
            People.update(tx, person, personOf(aggregate));
            Map<Field<?>, Object> columns = new HashMap<>(columnsOf(tx, aggregate));
            columns.put(updatedAt, DSL.currentLocalDateTime());
            tx.update(table)
                    .set(columns)
                    .where(externalId.eq(aggregate.getId().value()))
                    .execute();
            return aggregate;
        }));
    }

    public void deleteById(ID id) {
        dsl.transaction(configuration -> {
            DSLContext tx = DSL.using(configuration);
            tx.deleteFrom(table)
                    .where(externalId.eq(id.value()))
                    .returning(personId)
                    .fetchOptional(personId)
                    .ifPresent(person -> People.delete(tx, person));
        });
    }

    public Optional<T> findById(ID id) {
        return select().where(externalId.eq(id.value())).fetchOptional(this::toAggregate);
    }

    public Optional<T> findByCpf(Cpf cpf) {
        return select().where(PEOPLE.CPF.eq(cpf.value())).fetchOptional(this::toAggregate);
    }

    public List<T> findAllById(Collection<ID> ids) {
        if (ids.isEmpty()) return List.of();
        return select().where(externalId.in(ids.stream().map(Identifier::value).toList()))
                .fetch(this::toAggregate);
    }

    public Pagination<T> findAll(SearchQuery query) {
        Condition matches = matching(query.terms());
        long total = dsl.fetchCount(select().where(matches));
        List<T> items = select().where(matches)
                .orderBy(PEOPLE.NAME, PEOPLE.ID)
                .limit(query.perPage())
                .offset(query.offset())
                .fetch(this::toAggregate);
        return new Pagination<>(query.page(), query.perPage(), total, items);
    }

    private <R> R write(Supplier<R> work) {
        return Constraints.translating(
                violations(), "Could not save the " + type.getSimpleName().toLowerCase(), work);
    }

    private static Condition matching(String terms) {
        if (terms.isEmpty()) return DSL.noCondition();
        Condition byName = PEOPLE.NAME.containsIgnoreCase(terms);
        String digits = terms.replaceAll("\\D", "");
        return digits.isEmpty() ? byName : byName.or(PEOPLE.CPF.contains(digits));
    }
}
