package com.victordev.ferreclickbackend.persistence.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Caracteriza las authorities derivadas del rol y de los permisos leídos de base de datos.
 */
class UserAuthoritiesTest {

    @Test
    @DisplayName("Las authorities incluyen ROLE_ más los permisos del rol")
    void authoritiesIncludeRoleAndPermissions() {
        Permission permission = new Permission();
        permission.setName("cart:read");
        Role_Permission rolePermission = new Role_Permission();
        rolePermission.setPermission(permission);

        Role role = new Role();
        role.setName(Role.RoleEnum.CUSTOMER);
        role.setPermissions(List.of(rolePermission));

        User user = new User();
        user.setRole(role);

        List<String> authorities = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        assertThat(authorities).containsExactly("ROLE_CUSTOMER", "cart:read");
    }

    @Test
    @DisplayName("Sin filas de permisos solo se expone la authority del rol")
    void authoritiesContainOnlyRoleWhenPermissionsAreNull() {
        Role role = new Role();
        role.setName(Role.RoleEnum.ADMIN);

        User user = new User();
        user.setRole(role);

        List<String> authorities = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        assertThat(authorities).containsExactly("ROLE_ADMIN");
    }

    @Test
    @DisplayName("Un usuario sin rol devuelve null en getAuthorities")
    void authoritiesAreNullWhenRoleIsMissing() {
        User user = new User();

        assertThat(user.getAuthorities()).isNull();
    }
}
