# Plan de mantenimiento y profesionalización — ferreclick-backend

> Documento aprobado el 2026-11-28. Describe el trabajo acordado, no su ejecución.
> Estado operativo: [`PROJECT_PROGRESS.md`](PROJECT_PROGRESS.md).
> Decisiones: [`PROJECT_DECISIONS.md`](PROJECT_DECISIONS.md).
> Verificación futura: [`PROJECT_AUDIT.md`](PROJECT_AUDIT.md).

## 1. Resumen ejecutivo

El repositorio contiene un backend de e-commerce parcialmente terminado con dominio de productos, categorías, usuarios, carrito, analítica y carga de imágenes en Cloudinary. La arquitectura base es adecuada y debe conservarse: controladores → interfaces de servicio → implementaciones → repositorios JPA, con DTOs, seguridad JWT y manejo global de excepciones.

Los bloqueos reales no son funcionalidades ausentes, sino falta de reproducibilidad:

1. No hay migraciones ni datos esenciales. Una instalación nueva crea el esquema con `ddl-auto=update`, pero no crea roles ni permisos; el registro y las autorizaciones fallan.
2. ~~El perfil `prod` no define `cloudinary.folder`, aunque `ImageServiceImpl` lo exige.~~ Resuelto en T-07.
3. La única prueba (`contextLoads`) depende de MySQL y de ocho variables de entorno; hoy no es hermética.
4. No hay README, Docker, CI, tests de negocio ni documentación de contratos.

La estrategia es **caracterizar primero, corregir después**: perfil de test aislado, tests que congelen el comportamiento actual, migraciones y seed, correcciones puntuales, Docker y CI. No se reescribirá el sistema ni se cambiarán contratos sin decisión explícita.

No se ejecutaron build ni tests durante la elaboración de este plan, para evitar crear artefactos o descargar dependencias.

## 2. Stack identificado

| Elemento | Evidencia |
|---|---|
| Java 17 | `pom.xml` (`java.version=17`) |
| Spring Boot 3.3.5 | `spring-boot-starter-parent` |
| Maven wrapper 3.9.9 | `.mvn/wrapper/maven-wrapper.properties` (`distributionType=only-script`) |
| Spring Web, Data JPA, Security, Validation | `pom.xml` |
| MySQL | `mysql-connector-j`, `application-dev.properties`, `application-prod.properties` |
| Cloudinary HTTP5 2.0.0 | `pom.xml`, `CloudinaryConfig`, `CloudinayServiceImpl` |
| JJWT 0.12.6 | `pom.xml`, `JwtService`, `JwtAuthenticationFilter` |
| Lombok | `pom.xml` |
| JUnit 5 + Spring Boot Test + spring-security-test | `pom.xml`, `FerreclickBackendApplicationTests` |
| DevTools | `pom.xml`, scope runtime/opcional |
| Sin Flyway, Liquibase, OpenAPI, Checkstyle/Spotless, Docker ni CI | árbol del repositorio y `pom.xml` |

Punto de entrada: `FerreclickBackendApplication`, que también registra CORS global para `HEAD`, `GET`, `PUT`, `POST`, `DELETE` y `PATCH`.

No existe frontend en este repositorio. Hay evidencia de un consumidor Angular externo: `@CrossOrigin("http://localhost:4200")` en `FileController`, el commit `a2d78c4` (`Para las metricas del frontEnd`) y `FileService` contando archivos `.ts`.

## 3. Arquitectura actual

```text
web/controller
    -> service interfaces (service/*)
        -> service/impl
            -> persistence/repository
            -> utils/DtoConverter
            -> Cloudinary / JWT / otros servicios
```

Convenciones observadas:

- El paquete de DTOs se llama `DTOs` con mayúscula: `DTOs/api/...`, `DTOs/security`, `DTOs/exception/support`.
- `User` implementa `UserDetails`; `Role` implementa `GrantedAuthority`.
- Las autoridades son `ROLE_CUSTOMER` / `ROLE_ADMIN` más los valores de `Permission.name` leídos desde la base de datos.
- `WebSecurity` termina en `anyRequest().permitAll()`; la restricción real está en `@PreAuthorize("hasAuthority('...')")` de los controladores.
- Las excepciones de dominio se traducen a HTTP únicamente en `GlobalExceptionHandler`.
- La imagen del producto se guarda como URL en `Product.image`; además se inserta una fila en la tabla `image`, que hoy no se consulta ni se limpia.
- `application.properties` fija `spring.profiles.active=dev`.

## 4. Funcionalidades identificadas y estado

| Funcionalidad | Estado | Evidencia / observación |
|---|---|---|
| Alta, consulta, actualización y borrado de productos; listado paginado | Implementada, aparentemente funcional | `ProductController`, `ProductServiceImpl`, `ProductRepository`; commits `d65aa14`, `be1d1c0`, `41f9887` |
| Categorías de producto con CRUD y asociación producto↔categoría | Implementada con observaciones | `ProductCategoryController`, `ProductCategoryServiceImpl`; `getCategories()` devuelve 404 si no hay categorías |
| Registro de usuarios con validación, BCrypt y creación de carrito inicial | Implementada parcialmente | `UserServiceImpl`; depende de que exista un `Role` y de que no sea `ADMIN` (`EntityFinderServiceImpl.getRoleByName`) |
| Login JWT y filtro `Authorization: Bearer` | Implementada con observaciones | `AuthServiceImpl`, `JwtService`, `JwtAuthenticationFilter`; el login busca por email y carga `UserDetails` por username |
| Logout | Implementada con defecto | `AuthServiceImpl.logout()` configura un `HttpSecurity` inyectado; no revoca el JWT y no hay token store |
| Consulta de usuario por ID | Implementada | `GET /api/user/{userId}`, protegida en `WebSecurity` con `hasAuthority("user:read")` |
| Carrito: añadir, leer, quitar, vaciar y “pagar” | Implementada parcialmente | `CartServiceImpl`; `pay` marca `completed=true`, crea otro carrito y no hay pasarela ni entidad `Order` |
| Cantidad al añadir producto | Comportamiento determinado, a confirmar | El commit `2e187bc` cambió deliberadamente acumular por **sobrescribir** la cantidad |
| Analítica: ingresos mensuales, top productos y distribución por categoría | Implementada con inconsistencias | `AnalyticsRepository`; ingresos filtran `completed=true`, los top no filtran; ingresos agrupan solo por mes, sin año |
| Subida y borrado de imágenes en Cloudinary | Implementada parcialmente | `ImageServiceImpl`, `CloudinayServiceImpl`; la fila `Image` queda huérfana al borrar un producto; T-07 añade `cloudinary.folder` a `prod` |
| Endpoints `/api/contar-lineas*` | Implementada; utilidad de métricas | `FileController`, `FileService`; dependen de rutas absolutas del host vía `MY_JAVA_FOLDER_PATH` y `MY_FRONT_FOLDER_PATH`; A-08 los limita a `dev`/`metrics` |
| Esquema y datos iniciales | Parcial | Hibernate `ddl-auto=update` crea tablas; no hay `data.sql`, Flyway ni roles/permisos sembrados |
| Tests | Pendiente salvo humo | Solo `FerreclickBackendApplicationTests.contextLoads` |
| Docker / Compose | Implementada en T-14/T-15 | `Dockerfile` multi-stage, `.dockerignore`, `docker-compose.yml` con MySQL 8 y `.env.example`; CI sigue pendiente |
| CI | Pendiente | No hay `.github/workflows` |
| Documentación de API | Pendiente | Existen `README.md` y `AGENTS.md`, pero aún no hay documentación de contratos/OpenAPI |

