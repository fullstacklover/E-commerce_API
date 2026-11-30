package com.ept.ecommerce.config;

import com.ept.ecommerce.entity.Role;
import com.ept.ecommerce.exception.EmailAlreadyExistsException;
import com.ept.ecommerce.exception.FieldValidationException;
import com.ept.ecommerce.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;














@Component
@Profile("bootstrap")
public class BootstrapAdminRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapAdminRunner.class);

    private final UserService userService;
    private final String adminName;
    private final String adminEmail;
    private final String adminPassword;

    public BootstrapAdminRunner(UserService userService,
                                 @Value("${app.bootstrap.admin-name}") String adminName,
                                 @Value("${app.bootstrap.admin-email}") String adminEmail,
                                 @Value("${app.bootstrap.admin-password}") String adminPassword) {
        this.userService = userService;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (userService.existsAdmin()) {
            log.info("[bootstrap] Un compte ADMIN existe deja : aucune modification effectuee.");
            return;
        }

        try {
            var created = userService.createAdminAccount(adminName, adminEmail, adminPassword, Role.ADMIN);
            log.info("[bootstrap] Premier compte ADMIN cree avec succes (id={}, email={}). "
                            + "Retirez maintenant le profil 'bootstrap' et les variables BOOTSTRAP_ADMIN_* "
                            + "puis redemarrez avec SPRING_PROFILES_ACTIVE=tp seul.",
                    created.id(), created.email());
        } catch (EmailAlreadyExistsException ex) {
            throw new IllegalStateException("[bootstrap] Echec : BOOTSTRAP_ADMIN_EMAIL est deja utilise. "
                    + "Aucun compte existant n'a ete modifie. Choisissez un autre email puis relancez.");
        } catch (FieldValidationException ex) {
            throw new IllegalStateException("[bootstrap] Les variables BOOTSTRAP_ADMIN_* ne respectent "
                    + "pas les regles de validation : " + ex.getErrors().keySet());
        }
    }
}
