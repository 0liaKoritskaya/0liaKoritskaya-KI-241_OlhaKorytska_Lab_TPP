package ua.edu.daybook.lab3;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.StringJoiner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class TeamRecords {
    private final JdbcTemplate jdbc;

    TeamRecords(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    List<Map<String, Object>> read(TeamTable table) {
        return jdbc.queryForList("SELECT id, " + columns(table) + " FROM " + table.name + " ORDER BY id");
    }

    long insert(TeamTable table, Map<String, Object> values) {
        Object[] parameters = parameters(table, values);
        String placeholders = String.join(", ", java.util.Collections.nCopies(parameters.length, "?"));
        return jdbc.queryForObject(
                "INSERT INTO " + table.name + " (" + columns(table) + ") VALUES (" + placeholders + ") RETURNING id",
                Long.class,
                parameters);
    }

    void update(TeamTable table, long id, Map<String, Object> values) {
        validateId(id);
        Object[] parameters = java.util.Arrays.copyOf(parameters(table, values), table.fields.size() + 1);
        parameters[parameters.length - 1] = id;
        StringJoiner assignments = new StringJoiner(", ");
        table.fields.forEach(field -> assignments.add(field.name() + " = ?"));
        requireRecord(jdbc.update("UPDATE " + table.name + " SET " + assignments + " WHERE id = ?", parameters));
    }

    void delete(TeamTable table, long id) {
        validateId(id);
        requireRecord(jdbc.update("DELETE FROM " + table.name + " WHERE id = ?", id));
    }

    private static Object[] parameters(TeamTable table, Map<String, Object> values) {
        if (values.size() != table.fields.size()) {
            throw new IllegalArgumentException("Вкажи всі поля обраної таблиці.");
        }
        return table.fields.stream().map(field -> field.validate(values.get(field.name()))).toArray();
    }

    private static String columns(TeamTable table) {
        StringJoiner columns = new StringJoiner(", ");
        table.fields.forEach(field -> columns.add(field.name()));
        return columns.toString();
    }

    private static void validateId(long id) {
        if (id < 1) {
            throw new IllegalArgumentException("ID має бути додатним цілим числом.");
        }
    }

    private static void requireRecord(int affectedRows) {
        if (affectedRows == 0) {
            throw new NoSuchElementException("Запис із таким ID не знайдено.");
        }
    }
}
