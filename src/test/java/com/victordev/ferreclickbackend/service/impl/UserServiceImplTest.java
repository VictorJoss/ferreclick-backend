package com.victordev.ferreclickbackend.service.impl;

import com.victordev.ferreclickbackend.DTOs.api.user.RegistrationBody;
import com.victordev.ferreclickbackend.exceptions.role.TheRoleNotFoundException;
import com.victordev.ferreclickbackend.exceptions.user.UserAlreadyExistsException;
import com.victordev.ferreclickbackend.exceptions.user.UserNotFoundException;
import com.victordev.ferreclickbackend.exceptions.user.UserRegistrationException;
import com.victordev.ferreclickbackend.persistence.entity.Cart;
import com.victordev.ferreclickbackend.persistence.entity.Role;
import com.victordev.ferreclickbackend.persistence.entity.User;
import com.victordev.ferreclickbackend.persistence.repository.ProductCategoryRepository;
import com.victordev.ferreclickbackend.persistence.repository.ProductRepository;
import com.victordev.ferreclickbackend.persistence.repository.RoleRepository;
import com.victordev.ferreclickbackend.persistence.repository.UserRepository;
import com.victordev.ferreclickbackend.service.ICartService;
import com.victordev.ferreclickbackend.service.IEntityFinderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Caracteriza el registro: bloqueo heredado del rol ADMIN y creación del carrito inicial.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductCategoryRepository categoryRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ICartService cartService;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        IEntityFinderService entityFinderService = new EntityFinderServiceImpl(
                userRepository, productRepository, categoryRepository, roleRepository);
        userService = new UserServiceImpl(userRepository, entityFinderService, passwordEncoder, cartService);
    }

    @Test
    @DisplayName("El rol ADMIN se rechaza y el error queda envuelto como UserRegistrationException")
    void registerUserRejectsAdminRole() {
        stubNoDuplicates();
        when(passwordEncoder.encode("Password1")).thenReturn("encoded-password");

        assertThatThrownBy(() -> userService.registerUser(registration("ADMIN")))
                .isInstanceOf(UserRegistrationException.class)
                .hasMessage("Unexpected error during user registration")
                .hasCauseInstanceOf(TheRoleNotFoundException.class)
                .hasRootCauseMessage("Role 'ADMIN' is not allowed to be retrieved");

        verify(roleRepository, never()).findByName(any());
        verify(userRepository, never()).save(any());
        verify(cartService, never()).createCart(any());
    }

    @Test
    @DisplayName("Un CUSTOMER se registra con contraseña codificada y carrito inicial")
    void registerUserCreatesCustomerWithInitialCart() {
        Role role = new Role();
        role.setName(Role.RoleEnum.CUSTOMER);
        Cart initialCart = new Cart();

        stubNoDuplicates();
        when(passwordEncoder.encode("Password1")).thenReturn("encoded-password");
        when(roleRepository.findByName(Role.RoleEnum.CUSTOMER)).thenReturn(Optional.of(role));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(cartService.createCart(any(User.class))).thenReturn(initialCart);

        userService.registerUser(registration("CUSTOMER"));

        ArgumentCaptor<User> savedUser = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUser.capture());
        User user = savedUser.getValue();
        assertThat(user.getName()).isEqualTo("Nuevo");
        assertThat(user.getUsername()).isEqualTo("nuevo");
        assertThat(user.getEmail()).isEqualTo("nuevo@example.com");
        assertThat(user.getPassword()).isEqualTo("encoded-password");
        assertThat(user.getRole()).isSameAs(role);
        assertThat(user.isEnabled()).isTrue();
        assertThat(user.isAccountNonExpired()).isTrue();
        assertThat(user.isAccountNonLocked()).isTrue();
        assertThat(user.isCredentialsNonExpired()).isTrue();
        assertThat(user.getCarts()).containsExactly(initialCart);
        verify(cartService).createCart(user);
    }

    @Test
    @DisplayName("Un username ya existente produce UserAlreadyExistsException sin guardar")
    void registerUserRejectsDuplicateUsername() {
        when(userRepository.findByUsernameIgnoreCase("nuevo")).thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> userService.registerUser(registration("CUSTOMER")))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessage("User already exists with the provided username or email");

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder, roleRepository, cartService);
    }

    @Test
    @DisplayName("findUserIdByUsername devuelve el id para construir el Location de V2")
    void findUserIdByUsernameReturnsId() {
        User user = new User();
        user.setId(9L);
        when(userRepository.findByUsernameIgnoreCase("nuevo")).thenReturn(Optional.of(user));

        assertThat(userService.findUserIdByUsername("nuevo")).isEqualTo(9L);
    }

    @Test
    @DisplayName("findUserIdByUsername falla con UserNotFoundException si no existe")
    void findUserIdByUsernameFailsWhenMissing() {
        when(userRepository.findByUsernameIgnoreCase("ausente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findUserIdByUsername("ausente"))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessage("User not found with the provided username");
    }

    private void stubNoDuplicates() {
        when(userRepository.findByUsernameIgnoreCase("nuevo")).thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase("nuevo@example.com")).thenReturn(Optional.empty());
    }

    private RegistrationBody registration(String role) {
        RegistrationBody body = new RegistrationBody();
        body.setName("Nuevo");
        body.setUsername("nuevo");
        body.setEmail("nuevo@example.com");
        body.setPassword("Password1");
        body.setRole(role);
        return body;
    }
}
