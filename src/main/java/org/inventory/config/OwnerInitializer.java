package org.inventory.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.inventory.entity.Role;
import org.inventory.entity.User;
import org.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OwnerInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.manager.username:admin_manager}")
    private String username;

    @Value("${app.manager.password:Admin@1375}")
    private String password;

    @Override
    public void run(String... args) {
        User user = userRepository.findByUsername(username)
                .orElseGet(() -> User.builder()
                        .username(username)
                        .role(Role.OWNER)
                        .build());

        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.OWNER);
        user.setEnabled(true);
        userRepository.save(user);

        log.info(">>> Owner account '{}' synced with configured password.", username);
    }
}
