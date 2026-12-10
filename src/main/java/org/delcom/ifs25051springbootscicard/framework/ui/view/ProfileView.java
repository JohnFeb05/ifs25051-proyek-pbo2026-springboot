package org.delcom.ifs25051springbootscicard.framework.ui.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25051springbootscicard.framework.security.AuthSession;
import org.delcom.ifs25051springbootscicard.framework.ui.MainLayout;
import org.delcom.ifs25051springbootscicard.usecase.auth.UpdateProfileUseCase;

@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | SciCard")
public class ProfileView extends AuthenticatedView {
    private static final String FIELD_WIDTH = "min(100%, 500px)";

    public ProfileView(UpdateProfileUseCase update) {
        addClassName("page-shell");
        setWidthFull();
        if (user() == null) return;
        add(new H2("Profil"));
        TextField name = new TextField("Nama");
        name.setValue(user().name());
        name.setWidth(FIELD_WIDTH);
        Component loginId;
        if (user().username() != null) {
            TextField username = new TextField("Username");
            username.setValue(user().username());
            username.setReadOnly(true);
            username.setWidth(FIELD_WIDTH);
            loginId = username;
        } else {
            EmailField email = new EmailField("Email");
            email.setValue(user().email());
            email.setReadOnly(true);
            email.setWidth(FIELD_WIDTH);
            loginId = email;
        }
        if (user().photoPath() != null) {
            Image image = new Image(user().photoPath(), "Foto profil");
            image.setWidth("120px");
            image.setHeight("120px");
            image.getStyle().set("border-radius", "50%").set("object-fit", "cover");
            add(image);
        }
        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/webp", ".png", ".jpg", ".jpeg", ".webp");
        upload.setMaxFileSize(10 * 1024 * 1024);
        Button save = new Button("Simpan profil", event -> {
            try {
                var result = update.execute(user().id(), name.getValue(),
                        buffer.getFileData() == null ? null : buffer.getInputStream(), buffer.getFileName());
                AuthSession.signIn(result);
                Notification.show("Profil berhasil diperbarui.");
                UI.getCurrent().getPage().reload();
            } catch (RuntimeException exception) { Notification.show(exception.getMessage()); }
        });
        save.addClassName("primary-action");
        Button logout = new Button("Keluar", event -> {
            AuthSession.signOut();
            UI.getCurrent().navigate("login");
        });
        add(name, loginId, upload, save, logout);
    }
}
