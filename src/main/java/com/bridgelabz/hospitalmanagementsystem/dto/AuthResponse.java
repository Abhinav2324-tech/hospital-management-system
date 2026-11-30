package com.bridgelabz.hospitalmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Returns the JWT and a message after successful login.
 */
@Getter
@AllArgsConstructor
public class AuthResponse {

    // These fields hold the values used by this class.
    private final String token;
    private final String message;
}