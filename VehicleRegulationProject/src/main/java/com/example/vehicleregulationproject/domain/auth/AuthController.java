package com.example.vehicleregulationproject.domain.auth;

import com.example.vehicleregulationproject.domain.token.RefreshTokenRequest;
import com.example.vehicleregulationproject.domain.token.RefreshTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    private RefreshTokenService refreshTokenService;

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

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        String newAccessToken = refreshTokenService.refreshAccessToken(request.refreshToken());
        return ResponseEntity.ok(new AuthResponse(newAccessToken, request.refreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(org.springframework.security.core.Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            authService.logout(authentication.getName());
        }
        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }
}