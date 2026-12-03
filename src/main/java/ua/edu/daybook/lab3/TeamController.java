package ua.edu.daybook.lab3;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tables")
class TeamController {
    private final TeamRecords records;

    TeamController(TeamRecords records) {
        this.records = records;
    }

    @GetMapping
    List<TableInfo> tables() {
        return Arrays.stream(TeamTable.values())
                .map(table -> new TableInfo(table.name, table.label, table.fields))
                .toList();
    }

    @GetMapping("/{name}")
    List<Map<String, Object>> read(@PathVariable String name) {
        return records.read(TeamTable.byName(name));
    }

    @PostMapping("/{name}")
    @ResponseStatus(HttpStatus.CREATED)
    Map<String, Long> insert(@PathVariable String name, @RequestBody Map<String, Object> fields) {
        return Map.of("id", records.insert(TeamTable.byName(name), fields));
    }

    @PutMapping("/{name}/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void update(@PathVariable String name, @PathVariable long id, @RequestBody Map<String, Object> fields) {
        records.update(TeamTable.byName(name), id, fields);
    }

    @DeleteMapping("/{name}/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String name, @PathVariable long id) {
        records.delete(TeamTable.byName(name), id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<Map<String, String>> invalid(IllegalArgumentException exception) {
        return error(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(NoSuchElementException.class)
    ResponseEntity<Map<String, String>> missing(NoSuchElementException exception) {
        return error(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    ResponseEntity<Map<String, String>> duplicate() {
        return error(HttpStatus.CONFLICT, "Сезон із таким роком уже існує.");
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<Map<String, String>> databaseError() {
        return error(HttpStatus.SERVICE_UNAVAILABLE, "Не вдалося виконати операцію з базою даних.");
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }

    record TableInfo(String name, String label, List<TeamTable.Field> fields) {}
}
