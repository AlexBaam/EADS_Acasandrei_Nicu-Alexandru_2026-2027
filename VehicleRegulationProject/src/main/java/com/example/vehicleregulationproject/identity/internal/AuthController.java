package com.example.vehicleregulationproject.identity.internal;

import com.example.vehicleregulationproject.shared.MessageResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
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

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        // Rotation: the response contains a NEW refresh token; the one in the request is now dead.
        return ResponseEntity.ok(refreshTokenService.rotate(request.refreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(org.springframework.security.core.Authentication authentication) {
        // /api/auth/** is public, so an anonymous caller arrives here too: nothing to revoke then.
        if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken)) {
            authService.logout(authentication.getName());
        }
        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }
}