package br.udesc.ceavi.progii.avicena.infrastructure.user;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.ROLES;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.USERS;
import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.USER_ROLES;

import br.udesc.ceavi.progii.avicena.domain.exceptions.NotFoundException;
import br.udesc.ceavi.progii.avicena.domain.pagination.Pagination;
import br.udesc.ceavi.progii.avicena.domain.pagination.SearchQuery;
import br.udesc.ceavi.progii.avicena.domain.user.Role;
import br.udesc.ceavi.progii.avicena.domain.user.User;
import br.udesc.ceavi.progii.avicena.domain.user.UserGateway;
import br.udesc.ceavi.progii.avicena.domain.user.UserID;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import br.udesc.ceavi.progii.avicena.infrastructure.persistence.Constraints;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.SelectJoinStep;
import org.jooq.impl.DSL;

public class UserPostgresGateway implements UserGateway {

    private static final Map<String, Error> VIOLATIONS =
            Map.of("users_username_key", new Error("username", "is already taken"));

    private static final Field<Set<Role>> ROLE_SET = DSL.multiset(DSL.select(ROLES.NAME)
                    .from(USER_ROLES)
                    .join(ROLES)
                    .on(ROLES.ID.eq(USER_ROLES.ROLE_ID))
                    .where(USER_ROLES.USER_ID.eq(USERS.ID)))
            .convertFrom(roles ->
                    roles.stream().map(role -> Role.valueOf(role.value1())).collect(Collectors.toSet()));

    private final DSLContext dsl;

    public UserPostgresGateway(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public User create(User user) {
        return Constraints.translating(
                VIOLATIONS,
                "Could not create the user",
                () -> dsl.transactionResult(configuration -> {
                    DSLContext tx = DSL.using(configuration);
                    long id = tx.insertInto(USERS)
                            .set(USERS.EXTERNAL_ID, user.getId().value())
                            .set(USERS.USERNAME, user.getUsername())
                            .set(USERS.PASSWORD_HASH, user.getPasswordHash())
                            .set(USERS.IS_ACTIVE, user.isActive())
                            .returning(USERS.ID)
                            .fetchSingle(USERS.ID);
                    saveRoles(tx, id, user.getRoles());
                    return user;
                }));
    }

    @Override
    public User update(User user) {
        return dsl.transactionResult(configuration -> {
            DSLContext tx = DSL.using(configuration);
            long id = tx.update(USERS)
                    .set(USERS.PASSWORD_HASH, user.getPasswordHash())
                    .set(USERS.IS_ACTIVE, user.isActive())
                    .set(USERS.UPDATED_AT, DSL.currentLocalDateTime())
                    .where(USERS.EXTERNAL_ID.eq(user.getId().value()))
                    .returning(USERS.ID)
                    .fetchOptional(USERS.ID)
                    .orElseThrow(() -> NotFoundException.with(User.class, user.getId()));
            tx.deleteFrom(USER_ROLES).where(USER_ROLES.USER_ID.eq(id)).execute();
            saveRoles(tx, id, user.getRoles());
            return user;
        });
    }

    @Override
    public void deleteById(UserID id) {
        dsl.transaction(configuration -> {
            DSLContext tx = DSL.using(configuration);
            tx.deleteFrom(USER_ROLES)
                    .where(USER_ROLES.USER_ID.in(
                            DSL.select(USERS.ID).from(USERS).where(USERS.EXTERNAL_ID.eq(id.value()))))
                    .execute();
            tx.deleteFrom(USERS).where(USERS.EXTERNAL_ID.eq(id.value())).execute();
        });
    }

    @Override
    public Optional<User> findById(UserID id) {
        return select().where(USERS.EXTERNAL_ID.eq(id.value())).fetchOptional(UserPostgresGateway::toUser);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return select().where(USERS.USERNAME.eq(username)).fetchOptional(UserPostgresGateway::toUser);
    }

    @Override
    public Pagination<User> findAll(SearchQuery query) {
        Condition matches = USERS.USERNAME.containsIgnoreCase(query.terms());
        List<User> items = select().where(matches)
                .orderBy(USERS.USERNAME)
                .limit(query.perPage())
                .offset(query.offset())
                .fetch(UserPostgresGateway::toUser);
        return new Pagination<>(query.page(), query.perPage(), dsl.fetchCount(USERS, matches), items);
    }

    @Override
    public boolean existsAny() {
        return dsl.fetchExists(USERS);
    }

    private SelectJoinStep<Record> select() {
        return dsl.select(List.of(USERS.EXTERNAL_ID, USERS.USERNAME, USERS.PASSWORD_HASH, USERS.IS_ACTIVE, ROLE_SET))
                .from(USERS);
    }

    private static User toUser(Record row) {
        return User.with(
                new UserID(row.get(USERS.EXTERNAL_ID)),
                row.get(USERS.USERNAME),
                row.get(USERS.PASSWORD_HASH),
                row.get(USERS.IS_ACTIVE),
                row.get(ROLE_SET));
    }

    private static void saveRoles(DSLContext tx, long userId, Set<Role> roles) {
        for (Role role : roles)
            tx.insertInto(USER_ROLES)
                    .set(USER_ROLES.USER_ID, userId)
                    .set(
                            USER_ROLES.ROLE_ID,
                            DSL.field(DSL.select(ROLES.ID).from(ROLES).where(ROLES.NAME.eq(role.name()))))
                    .execute();
    }
}
