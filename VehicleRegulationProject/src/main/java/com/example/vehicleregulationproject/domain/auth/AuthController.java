package com.example.vehicleregulationproject.domain.auth;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    // Note: You would inject AuthService here to handle the actual logic

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        // 1. Verify email and password against database
        // 2. Generate JWT Token
        String dummyToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.dummy.signature";

        return ResponseEntity.ok(new AuthResponse(dummyToken));
    }

    @PostMapping("/register/customer")
    public ResponseEntity<MessageResponse> registerCustomer(@RequestBody RegisterCustomerRequest request) {
        // 1. Hash password
        // 2. Create Customer entity with Role.CUSTOMER
        // 3. Save to DB

        return ResponseEntity.ok(new MessageResponse("Customer registered successfully"));
    }
}