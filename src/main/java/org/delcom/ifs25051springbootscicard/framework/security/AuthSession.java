package org.delcom.ifs25051springbootscicard.framework.security;

import com.vaadin.flow.server.VaadinSession;
import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.enums.Role;

public final class AuthSession {
    private static final String USER_ATTRIBUTE = AuthSession.class.getName() + ".user";
    private AuthSession() {}

    public static User currentUser() {
        VaadinSession session = VaadinSession.getCurrent();
        return session == null ? null : (User) session.getAttribute(USER_ATTRIBUTE);
    }
    public static void signIn(User user) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) throw new IllegalStateException("Sesi Vaadin tidak tersedia.");
        session.setAttribute(USER_ATTRIBUTE, user);
    }
    public static void signOut() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session != null) session.setAttribute(USER_ATTRIBUTE, null);
    }
    public static boolean isAdmin() {
        User user = currentUser();
        return user != null && user.role() == Role.ADMIN;
    }
}
