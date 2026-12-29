package br.udesc.ceavi.progii.avicena.domain.person;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;
import java.util.stream.IntStream;

public record Cpf(String value) implements ValueObject {

    private static final int LENGTH = 11;

    public Cpf {
        value = value == null ? "" : value.replaceAll("\\D", "");
    }

    public static Cpf of(String raw) {
        return new Cpf(raw);
    }

    public boolean isValid() {
        return value.length() == LENGTH
                && value.chars().distinct().count() > 1
                && checkDigit(9) == digit(9)
                && checkDigit(10) == digit(10);
    }

    public String formatted() {
        return value.length() != LENGTH ? value : value.replaceFirst("(\\d{3})(\\d{3})(\\d{3})(\\d{2})", "$1.$2.$3-$4");
    }

    @Override
    public String toString() {
        return formatted();
    }

    private int checkDigit(int position) {
        int sum = IntStream.range(0, position)
                .map(index -> digit(index) * (position + 1 - index))
                .sum();
        return sum * 10 % 11 % 10;
    }

    private int digit(int index) {
        return value.charAt(index) - '0';
    }
}
