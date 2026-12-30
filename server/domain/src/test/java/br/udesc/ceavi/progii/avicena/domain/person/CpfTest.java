package br.udesc.ceavi.progii.avicena.domain.person;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CpfTest {

    @Test
    void keepsOnlyTheDigits() {
        assertEquals("52998224725", Cpf.of("529.982.247-25").value());
    }

    @Test
    void acceptsACpfWithValidCheckDigits() {
        assertTrue(Cpf.of("529.982.247-25").isValid());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"52998224724", "11111111111", "5299822472", "abc"})
    void rejectsAMalformedCpf(String raw) {
        assertFalse(Cpf.of(raw).isValid());
    }

    @Test
    void formatsElevenDigitsWithPunctuation() {
        assertEquals("529.982.247-25", Cpf.of("52998224725").formatted());
    }
}
