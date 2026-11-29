package com.victordev.ferreclickbackend.exceptions;

import com.victordev.ferreclickbackend.DTOs.api.user.RegistrationBody;
import com.victordev.ferreclickbackend.DTOs.exception.support.ErrorResponse;
import com.victordev.ferreclickbackend.exceptions.cart.ActiveCartConflictException;
import com.victordev.ferreclickbackend.exceptions.cart.CartNotFoundException;
import com.victordev.ferreclickbackend.exceptions.product.ProductNotFoundException;
import com.victordev.ferreclickbackend.exceptions.security.IllegalUserException;
import com.victordev.ferreclickbackend.exceptions.user.UserAlreadyExistsException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Caracteriza el cuerpo de error común {status, message, timestamp} y los códigos asignados
 * a las excepciones de dominio más representativas.
 */
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("Producto no encontrado se traduce a 404 con cuerpo de error")
    void productNotFoundExceptionMapsToNotFound() {
        ResponseEntity<ErrorResponse> response =
                handler.handleProductNotExist(new ProductNotFoundException("Producto inexistente"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertErrorBody(response, 404, "Producto inexistente");
    }

    @Test
    @DisplayName("Carrito no encontrado se traduce a 404")
    void cartNotFoundExceptionMapsToNotFound() {
        ResponseEntity<ErrorResponse> response =
                handler.handleCartNotFound(new CartNotFoundException("Sin carrito"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertErrorBody(response, 404, "Sin carrito");
    }

    @Test
    @DisplayName("Usuario duplicado se traduce a 409")
    void userAlreadyExistsMapsToConflict() {
        ResponseEntity<ErrorResponse> response =
                handler.handleUserAlreadyExists(new UserAlreadyExistsException("Duplicado"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertErrorBody(response, 409, "Duplicado");
    }

    @Test
    @DisplayName("Un segundo carrito activo se traduce a 409 con el cuerpo estándar")
    void activeCartConflictMapsToConflict() {
        ResponseEntity<ErrorResponse> response = handler.handleActiveCartConflict(
                new ActiveCartConflictException("User already has an active cart."));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertErrorBody(response, 409, "User already has an active cart.");
    }

    @Test
    @DisplayName("Usuario illegal se traduce a 401")
    void illegalUserMapsToUnauthorized() {
        ResponseEntity<ErrorResponse> response =
                handler.handleIllegalUser(new IllegalUserException("No autorizado"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertErrorBody(response, 401, "No autorizado");
    }

    @Test
    @DisplayName("La excepción genérica devuelve 500 con mensaje fijo")
    void genericExceptionMapsToInternalServerError() {
        ResponseEntity<ErrorResponse> response =
                handler.handleGenericException(new RuntimeException("secreto interno"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertErrorBody(response, 500, "An unexpected error occurred.");
    }

    @Test
    @DisplayName("Los errores de validación se unen en campo: mensaje y devuelven 400")
    void validationErrorsAreJoinedIntoMessage() throws Exception {
        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(new RegistrationBody(), "registrationBody");
        bindingResult.addError(new FieldError("registrationBody", "name", "must not be blank"));
        bindingResult.addError(new FieldError("registrationBody", "email", "must be a well-formed email address"));
        MethodParameter parameter = new MethodParameter(
                ValidationParameterHolder.class.getDeclaredMethod("target", RegistrationBody.class), 0);

        ResponseEntity<ErrorResponse> response = handler.handleValidationExceptions(
                new MethodArgumentNotValidException(parameter, bindingResult));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertErrorBody(response, 400,
                "name: must not be blank, email: must be a well-formed email address");
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Un rechazo anónimo en analítica se traduce a 401")
    void anonymousAnalyticsDenialMapsToUnauthorized() {
        SecurityContextHolder.clearContext();

        ResponseEntity<ErrorResponse> response = handler.handleAuthorizationDeniedException(
                new AuthorizationDeniedException("Access Denied", new AuthorizationDecision(false)), analyticsRequest());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertErrorBody(response, 401, "Full authentication is required to access this resource");
    }

    @Test
    @DisplayName("Un CUSTOMER autenticado se traduce a 403 en analítica")
    void authenticatedAnalyticsDenialMapsToForbidden() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "customer", null, List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"))));

        ResponseEntity<ErrorResponse> response = handler.handleAuthorizationDeniedException(
                new AuthorizationDeniedException("Access Denied", new AuthorizationDecision(false)), analyticsRequest());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertErrorBody(response, 403, "Access Denied");
    }

    @Test
    @DisplayName("Un rechazo anónimo fuera de analítica conserva el 403 heredado")
    void anonymousDenialOutsideAnalyticsRemainsForbidden() {
        SecurityContextHolder.clearContext();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/products");
        request.setServletPath("/api/products");

        ResponseEntity<ErrorResponse> response = handler.handleAuthorizationDeniedException(
                new AuthorizationDeniedException("Access Denied", new AuthorizationDecision(false)), request);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertErrorBody(response, 403, "Access Denied");
    }

    private MockHttpServletRequest analyticsRequest() {
        MockHttpServletRequest request =
                new MockHttpServletRequest("GET", "/api/analytics/monthly-revenue");
        request.setServletPath("/api/analytics/monthly-revenue");
        return request;
    }

    private void assertErrorBody(ResponseEntity<ErrorResponse> response, int status, String message) {
        ErrorResponse body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getStatus()).isEqualTo(status);
        assertThat(body.getMessage()).isEqualTo(message);
        assertThat(body.getTimestamp()).isNotNull();
    }

    private static class ValidationParameterHolder {
        @SuppressWarnings("unused")
        void target(RegistrationBody body) {
        }
    }
}
