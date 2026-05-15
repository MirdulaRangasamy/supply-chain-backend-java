package com.exterro.supply.server.controller;

import com.exterro.supply.server.entity.AppUser;
import com.exterro.supply.server.repository.AppUserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/internal/users")
public class InternalUserController {

    private final AppUserRepository userRepository;

    public InternalUserController(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/{username}")
    public ResponseEntity<AppUser> getUserByUsername(@PathVariable String username) {
        Optional<AppUser> user = userRepository.findByUsername(username);
        return user.map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }
}