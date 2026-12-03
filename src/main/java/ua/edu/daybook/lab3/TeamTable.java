package ua.edu.daybook.lab3;

import java.util.List;

enum TeamTable {
    DRIVERS("drivers", "Пілоти", List.of(
            new Field("full_name", "Ім’я та прізвище", null, null, 120),
            new Field("nationality", "Громадянство", null, null, 80),
            new Field("car_number", "Номер боліда", 1, 99, null))),
    SEASONS("seasons", "Сезони", List.of(
            new Field("year", "Рік", 1950, 2100, null),
            new Field("description", "Опис", null, null, 240)));

    final String name;
    final String label;
    final List<Field> fields;

    TeamTable(String name, String label, List<Field> fields) {
        this.name = name;
        this.label = label;
        this.fields = fields;
    }

    static TeamTable byName(String name) {
        for (TeamTable table : values()) {
            if (table.name.equals(name)) {
                return table;
            }
        }
        throw new IllegalArgumentException("Невідома таблиця.");
    }

    record Field(String name, String label, Integer min, Integer max, Integer maxLength) {
        Object validate(Object input) {
            if (!(input instanceof String) && !(input instanceof Number)) {
                throw new IllegalArgumentException("Заповни поле «" + label + "».");
            }
            String value = input.toString().strip();
            if (min != null) {
                try {
                    int number = Integer.parseInt(value);
                    if (number >= min && number <= max) {
                        return number;
                    }
                } catch (NumberFormatException ignored) {
                    // Use the same range error for malformed and out-of-range input.
                }
                throw new IllegalArgumentException("Поле «" + label + "» має бути цілим числом від " + min + " до " + max + ".");
            }
            if (value.isEmpty() || value.codePointCount(0, value.length()) > maxLength) {
                throw new IllegalArgumentException("Поле «" + label + "» має містити від 1 до " + maxLength + " символів.");
            }
            return value;
        }
    }
}
