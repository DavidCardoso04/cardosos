package com.cardosos.auth.internal;

import com.cardosos.auth.domain.AdminUser;
import com.cardosos.auth.domain.AdminUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class AdminUserBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserBootstrap.class);

    private final AdminUserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    AdminUserBootstrap(AdminUserRepository users, PasswordEncoder passwordEncoder,
                       @Value("${auth.admin-email:}") String email,
                       @Value("${auth.admin-password:}") String password) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank()) {
            log.info("ADMIN_EMAIL/ADMIN_PASSWORD não definidos — nenhum administrador criado");
            return;
        }

        users.findByEmail(email).ifPresentOrElse(
                existing -> {
                    // Repor a password a cada arranque permite recuperar acesso mudando a
                    // variável de ambiente, sem mexer na base de dados à mão.
                    existing.changePasswordHash(passwordEncoder.encode(password));
                    log.info("Administrador {} já existia — password reposta a partir do ambiente", email);
                },
                () -> {
                    users.save(new AdminUser(email, passwordEncoder.encode(password)));
                    log.info("Administrador {} criado", email);
                });
    }
}
