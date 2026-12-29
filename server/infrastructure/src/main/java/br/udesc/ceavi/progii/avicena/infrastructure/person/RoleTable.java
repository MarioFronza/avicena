package br.udesc.ceavi.progii.avicena.infrastructure.person;

import br.udesc.ceavi.progii.avicena.domain.Identifier;
import br.udesc.ceavi.progii.avicena.domain.person.PersonRole;
import br.udesc.ceavi.progii.avicena.domain.validation.Error;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.SelectJoinStep;
import org.jooq.Table;
import org.jooq.TableField;

public record RoleTable<T extends PersonRole<ID>, ID extends Identifier>(
        Class<T> type,
        Table<?> table,
        TableField<?, UUID> externalId,
        TableField<?, Long> personId,
        TableField<?, LocalDateTime> updatedAt,
        BiFunction<DSLContext, T, Map<Field<?>, Object>> columns,
        Function<Record, T> toAggregate,
        UnaryOperator<SelectJoinStep<Record>> joins,
        Map<String, Error> violations) {}
