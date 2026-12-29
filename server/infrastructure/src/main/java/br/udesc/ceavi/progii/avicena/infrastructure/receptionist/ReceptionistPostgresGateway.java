package br.udesc.ceavi.progii.avicena.infrastructure.receptionist;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.RECEPTIONISTS;

import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Employment;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;
import br.udesc.ceavi.progii.avicena.infrastructure.person.People;
import br.udesc.ceavi.progii.avicena.infrastructure.person.PeoplePostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.person.RoleTable;
import java.util.Map;
import java.util.function.UnaryOperator;
import org.jooq.DSLContext;
import org.jooq.Field;

public final class ReceptionistPostgresGateway {

    private ReceptionistPostgresGateway() {}

    public static PeopleGateway<Receptionist, ReceptionistID> using(DSLContext dsl) {
        return new PeoplePostgresGateway<>(
                dsl,
                new RoleTable<>(
                        Receptionist.class,
                        RECEPTIONISTS,
                        RECEPTIONISTS.EXTERNAL_ID,
                        RECEPTIONISTS.PERSON_ID,
                        RECEPTIONISTS.UPDATED_AT,
                        (tx, receptionist) -> columns(receptionist.employment()),
                        row -> new Receptionist(
                                new ReceptionistID(row.get(RECEPTIONISTS.EXTERNAL_ID)),
                                People.person(row),
                                new Employment(
                                        row.get(RECEPTIONISTS.WORK_HOURS),
                                        row.get(RECEPTIONISTS.SALARY),
                                        row.get(RECEPTIONISTS.OVERTIME_HOURS),
                                        row.get(RECEPTIONISTS.LABOR_CARD_NUMBER))),
                        UnaryOperator.identity(),
                        Map.of()));
    }

    private static Map<Field<?>, Object> columns(Employment employment) {
        return Map.of(
                RECEPTIONISTS.WORK_HOURS, employment.workHours(),
                RECEPTIONISTS.SALARY, employment.salary(),
                RECEPTIONISTS.OVERTIME_HOURS, employment.overtimeHours(),
                RECEPTIONISTS.LABOR_CARD_NUMBER, employment.laborCardNumber());
    }
}
