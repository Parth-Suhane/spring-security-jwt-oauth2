package com.example.demo.controller;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.security.JwtUtil;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder encoder;

    record Login(String username, String password) {}
    record Register(String username, String password, String email) {}

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Register r) {
        var user = userService.register(r.username(), r.password(), r.email());
        return ResponseEntity.ok(Map.of("user", user.getUsername()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Login l) {
        var u = userService.findByUsername(l.username()).orElse(null);
        if (u == null || !encoder.matches(l.password(), u.getPassword()))
            return ResponseEntity.status(401).body(Map.of("error", "bad credentials"));
        String token = jwtUtil.generate(u.getUsername(), u.getRoles());
        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/register-admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> registerAdmin(@RequestBody Register r) {
        User admin = userService.registerWithRoles(r.username(), r.password(), r.email(), Set.of(Role.ROLE_ADMIN));
        return ResponseEntity.ok(Map.of("admin", admin.getUsername()));
    }
}
