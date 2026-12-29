package br.udesc.ceavi.progii.avicena.domain.diagnosis;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;
import br.udesc.ceavi.progii.avicena.domain.validation.Validator;
import java.math.BigDecimal;

public record VitalSigns(BigDecimal bloodPressure, BigDecimal temperature, Integer height, Integer weight)
        implements ValueObject {

    private static final BigDecimal MAX_TEMPERATURE = new BigDecimal("999.9");

    void validate(Validator validator) {
        validator
                .notNegative("bloodPressure", bloodPressure)
                .notNegative("temperature", temperature)
                .atMost("temperature", temperature, MAX_TEMPERATURE)
                .notNegative("height", height)
                .notNegative("weight", weight);
    }
}
