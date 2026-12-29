package br.udesc.ceavi.progii.avicena.domain.receptionist;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;
import java.math.BigDecimal;

public record Employment(Integer workHours, BigDecimal salary, Integer overtimeHours, String laborCardNumber)
        implements ValueObject {}
