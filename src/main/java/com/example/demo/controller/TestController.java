package com.example.demo.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestController {
    @GetMapping("/public/hello")
    public Map<String, String> pub() {
        return Map.of("msg", "public ok");
    }

    @GetMapping("/user/me")
    public Map<String, Object> me(Authentication a) {
        return Map.of("user", a.getName(), "roles", a.getAuthorities());
    }

    @GetMapping("/admin/secret")
    public Map<String, String> admin() {
        return Map.of("secret", "top-secret");
    }

    @GetMapping("/oauth/me")
    public Map<String, Object> oauthUser(Authentication authentication) {
        return Map.of(
                "principal", authentication.getPrincipal(),
                "authorities", authentication.getAuthorities()
        );
    }
}
