package ua.edu.daybook.lab3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Lab3Application {
    public static void main(String[] args) {
        if (args.length == 1 && !args[0].startsWith("--")) {
            var app = new SpringApplication(Lab3Application.class);
            app.setWebApplicationType(WebApplicationType.NONE);
            try (var context = app.run()) {
                int exitCode = context.getBean(TeamCommand.class).run(args[0]);
                if (exitCode == 0) {
                    return;
                }
            }
            System.exit(1);
        } else {
            SpringApplication.run(Lab3Application.class, args);
        }
    }
}
