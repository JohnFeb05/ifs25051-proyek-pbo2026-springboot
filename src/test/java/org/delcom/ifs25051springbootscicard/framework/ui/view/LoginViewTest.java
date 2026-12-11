package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import org.delcom.ifs25051springbootscicard.usecase.auth.LoginUserUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class LoginViewTest {
    @AfterEach
    void tearDown() {
        MockVaadin.tearDown();
    }

    @Test
    void exposesStableIdsForGradingLoginSelectors() {
        MockVaadin.setup();
        LoginView view = new LoginView(mock(LoginUserUseCase.class));
        UI.getCurrent().add(view);

        assertEquals("main", view.getElement().getAttribute("role"));
        assertEquals("login-username-field", find(view, TextField.class).getId().orElseThrow());
        assertEquals("login-password-field", find(view, PasswordField.class).getId().orElseThrow());
        assertEquals("login-submit", find(view, Button.class).getId().orElseThrow());
    }

    private static <T extends Component> T find(Component root, Class<T> type) {
        return descendants(root)
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Component not found: " + type.getSimpleName()));
    }

    private static Stream<Component> descendants(Component component) {
        return Stream.concat(Stream.of(component), component.getChildren().flatMap(LoginViewTest::descendants));
    }
}
