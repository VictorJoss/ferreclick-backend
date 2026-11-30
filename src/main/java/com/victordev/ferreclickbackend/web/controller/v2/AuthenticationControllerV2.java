package com.victordev.ferreclickbackend.web.controller.v2;

import com.victordev.ferreclickbackend.DTOs.api.v2.ApiResponse;
import com.victordev.ferreclickbackend.DTOs.security.LoginRequest;
import com.victordev.ferreclickbackend.DTOs.security.LoginResponse;
import com.victordev.ferreclickbackend.service.IAuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Autenticación del contrato V2: respuestas con envelope {@code data}.
 */
@RestController
@RequestMapping("/api/v2/auth")
@RequiredArgsConstructor
@Tag(name = "V2 - Autenticación", description = "Contrato V2: envelope data y códigos uniformes")
public class AuthenticationControllerV2 {

    private final IAuthService authService;

    /**
     * Autentica un usuario y devuelve el JWT dentro del envelope V2.
     *
     * @param loginRequest credenciales.
     * @return respuesta 200 con el token.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody @Valid LoginRequest loginRequest) {
        return ResponseEntity.ok(new ApiResponse<>(authService.loginUser(loginRequest)));
    }

    /**
     * Cierra la sesión local. No revoca el JWT, igual que en v1 (A-09).
     *
     * @return respuesta 204 sin cuerpo.
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        authService.logout();
        return ResponseEntity.noContent().build();
    }
}
