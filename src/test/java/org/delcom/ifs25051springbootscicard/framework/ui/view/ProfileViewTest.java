package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.github.mvysny.kaributesting.v10.ButtonKt;
import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.framework.security.AuthSession;
import org.delcom.ifs25051springbootscicard.usecase.auth.UpdateProfileUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Predicate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProfileViewTest {
    private static final User USER_WITH_USERNAME = user("test", "/profile.png");
    private static final User USER_WITH_EMAIL = user(null, null);
    private UpdateProfileUseCase update;

    @BeforeEach
    void setUp() {
        MockVaadin.setup();
        update = mock(UpdateProfileUseCase.class);
    }

    @AfterEach
    void tearDown() {
        MockVaadin.tearDown();
    }

    @Test
    void showsUsernameAndPhotoAndHandlesSaveFailure() {
        AuthSession.signIn(USER_WITH_USERNAME);
        doThrow(new IllegalStateException("Profile update failed"))
                .when(update).execute(eq(USER_WITH_USERNAME.id()), anyString(),
                        nullable(InputStream.class), nullable(String.class));

        ProfileView view = createView();

        assertEquals("main", view.getElement().getAttribute("role"));
        assertEquals(USER_WITH_USERNAME.name(), find(view, TextField.class,
                field -> "Nama".equals(field.getLabel())).getValue());
        assertTrue(find(view, TextField.class, field -> "Username".equals(field.getLabel())).isReadOnly());
        assertNotNull(find(view, Image.class, image -> "/profile.png".equals(image.getSrc())));

        ButtonKt._click(find(view, Button.class, button -> "Simpan profil".equals(button.getText())));
        verify(update).execute(eq(USER_WITH_USERNAME.id()), anyString(),
                nullable(InputStream.class), nullable(String.class));
    }

    @Test
    void showsEmailAndOmitsPhotoWhenUsernameAndPhotoAreMissing() {
        AuthSession.signIn(USER_WITH_EMAIL);

        ProfileView view = createView();

        assertTrue(find(view, EmailField.class, field -> "Email".equals(field.getLabel())).isReadOnly());
        assertNull(findOrNull(view, Image.class, image -> true));
    }

    @Test
    void omitsProfileFormWithoutAuthenticatedUser() {
        AuthSession.signOut();

        ProfileView view = createView();

        assertNull(findOrNull(view, TextField.class, field -> true));
        assertNull(findOrNull(view, EmailField.class, field -> true));
    }

    private ProfileView createView() {
        ProfileView view = new ProfileView(update);
        UI.getCurrent().add(view);
        return view;
    }

    private static User user(String username, String photoPath) {
        return new User("user-1", "Test User", "test@example.com", username, "hash", Role.USER,
                photoPath, 0, LocalDate.now(), LocalDateTime.now());
    }

    private static <T extends Component> T find(
            Component root, Class<T> type, Predicate<T> predicate) {
        return descendants(root)
                .filter(type::isInstance)
                .map(type::cast)
                .filter(predicate)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Component not found: " + type.getSimpleName()));
    }

    private static <T extends Component> T findOrNull(
            Component root, Class<T> type, Predicate<T> predicate) {
        return descendants(root)
                .filter(type::isInstance)
                .map(type::cast)
                .filter(predicate)
                .findFirst()
                .orElse(null);
    }

    private static Stream<Component> descendants(Component component) {
        return Stream.concat(Stream.of(component), component.getChildren().flatMap(ProfileViewTest::descendants));
    }
}
