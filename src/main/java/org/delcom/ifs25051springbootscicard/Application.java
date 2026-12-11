package org.delcom.ifs25051springbootscicard;

import io.github.cdimascio.dotenv.Dotenv;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.dependency.JavaScript;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.server.AppShellSettings;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@StyleSheet("styles/scicard.css")
@JavaScript("context://scripts/accessibility.js")
@Meta(name = "description", content = "SciCard membantu Anda belajar konsep sains melalui flashcard, kuis, dan pengulangan terjadwal.")
public class Application implements AppShellConfigurator {
    @Override
    public void configurePage(AppShellSettings settings) {
        settings.setPageTitle("SciCard | Belajar Sains");
    }

    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        dotenv.entries().forEach(entry -> {
            String value = entry.getValue();
            if (!value.isBlank()) {
                System.setProperty(entry.getKey(), value);
            }
        });
        validateDatabaseConnection(System.getProperty("DB_CONNECTION", System.getenv("DB_CONNECTION")));
        SpringApplication.run(Application.class, args);
    }

    static void validateDatabaseConnection(String connection) {
        if (connection != null && !connection.equalsIgnoreCase("pgsql")
                && !connection.equalsIgnoreCase("postgresql")) {
            throw new IllegalArgumentException("DB_CONNECTION hanya mendukung pgsql.");
        }
    }
}
