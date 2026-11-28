package com.victordev.ferreclickbackend.service.impl;

import com.victordev.ferreclickbackend.persistence.entity.Role;
import com.victordev.ferreclickbackend.persistence.entity.User;
import com.victordev.ferreclickbackend.persistence.repository.UserRepository;
import com.victordev.ferreclickbackend.service.JwtService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Caracteriza el nombre invertido de isLegalUser: devuelve true cuando el usuario autenticado
 * es distinto del userId consultado. T-11 podrá renombrarlo, pero hoy este es su contrato interno.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserDetailsService userDetailsService;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(
                userRepository, userDetailsService, authenticationManager, jwtService);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("isLegalUser devuelve false cuando consulta al usuario autenticado")
    void isLegalUserReturnsFalseForAuthenticatedUser() {
        User user = authenticateUser();
        when(userRepository.findByUsernameIgnoreCase("conectado")).thenReturn(Optional.of(user));

        assertThat(authService.isLegalUser(42L)).isFalse();
    }

    @Test
    @DisplayName("isLegalUser devuelve true cuando consulta a un usuario distinto")
    void isLegalUserReturnsTrueForAnotherUser() {
        User user = authenticateUser();
        when(userRepository.findByUsernameIgnoreCase("conectado")).thenReturn(Optional.of(user));

        assertThat(authService.isLegalUser(99L)).isTrue();
    }

    @Test
    @DisplayName("logout limpia el contexto de seguridad local")
    void logoutClearsSecurityContext() {
        authenticateUser();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();

        authService.logout();

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    private User authenticateUser() {
        Role role = new Role();
        role.setName(Role.RoleEnum.CUSTOMER);

        User user = new User();
        user.setId(42L);
        user.setUsername("conectado");
        user.setRole(role);
        user.setEnabled(true);

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return user;
    }
}