No se encontraron indicios de inventario, órdenes, pasarela de pago ni frontend en este repositorio. No deben añadirse salvo decisión explícita.

## 5. Problemas y mejoras propuestas

### P0 — Bloqueantes

1. **Instalación nueva no funcional por falta de datos esenciales.** No hay seed de `Role` ni `Permission`; `UserServiceImpl.registerUser()` llama a `getRoleByName()` y falla sin filas. Los `@PreAuthorize` tampoco pueden funcionar sin permisos en BD. → T-04, T-05.
2. ~~**Perfil `prod` incompleto.** `application-prod.properties` no define `cloudinary.folder`, pero `ImageServiceImpl` lo exige. Además usa `spring.user.datasource.driver-class-name`, clave no estándar.~~ Resuelto en T-07.

### P1 — Necesarios

3. **Test no hermético.** `contextLoads` exige MySQL, ocho variables y Cloudinary. → T-02.
4. **Logout engañoso.** No revoca JWT y muta un `HttpSecurity` inyectado. → T-09, con D9 resuelta como A-09 (sin revocación).
5. **Excepciones del filtro JWT fuera del advice.** `JwtAuthenticationFilter` captura solo `JwtException`; `UsernameNotFoundException` puede terminar como 500. → T-08.
6. **Analítica inconsistente.** Ingresos usan solo carritos completados y agrupan por mes sin año; top productos/categorías incluyen carritos activos; productos suman `quantity` y categorías cuentan filas. → T-10.
7. **Sin migraciones ni constraints únicos.** `User.email`, `User.username`, `Product.name`, `Category.name`, `Role.name` y `Permission.name` se validan solo en servicio. → T-04.
8. **CI y Docker inexistentes; `.gitignore` no ignora `.env`.** → T-07, T-14, T-15, T-16.

### P2 — Calidad y mantenibilidad

9. `AuthServiceImpl.isLegalUser()` tiene nombre invertido: devuelve `true` cuando **no** es el mismo usuario. → T-11.
10. `CartServiceImpl` repite la comprobación de propiedad y no hay constraint de carrito activo único. → T-11 para la comprobación; el constraint se ejecuta en T-22 según A-20.
11. `ProductServiceImpl` mezcla operaciones de BD con llamadas externas a Cloudinary dentro de transacciones. → T-12; A-15 conserva el enfoque y hace explícitos el orden y el fallo.
12. La tabla `image` se inserta pero nunca se consulta ni se limpia. → T-12.
13. `GlobalExceptionHandler` crece con un handler por excepción; es aceptable, pero sin jerarquía base. → T-12 como referencia de alcance; no se refactoriza en este plan.
14. `FileService` duplica recorrido/conteo para Java y TypeScript. → A-08 conserva el endpoint en `dev`/`metrics`; no se refactoriza en este plan.
15. No hay configuración de logging; se usa la de Spring Boot por defecto. → P3, fuera del alcance aprobado.
16. Contratos de éxito mezclan `200`, `201` con body, `201` vacío y `204`; los errores son consistentes: `{status, message, timestamp}`. → T-13; A-17 conserva el formato en v1.
17. `Product.id` se serializa como `producId` por `@JsonProperty` (commit `2b02669`). Tratar como contrato v1 según A-17; la estandarización en V2 quedó aprobada en T-20. → T-13, T-19, T-20.
18. **Rutas inexistentes responden `500`.** Hallazgo de T-15: `@ExceptionHandler(Exception.class)` captura la excepción de “sin handler” de Spring y devuelve `{status,message,timestamp}` con estado 500, también en `prod` para `/api/contar-lineas` después de que A-08 retire el controlador. → T-21 (aprobada; excepción autorizada a A-17).

## 6. Fases, prioridades y dependencias

| Fase | Objetivo | Tareas |
|---|---|---|
| 0. Fundamentos | Hacer ejecutable y observable el estado actual | T-01 → T-03 |
| 1. Base reproducible | Esquema, seed y tests de integración | T-04 → T-06 |
| 2. Correcciones | Bloqueos y defectos con evidencia | T-07 → T-12 |
| 3. API | Contratos y CORS sin romper consumidores | T-13 |
| 4. Portabilidad | Docker y Compose | T-14 → T-15 |
| 5. CI | Integración continua | T-16 → T-23 |
| 6. Cierre | Documentación definitiva | T-17 |

Prioridades:

- **P0:** bloqueantes o críticos.
- **P1:** necesarios para completar el proyecto.
- **P2:** mejoras importantes de mantenibilidad.
- **P3:** mejoras opcionales; no incluidas en las 17 tareas aprobadas.

T-18, T-19, T-20, T-21, T-22, T-23, T-24 y T-25 están aprobadas pero no se contabilizan en el total original de 17: T-18 ya ejecutada, T-22 derivada de D10/A-20, y T-19/T-20/T-21/T-23 aprobadas el 2026-11-29. T-23 separa la integración de MySQL en CI del trabajo de contratos de T-20. T-24 deriva de A-22, aprobada y ejecutada el 2026-11-29 como excepción a A-17 para corregir `producId` en v1. T-25 deriva de A-23 y quedó ejecutada y verificada el 2026-11-29: añade soporte de prueba manual con datos demo de `dev`, sin contabilizarse en las 17 tareas originales y pendiente de commit.

Dependencias:

```text
T-01
 ├─ T-02 ─┬─ T-03 ─┬─ T-04 ─ T-05 ─ T-06
 │        │        │            │
 │        │        ├─ T-08      ├─ T-15
 │        │        ├─ T-09      │
 │        │        ├─ T-10      │
 │        │        ├─ T-11      │
 │        │        └─ T-12      │
 │        └─ T-14 ──────────────┼─ T-16
 ├─ T-07 ───────────────────────┘
 ├─ T-13 (D6 resuelta por A-17) ─ T-19 aprobada ─ T-20 aprobada (V2 con PagedModel); T-21 aprobada
 └─ T-17 ← T-05, T-15, T-16
```

