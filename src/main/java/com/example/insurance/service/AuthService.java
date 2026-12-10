package com.example.insurance.service;

import com.example.insurance.dto.AuthResponse;
import com.example.insurance.dto.LoginRequest;
import com.example.insurance.dto.RegisterRequest;
import com.example.insurance.model.User;
import com.example.insurance.repository.UserRepository;
import com.example.insurance.security.JwtService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest req) {
        String email = normalise(req.email());
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        User user;
        try {
            user = users.save(new User(email, req.fullName().trim(), encoder.encode(req.password())));
        } catch (DuplicateKeyException e) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
        return new AuthResponse(jwt.issue(email), user.getEmail(), user.getFullName());
    }

    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmail(normalise(req.email()))
                .filter(u -> encoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Incorrect email or password"));
        return new AuthResponse(jwt.issue(user.getEmail()), user.getEmail(), user.getFullName());
    }

    public void logout(String token) {
        jwt.revoke(token);
    }

    private static String normalise(String email) {
        return email.trim().toLowerCase();
    }
}
