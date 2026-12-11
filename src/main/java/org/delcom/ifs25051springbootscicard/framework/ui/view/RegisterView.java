package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25051springbootscicard.framework.security.AuthSession;
import org.delcom.ifs25051springbootscicard.usecase.auth.RegisterUserUseCase;

@Route("register")
@PageTitle("Daftar | SciCard")
public class RegisterView extends VerticalLayout {
    public RegisterView(RegisterUserUseCase register) {
        setSizeFull();
        getElement().setAttribute("role", "main");
        addClassName("auth-page");
        VerticalLayout panel = new VerticalLayout();
        panel.addClassName("auth-panel");
        panel.setWidth("440px");
        panel.setMaxWidth("100%");
        TextField username = new TextField("Username");
        username.setHelperText("3-30 karakter: huruf kecil, angka, titik, garis bawah, atau tanda hubung.");
        PasswordField password = new PasswordField("Kata sandi (minimal 8 karakter)");
        Button submit = new Button("Buat akun", event -> {
            try {
                AuthSession.signIn(register.execute(username.getValue(), password.getValue()));
                UI.getCurrent().navigate("dashboard");
            } catch (RuntimeException exception) {
                Notification.show(exception.getMessage(), 4000, Notification.Position.MIDDLE);
            }
        });
        submit.addClassName("primary-action");
        panel.add(new H1("Buat akun SciCard"), username, password, submit,
                new Anchor("login", "Sudah punya akun? Masuk"));
        add(panel);
    }
}
