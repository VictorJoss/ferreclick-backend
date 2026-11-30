package com.victordev.ferreclickbackend.DTOs.api.v2;

/**
 * Envelope de éxito del contrato V2. Los errores conservan el cuerpo común
 * {@code {status, message, timestamp}} y no usan este envelope.
 *
 * @param data payload de la respuesta.
 * @param <T>  tipo del payload.
 */
public record ApiResponse<T>(T data) {
}
