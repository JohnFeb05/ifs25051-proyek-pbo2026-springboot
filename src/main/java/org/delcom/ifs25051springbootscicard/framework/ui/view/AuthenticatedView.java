package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.framework.security.AuthSession;

abstract class AuthenticatedView extends VerticalLayout implements BeforeEnterObserver {
    AuthenticatedView() {
        getElement().setAttribute("role", "main");
    }

    protected User user() { return AuthSession.currentUser(); }

    @Override public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser() == null) {
            event.forwardTo("login");
        }
    }

    protected boolean requireAdmin() {
        if (!AuthSession.isAdmin()) {
            UI.getCurrent().navigate("dashboard");
            return false;
        }
        return true;
    }
}
