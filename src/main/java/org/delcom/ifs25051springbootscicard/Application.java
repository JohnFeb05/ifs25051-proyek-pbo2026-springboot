package org.delcom.ifs25051springbootscicard;

import io.github.cdimascio.dotenv.Dotenv;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.dependency.JavaScript;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@StyleSheet("styles/scicard.css")
@JavaScript("https://cdn.jsdelivr.net/npm/mathjax@3/es5/tex-mml-chtml.js")
public class Application implements AppShellConfigurator {
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
        validateDatabaseConnection();
        SpringApplication.run(Application.class, args);
    }

    private static void validateDatabaseConnection() {
        String connection = System.getProperty("DB_CONNECTION", System.getenv("DB_CONNECTION"));
        if (connection != null && !connection.equalsIgnoreCase("pgsql")
                && !connection.equalsIgnoreCase("postgresql")) {
            throw new IllegalArgumentException("DB_CONNECTION hanya mendukung pgsql.");
        }
    }
}
