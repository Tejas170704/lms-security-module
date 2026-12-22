
package com.Ims.security.controller;

import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeController {

    @GetMapping("/api/me")
    public Map<String, Object> getCurrentUser(
            Authentication authentication) {

        return Map.of(
            "email", authentication.getName(),
            "roles", authentication.getAuthorities()
                    .stream()
                    .map(authority -> authority.getAuthority())
                    .collect(Collectors.toList()),
            "authenticated", authentication.isAuthenticated()
        );
    }
}