T-22 (A-20) ← T-11; ejecutada el 2026-11-29, antes de T-20. Orden acordado: T-22 → T-21 → T-19 → T-20; las cuatro quedaron ejecutadas y verificadas el 2026-11-29, con T-20 cometida como `d48749d` en `feature/t20-api-v2` y fusión en `main` autorizada. T-23 quedó acordada como tarea separada, con dependencia de T-16 y T-20, y fue ejecutada en GitHub. T-24 (A-22) depende de T-20, es un cambio rupturista en v1 y se ejecutó el 2026-11-29 después de T-23. T-25 (A-23) depende de T-20, T-22 y T-24 para sembrar datos coherentes con las superficies actuales; quedó ejecutada y verificada el 2026-11-29, pendiente de commit. T-17 sigue diferida por indicación del usuario.

Regla: **T-03 va antes de T-08 a T-12**. Sin tests de caracterización, las correcciones podrían alterar comportamiento heredado sin detectarlo.

T-10 ya no está condicionada por decisiones pendientes: D4 y D5 quedaron resueltas como A-10 y A-11. D1 y D2 quedaron resueltas como A-12 y A-13, por lo que T-11 pudo ejecutarse sin cambiar reglas de negocio. D11, D12 y D13 quedaron resueltas como A-14, A-15 y A-16, de modo que T-12 pudo ejecutarse sin cambiar contratos. D6 quedó resuelta como A-17: T-13 puede ejecutarse documentando v1 sin modificar contratos. A-18 fija CORS con orígenes explícitos en `prod` y A-19 fija la visibilidad de Swagger para esa tarea. D10 quedó resuelta el 2026-11-29 como A-20; su ejecución, T-22, quedó completada el 2026-11-29. T-19, T-20 y T-21 también quedaron aprobadas el 2026-11-29; ninguna se cuenta en el total de 17 tareas del plan original.

Hallazgo de T-02: `mvnw` estaba versionado con modo `100644`, por lo que `./mvnw` fallaba con `Permission denied` en un checkout limpio; T-16 y el README dependen de ese comando. T-18 fue propuesta como prerrequisito de T-16, aprobada por el usuario y ejecutada el 2026-11-28 en `chore/t18-mvnw-executable` (`4b4402e`): el modo en el índice pasó a `100755`. No modifica el total de 17 tareas aprobadas.

Hallazgo de T-03 (aprobada como T-19): `ProductController.getAllProducts` y `getProductsByCategory` serializan `PageImpl` directamente y Spring advierte de que esa estructura JSON no es estable a largo plazo. Tras A-17, la estabilización en v1 solo es aceptable si el JSON resultante es idéntico byte a byte; el formato nuevo se hará en la V2 de T-20. No modifica el total de 17 tareas aprobadas.

Hallazgo de T-15 (aprobado como T-21): una ruta inexistente devuelve `500` con el cuerpo genérico porque `GlobalExceptionHandler` captura `Exception` de forma global. T-21 mapea la excepción de “sin handler” a `404` sin tocar los handlers de dominio; es una excepción autorizada a A-17. No modifica el total de 17 tareas aprobadas.

Hallazgo de T-22: H2 2.2.224 no admite la cláusula `STORED` al añadir columnas generadas. La migración `V4` omite `STORED`/`VIRTUAL`, sintaxis aceptada por H2 y por MySQL 8 (donde el valor por defecto es `VIRTUAL`); el índice único sobre la columna funciona en ambos motores. No requiere cambiar A-20 ni añadir tarea.

## 7. Catálogo de tareas

### T-01 — Baseline y documentación mínima

- **Objetivo:** dejar constancia del estado real y versionar `AGENTS.md`.
- **Descripción:** crear `README.md` inicial con stack, comandos `./mvnw`, variables de entorno y estado conocido; commitear `AGENTS.md`. No inventar requerimientos.
- **Prioridad:** P1. **Fase:** 0.
- **Archivos:** `AGENTS.md`, `README.md`, `.gitignore` (incluido por autorización explícita del usuario).
- **Dependencias:** ninguna.
- **Criterios de aceptación:** el README coincide con `pom.xml` y `application-*.properties`.
- **Verificación:** `git status --short` sin `AGENTS.md` suelto; revisión manual del README.

### T-02 — Perfil de test hermético

- **Objetivo:** que `./mvnw test` funcione sin MySQL ni secretos.
- **Descripción:** añadir H2 en scope test, `src/test/resources/application-test.properties` con datasource en memoria, `ddl-auto=create-drop`, Cloudinary/JWT/folders dummy y `SECRET_KEY` de al menos 32 bytes; anotar el test con `@ActiveProfiles("test")` y mockear `ICloudinaryService`.
- **Prioridad:** P1. **Fase:** 0.
- **Archivos:** `pom.xml`, `src/test/resources/application-test.properties`, `FerreclickBackendApplicationTests`, nueva configuración de test.
- **Dependencias:** T-01.
- **Criterios de aceptación:** `./mvnw clean test` pasa en checkout limpio, sin variables de entorno.
- **Verificación:** ejecutar con un entorno sin las variables actuales.

### T-03 — Tests de caracterización

- **Objetivo:** congelar el comportamiento actual antes de refactorizar.
- **Descripción:** tests unitarios con JUnit/Mockito para sobrescritura de cantidad, pago simulado, `ADMIN` rechazado en registro, mapeo de excepciones, validaciones de DTO y authorities derivadas de rol+permisos. Añadir `@WebMvcTest` para endpoints críticos con servicios mockeados.
- **Prioridad:** P1. **Fase:** 0.
- **Archivos:** `src/test/java/...`.
- **Dependencias:** T-02.
- **Criterios de aceptación:** los tests documentan explícitamente los comportamientos actuales; ninguno falla.
- **Verificación:** `./mvnw -Dtest=CartServiceImplTest,AuthServiceImplTest,ProductControllerTest test`.

### T-04 — Flyway y baseline de esquema

- **Objetivo:** esquema reproducible desde cero.
- **Descripción:** añadir `flyway-core` y `flyway-mysql`; crear `V1__baseline.sql` con tablas y FKs derivadas de las entidades actuales; mantener `ddl-auto=update` solo durante la transición y pasar a `validate` en prod/test. Probar la migración contra una copia de una BD existente.
- **Prioridad:** P0. **Fase:** 1.
- **Archivos:** `pom.xml`, `application-*.properties`, `src/main/resources/db/migration/V1__baseline.sql`.
- **Dependencias:** T-03.
- **Criterios de aceptación:** una BD vacía queda con el esquema completo usando Flyway y el contexto arranca.
- **Verificación:** `./mvnw test` con perfil `test` y Flyway habilitado.

### T-05 — Seed esencial de roles y permisos

