package com.exterro.supply.orchestrator.controller;




import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.exterro.supply.orchestrator.security.SecurityConfig;

@RestController
@RequestMapping("/api")
public class AuthController {

    @PostMapping("/login")
    public Map<String, String> login(@RequestParam String username, @RequestParam String password) {
        // Mock Authentication: If you log in as 'alice', you get Manager rights.
        // Anyone else gets standard Operator rights.
        String role = username.equalsIgnoreCase("alice") ? "ROLE_MANAGER" : "ROLE_OPERATOR";
        
        String token = SecurityConfig.generateToken(username, role);
        return Map.of("token", token, "role", role);
    }
}