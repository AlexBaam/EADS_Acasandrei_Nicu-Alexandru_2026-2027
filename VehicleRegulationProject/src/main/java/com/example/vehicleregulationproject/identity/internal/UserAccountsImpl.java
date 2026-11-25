package com.example.vehicleregulationproject.identity.internal;

import com.example.vehicleregulationproject.identity.Role;
import com.example.vehicleregulationproject.identity.UserAccounts;
import com.example.vehicleregulationproject.identity.UserEntity;
import com.example.vehicleregulationproject.shared.DuplicateEmailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAccountsImpl implements UserAccounts {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountsImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserEntity register(String name, String email, String rawPassword, Role role, String phone) {
        if (emailExists(email)) {
            throw new DuplicateEmailException("Email is already in use: " + email);
        }
        return userRepository.save(new UserEntity(name, email, passwordEncoder.encode(rawPassword), role, phone));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
}
