package com.example.vehicleregulationproject.domain.auth;

import com.example.vehicleregulationproject.common.Coordinates;
import com.example.vehicleregulationproject.common.Role;
import com.example.vehicleregulationproject.domain.token.RefreshTokenRepository;
import com.example.vehicleregulationproject.domain.token.RefreshTokenService;
import com.example.vehicleregulationproject.domain.user.common.UserEntity;
import com.example.vehicleregulationproject.domain.user.common.UserRepository;
import com.example.vehicleregulationproject.domain.user.customer.CustomerEntity;
import com.example.vehicleregulationproject.domain.user.customer.CustomerRepository;
import com.example.vehicleregulationproject.exception.DuplicateEmailException;
import com.example.vehicleregulationproject.exception.InvalidCredentialsException;
import com.example.vehicleregulationproject.security.CustomUserDetailsService;
import com.example.vehicleregulationproject.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
            CustomerRepository customerRepository,
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            AuthenticationManager authenticationManager,
            CustomUserDetailsService userDetailsService,
            RefreshTokenService refreshTokenService
    ) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public MessageResponse registerCustomer(RegisterCustomerRequest request) {
        if (customerRepository.findByUserEmail(request.email()).isPresent()) {
            throw new DuplicateEmailException("Email is already in use: " + request.email());
        }

        UserEntity newUser = new UserEntity(
                request.name(),
                request.email(),
                passwordEncoder.encode(request.password()),
                Role.CUSTOMER,
                request.phone()
        );

        CustomerEntity customer = new CustomerEntity(
                newUser,
                request.address(),
                new Coordinates(0.0, 0.0)
        );

        customerRepository.save(customer);

        return new MessageResponse("Customer registered successfully");
    }

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
        } catch (BadCredentialsException e) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        UserDetails user = userDetailsService.loadUserByUsername(request.email());
        String accessToken = jwtService.generateToken(user);
        return new AuthResponse(accessToken, refreshTokenService.createRefreshToken(request.email()).getToken());
    }

    @Transactional
    public void logout(String email) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        refreshTokenRepository.deleteByUser(user);
    }
}