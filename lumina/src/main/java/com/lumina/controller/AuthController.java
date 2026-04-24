package com.lumina.controller;
import com.lumina.dto.LoginRequest;
import com.lumina.dto.RegisterRequest;
import com.lumina.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        AuthService.AuthResult r = authService.register(req.username, req.password, req.confirmPassword);
        if (r.success) return ResponseEntity.ok(Map.of("message","Account created! You can now log in."));
        return ResponseEntity.badRequest().body(Map.of("error", r.message));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req, HttpSession session) {
        AuthService.AuthResult r = authService.login(req.username, req.password);
        if (r.success) { session.setAttribute("username", r.username); return ResponseEntity.ok(Map.of("username", r.username)); }
        return ResponseEntity.status(401).body(Map.of("error", r.message));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) { session.invalidate(); return ResponseEntity.ok(Map.of("message","Logged out.")); }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        String u = (String) session.getAttribute("username");
        if (u == null) return ResponseEntity.status(401).body(Map.of("error","Not logged in."));
        return ResponseEntity.ok(Map.of("username", u));
    }
}
