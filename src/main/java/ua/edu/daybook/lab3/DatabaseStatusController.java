package ua.edu.daybook.lab3;

import java.sql.SQLException;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DatabaseStatusController {
    private final DataSource dataSource;

    DatabaseStatusController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/api/database/status")
    ResponseEntity<Map<String, Boolean>> status() {
        try (var connection = dataSource.getConnection()) {
            return connection.isValid(2) ? ResponseEntity.ok(Map.of("connected", true)) : unavailable();
        } catch (SQLException exception) {
            return unavailable();
        }
    }

    private ResponseEntity<Map<String, Boolean>> unavailable() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("connected", false));
    }
}
