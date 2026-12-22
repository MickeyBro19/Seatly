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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    private User checkUser(RegisterRequest registerRequest) {
        if (registerRequest.username().isEmpty() || registerRequest.password().isEmpty() || registerRequest.email().isEmpty()) {
            throw new RuntimeException("Invalid Credentials");
        }
        userRepository.findByUsername(registerRequest.username())
                      .ifPresent(existingUser -> {
                          throw new RuntimeException("User Already Exists");
                      });

        User user = new User();
        user.setUsername(registerRequest.username().trim());
        user.setEmail(registerRequest.email().trim().toLowerCase(Locale.ROOT));
        user.setPassword(passwordEncoder.encode(registerRequest.password().trim()));
        return user;
    }

    public RegisterResponse registerNormalUser(RegisterRequest registerRequest) {
        User user = checkUser(registerRequest);
        user.setRole(Role.USER);
        User newUser = userRepository.save(user);
        return new RegisterResponse(newUser.getId(), newUser.getUsername(), newUser.getEmail(), newUser.getRole());
    }


    public RegisterResponse registerAdminUser(RegisterRequest registerRequest) {
        User user = checkUser(registerRequest);
        user.setRole(Role.ADMIN);
        User newUser = userRepository.save(user);
        return new RegisterResponse(newUser.getId(), newUser.getUsername(), newUser.getEmail(), newUser.getRole());
    }


    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username().trim(), request.password().trim()));
        User user = userRepository.findByUsername(request.username().trim()).orElseThrow(() -> new RuntimeException("User doesn't exist"));
        String token = jwtService.generateToken(request);
        return new LoginResponse(token, user.getUsername(),user.getRole());
    }


}