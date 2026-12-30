package br.udesc.ceavi.progii.avicena.infrastructure.person;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.PEOPLE;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.person.Cpf;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.Constraints;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.SelectJoinStep;
import org.jooq.impl.DSL;

public final class PeoplePostgresGateway<T extends PersonRole<ID>, ID extends Identifier>
        implements PeopleGateway<T, ID> {

    private static final Map<String, Error> PEOPLE_VIOLATIONS =
            Map.of("people_cpf_key", new Error("cpf", "is already registered"));

    private final DSLContext dsl;
    private final RoleTable<T, ID> role;
    private final Map<String, Error> violations;

    public PeoplePostgresGateway(DSLContext dsl, RoleTable<T, ID> role) {
        this.dsl = dsl;
        this.role = role;
        this.violations = new HashMap<>(PEOPLE_VIOLATIONS);
        this.violations.putAll(role.violations());
    }

    @Override
    public T create(T person) {
        return write(tx -> {
            Map<Field<?>, Object> columns = new HashMap<>(role.columns().apply(tx, person));
            columns.put(role.externalId(), person.id().value());
            columns.put(role.personId(), People.insert(tx, person.person()));
            tx.insertInto(role.table()).set(columns).execute();
            return person;
        });
    }

    @Override
    public T update(T person) {
        return write(tx -> {
            People.update(tx, personIdOf(tx, person.id()), person.person());
            tx.update(role.table())
                    .set(role.columns().apply(tx, person))
                    .set(role.updatedAt(), DSL.currentLocalDateTime())
                    .where(role.externalId().eq(person.id().value()))
                    .execute();
            return person;
        });
    }

    @Override
    public void deleteById(ID id) {
        dsl.transaction(configuration -> {
            DSLContext tx = DSL.using(configuration);
            tx.deleteFrom(role.table())
                    .where(role.externalId().eq(id.value()))
                    .returning(role.personId())
                    .fetchOptional(role.personId())
                    .ifPresent(personId -> People.delete(tx, personId));
        });
    }

    @Override
    public Optional<T> findById(ID id) {
        return select().where(role.externalId().eq(id.value())).fetchOptional(role.toAggregate()::apply);
    }

    @Override
    public Optional<T> findByCpf(Cpf cpf) {
        return select().where(PEOPLE.CPF.eq(cpf.value())).fetchOptional(role.toAggregate()::apply);
    }

    @Override
    public List<T> findAllById(Collection<ID> ids) {
        return ids.isEmpty()
                ? List.of()
                : select().where(role.externalId()
                                .in(ids.stream().map(Identifier::value).toList()))
                        .fetch(role.toAggregate()::apply);
    }

    @Override
    public Pagination<T> findAll(SearchQuery query) {
        Condition matches = matching(query.terms());
        List<T> items = select().where(matches)
                .orderBy(PEOPLE.NAME, PEOPLE.ID)
                .limit(query.perPage())
                .offset(query.offset())
                .fetch(role.toAggregate()::apply);
        return new Pagination<>(query.page(), query.perPage(), dsl.fetchCount(select().where(matches)), items);
    }

    private SelectJoinStep<Record> select() {
        return role.joins().apply(People.select(dsl, role.table(), role.personId()));
    }

    private long personIdOf(DSLContext tx, ID id) {
        return tx.select(role.personId())
                .from(role.table())
                .where(role.externalId().eq(id.value()))
                .fetchOptional(role.personId())
                .orElseThrow(() -> NotFoundException.with(role.type(), id));
    }

    private T write(Function<DSLContext, T> work) {
        return Constraints.translating(
                violations,
                "Could not save the " + role.type().getSimpleName().toLowerCase(),
                () -> dsl.transactionResult(configuration -> work.apply(DSL.using(configuration))));
    }

    private static Condition matching(String terms) {
        String digits = terms.replaceAll("\\D", "");
        Condition byName = PEOPLE.NAME.containsIgnoreCase(terms);
        return digits.isEmpty() ? byName : byName.or(PEOPLE.CPF.contains(digits));
    }
}
