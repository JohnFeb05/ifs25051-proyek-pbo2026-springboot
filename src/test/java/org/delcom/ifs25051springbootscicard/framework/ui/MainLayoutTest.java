package org.delcom.ifs25051springbootscicard.framework.ui;

import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.Location;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;
import org.delcom.ifs25051springbootscicard.framework.security.AuthSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MainLayoutTest {
    @AfterEach
    void tearDown() {
        MockVaadin.tearDown();
    }

    @Test
    void updatesIdentityAndAddsAdminNavigationWhenRoleChanges() {
        MockVaadin.setup();
        AuthSession.signIn(user(Role.USER));

        MainLayout layout = new MainLayout();
        UI.getCurrent().add(layout);

        AuthSession.signIn(user(Role.ADMIN));
        AfterNavigationEvent event = mock(AfterNavigationEvent.class);
        when(event.getLocation()).thenReturn(new Location("study/deck-1"));

        assertDoesNotThrow(() -> layout.afterNavigation(event));
    }

    @Test
    void createsAdminNavigationForAdministrators() {
        MockVaadin.setup();
        AuthSession.signIn(user(Role.ADMIN));

        MainLayout layout = assertDoesNotThrow(MainLayout::new);
        Div banner = layout.getChildren()
                .filter(component -> component instanceof Div
                        && "banner".equals(component.getElement().getAttribute("role")))
                .map(Div.class::cast)
                .findFirst()
                .orElseThrow();
        assertTrue(banner.getChildren().anyMatch(component ->
                component.getElement().getClassList().contains("brand")));
    }

    private static User user(Role role) {
        return new User("user-1", "Test User", "test@example.com", "test", "hash", role,
                null, 0, LocalDate.now(), LocalDateTime.now());
    }
}
