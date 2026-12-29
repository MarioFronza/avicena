package br.udesc.ceavi.progii.avicena.infrastructure.receptionist;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.RECEPTIONISTS;

import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Employment;
import br.udesc.ceavi.progii.avicena.domain.receptionist.Receptionist;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistGateway;
import br.udesc.ceavi.progii.avicena.domain.receptionist.ReceptionistID;
import br.udesc.ceavi.progii.avicena.infrastructure.person.People;
import br.udesc.ceavi.progii.avicena.infrastructure.person.PeoplePostgresGateway;
import java.util.Map;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;

public class ReceptionistPostgresGateway extends PeoplePostgresGateway<Receptionist, ReceptionistID>
        implements ReceptionistGateway {

    public ReceptionistPostgresGateway(DSLContext dsl) {
        super(
                dsl,
                Receptionist.class,
                RECEPTIONISTS,
                RECEPTIONISTS.EXTERNAL_ID,
                RECEPTIONISTS.PERSON_ID,
                RECEPTIONISTS.UPDATED_AT);
    }

    @Override
    protected Person personOf(Receptionist receptionist) {
        return receptionist.getPerson();
    }

    @Override
    protected Map<Field<?>, Object> columnsOf(DSLContext tx, Receptionist receptionist) {
        Employment employment = receptionist.getEmployment();
        return Map.of(
                RECEPTIONISTS.WORK_HOURS, employment.workHours(),
                RECEPTIONISTS.SALARY, employment.salary(),
                RECEPTIONISTS.OVERTIME_HOURS, employment.overtimeHours(),
                RECEPTIONISTS.LABOR_CARD_NUMBER, employment.laborCardNumber());
    }

    @Override
    protected Receptionist toAggregate(Record row) {
        return Receptionist.with(
                new ReceptionistID(row.get(RECEPTIONISTS.EXTERNAL_ID)),
                People.person(row),
                new Employment(
                        row.get(RECEPTIONISTS.WORK_HOURS),
                        row.get(RECEPTIONISTS.SALARY),
                        row.get(RECEPTIONISTS.OVERTIME_HOURS),
                        row.get(RECEPTIONISTS.LABOR_CARD_NUMBER)));
    }
}
