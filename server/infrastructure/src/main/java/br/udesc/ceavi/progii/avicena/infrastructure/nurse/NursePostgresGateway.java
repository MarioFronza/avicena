package br.udesc.ceavi.progii.avicena.infrastructure.nurse;

import static br.udesc.ceavi.progii.avicena.infrastructure.persistence.jooq.Tables.NURSES;

import br.udesc.ceavi.progii.avicena.domain.nurse.Nurse;
import br.udesc.ceavi.progii.avicena.domain.nurse.NurseID;
import br.udesc.ceavi.progii.avicena.domain.person.PeopleGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.person.People;
import br.udesc.ceavi.progii.avicena.infrastructure.person.PeoplePostgresGateway;
import br.udesc.ceavi.progii.avicena.infrastructure.person.RoleTable;
import java.util.Map;
import java.util.function.UnaryOperator;
import org.jooq.DSLContext;

public final class NursePostgresGateway {

    private NursePostgresGateway() {}

    public static PeopleGateway<Nurse, NurseID> using(DSLContext dsl) {
        return new PeoplePostgresGateway<>(
                dsl,
                new RoleTable<>(
                        Nurse.class,
                        NURSES,
                        NURSES.EXTERNAL_ID,
                        NURSES.PERSON_ID,
                        NURSES.UPDATED_AT,
                        (tx, nurse) -> Map.of(
                                NURSES.QUALIFICATION,
                                nurse.qualification(),
                                NURSES.TRAINING_HOURS,
                                nurse.trainingHours()),
                        row -> new Nurse(
                                new NurseID(row.get(NURSES.EXTERNAL_ID)),
                                People.person(row),
                                row.get(NURSES.QUALIFICATION),
                                row.get(NURSES.TRAINING_HOURS)),
                        UnaryOperator.identity(),
                        Map.of()));
    }
}
