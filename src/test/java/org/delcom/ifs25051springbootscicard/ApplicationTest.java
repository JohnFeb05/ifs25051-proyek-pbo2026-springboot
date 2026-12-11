package org.delcom.ifs25051springbootscicard;

import com.vaadin.flow.component.page.Inline;
import com.vaadin.flow.server.AppShellSettings;
import io.github.cdimascio.dotenv.Dotenv;
import io.github.cdimascio.dotenv.DotenvBuilder;
import io.github.cdimascio.dotenv.DotenvEntry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApplicationTest {
    @Test
    void configurePageSetsDefaultTitle() {
        Application application = new Application();
        AppShellSettings settings = mock(AppShellSettings.class);

        application.configurePage(settings);

        verify(settings).setPageTitle("SciCard | Belajar Sains");
        verify(settings).addInlineFromFile(
                "META-INF/resources/scripts/accessibility.js", Inline.Wrapping.JAVASCRIPT);
    }

    @Test
    void mainLoadsDotenvEntriesValidatesDatabaseAndStartsSpring() {
        DotenvBuilder builder = mock(DotenvBuilder.class);
        Dotenv dotenv = mock(Dotenv.class);
        String oldValue = System.getProperty("SCICARD_TEST_DOTENV");
        String oldEmptyValue = System.getProperty("SCICARD_TEST_EMPTY");
        String oldConnection = System.getProperty("DB_CONNECTION");
        System.setProperty("DB_CONNECTION", "POSTGRESQL");
        System.setProperty("SCICARD_TEST_EMPTY", "existing");
        when(builder.ignoreIfMissing()).thenReturn(builder);
        when(builder.load()).thenReturn(dotenv);
        when(dotenv.entries()).thenReturn(Set.of(
                new DotenvEntry("SCICARD_TEST_DOTENV", "loaded"),
                new DotenvEntry("SCICARD_TEST_EMPTY", "")));

        try (var dotenvMock = mockStatic(Dotenv.class);
             var springMock = mockStatic(SpringApplication.class)) {
            dotenvMock.when(Dotenv::configure).thenReturn(builder);
            String[] args = {"--spring.main.web-application-type=none"};
            springMock.when(() -> SpringApplication.run(Application.class, args)).thenReturn(null);

            Application.main(args);

            assertEquals("loaded", System.getProperty("SCICARD_TEST_DOTENV"));
            assertEquals("existing", System.getProperty("SCICARD_TEST_EMPTY"));
            springMock.verify(() -> SpringApplication.run(Application.class, args));
        } finally {
            restoreProperty("SCICARD_TEST_DOTENV", oldValue);
            restoreProperty("SCICARD_TEST_EMPTY", oldEmptyValue);
            restoreProperty("DB_CONNECTION", oldConnection);
        }
    }

    @Test
    void databaseConnectionAllowsPostgresAliasesAndMissingValue() {
        assertDoesNotThrow(() -> Application.validateDatabaseConnection(null));
        assertDoesNotThrow(() -> Application.validateDatabaseConnection("pgsql"));
        assertDoesNotThrow(() -> Application.validateDatabaseConnection("POSTGRESQL"));
        assertThrows(IllegalArgumentException.class,
                () -> Application.validateDatabaseConnection("mysql"));
    }

    private static void restoreProperty(String key, String previousValue) {
        if (previousValue == null) System.clearProperty(key);
        else System.setProperty(key, previousValue);
    }
}
