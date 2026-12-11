package org.delcom.ifs25051springbootscicard.framework.ui;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.framework.security.AuthSession;

public class MainLayout extends AppLayout implements AfterNavigationObserver {
    private static final String ADMIN_ROUTE = "admin";

    private final Span identity = new Span();
    private final VerticalLayout menu = new VerticalLayout();

    public MainLayout() {
        DrawerToggle toggle = new DrawerToggle();
        Span brand = new Span("SciCard");
        brand.addClassName("brand");
        identity.addClassName("identity");
        Div navbar = new Div(toggle, brand, identity);
        navbar.addClassName("app-navbar");
        navbar.getElement().setAttribute("role", "banner");
        addToNavbar(navbar);
        menu.setSpacing(false);
        menu.addClassName("nav-menu");
        menu.add(nav("Dashboard", "dashboard"), nav("Jelajahi", "explore"),
                nav("Profil", "profile"));
        if (AuthSession.isAdmin()) menu.add(nav("Admin", ADMIN_ROUTE));
        addToDrawer(menu);
    }

    @Override public void afterNavigation(AfterNavigationEvent event) {
        User user = AuthSession.currentUser();
        if (user == null) {
            UI.getCurrent().navigate("login");
            return;
        }
        identity.setText(user.name());
        if (user.role() == org.delcom.ifs25051springbootscicard.domain.enums.Role.ADMIN
                && menu.getChildren().noneMatch(component -> component instanceof Anchor a && a.getHref().contains(ADMIN_ROUTE))) {
            menu.add(nav("Admin", ADMIN_ROUTE));
        }
        String currentPath = event.getLocation().getPath();
        if (currentPath.startsWith("deck/") || currentPath.startsWith("study/")
                || currentPath.startsWith("quiz/")) currentPath = "dashboard";
        for (var component : menu.getChildren().toList()) {
            if (component instanceof Anchor link) {
                link.getElement().getClassList().set("active",
                        link.getHref().replaceFirst("^/", "").equals(currentPath));
            }
        }
    }

    private Anchor nav(String label, String path) {
        Anchor link = new Anchor("/" + path, label);
        link.addClassName("nav-link");
        return link;
    }
}