- **Objetivo:** que registro y autorizaciones funcionen en una instalación nueva.
- **Descripción:** `V2__seed_essential_data.sql` con `CUSTOMER`, `ADMIN` y los permisos usados en `@PreAuthorize`: `user:read`, `product:create|update|delete`, `category:create|update|delete`, `cart:add-product|read|remove-product|pay`. Las asignaciones por rol se definen con D3. Sin datos ficticios. `analytics:read` no se siembra aquí: A-10 lo añade en `V3` dentro de T-10 y solo para `ADMIN`.
- **Prioridad:** P0. **Fase:** 1.
- **Archivos:** `src/main/resources/db/migration/V2__seed_essential_data.sql`.
- **Dependencias:** T-04; D3 resuelta en A-06 y D8 resuelta en A-07. El seed incluye el rol `ADMIN` pero no crea usuarios administradores.
- **Criterios de aceptación:** tras `flyway migrate` existe al menos un `CUSTOMER` con los permisos necesarios; registro y login funcionan.
- **Verificación:** test de integración que registre un usuario `CUSTOMER` y consulte sus authorities.

### T-06 — Tests de integración de BD y analítica

- **Objetivo:** validar JPQL, relaciones y datos sembrados.
- **Descripción:** `@DataJpaTest` sobre H2 con dataset de carritos completados y activos; verificar consultas de `AnalyticsRepository` y cascades de `Product`, `ProductCategory` y `Cart`. Perfil opcional con Testcontainers MySQL para mayor fidelidad, no obligatorio en CI inicial.
- **Prioridad:** P1. **Fase:** 1.
- **Archivos:** `src/test/java/.../repository/*`, `src/test/resources/*.sql`.
- **Dependencias:** T-04, T-05.
- **Criterios de aceptación:** las consultas devuelven lo esperado con datos conocidos.
- **Verificación:** `./mvnw -Dtest=AnalyticsRepositoryTest test`.

### T-07 — Perfil `prod` arrancable

- **Objetivo:** que `prod` no dependa de propiedades implícitas.
- **Descripción:** añadir `cloudinary.folder=${CLOUDINARY_FOLDER}`, sustituir `spring.user.datasource.driver-class-name` por `spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver` y documentar `DB_*`. Según A-08, `FileController` queda limitado a `dev`/`metrics`, por lo que `prod` no exige `MY_*_FOLDER_PATH`. Añadir `.env` a `.gitignore` antes de crear `.env.example`.
- **Prioridad:** P0. **Fase:** 2.
- **Archivos:** `application-prod.properties`, `FileController`, `.gitignore`, `README.md`, test de perfil y documentación de la decisión.
- **Dependencias:** ninguna; D7 resuelta por A-08.
- **Criterios de aceptación:** con las variables definidas, el contexto arranca con `--spring.profiles.active=prod`; `FileController` no se registra en `prod`.
- **Verificación:** test hermético `FileControllerProfileTest`, `./mvnw clean verify` y arranque `prod` con MySQL. Sin MySQL disponible, registrar la limitación y revalidar en T-15.

### T-08 — Errores JWT fuera del advice

- **Objetivo:** respuestas 401 JSON consistentes.
- **Descripción:** en `JwtAuthenticationFilter`, capturar también `UsernameNotFoundException`/`AuthenticationException` y escribir `ErrorResponse` con `SC_UNAUTHORIZED`, sin depender de `@RestControllerAdvice`.
- **Prioridad:** P1. **Fase:** 2.
- **Archivos:** `JwtAuthenticationFilter`, tests asociados.
- **Dependencias:** T-03.
- **Criterios de aceptación:** un token válido de usuario eliminado devuelve 401 con `{status,message,timestamp}`, no 500.
- **Verificación:** test de filtro con `MockHttpServletRequest`.

### T-09 — Comportamiento real de logout

- **Objetivo:** eliminar la ilusión de revocación.
- **Descripción:** quitar el `HttpSecurity` inyectado de `AuthServiceImpl`; documentar que `/api/auth/logout` solo limpia el contexto local y que el JWT sigue vigente hasta expirar, según A-09. No se implementa token store; cualquier revocación futura sería una tarea nueva.
- **Prioridad:** P1. **Fase:** 2.
- **Archivos:** `AuthServiceImpl`, `AuthenticationController`, tests, README.
- **Dependencias:** T-03; D9 resuelta (A-09).
- **Criterios de aceptación:** código y documentación coinciden; no queda configuración de logout inútil.
- **Verificación:** test de login→logout→reuso de JWT que confirme lo decidido en A-09.

### T-10 — Consistencia de analítica

- **Objetivo:** métricas interpretables y restringidas a `ADMIN`.
- **Descripción:** según A-11, las tres consultas filtran `completed=true` (carritos cerrados por el pago simulado, documentado como aproximación y no como pago real); ingresos agrupados por `YEAR`/`MONTH` con `year` en `MonthlyRevenueDto`; top productos y categorías suman `quantity` en lugar de contar filas. Según A-10, añadir `V3` con `analytics:read` asignado solo a `ADMIN`, sustituir los tres `@PreAuthorize("permitAll()")` por `hasAuthority('analytics:read')` y conservar las claves JSON actuales. README se actualizará al ejecutar la tarea. D6 quedó resuelta posteriormente como A-17 para el resto de contratos.
- **Prioridad:** P1. **Fase:** 2.
- **Archivos:** `AnalyticsRepository`, `MonthlyRevenueDto`, `AnalyticsServiceImpl`, `AnalyticsController`, `src/main/resources/db/migration/V3__*.sql`, `SeedEssentialDataTest`, `AnalyticsRepositoryTest`, nuevos tests de servicio/seguridad, README.
- **Dependencias:** T-06; D4 resuelta en A-10 y D5 resuelta en A-11. D6 no impide el campo aditivo `year`.
- **Criterios de aceptación:** dos años con el mismo mes no se mezclan; las tres métricas usan la misma definición de “completado”; las categorías suman unidades; solo `ADMIN` obtiene 200 (401 anónimo, 403 `CUSTOMER`).
- **Verificación:** `./mvnw -Dtest=AnalyticsRepositoryTest,AnalyticsServiceImplTest,AnalyticsAccessTest test` y `./mvnw clean verify` sin secretos. Sin MySQL real, validación con H2 y `ddl-auto=validate`.

### T-11 — Reglas de carrito

- **Objetivo:** reducir confusión sin cambiar el contrato salvo decisión.
- **Descripción:** renombrar `isLegalUser` a `isDifferentUser` conservando la lógica y extraer un helper de propiedad en `CartServiceImpl`. Según A-12 se conserva la sobrescritura de cantidad y según A-13 se mantiene el pago simulado. No se añade constraint de carrito activo único: D10 queda como decisión futura.
- **Prioridad:** P1. **Fase:** 2.
- **Archivos:** `IAuthService`, `AuthServiceImpl`, `CartServiceImpl`, migración si aplica, tests.
- **Dependencias:** T-03; D1 resuelta en A-12, D2 resuelta en A-13 y D8 resuelta en A-07 conservan el bloqueo heredado de `ADMIN`. D10 queda fuera del alcance de T-11.
- **Criterios de aceptación:** con A-12/A-13, comportamiento idéntico y tests en verde; D10 queda documentado como decisión futura, sin migración de constraint en esta tarea.
- **Verificación:** `./mvnw -Dtest=CartServiceImplTest test`.

