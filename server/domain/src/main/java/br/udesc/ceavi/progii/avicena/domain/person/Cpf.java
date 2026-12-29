package br.udesc.ceavi.progii.avicena.domain.person;

import br.udesc.ceavi.progii.avicena.domain.ValueObject;

public record Cpf(String value) implements ValueObject {

    public Cpf {
        value = value == null ? "" : value.replaceAll("\\D", "");
    }

    public static Cpf of(String raw) {
        return new Cpf(raw);
    }

    public boolean isValid() {
        if (value.length() != 11 || value.chars().distinct().count() == 1) return false;
        return checkDigit(9) == value.charAt(9) - '0' && checkDigit(10) == value.charAt(10) - '0';
    }

    public String formatted() {
        if (value.length() != 11) return value;
        return value.substring(0, 3) + "." + value.substring(3, 6) + "." + value.substring(6, 9) + "-"
                + value.substring(9);
    }

    private int checkDigit(int position) {
        int sum = 0;
        for (int i = 0; i < position; i++) sum += (value.charAt(i) - '0') * (position + 1 - i);
        int rest = sum * 10 % 11;
        return rest == 10 ? 0 : rest;
    }

    @Override
    public String toString() {
        return formatted();
    }
}
