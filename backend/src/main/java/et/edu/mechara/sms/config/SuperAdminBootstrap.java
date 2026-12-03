package et.edu.mechara.sms.config;

import et.edu.mechara.sms.domain.Role;
import et.edu.mechara.sms.domain.UserEntity;
import et.edu.mechara.sms.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.bootstrap.superadmin.enabled", havingValue = "true", matchIfMissing = true)
public class SuperAdminBootstrap implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(SuperAdminBootstrap.class);

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public SuperAdminBootstrap(UserRepository users,
                               PasswordEncoder passwordEncoder,
                               @Value("${app.bootstrap.superadmin.username:nadiri}") String username,
                               @Value("${app.bootstrap.superadmin.password:}") String password) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (username == null || username.isBlank() || username.length() > 80) {
            throw new IllegalStateException("SUPERADMIN_USERNAME must be between 1 and 80 characters");
        }

        var existingUser = users.findByUsername(username);
        if (existingUser.isPresent()) {
            if (existingUser.get().role != Role.SUPER_ADMIN) {
                throw new IllegalStateException("SUPERADMIN_USERNAME is already assigned to a non-superadmin account");
            }
            return;
        }

        if (password == null || password.isBlank()) {
            throw new IllegalStateException("Set SUPERADMIN_PASSWORD to create the initial superadmin account");
        }
        if (password.length() < 12) {
            throw new IllegalStateException("SUPERADMIN_PASSWORD must be at least 12 characters");
        }
        if (users.count() >= 9999) {
            throw new IllegalStateException("The four-digit account ID limit (9999) has been reached");
        }

        users.saveAndFlush(new UserEntity(username, passwordEncoder.encode(password), Role.SUPER_ADMIN));
        logger.info("Created initial superadmin account '{}'", username);
    }
}