### T-12 — Ciclo de vida de imágenes

- **Objetivo:** evitar huérfanos remotos y en base de datos.
- **Descripción:** según A-14, eliminar la fila o las filas de `Image` por URL exacta al borrar un producto y al reemplazar su imagen en `updateProduct`; según A-15, hacer explícito el borrado remoto antes del borrado en BD dentro de la transacción, con `DeleteImageException` y rollback si Cloudinary falla; según A-16, reforzar `extractPublicId` para URLs canónicas, con transformaciones, versión y firma, con fallo explícito si no se puede interpretar. No se añade FK, constraint, outbox ni migración.
- **Prioridad:** P2. **Fase:** 2.
- **Archivos:** `ImageRepository`, `ImageServiceImpl`, `CloudinayServiceImpl`, `ProductServiceImpl`, tests.
- **Dependencias:** T-02; D11 resuelta en A-14, D12 resuelta en A-15 y D13 resuelta en A-16.
- **Criterios de aceptación:** tras `deleteProduct` con éxito no queda fila `Image` ni objeto remoto; tras `updateProduct` con nueva imagen no queda fila de la URL anterior; si Cloudinary falla se conservan producto y fila y se responde `500` con `{status,message,timestamp}`; las URLs con transformación, versión o firma no producen un `publicId` erróneo y las inválidas fallan explícitamente.
- **Verificación:** tests con `ICloudinaryService` mockeado y `./mvnw test` sin secretos ni MySQL externo.

### T-13 — Contratos, OpenAPI y CORS

- **Objetivo:** documentar lo que existe y parametrizar CORS sin romper clientes.
- **Descripción:** añadir `springdoc-openapi-starter-webmvc-ui` y configurar el esquema Bearer JWT en la UI; documentar `producId` y los formatos de éxito no uniformes como contrato v1 según A-17. Según A-18, configurar `CORS_ALLOWED_ORIGINS` como lista separada por comas: `dev` y `test` usan `http://localhost:4200` por defecto, mientras `prod` exige la variable y rechaza `*`; declarar `Authorization` y `Content-Type` como headers permitidos, mantener los métodos actuales, exponer `Location` y conservar `allowCredentials=false`. Según A-19, Swagger/OpenAPI queda público en todos los perfiles. No aplicar envelope global ni renombrar `producId` en v1.
- **Prioridad:** P2. **Fase:** 3.
- **Archivos:** `pom.xml`, configuración CORS, configuración OpenAPI, `application-dev.properties`, `application-test.properties`, `application-prod.properties`, README.
- **Dependencias:** T-01; D6 resuelta como A-17; A-18 revisada a fail-closed y A-19 registrada.
- **Criterios de aceptación:** `/swagger-ui/index.html` lista todos los endpoints y permite enviar un JWT Bearer; `/v3/api-docs` está disponible sin restricción; el README documenta `CORS_ALLOWED_ORIGINS`, el separador por comas, el default de `dev`/`test`, la obligatoriedad en `prod`, la prohibición de `*` y los headers expuestos; las respuestas de éxito de v1 siguen sin ser uniformes y los contratos existentes no cambian.
- **Verificación:** arranque local, revisión manual del contrato generado, tests de configuración CORS que comprueben el rechazo de `*` en `prod` y `bash ./mvnw -B -ntp clean verify` sin secretos. Los tests con perfil `prod` que arranquen el contexto completo deberán definir un valor dummy de la variable.

### T-14 — Dockerfile multi-stage

- **Objetivo:** imagen reproducible en Linux, macOS y Windows.
- **Descripción:** etapa build con Maven 3.9.9/JDK 17 y etapa runtime con JRE 17, usuario no root, `./mvnw -B -ntp -DskipTests package`, copiar solo el jar; `.dockerignore` para `.git`, `target`, IDE y `.env`. Añadir actuator solo si se decide healthcheck HTTP.
- **Prioridad:** P1. **Fase:** 4.
- **Archivos:** `Dockerfile`, `.dockerignore`, `pom.xml` si se añade actuator.
- **Dependencias:** T-02.
- **Criterios de aceptación:** `docker build -t ferreclick-backend:dev .` tiene éxito; la imagen no contiene fuentes ni secretos.
- **Verificación:** `docker run --rm -p 8080:8080 ...` con variables dummy.

### T-15 — Docker Compose y variables

- **Objetivo:** `docker compose up --build` funcione desde cero.
- **Descripción:** servicios `db` (MySQL 8, healthcheck `mysqladmin ping`, volumen `mysql_data`) y `app` (`depends_on: condition: service_healthy`, `env_file: .env.example` copiado a `.env`). Según A-08, `/api/contar-lineas*` solo se registra en `dev`/`metrics`, por lo que no se montan volúmenes `MY_*_FOLDER_PATH` en `prod`.
- **Prioridad:** P1. **Fase:** 4.
- **Archivos:** `docker-compose.yml`, `.env.example`, `.gitignore`, README.
- **Dependencias:** T-04, T-05, T-07, T-14.
- **Criterios de aceptación:** tras `docker compose down -v && docker compose up --build`, Flyway siembra roles/permisos y la app responde.
- **Verificación:** `docker compose config` y prueba manual de `POST /api/user/register`.

### T-16 — GitHub Actions CI

- **Objetivo:** validar PRs y `main` sin secretos.
- **Descripción:** workflow con `actions/checkout@v4`, `actions/setup-java@v4` (Temurin 17, caché Maven), `./mvnw -B -ntp clean verify` y `docker build` sin push. Ejecutar en `pull_request` a `main` y `push` a `main`. No añadir lint hasta que exista una herramienta elegida.
- **Prioridad:** P1. **Fase:** 5.
- **Archivos:** `.github/workflows/ci.yml`.
- **Dependencias:** T-02, T-14.
- **Criterios de aceptación:** CI verde en PR y `main`; ningún paso requiere Cloudinary ni MySQL externo.
- **Verificación:** PR de prueba con el workflow.

### T-17 — README definitivo y checklist de PR

- **Objetivo:** documentación alineada con el código final.
- **Descripción:** incluir prerrequisitos, `.env`, ejecución local con y sin Docker, migraciones, seed, comandos de test, arquitectura, endpoints, variables, CI y decisiones tomadas. Añadir checklist de PR: tests, migraciones revisadas y sin cambios de contrato no decididos.
- **Prioridad:** P1. **Fase:** 6.
- **Archivos:** `README.md`, `AGENTS.md` si cambian los comandos.
- **Dependencias:** T-05, T-15, T-16.
- **Criterios de aceptación:** una persona nueva puede arrancar el sistema siguiendo solo el README.
- **Verificación:** revisión en sesión independiente sin contexto previo.

