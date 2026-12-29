package br.udesc.ceavi.progii.avicena.domain.diagnosis;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;
import java.math.BigDecimal;

public record VitalSigns(BigDecimal bloodPressure, BigDecimal temperature, Integer height, Integer weight)
        implements ValueObject {}
