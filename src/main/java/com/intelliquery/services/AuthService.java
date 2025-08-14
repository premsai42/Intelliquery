package com.intelliquery.services;

import com.intelliquery.models.Role;
import com.intelliquery.models.User;
import com.intelliquery.repositories.RoleRepository;
import com.intelliquery.repositories.UserRepository;
import com.intelliquery.security.jwt.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    public String login(String username, String password) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        return jwtUtil.generateToken(username);
    }

    public String register(String username, String password) {
        if (users.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Username already exists");
        }
        Role userRole = roles.findByName("ROLE_USER")
                .orElseGet(() -> roles.save(new Role(null, "ROLE_USER")));
        User u = new User();
        u.setUsername(username);
        u.setPassword(encoder.encode(password));
        u.setRoles(Set.of(userRole));
        users.save(u);
        return jwtUtil.generateToken(username);
    }
}