### T-18 — Permiso de ejecución de `mvnw` (completada)

- **Objetivo:** que los comandos documentados `./mvnw ...` funcionen en un checkout limpio.
- **Descripción:** cambiar el modo de `mvnw` de `100644` a `100755` en el índice de Git y verificar `git ls-files -s mvnw`. No cambia el contenido del script ni las dependencias.
- **Prioridad:** P1. **Fase:** 0 (aprobada y ejecutada por el usuario el 2026-11-28).
- **Archivos:** `mvnw` (solo metadatos de modo).
- **Dependencias:** ninguna; debe resolverse antes de T-16 y de la verificación final de T-17.
- **Criterios de aceptación:** `./mvnw -v` funciona sin `bash` ni `chmod` previos.
- **Verificación:** checkout limpio y `git ls-files -s mvnw` con modo `100755`.

### T-19 — Serialización estable de páginas (completada)

- **Objetivo:** eliminar la dependencia de la estructura interna de `PageImpl` en las respuestas paginadas sin cambiar el contrato v1.
- **Descripción:** sustituir la serialización directa de `PageImpl` por un DTO propio que reproduzca exactamente el JSON actual en `getAllProducts` y `getProductsByCategory` de `ProductController`. Se congelará primero el cuerpo completo en un test de caracterización. `PagedModel` no se usa en v1 porque cambia la forma del JSON; queda reservado para la V2 de T-20.
- **Prioridad:** P2. **Fase:** 3 (aprobada el 2026-11-29).
- **Archivos:** `ProductController`, DTOs de paginación, tests de `web/controller`, documentación de API. No se toca la lógica de servicio ni el repositorio.
- **Dependencias:** T-13 y aprobación del usuario (ya concedida). No afecta al total de 17 tareas aprobadas.
- **Criterios de aceptación:** desaparece el aviso de serialización inestable de Spring; el JSON de los dos endpoints paginados es idéntico byte a byte al actual.
- **Verificación:** `./mvnw -Dtest=ProductControllerTest test`, comparación del JSON completo y `./mvnw -B -ntp clean verify`.

### T-20 — Estandarización de contratos en V2 (aprobada; ejecutada, verificada y cometida como `d48749d`)

- **Objetivo:** ofrecer una superficie `/api/v2` con respuestas uniformes sin romper el consumidor actual de `/api/...`.
- **Descripción:** implementar el contrato V2 derivado de A-17 y aprobado el 2026-11-29: prefijo `/api/v2/...` para todas las rutas de negocio actuales (`auth`, `user`, `products`, `product-categories`, `cart`, `analytics`), envelope de éxito `{ "data": <payload> }` con la paginación dentro de `data`, códigos uniformes (`201 + body + Location` para altas, `200 + body` para lecturas y actualizaciones, `204` para borrados), paginación con `org.springframework.data.web.PagedModel` e identificador `id` en V2. Quedan fuera Swagger, `/v3/api-docs` y `/api/contar-lineas*`. El consumidor Angular se migra fuera de este repositorio. T-19 no se absorbe porque v1 no cambia.
- **Prioridad:** P2. **Fase:** 3 o posterior (aprobada el 2026-11-29).
- **Archivos:** nuevos controladores/DTOs versionados, tests de contrato, documentación de API y OpenAPI.
- **Dependencias:** T-13, T-19, A-17 y la aprobación del contrato V2 (ya concedida); se ejecuta después de T-22 y T-21. No modifica el total de 17 tareas aprobadas.
- **Criterios de aceptación:** v1 conserva `producId`, códigos y formatos actuales según T-19; V2 aplica el contrato acordado con `data` y `PagedModel`; la documentación distingue ambas versiones.
- **Verificación:** tests de contrato para ambas superficies, `./mvnw -B -ntp clean verify` sin secretos ni MySQL externo y validación complementaria con MySQL 8 mediante `docker compose up --build -d` (Flyway `V1`–`V4` y rutas v1/v2 con JWT). Ejecutada: 129 tests herméticos en verde y validación real con MySQL 8 en verde; el detalle está en `PROJECT_PROGRESS.md`. Commit `d48749d` creado y fusión en `main` autorizada por el usuario; sin push.

### T-21 — Respuesta 404 para rutas inexistentes (aprobada)

- **Objetivo:** que una petición a una ruta no registrada devuelva `404` en lugar del `500` genérico actual.
- **Descripción:** añadir en `GlobalExceptionHandler` un handler específico para la excepción que Spring lanza cuando no hay handler (`NoHandlerFoundException` o `NoResourceFoundException`, según la configuración de recursos estáticos), con el mismo cuerpo `{status,message,timestamp}` que el resto de errores. No se modificarán los handlers de excepciones de dominio, los `@PreAuthorize`, CORS ni los contratos de éxito. Es una excepción autorizada a A-17, aprobada el 2026-11-29.
- **Prioridad:** P2. **Fase:** 3 o posterior (aprobada el 2026-11-29).
- **Archivos:** `GlobalExceptionHandler`, tests de `web/controller` o `exceptions`, documentación del comportamiento de errores.
- **Dependencias:** T-05 y la aprobación del cambio de contrato (ya concedida); T-15 aportó la evidencia en `prod`, pero no es dependencia funcional.
- **Criterios de aceptación:** una ruta inexistente devuelve `404` con `{status,message,timestamp}` en los perfiles `test`, `dev` y `prod`; los errores de dominio y las respuestas de éxito de v1 conservan sus códigos y formatos actuales; `/api/contar-lineas` en `prod` deja de parecer un fallo interno y pasa a `404` como ruta no registrada.
- **Verificación:** tests de MVC con perfil `test` y `prod` para una ruta inexistente, más `./mvnw -B -ntp clean verify` sin secretos. No modifica el total de 17 tareas aprobadas.

### T-22 — Constraint de carrito activo único por usuario (aprobada)

- **Objetivo:** garantizar en base de datos que cada usuario tenga como máximo un carrito no completado y responder con un error controlado cuando se intente crear otro.
- **Descripción:** añadir una migración `V4` sin editar `V1`–`V3`, con una columna generada que valga `user_id` cuando `completed = 0` y `NULL` en caso contrario, e índice `UNIQUE` sobre esa columna. La migración conserva el carrito activo más antiguo por usuario, marca los duplicados como `completed=true` y no elimina filas de `cart_item`. `CartServiceImpl` y `GlobalExceptionHandler` convierten la violación en `409` con `{status,message,timestamp}`. `processPaymentCart` marca el carrito anterior como completado antes de crear el nuevo dentro de la misma transacción. No se cambian la sobrescritura de cantidad, el pago simulado ni el bloqueo de `ADMIN`.
- **Prioridad:** P1. **Fase:** 2/3 (aprobada y ejecutada el 2026-11-29 como A-20; no contabilizada en el plan original de 17).
- **Archivos:** nueva migración `V4`, entidad `Cart` solo si hace falta mapear la columna generada con `insertable=false, updatable=false`, `CartServiceImpl`, `GlobalExceptionHandler` y tests de migración, servicio y controlador.
- **Dependencias:** T-11 como contexto y A-20 como decisión. Debe ejecutarse antes de T-20.
- **Criterios de aceptación:** el constraint está activo en MySQL 8 y H2; los duplicados quedan limpios sin pérdida de items; un segundo carrito activo devuelve `409` controlado; el resto de contratos de v1 se conserva salvo la excepción autorizada por A-20.
- **Verificación:** `./mvnw -B -ntp clean verify`, test de `V4` sobre H2 y, si está disponible, validación adicional con MySQL 8 de Compose.

