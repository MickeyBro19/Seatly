package com.mickey.MovieApplication.service;

import com.mickey.MovieApplication.dto.LoginRequest;
import com.mickey.MovieApplication.dto.LoginResponse;
import com.mickey.MovieApplication.dto.RegisterRequest;
import com.mickey.MovieApplication.dto.RegisterResponse;
import com.mickey.MovieApplication.entity.User;
import com.mickey.MovieApplication.entity.enums.Role;
import com.mickey.MovieApplication.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    private User checkUser(RegisterRequest request) {
        String username = request.username()
                .trim()
                .toLowerCase(Locale.ROOT);

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new IllegalStateException("Username already exists");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalStateException("Email already registered");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        return user;
    }

    @Transactional
    public RegisterResponse registerNormalUser(RegisterRequest request) {
        User user = checkUser(request);
        user.setRole(Role.USER);
        User saved = userRepository.save(user);

        return new RegisterResponse(
                saved.getId(), saved.getUsername(),
                saved.getEmail(), saved.getRole()
        );
    }

    @Transactional
    public RegisterResponse registerAdminUser(RegisterRequest request) {
        User user = checkUser(request);
        user.setRole(Role.ADMIN);
        User saved = userRepository.save(user);

        return new RegisterResponse(
                saved.getId(), saved.getUsername(),
                saved.getEmail(), saved.getRole()
        );
    }

    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username().trim().toLowerCase(Locale.ROOT),
                        request.password()
                )
        );

        User user = (User) authentication.getPrincipal();
        String token = jwtService.generateToken(user);

        return new LoginResponse(token, user.getUsername(), user.getRole());
    }
}
