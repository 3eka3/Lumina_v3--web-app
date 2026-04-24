package com.lumina.service;

import com.lumina.model.User;
import com.lumina.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public static class AuthResult {
        public final boolean success;
        public final String  message;
        public final String  username;
        private AuthResult(boolean success, String message, String username) {
            this.success = success; this.message = message; this.username = username;
        }
        public static AuthResult ok(String u)     { return new AuthResult(true,  "", u); }
        public static AuthResult fail(String msg) { return new AuthResult(false, msg, null); }
    }

    public AuthResult register(String username, String password, String confirmPassword) {
        if (username == null || username.trim().isEmpty()) return AuthResult.fail("Username cannot be empty.");
        username = username.trim();
        if (username.length() < 3)  return AuthResult.fail("Username must be at least 3 characters.");
        if (password == null || password.length() < 6) return AuthResult.fail("Password must be at least 6 characters.");
        if (!password.equals(confirmPassword)) return AuthResult.fail("Passwords do not match.");
        if (userRepo.existsByUsername(username)) return AuthResult.fail("Username already exists.");
        userRepo.save(new User(username, encoder.encode(password)));
        return AuthResult.ok(username);
    }

    public AuthResult login(String username, String password) {
        if (username == null || username.trim().isEmpty()) return AuthResult.fail("Please enter your username.");
        if (password == null || password.isEmpty()) return AuthResult.fail("Please enter your password.");
        final String trimmedUsername = username.trim();
        return userRepo.findByUsername(trimmedUsername)
                .map(u -> encoder.matches(password, u.getPassword())
                        ? AuthResult.ok(trimmedUsername)
                        : AuthResult.fail("Incorrect username or password."))
                .orElse(AuthResult.fail("Incorrect username or password."));
    }
}