package com.victordev.ferreclickbackend.DTOs.api.v2;

/**
 * Usuario devuelto por el contrato V2, con identificador {@code id}.
 */
public record UserResponse(
        Long id,
        String name,
        String username,
        String email,
        String role) {
}
