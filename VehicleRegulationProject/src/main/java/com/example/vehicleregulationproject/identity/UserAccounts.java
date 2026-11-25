package com.example.vehicleregulationproject.identity;

/**
 * Public API of the identity module for OTHER modules that need to create accounts
 * (customer registration, demo drivers). Only identity knows how accounts are stored
 * and how passwords are hashed.
 */
public interface UserAccounts {

    /**
     * Creates and saves a new account with a BCrypt-hashed password.
     * Joins the caller's transaction, so if the caller fails afterwards the account is rolled back too.
     *
     * @throws com.example.vehicleregulationproject.shared.DuplicateEmailException if the e-mail is taken
     */
    UserEntity register(String name, String email, String rawPassword, Role role, String phone);

    boolean emailExists(String email);
}
