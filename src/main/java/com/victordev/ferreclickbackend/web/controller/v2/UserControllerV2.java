package com.victordev.ferreclickbackend.web.controller.v2;

import com.victordev.ferreclickbackend.DTOs.api.user.RegistrationBody;
import com.victordev.ferreclickbackend.DTOs.api.user.UserDto;
import com.victordev.ferreclickbackend.DTOs.api.v2.ApiResponse;
import com.victordev.ferreclickbackend.DTOs.api.v2.UserResponse;
import com.victordev.ferreclickbackend.service.IUserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

/**
 * Usuarios del contrato V2: identificador {@code id} y envelope {@code data}.
 */
@RestController
@RequestMapping("/api/v2/user")
@RequiredArgsConstructor
@Tag(name = "V2 - Usuarios", description = "Contrato V2: identificador id y envelope data")
public class UserControllerV2 {

    private final IUserService userService;

    /**
     * Registra un usuario y devuelve su representación V2 y la URI del recurso creado.
     *
     * @param registrationBody datos de registro.
     * @return respuesta 201 con cuerpo y cabecera Location.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@RequestBody @Valid RegistrationBody registrationBody) {
        userService.registerUser(registrationBody);
        Long userId = userService.findUserIdByUsername(registrationBody.getUsername());
        UserDto user = userService.getUser(userId);
        UserResponse payload = new UserResponse(
                userId, user.getName(), user.getUsername(), user.getEmail(), user.getRole());
        return ResponseEntity.created(URI.create("/api/v2/user/" + userId))
                .body(new ApiResponse<>(payload));
    }

    /**
     * Obtiene un usuario por identificador.
     *
     * @param userId identificador del usuario.
     * @return respuesta 200 con el usuario dentro de {@code data}.
     */
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUser(@PathVariable Long userId) {
        UserDto user = userService.getUser(userId);
        UserResponse payload = new UserResponse(
                userId, user.getName(), user.getUsername(), user.getEmail(), user.getRole());
        return ResponseEntity.ok(new ApiResponse<>(payload));
    }
}
