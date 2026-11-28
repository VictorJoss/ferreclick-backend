package com.victordev.ferreclickbackend.service;

import com.victordev.ferreclickbackend.DTOs.security.LoginRequest;
import com.victordev.ferreclickbackend.DTOs.security.LoginResponse;

/**
 * Interfaz del servicio de autenticación que proporciona métodos para iniciar y cerrar sesión, y comprobar si el usuario
 * autenticado es distinto del usuario consultado.
 */
public interface IAuthService {
    /**
     * Inicia sesión.
     * @param loginRequest Objeto que contiene las credenciales del usuario.
     * @return Objeto que contiene el token de acceso.
     */
    LoginResponse loginUser(LoginRequest loginRequest);

    /**
     * Cierra sesión.
     */
    void logout();

    /**
     * Comprueba si el usuario autenticado es distinto del usuario consultado.
     * @param userId Identificador del usuario consultado.
     * @return true si el usuario autenticado es distinto, false si es el mismo.
     */
    boolean isDifferentUser(Long userId);
}
