package com.bridgelabz.hospitalmanagementsystem.controller;

import com.bridgelabz.hospitalmanagementsystem.dto.AuthRequest;
import com.bridgelabz.hospitalmanagementsystem.dto.AuthResponse;
import com.bridgelabz.hospitalmanagementsystem.service.AuthService;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes the public registration and login endpoints.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @Valid @RequestBody AuthRequest request) {
        // Build the HTTP response from the result of this operation.
        authService.registerUser(request);
        // Build the HTTP response from the operation's result.
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "User registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody AuthRequest request) {
        // Build the HTTP response from the result of this operation.
        return ResponseEntity.ok(authService.loginUser(request));
    }
}