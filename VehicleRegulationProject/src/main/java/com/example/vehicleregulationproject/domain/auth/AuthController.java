package com.example.vehicleregulationproject.domain.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register/customer")
    public ResponseEntity<MessageResponse> registerCustomer(@RequestBody RegisterCustomerRequest request) {
        return ResponseEntity.ok(authService.registerCustomer(request));
    }

    @GetMapping("/debug-auth")
    public ResponseEntity<java.util.Collection<? extends org.springframework.security.core.GrantedAuthority>> debugAuth(org.springframework.security.core.Authentication auth) {
        return ResponseEntity.ok(auth.getAuthorities());
    }
}