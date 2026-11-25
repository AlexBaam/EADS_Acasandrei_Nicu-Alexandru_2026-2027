package com.example.vehicleregulationproject.identity.internal;

/** Custom runtime exception: unknown, reused, expired or missing refresh token -> 401. */
public class InvalidRefreshTokenException extends RuntimeException {
    public InvalidRefreshTokenException(String message) {
        super(message);
    }
}
