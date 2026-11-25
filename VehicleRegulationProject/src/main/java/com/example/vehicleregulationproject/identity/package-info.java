/**
 * Identity module: user accounts, roles, login, JWT access/refresh tokens, Keycloak,
 * and the whole Spring Security configuration.
 * Public API: UserEntity, Role, UserAccounts.
 */
@org.springframework.modulith.ApplicationModule(
        displayName = "Identity & Security",
        allowedDependencies = {"shared"}
)
package com.example.vehicleregulationproject.identity;