### T-23 — Integración de MySQL en CI (completada)

- **Objetivo:** añadir una verificación en CI contra MySQL 8 efímero sin sustituir ni hacer dependiente la puerta hermética actual.
- **Descripción:** mantener el job `verify` existente (`./mvnw -B -ntp clean verify` con perfil `test`/H2) y añadir un job separado con un service container de MySQL 8. Ese job ejecutará una capa de integración con perfil/configuración específica que aplique `V1`–`V4`, verifique el seed esencial y ejerza rutas representativas de v1 y v2 definidas en T-20. No se añaden secretos ni bases externas: la instancia de MySQL vive y muere con el job.
- **Prioridad:** P1. **Fase:** 5 (aprobada el 2026-11-29).
- **Archivos:** `.github/workflows/ci.yml`, configuración de test/integración y tests de smoke. No se modifica el contrato v1 ni el contrato V2 acordado en T-20.
- **Dependencias:** T-16 y T-20. La validación real acordada para T-20 con `docker compose` es complementaria y no sustituye a este job; T-23 la lleva a CI de forma aislada.
- **Criterios de aceptación:** CI ejecuta ambos jobs en `push` a `main` y `pull_request`; el job hermético sigue pasando sin MySQL; el job de integración arranca MySQL 8, aplica las cuatro migraciones y comprueba respuestas v1/v2; ningún paso requiere Cloudinary real ni secretos.
- **Verificación:** ejecutada con un push autorizado a `main` el 2026-11-29; run `46331528992` terminó `success` con los jobs `verify` y `mysql-integration` en verde. El trigger `pull_request` sigue sin haberse probado; su validación requiere autorización para abrir un PR de prueba. No se publican imágenes.

### T-24 — Corrección de `producId` a `productId` en v1 (completada y verificada)

- **Objetivo:** eliminar la errata `producId` del contrato v1 sin alterar la superficie V2 de T-20.
- **Descripción:** sustituir la serialización JSON de la entidad `Product` de `producId` a `productId` con ruptura seca, sin emitir ambos nombres durante una transición. El cambio alcanza solo a `POST /api/cart/add-product` y `GET /api/cart/{userId}`; la columna de base de datos sigue siendo `id` y no se crea ninguna migración nueva. V2 conserva `id` y no debe exponer `productId`. Es la excepción A-22 a A-17: el consumidor Angular se migra fuera de este repositorio antes del despliegue.
- **Prioridad:** P2. **Fase:** 3 o posterior (aprobada el 2026-11-29).
- **Archivos:** `Product.java` (`@JsonProperty`), javadoc de `CartProductResponse`, descripción de v1 en `OpenApiConfig`, tests de contrato de carrito v1 y V2, `README.md` y documentación de proceso. No se modifica el esquema ni la lógica de negocio.
- **Dependencias:** T-20 y A-22, con aprobación del usuario ya concedida. No modifica el total de 17 tareas aprobadas. Se ejecutó después de T-23.
- **Criterios de aceptación:** los dos endpoints de carrito de v1 exponen `productId` y ya no `producId`; V2 sigue usando `id` sin `producId` ni `productId`; códigos de estado, `@PreAuthorize`, cuerpo de errores y JSON paginado de v1 permanecen intactos.
- **Verificación:** ejecutada con `./mvnw -B -ntp clean verify` hermético (131 tests en verde), 27 tests de los contratos afectados y 2 tests contra un MySQL 8 efímero que aplicó `V1`–`V4` (`now at version v4`). El detalle está en `PROJECT_PROGRESS.md`. Commit `96e6f0f`, fusión en `main` y push a `origin/main` (`f653cb6..96e6f0f`) autorizados por el usuario.

### T-25 — Soporte de prueba manual con datos demo de desarrollo (ejecutada, pendiente de commit)

- **Objetivo:** permitir probar manualmente el backend con una cuenta `CUSTOMER` y otra `ADMIN`, y con datos de negocio coherentes.
- **Descripción:** crear `scripts/dev-demo-seed.sql`, idempotente y ejecutado a mano tras arrancar con el perfil `dev`, con dos usuarios (`cliente.demo@ferreclick.test` / `Cliente123` y `admin.demo@ferreclick.test` / `Admin123`, contraseñas BCrypt), categorías, productos con URLs de imagen de ejemplo, enlaces producto↔categoría, un carrito activo por usuario y varios carritos completados con fechas repartidas para analítica. Añadir en `README.md` una sección **“Prueba manual”** con arranque de MySQL, variables `dev`, ejecución del script, login v1/V2, uso desde Swagger UI y una matriz de comprobaciones por rol. Sin nuevas migraciones: Flyway sigue en `V4`. No cambian `test`, `prod`, contratos ni lógica de negocio.
- **Prioridad:** P2. **Fase:** 6 — Cierre (aprobada el 2026-11-29; no contabilizada en las 17 tareas originales).
- **Archivos:** `scripts/dev-demo-seed.sql` y `README.md`, además de la documentación de proceso. No se modifica código Java, `pom.xml`, `application*.properties` ni migraciones Flyway.
- **Dependencias:** T-20, T-22, T-24 y A-23. El registro público seguirá rechazando `ADMIN` según A-07; el rol administrativo solo se obtiene al sembrar la base de datos en `dev`.
- **Criterios de aceptación:** ambos usuarios inician sesión y obtienen un JWT con `ROLE_CUSTOMER`/`ROLE_ADMIN` y sus permisos; `CUSTOMER` puede usar el carrito y recibe `403` en productos, categorías y analítica; `ADMIN` puede acceder a esas superficies y conserva los permisos de carrito; los carritos sembrados respetan el constraint de activo único de V4; el script puede reejecutarse sin duplicar filas; `GET /api/analytics/**` muestra meses, productos y categorías con datos no vacíos.
- **Verificación:** ejecutada el 2026-11-29 con MySQL 8 efímero y la app en perfil `dev`: el script se aplicó dos veces con los mismos totales (2 usuarios, 5 categorías, 10 productos, 2 carritos activos y 6 completados), login de ambos roles con las autoridades esperadas, carrito v1/V2 en `200`, `403` de `CUSTOMER` en productos/categorías/analítica y `200` de `ADMIN` en esas superficies, meses `[6..11]` en analítica y Flyway en `V4`. `./mvnw -B -ntp clean verify` pasó con 131 tests y `git diff --check` está limpio. Sin commit ni push salvo autorización explícita.

