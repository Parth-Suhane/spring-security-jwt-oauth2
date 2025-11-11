package com.example.demo.service;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repo;
    private final PasswordEncoder encoder;

    public User register(String username, String rawPassword, String email) {
        if (repo.findByUsername(username).isPresent()) throw new IllegalArgumentException("Username exists");
        User u = User.builder().username(username).password(encoder.encode(rawPassword)).email(email)
                .roles(Set.of(Role.ROLE_USER)).build();
        return repo.save(u);
    }

    public Optional<User> findByUsername(String username) {
        return repo.findByUsername(username);
    }

    public User registerWithRoles(String username, String rawPassword, String email, Set<Role> roles) {
        if (repo.findByUsername(username).isPresent())
            throw new IllegalArgumentException("Username exists");
        User u = User.builder()
                .username(username)
                .password(encoder.encode(rawPassword))
                .email(email)
                .roles(roles)
                .build();
        return repo.save(u);
    }

}
