package com.victordev.ferreclickbackend.web.controller.v2;

import com.victordev.ferreclickbackend.web.controller.AnalyticsController;
import com.victordev.ferreclickbackend.web.controller.AuthenticationController;
import com.victordev.ferreclickbackend.web.controller.CartController;
import com.victordev.ferreclickbackend.web.controller.ProductCategoryController;
import com.victordev.ferreclickbackend.web.controller.ProductController;
import com.victordev.ferreclickbackend.web.controller.UserController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprueba que la superficie V2 replica las 23 rutas de negocio de v1 y sus
 * {@link PreAuthorize} exactos. No arranca el contexto: lee las anotaciones.
 */
class ApiV2AuthorizationParityTest {

    private static final List<Class<?>> V1_CONTROLLERS = List.of(
            AuthenticationController.class,
            UserController.class,
            ProductController.class,
            ProductCategoryController.class,
            CartController.class,
            AnalyticsController.class);

    private static final List<Class<?>> V2_CONTROLLERS = List.of(
            AuthenticationControllerV2.class,
            UserControllerV2.class,
            ProductControllerV2.class,
            ProductCategoryControllerV2.class,
            CartControllerV2.class,
            AnalyticsControllerV2.class);

    @Test
    @DisplayName("V2 cubre las 23 rutas de negocio con los mismos @PreAuthorize que v1")
    void v2RoutesMirrorV1RoutesAndAuthorities() {
        Map<String, String> v1 = routes(V1_CONTROLLERS, false);
        Map<String, String> v2 = routes(V2_CONTROLLERS, true);

        assertThat(v1).hasSize(23);
        assertThat(v2).hasSize(23);
        assertThat(v2).isEqualTo(v1);
    }

    private static Map<String, String> routes(List<Class<?>> controllers, boolean normalizeV2) {
        Map<String, String> routes = new HashMap<>();
        for (Class<?> controller : controllers) {
            String basePath = controller.getAnnotation(RequestMapping.class).value()[0];
            if (normalizeV2) {
                assertThat(basePath).startsWith("/api/v2");
                basePath = basePath.replaceFirst("/api/v2", "/api");
            }
            for (Method method : controller.getDeclaredMethods()) {
                String methodPath = methodPath(method);
                if (methodPath == null) {
                    continue;
                }
                String verb = methodVerb(method);
                String key = verb + " " + basePath + methodPath;
                PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
                routes.put(key, preAuthorize == null ? "" : preAuthorize.value());
            }
        }
        return routes;
    }

    private static String methodVerb(Method method) {
        if (method.isAnnotationPresent(GetMapping.class)) {
            return "GET";
        }
        if (method.isAnnotationPresent(PostMapping.class)) {
            return "POST";
        }
        if (method.isAnnotationPresent(PutMapping.class)) {
            return "PUT";
        }
        if (method.isAnnotationPresent(DeleteMapping.class)) {
            return "DELETE";
        }
        return null;
    }

    private static String methodPath(Method method) {
        GetMapping get = method.getAnnotation(GetMapping.class);
        if (get != null) {
            return firstPath(get.value());
        }
        PostMapping post = method.getAnnotation(PostMapping.class);
        if (post != null) {
            return firstPath(post.value());
        }
        PutMapping put = method.getAnnotation(PutMapping.class);
        if (put != null) {
            return firstPath(put.value());
        }
        DeleteMapping delete = method.getAnnotation(DeleteMapping.class);
        if (delete != null) {
            return firstPath(delete.value());
        }
        return null;
    }

    private static String firstPath(String[] paths) {
        return paths.length == 0 ? "" : paths[0];
    }
}
