package com.mickey.MovieApplication.service;

import com.mickey.MovieApplication.dto.RegisterRequest;
import com.mickey.MovieApplication.entity.enums.Role;
import com.mickey.MovieApplication.repository.UserRepository;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AdminBootstrapService implements ApplicationRunner {

    private final UserRepository userRepository;
    private final AuthService authService;
    private final Validator validator;

    @Value("${app.bootstrap-admin.enabled:false}")
    private boolean enabled;

    @Value("${app.bootstrap-admin.username:}")
    private String username;

    @Value("${app.bootstrap-admin.email:}")
    private String email;

    @Value("${app.bootstrap-admin.password:}")
    private String password;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled || userRepository.existsByRole(Role.ADMIN)) {
            return;
        }

        RegisterRequest request = new RegisterRequest(
                username,
                email,
                password
        );

        if (!validator.validate(request).isEmpty()) {
            throw new IllegalStateException(
                    "Initial administrator credentials are invalid"
            );
        }

        authService.registerAdminUser(request);
    }
}
