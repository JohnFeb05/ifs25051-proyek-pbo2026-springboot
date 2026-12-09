package org.delcom.ifs25051springbootscicard.framework.config;

import org.delcom.ifs25051springbootscicard.domain.entity.User;
import org.delcom.ifs25051springbootscicard.domain.repository.UserRepository;
import org.delcom.ifs25051springbootscicard.usecase.auth.SeedAdminUseCase;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import java.util.Locale;

@Component
public class DataInitializer implements ApplicationRunner {
    private final SeedAdminUseCase seedAdmin;
    private final UserRepository users;
    @Value("${ROOT_USERNAME:}") private String username;
    @Value("${ROOT_PASSWORD:}") private String password;

    public DataInitializer(SeedAdminUseCase seedAdmin, UserRepository users) {
        this.seedAdmin = seedAdmin;
        this.users = users;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedAdmin.execute("Administrator", username, password);
        backfillUsernames();
    }

    private void backfillUsernames() {
        for (User user : users.findAll()) {
            if (user.username() != null && !user.username().isBlank()) continue;
            String base = usernameBase(user);
            String candidate = base;
            for (int suffix = 2; users.findByUsername(candidate).isPresent(); suffix++) {
                String suffixText = Integer.toString(suffix);
                candidate = base.substring(0, Math.min(base.length(), 30 - suffixText.length())) + suffixText;
            }
            users.save(user.withUsername(candidate));
        }
    }

    private static String usernameBase(User user) {
        String email = user.email() == null ? "" : user.email();
        int at = email.indexOf('@');
        String localPart = (at < 0 ? email : email.substring(0, at)).trim().toLowerCase(Locale.ROOT);
        String base = localPart.replaceAll("[^a-z0-9._-]", "_");
        if (base.isBlank() || !Character.isLetterOrDigit(base.charAt(0))) base = "user" + base;
        if (base.length() < 3) base = "user" + base;
        return base.substring(0, Math.min(base.length(), 30));
    }
}
