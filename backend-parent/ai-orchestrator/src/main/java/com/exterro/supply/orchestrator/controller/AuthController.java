package com.exterro.supply.orchestrator.controller;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpClientErrorException;

import com.exterro.supply.orchestrator.security.JwtUtil;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final RestClient restClient;

    public AuthController(JwtUtil jwtUtil, PasswordEncoder passwordEncoder) {
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
        // Point the client to your McpServer
        this.restClient = RestClient.create("http://localhost:8080"); 
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String username, @RequestParam String password) {
        try {
            // 1. Ask the McpServer for the user details from the database
            UserDto dbUser = restClient.get()
                    .uri("/internal/users/" + username)
                    .retrieve()
                    .body(UserDto.class);

            // 2. Mathematically verify the password against the database hash
            if (dbUser != null && passwordEncoder.matches(password, dbUser.password())) {
                
                // 3. Passwords match! Generate the JWT.
                String token = jwtUtil.generateToken(dbUser.username(), dbUser.role());
                return ResponseEntity.ok(Map.of("token", token, "role", dbUser.role()));
            }

        } catch (HttpClientErrorException.NotFound e) {
            // The McpServer returned a 404 (User not found in DB)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
        } catch (Exception e) {
            // Catch connection errors if the McpServer is down
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Auth service unavailable"));
        }

        // Catch-all for wrong password
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
    }

    // A lightweight record to hold the JSON response from McpServer
    public record UserDto(String username, String password, String role) {}
}