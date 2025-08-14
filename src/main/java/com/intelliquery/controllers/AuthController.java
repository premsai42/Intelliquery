package com.intelliquery.controllers;

import com.intelliquery.dto.AuthRequest;
import com.intelliquery.dto.JwtResponse;
import com.intelliquery.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(new JwtResponse(authService.login(request.getUsername(), request.getPassword())));
    }

    @PostMapping("/register")
    public ResponseEntity<JwtResponse> register(@Valid @RequestBody AuthRequest request) {
        return ResponseEntity.ok(new JwtResponse(authService.register(request.getUsername(), request.getPassword())));
    }
}
