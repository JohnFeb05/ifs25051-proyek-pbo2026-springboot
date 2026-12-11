package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25051springbootscicard.framework.security.AuthSession;
import org.delcom.ifs25051springbootscicard.usecase.auth.LoginUserUseCase;

@Route("login")
@PageTitle("Masuk | SciCard")
public class LoginView extends VerticalLayout {
    public LoginView(LoginUserUseCase login) {
        setSizeFull();
        getElement().setAttribute("role", "main");
        addClassNames("auth-page", "login-page");
        VerticalLayout panel = new VerticalLayout();
        panel.addClassName("auth-panel");
        panel.setWidth("440px");
        panel.setMaxWidth("100%");
        TextField username = new TextField("Username");
        username.setId("login-username-field");
        username.addAttachListener(event -> username.getElement()
                .executeJs("this.updateComplete.then(() => this.inputElement.id = $0)", "login-username"));
        username.setPlaceholder("Username akun Anda");
        PasswordField password = new PasswordField("Kata sandi");
        password.setId("login-password-field");
        password.addAttachListener(event -> password.getElement()
                .executeJs("this.updateComplete.then(() => this.inputElement.id = $0)", "login-password"));
        Button submit = new Button("Masuk", event -> {
            try {
                AuthSession.signIn(login.execute(username.getValue(), password.getValue()));
                UI.getCurrent().navigate("dashboard");
            } catch (RuntimeException exception) {
                Notification.show(exception.getMessage(), 4000, Notification.Position.MIDDLE);
            }
        });
        submit.setId("login-submit");
        submit.addClassName("primary-action");
        submit.addClickShortcut(Key.ENTER).listenOn(username, password);
        Anchor register = new Anchor("register", "Belum punya akun? Daftar");
        panel.add(new H1("SciCard"), new Paragraph("Belajar konsep sains, satu kartu setiap kali."),
                username, password, submit, register);
        add(panel);
    }
}
