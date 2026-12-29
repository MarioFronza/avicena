package br.udesc.ceavi.progii.avicena.infrastructure.nurse;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.NURSES;

import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseGateway;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.person.Person;
import br.udesc.ceavi.progii.avicena.infrastructure.person.People;
import br.udesc.ceavi.progii.avicena.infrastructure.person.PeoplePostgresGateway;
import java.util.Map;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;

public class NursePostgresGateway extends PeoplePostgresGateway<Nurse, NurseID> implements NurseGateway {

    public NursePostgresGateway(DSLContext dsl) {
        super(dsl, Nurse.class, NURSES, NURSES.EXTERNAL_ID, NURSES.PERSON_ID, NURSES.UPDATED_AT);
    }

    @Override
    protected Person personOf(Nurse nurse) {
        return nurse.getPerson();
    }

    @Override
    protected Map<Field<?>, Object> columnsOf(DSLContext tx, Nurse nurse) {
        return Map.of(NURSES.QUALIFICATION, nurse.getQualification(), NURSES.TRAINING_HOURS, nurse.getTrainingHours());
    }

    @Override
    protected Nurse toAggregate(Record row) {
        return Nurse.with(
                new NurseID(row.get(NURSES.EXTERNAL_ID)),
                People.person(row),
                row.get(NURSES.QUALIFICATION),
                row.get(NURSES.TRAINING_HOURS));
    }
}