## 8. Criterios generales de finalización

1. `./mvnw -B -ntp clean verify` pasa desde un checkout limpio, sin MySQL externo, Cloudinary ni secretos.
2. `docker compose up --build` crea la BD, aplica migraciones, siembra datos esenciales y levanta la aplicación.
3. CI pasa en PRs y en `main`; no publica imágenes ni despliega.
4. No se cambian contratos existentes de v1 (formatos de éxito, códigos, endpoints) sin decisión documentada; A-17 autoriza los cambios de forma solo en una V2 futura (T-20). Excepciones autorizadas en v1: el campo aditivo `year` en `monthly-revenue` (A-11), el `404` para rutas inexistentes (T-21), el `409` al crear un segundo carrito activo (A-20/T-22) y el renombrado `producId` → `productId` con ruptura seca (A-22/T-24, ejecutada). T-19 conserva el JSON paginado byte a byte.
5. El comportamiento actual de cantidad, pago simulado y bloqueo de `ADMIN` se preserva o se cambia solo por decisión explícita.
6. README, `AGENTS.md` y configuración coinciden con el código ejecutable.
7. No se añaden inventario, órdenes, pasarela de pago, frontend ni Kubernetes.

## 9. Riesgos

| Riesgo | Mitigación | Tareas relacionadas |
|---|---|---|
| Cambiar `ddl-auto` rompa BDs existentes | Generar `V1` como baseline de la estructura actual y probar contra una copia antes de `validate` | T-04 |
| Seed con permisos incorrectos bloquee al frontend | Definir matriz con D3 antes de T-05; test de authorities | T-05, T-06 |
| Restringir analítica rompa al consumidor de métricas | A-10: el cliente web debe enviar un JWT de `ADMIN`; verificar 401/403/200 en T-10 | T-10 |
| H2 no reproduzca comportamiento MySQL | Mantener JPQL, no SQL nativo; capa opcional con Testcontainers MySQL | T-02, T-06 |
| Cambiar `producId` rompa el consumidor Angular | A-17 lo conservó en v1 y T-20 lo evita en V2; A-22 autorizó la ruptura seca en T-24, con migración del consumidor Angular fuera de este repositorio antes del despliegue | T-13, T-19, T-20, T-24 (ejecutada) |
| CORS quede abierto a cualquier origen en `prod` | A-18: exigir `CORS_ALLOWED_ORIGINS` sin default en `prod`, rechazar `*` y fallar en el arranque; default `http://localhost:4200` solo en `dev`/`test` | T-13 |
| Quitar endpoints de métricas rompa consumo del frontend | A-08 los limita a `dev`/`metrics`; el cliente web se ajusta fuera de este repositorio | T-07, T-15 |
| Llamadas a Cloudinary dentro de transacciones dejen estados inconsistentes | Tests con mock y compensación explícita | T-12 |
| Logout parezca seguro cuando no revoca | Ajustar código y documentación según D9 | T-09 |
| `.env` se commitee con secretos | Añadir `.env` a `.gitignore` antes de crear archivos locales | T-07, T-15 |
| Duplicados de carrito activo al aplicar el constraint | Limpieza controlada en `V4` conservando el más antiguo, sin borrar items, y `409` controlado | T-22 |

## 10. Decisiones pendientes

Las decisiones D1–D8 provienen del plan aprobado. D9 formaliza la pregunta que ya figuraba abierta en T-09; D10 se creó al resolver D1/D2 para excluir el constraint de carrito activo único de T-11; D11–D13 se crearon al preparar T-12. D1, D3, D4, D5, D7, D8 y D9 quedaron resueltas como A-12, A-06, A-10, A-11, A-08, A-07 y A-09, respectivamente; D2 quedó resuelta como A-13, D11, D12 y D13 como A-14, A-15 y A-16, D6 como A-17 y D10 como A-20 el 2026-11-29. A-18 y A-19 son decisiones nuevas para T-13. No queda ninguna decisión pendiente. El detalle, opciones y consecuencias están en [`PROJECT_DECISIONS.md`](PROJECT_DECISIONS.md).

| ID | Tema | Afecta | Estado |
|---|---|---|---|
| D1 | Cantidad al añadir producto: sobrescribir o acumular | T-11 | Resuelta (A-12) |
| D2 | Pago: simulado o con pasarela/órdenes reales | T-11 | Resuelta (A-13) |
| D3 | Matriz exacta de permisos por rol | T-05, T-06 | Resuelta (A-06) |
| D4 | Visibilidad pública de `/api/analytics/**` | T-10 | Resuelta (A-10) |
| D5 | Definición de “top” y conteo de categorías | T-10 | Resuelta (A-11) |
| D6 | Contratos: conservar `producId` y respuestas actuales o versionar | T-13 | Resuelta (A-17) |
| D7 | Destino de `/api/contar-lineas*` en entornos desplegables | T-07, T-15 | Resuelta (A-08) |
| D8 | Política de registro con rol `ADMIN` | T-05, T-11 | Resuelta (A-07) |
| D9 | Logout con o sin revocación de JWT | T-09 | Resuelta (A-09) |
| D10 | Constraint de carrito activo único por usuario | T-22 (ejecución), antes de T-20 | Resuelta (A-20) |
| D11 | Limpieza de fila `Image` en borrado y reemplazo | T-12 | Resuelta (A-14) |
| D12 | Orden de borrado y fallo de Cloudinary | T-12 | Resuelta (A-15) |
| D13 | Formatos de URL para `extractPublicId` | T-12 | Resuelta (A-16) |

A-18 y A-19 no tienen ID D porque no estaban en el plan original: fijan, respectivamente, la parametrización fail-closed de CORS y la visibilidad pública de Swagger/OpenAPI para T-13. T-20 es la tarea aprobada derivada de A-17 para estandarizar contratos en V2; T-19 conserva el JSON actual de v1 byte a byte y por eso no se absorbe en T-20. T-21 es la tarea aprobada derivada del hallazgo de T-15 sobre rutas inexistentes; T-22 ejecuta A-20. Las cuatro quedaron aprobadas el 2026-11-29 y rige el orden T-22 → T-21 → T-19 → T-20. T-23 lleva la validación MySQL a CI y quedó completada y verificada en GitHub el 2026-11-29 (run `46331528992`); T-24 ejecutó A-22 y quedó completada y verificada el mismo día. T-17 permanece diferida por indicación del usuario.

No quedan decisiones pendientes: rige la regla conservadora de A-02, **preservar el comportamiento observado y documentarlo como conocido**, salvo las excepciones autorizadas explícitamente en A-20, T-21 y A-22/T-24.
