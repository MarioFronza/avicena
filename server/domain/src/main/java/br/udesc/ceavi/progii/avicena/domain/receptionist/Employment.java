package br.udesc.ceavi.progii.avicena.domain.receptionist;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;
import java.math.BigDecimal;

public record Employment(Integer workHours, BigDecimal salary, Integer overtimeHours, String laborCardNumber)
        implements ValueObject {

    private static final int LABOR_CARD_LENGTH = 20;

    void validate(Validator validator) {
        validator
                .present("workHours", workHours)
                .present("salary", salary)
                .present("overtimeHours", overtimeHours)
                .notBlank("laborCardNumber", laborCardNumber, LABOR_CARD_LENGTH);
    }
}
