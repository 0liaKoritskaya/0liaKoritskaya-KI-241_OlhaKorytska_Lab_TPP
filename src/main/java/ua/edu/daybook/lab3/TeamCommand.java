package ua.edu.daybook.lab3;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.regex.Pattern;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

@Component
class TeamCommand {
    private static final Pattern COMMAND = Pattern.compile(
            "\\s*(read|insert|update|delete)\\s+([a-z_]+)\\s*\\((.*)\\)\\s*;?\\s*",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern FIELD = Pattern.compile(
            "\\s*([a-z_]+)\\s*=\\s*(?:'((?:[^']|'')*)'|(-?\\d+))\\s*",
            Pattern.CASE_INSENSITIVE);

    private final TeamRecords records;

    TeamCommand(TeamRecords records) {
        this.records = records;
    }

    int run(String input) {
        try {
            execute(input);
            return 0;
        } catch (IllegalArgumentException | NoSuchElementException exception) {
            System.err.println(exception.getMessage());
        } catch (DuplicateKeyException exception) {
            System.err.println("Сезон із таким роком уже існує.");
        } catch (DataAccessException exception) {
            System.err.println("Не вдалося виконати операцію з базою даних.");
        }
        return 1;
    }

    private void execute(String input) {
        var match = COMMAND.matcher(input);
        if (!match.matches()) {
            throw new IllegalArgumentException("Формат команди: операція таблиця(поле=значення).");
        }
        TeamTable table = TeamTable.byName(match.group(2).toLowerCase(Locale.ROOT));
        Map<String, Object> fields = fields(match.group(3));
        switch (match.group(1).toLowerCase(Locale.ROOT)) {
            case "read" -> {
                if (!fields.isEmpty()) {
                    throw new IllegalArgumentException("Для read залиш дужки порожніми.");
                }
                var rows = records.read(table);
                rows.forEach(System.out::println);
                System.out.println("Записів: " + rows.size());
            }
            case "insert" -> System.out.println("Створено запис ID " + records.insert(table, fields) + ".");
            case "update" -> {
                long id = id(fields.remove("id"));
                records.update(table, id, fields);
                System.out.println("Запис ID " + id + " оновлено.");
            }
            case "delete" -> {
                long id = id(fields.remove("id"));
                if (!fields.isEmpty()) {
                    throw new IllegalArgumentException("Для delete вкажи лише ID.");
                }
                records.delete(table, id);
                System.out.println("Запис ID " + id + " видалено.");
            }
            default -> throw new IllegalArgumentException("Невідома операція.");
        }
    }

    private static Map<String, Object> fields(String input) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (input.isBlank()) {
            return result;
        }

        var match = FIELD.matcher(input);
        int offset = 0;
        while (true) {
            match.region(offset, input.length());
            if (!match.lookingAt()) {
                throw new IllegalArgumentException("Некоректне поле команди.");
            }
            String name = match.group(1).toLowerCase(Locale.ROOT);
            String value = match.group(2) == null ? match.group(3) : match.group(2).replace("''", "'");
            if (result.putIfAbsent(name, value) != null) {
                throw new IllegalArgumentException("Поле вказано двічі: " + name);
            }

            offset = match.end();
            if (offset == input.length()) {
                return result;
            }
            if (input.charAt(offset++) != ',') {
                throw new IllegalArgumentException("Відокрем поля комою.");
            }
        }
    }

    private static long id(Object input) {
        try {
            long id = Long.parseLong((String) input);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // Missing and malformed values share the same error.
        }
        throw new IllegalArgumentException("Вкажи додатний цілий ID.");
    }
}
