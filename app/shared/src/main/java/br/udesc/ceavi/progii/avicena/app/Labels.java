package br.udesc.ceavi.progii.avicena.app;

import java.util.Map;

public final class Labels {

    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("cpf", "CPF"),
            Map.entry("crm", "CRM"),
            Map.entry("zipCode", "ZIP code"),
            Map.entry("maritalStatus", "Marital status"),
            Map.entry("scheduledAt", "Date and time"),
            Map.entry("trainingHours", "Training hours"),
            Map.entry("workHours", "Work hours"),
            Map.entry("overtimeHours", "Overtime hours"),
            Map.entry("laborCardNumber", "Labor card number"),
            Map.entry("bloodPressure", "Blood pressure"),
            Map.entry("examNotes", "Exam notes"));

    private Labels() {}

    public static String of(String field) {
        return LABELS.getOrDefault(field, capitalize(field));
    }

    public static String of(Enum<?> value) {
        return capitalize(value.name().replace('_', ' ').toLowerCase());
    }

    private static String capitalize(String text) {
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
