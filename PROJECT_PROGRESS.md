# Seguimiento del proyecto — ferreclick-backend

> Estado operativo del plan aprobado en [`PROJECT_PLAN.md`](PROJECT_PLAN.md).
> Las decisiones se gestionan en [`PROJECT_DECISIONS.md`](PROJECT_DECISIONS.md).
> La verificación futura se registra en [`PROJECT_AUDIT.md`](PROJECT_AUDIT.md).

## Estado general

| Campo | Valor |
|---|---|
| Última actualización | 2026-11-29 |
| Plan aprobado | Sí |
| Fase actual | Fase 6 — Cierre |
| Estado de la fase actual | Pendiente (0/1 tareas completadas) |
| Progreso global | 16/17 tareas completadas |
| Ejecución en esta sesión | T-25 ejecutada en `feature/t25-manual-testing-seed`: `scripts/dev-demo-seed.sql` y guía de prueba manual en `README.md`; validada contra MySQL 8 y con `clean verify` hermético (131 tests en verde); pendiente de commit |

T-01 a T-16 quedan completadas/verificadas; T-17 sigue **Pendiente** y el usuario indicó que no la tocará por ahora. El push a `main` realizado en `5b8d850` publicó también los commits anteriores, por lo que las menciones históricas «sin push» en los registros de T-01..T-18 quedan subsanadas y no se reescriben esos registros. A-17/A-18/A-19 quedaron aplicadas en T-13: no se cambiaron contratos de v1, `prod` exige orígenes explícitos sin `*` y Swagger/OpenAPI es público. T-18 quedó ejecutada, verificada y commiteada como `4b4402e` en `chore/t18-mvnw-executable` (no contabilizada en las 17 tareas del plan) y quedó publicada en el mismo push. El 2026-11-29 se resolvió D10 como A-20 y se aprobó su ejecución como T-22; T-19, T-20 y T-21 también quedaron aprobadas. Ninguna de estas cuatro se contabiliza en el total de 17. T-22, T-21, T-19 y T-20 quedaron completadas y verificadas, en ese orden; T-20 fue cometida como `d48749d` en `feature/t20-api-v2` y el usuario autorizó su fusión en `main`. El 2026-11-29 se acordó además que T-20 incluirá una validación real con MySQL 8 mediante Docker Compose, complementaria al `clean verify` hermético que sigue siendo la puerta automática, y que la integración de MySQL en CI se hará en T-23, aprobada como tarea separada tras T-16 y T-20. El mismo día el usuario pidió una excepción a A-17 para corregir la errata `producId` en v1: se registró como **A-22**, con nombre final `productId` y ruptura seca, y su ejecución quedó aprobada como **T-24**, inicialmente pendiente. T-23 quedó completada el 2026-11-29 en la rama `ci/t23-mysql-integration`: commit `7101bcb`, fusión en `main`, push a `origin/main` (`0628b37..7101bcb`) y run de CI `46331528992` con ambos jobs en verde. El 2026-11-29 se ejecutó T-24 en `feature/t24-productid-v1` (creada desde `f653cb6`): `producId` → `productId` en los dos endpoints de carrito de v1 con ruptura seca, verificado con 131 tests herméticos y 2 tests contra MySQL 8; commit `96e6f0f`, fusión en `main` con `--ff-only` y push a `origin/main` (`f653cb6..96e6f0f`). El mismo día el usuario aprobó A-23 y su ejecución como T-25: un script SQL de datos demo solo en `dev` con un usuario `CUSTOMER` y otro `ADMIN`, categorías, productos, carritos y analítica coherente, sin migraciones nuevas ni cambios de contrato. En esta sesión solo se documentó el acuerdo; T-25 queda pendiente de ejecutar.

## Bloqueos

### Bloqueos de ejecución inmediata

- Ninguno derivado de T-14 ni T-15: T-14 (`9208454`) y T-15 (`2f8b657`) quedaron fusionadas en `main` y publicadas con el push a `5b8d850`. No se añadió Actuator y el Dockerfile sigue aplicando `chmod +x mvnw` dentro del contenedor.
- T-16 quedó verificada con el trigger `push` a `main` (run `46223950545`, `success`). Queda como limitación documentada que el trigger `pull_request` no se ejecutó: el usuario optó por no abrir PR de prueba. T-23 fue verificada con un push a `main` (run `46331528992`, `success`): ambos jobs corrieron en ese evento. El trigger `pull_request` sigue sin probarse en GitHub. Esto no bloquea T-17.
- Hallazgo documental para T-17: `README.md` todavía afirma en la sección de comandos que `mvnw` tiene modo `100644`, pero T-18 dejó `100755` en el índice. No se corrigió en T-16 para no mezclar objetivos; T-17 debe alinear esa frase con el código ejecutable.
- No quedan decisiones pendientes: D10 se resolvió el 2026-11-29 como A-20 y su ejecución, T-22, quedó completada en una sesión anterior. T-21, T-19, T-20, T-23, T-24 y T-25 quedaron completadas y verificadas; T-25 está pendiente de commit. T-17 sigue diferida por indicación del usuario.
- T-10 quedó implementada, verificada, commiteada como `27bffa7` y fusionada en `main` sin push: D4 y D5 se aplicaron como A-10 y A-11. D6 seguía pendiente en ese momento para el resto de contratos, pero no impidió el campo aditivo `year`; quedó resuelta después como A-17.
- La limitación de MySQL quedó resuelta para el arranque `prod`: T-15 levantó MySQL 8 con Compose y verificó `V1`–`V3`, seed, registro y lectura con JWT. No se probó contra una instancia MySQL externa al host ni contra la BD `db_hyt3` del perfil `dev`.
- Hallazgo de T-15 (resuelto en T-21): rutas inexistentes como `/api/contar-lineas` en `prod` y `/api/definitely-not-here` devolvían `500` con `{status,message,timestamp}` porque `GlobalExceptionHandler` capturaba `Exception` de forma genérica. T-21 mapea la excepción de “sin handler” a `404` sin alterar los errores de dominio; no se corrigió en T-15 por estar fuera de alcance y porque A-17 exigía aprobación para cambiar contratos de v1, concedida el 2026-11-29.
- El problema del modo `100644` de `mvnw` quedó resuelto en T-18: el índice registra `100755`, `./mvnw -v` funciona directamente y el cambio quedó commiteado como `4b4402e` con fusión autorizada en `main`. Las verificaciones anteriores usaron `bash ./mvnw` porque entonces el permiso aún no estaba aplicado; T-18 ya no bloquea T-16 ni la verificación final de T-17.
- Los cuatro documentos `PROJECT_*.md` están versionados desde `94bdd1d`; ya no hay limitación de continuidad por `.gitignore`.

### Decisiones que afectan tareas

| Decisión | Tareas afectadas | Efecto |
|---|---|---|
| D9 — Logout con o sin revocación | T-09 | Resuelta como A-09; T-09 completada sin revocación |
| D1 — Cantidad: sobrescribir o acumular | T-11 | Resuelta como A-12: se conserva la sobrescritura del commit `2e187bc` |
| D2 — Pago simulado o real | T-11 | Resuelta como A-13: se mantiene el cierre de carrito actual |
| D4 — Visibilidad de analítica | T-10 | Resuelta como A-10: `analytics:read` solo para `ADMIN` |
| D5 — Definición de métricas | T-10 | Resuelta como A-11: completados, mes/año y unidades |
| D6 — Contratos de respuesta | T-13, T-19, T-20 | Aplicada como A-17: v1 documentado en OpenAPI sin cambios; T-19 congela v1 byte a byte y T-20 crea la V2 aprobada |
| A-18 — CORS (decisión nueva, revisada) | T-13 | Aplicada: `CORS_ALLOWED_ORIGINS` por lista separada por comas; default `http://localhost:4200` en `dev`/`test`; `prod` sin default y sin `*`; `Authorization`/`Content-Type` explícitos y `Location` expuesto |
| A-19 — Swagger (decisión nueva) | T-13 | Aplicada: público por ahora, sin restricción por perfil |
| A-20 — Carrito activo único (decisión nueva) | T-22 | Ejecutada el 2026-11-29 en T-22 con `V4`, limpieza sin borrar items y `409` controlado |
| D7 — Endpoints de métricas de archivos | T-07, T-15 | Resuelta como A-08: solo en `dev`/`metrics` |
| D10 — Carrito activo único por usuario | T-22 (antes de T-20) | Resuelta el 2026-11-29 como A-20 y ejecutada en T-22: `V4` con columna generada e índice único, limpieza de duplicados y `409` controlado |
| D11 — Limpieza de fila `Image` | T-12 | Resuelta como A-14: borrar en borrado y reemplazo |
| D12 — Fallo de Cloudinary | T-12 | Resuelta como A-15: remoto en transacción, rollback y `500` |
| D13 — `extractPublicId` | T-12 | Resuelta como A-16: canónica + transformación/versión/firma, fallo explícito |
| A-22 — Errata `producId` en v1 (decisión nueva) | T-24 | Aprobada y ejecutada el 2026-11-29: `productId` con ruptura seca, excepción a A-17; V2 conserva `id` |
| A-23 — Prueba manual con datos demo (decisión nueva) | T-25 | Aprobada y ejecutada el 2026-11-29: script SQL idempotente solo en `dev`, con usuarios `CUSTOMER`/`ADMIN`, productos, carritos y analítica; sin migraciones ni cambios de contrato; pendiente de commit |

D7 quedó resuelta el 2026-11-28 como A-08: los endpoints solo se registran en `dev`/`metrics` y T-15 no necesita montar volúmenes para `prod`.

D3 quedó resuelta el 2026-11-28 como A-06: `CUSTOMER` tiene 5 permisos y `ADMIN` 11. La matriz exacta está en `PROJECT_DECISIONS.md`.

D8 quedó resuelta el 2026-11-28 como A-07: el registro público sigue rechazando `ADMIN`; el rol se siembra pero no se autoasigna. T-05 y T-11 conservan la política heredada.

D9 quedó resuelta el 2026-11-28 como A-09: `/api/auth/logout` no revoca el JWT, que sigue vigente hasta expirar; no se añade token store. T-09 se ejecutó después conforme a esa decisión.

D4 quedó resuelta el 2026-11-28 como A-10: `/api/analytics/**` exige `analytics:read`, permiso nuevo que solo se asigna a `ADMIN`. T-10 lo añadió en `V3`, cambió los `@PreAuthorize` y verificó 401/403/200. El consumidor web deberá ajustarse fuera de este repositorio.

D5 quedó resuelta el 2026-11-28 como A-11: las tres métricas usan carritos completados como aproximación basada en carritos, ingresos agrupados por mes/año y categorías por unidades, manteniendo las claves JSON. D6 quedó resuelta después como A-17, aplicada en T-13.

D1 quedó resuelta el 2026-11-28 como A-12: se conserva la sobrescritura de cantidad con `setQuantity(quantity)`. T-11 mantendrá el test de caracterización y no cambiará DTOs ni respuestas.

D2 quedó resuelta el 2026-11-28 como A-13: `/api/cart/pay/{userId}` sigue siendo un checkout simulado que marca el carrito activo como completado y crea otro vacío. No se añaden órdenes, pasarela ni secretos.

D10 se creó el 2026-11-28 y se resolvió el 2026-11-29 como A-20: garantizar un único carrito activo por usuario en base de datos se hará con una columna generada e índice único en `V4`, conservando el carrito más antiguo y marcando los duplicados como completados sin borrar items; un segundo carrito activo devuelve `409` controlado. Se ejecutó en T-22 el 2026-11-29. `getActiveCart()` sigue tomando el primero con `findFirst()`; `V1` no define constraint y `V4` lo garantiza en base de datos.

D6 quedó resuelta el 2026-11-28 como A-17: se conservan `producId`, códigos y formatos de v1, y la estandarización se hará en la V2 aprobada como T-20. T-13 documentó las irregularidades sin modificarlas; T-19 conservará el JSON de v1 byte a byte y T-20 usará `PagedModel` solo en V2.

A-18 decide parametrizar CORS con `CORS_ALLOWED_ORIGINS` como lista separada por comas, con default `http://localhost:4200` en `dev`/`test` y sin default en `prod`, donde `*` está prohibido y la ausencia de la variable hace fallar el arranque; declara `Authorization` y `Content-Type`, expone `Location` y mantiene `allowCredentials=false`. La redacción inicial con default `*` fue descartada antes de ejecutar T-13 por ser fail-open. A-19 decide mantener Swagger/OpenAPI público por ahora, sin restricción por perfil ni autoridad. Ambas son decisiones nuevas, no numeradas como D en el plan original, y se ejecutarán en T-13.

## Tabla de tareas

| ID | Fase | Prioridad | Estado | Bloqueo / decisión asociada |
|---|---:|---|---|---|
| T-01 | 0 | P1 | Completada | Ninguno |
| T-02 | 0 | P1 | Completada | Ninguno |
| T-03 | 0 | P1 | Completada | Ninguno |
| T-04 | 1 | P0 | Completada | Limitación de MySQL registrada |
| T-05 | 1 | P0 | Completada | Validada con H2; sin MySQL real |
| T-06 | 1 | P1 | Completada | Limitación de H2 registrada |
| T-07 | 2 | P0 | Completada | Arranque `prod` revalidado con MySQL 8 en T-15 |
| T-08 | 2 | P1 | Completada | Publicada en `main` (`5b8d850`) |
| T-09 | 2 | P1 | Completada | Publicada en `main` (`5b8d850`) |
| T-10 | 2 | P1 | Completada | Commit `27bffa7`, publicada en `main` (`5b8d850`) |
| T-11 | 2 | P1 | Completada | Publicada en `main` (`5b8d850`); D10 fuera de alcance |
| T-12 | 2 | P2 | Completada | Commit `1132f99`, publicada en `main` (`5b8d850`); sin MySQL ni Cloudinary reales |
| T-13 | 3 | P2 | Completada | Commits `f421595`/`399277c`; publicada en `main` (`5b8d850`) |
| T-14 | 4 | P1 | Completada | Commit `9208454`, publicada en `main` (`5b8d850`) |
| T-15 | 4 | P1 | Completada | Commit `2f8b657`, publicada en `main` (`5b8d850`) |
| T-16 | 5 | P1 | Completada | Commit `5b8d850`, push a `main`; CI `success` (run `46223950545`). Trigger `pull_request` no ejecutado por decisión del usuario |
| T-17 | 6 | P1 | Pendiente | Ninguno |
| T-18 | 0 | P1 | Completada | Commit `4b4402e`; fusión autorizada en `main`; desbloquea T-16 y la verificación final de T-17 |
| T-19 | 3 | P2 | Completada | Commit `f89bbd5` fusionado en `main`; sin push; JSON de v1 idéntico byte a byte |
| T-20 | 3+ | P2 | Completada y verificada | Commit `d48749d` en `feature/t20-api-v2`; fusión en `main` autorizada; sin push |
| T-21 | 3+ | P2 | Completada | Hallazgo de T-15 resuelto; excepción autorizada a A-17 el 2026-11-29 |
| T-22 | 2/3 | P1 | Completada | Commit `d49c650` fusionado en `main`; sin push |
| T-23 | 5 | P1 | Completada y verificada en GitHub | Commit `7101bcb`, fusión y push a `main`; run `46331528992` `success` con `verify` y `mysql-integration` en verde |
| T-24 | 3+ | P2 | Completada y verificada | Commit `96e6f0f`, fusión en `main` y push autorizados; excepción A-22 ejecutada en `feature/t24-productid-v1` |
| T-25 | 6 | P2 | Completada y verificada, pendiente de commit | Script SQL de demo y guía en `README.md`; validada en MySQL 8 con ambos roles y `clean verify` en verde |

Los objetivos, descripciones, archivos, dependencias, criterios de aceptación y verificación de cada ID están en [`PROJECT_PLAN.md`](PROJECT_PLAN.md), sección 7. No se duplican aquí.

## Conteo por fase

| Fase | Nombre | Pendientes | En curso | Completadas |
|---:|---|---:|---:|---:|
| 0 | Fundamentos | 0 | 0 | 3 |
| 1 | Base reproducible | 0 | 0 | 3 |
| 2 | Correcciones | 0 | 0 | 6 |
| 3 | API | 0 | 0 | 1 |
| 4 | Portabilidad | 0 | 0 | 2 |
| 5 | CI | 0 | 0 | 1 |
| 6 | Cierre | 1 | 0 | 0 |
| **Total** |  | **1** | **0** | **16** |

T-18, T-21 y T-22 están completadas pero no se incluyen en el conteo de las 17 tareas del plan original; T-19, T-20, T-23, T-24 y T-25 están ejecutadas y verificadas, todas sin contabilizarse. El conteo de fases no cambia porque ninguna de esas tareas pertenece a las 17 originales.

## Próxima acción sugerida

T-24 quedó completada y verificada en `feature/t24-productid-v1` con `clean verify` hermético (131 tests en verde) y validación contra MySQL 8 efímero (2 tests en verde, Flyway en `V4`). El cambio fue cometido como `96e6f0f`, fusionado en `main` con `--ff-only` y publicado en `origin/main` (`f653cb6..96e6f0f`) con autorización del usuario. A-23 y T-25 quedaron documentadas el 2026-11-29 y ejecutadas ese mismo día en `feature/t25-manual-testing-seed`: script SQL de demo y guía de prueba manual, validados con MySQL 8 y `clean verify`; sin código, migraciones ni cambios de contrato, y pendientes de commit. T-17 permanece diferida por indicación del usuario y es la única tarea del plan original todavía pendiente. El trigger `pull_request` de CI sigue sin probarse en GitHub.

## Registro de ejecución

### T-01 — Baseline y documentación mínima

- **Estado:** completada.
- **Rama:** `feature/t01-baseline-documentacion` (creada desde `main` en `1131d9f`).
- **Commit:** `cc1f32e` — `docs: add baseline README and version agent instructions`.
- **Cambios realizados:** creado `README.md` con stack, comandos `./mvnw`, variables de entorno y estado conocido; versionado `AGENTS.md` sin cambios de contenido; incluido `.gitignore` con la regla de ignorados para documentación interna, según autorización explícita del usuario (regla retirada posteriormente en `94bdd1d`).
- **Archivos afectados:** `README.md`, `AGENTS.md`, `.gitignore`.
- **Tests ejecutados:** ninguno. La tarea no modifica código; no se generaron artefactos ni se descargaron dependencias.
- **Verificaciones:** `git diff --cached --check` sin errores; las 13 variables de `application*.properties` aparecen en el README; `git status --short` sin `AGENTS.md` suelto tras el commit.
- **Resultado:** criterios de aceptación de T-01 cumplidos.
- **Pendientes/bloqueos:** ninguno para T-02; el riesgo de continuidad quedó resuelto al versionar los documentos `PROJECT_*.md` en `94bdd1d`.

### T-02 — Perfil de test hermético

- **Estado:** completada.
- **Rama:** `feature/t02-test-hermetico` (creada desde `main` en `cc1f32e`, tras fusionar T-01 con autorización del usuario).
- **Cambios realizados:** añadida dependencia H2 en scope `test`; creado `src/test/resources/application-test.properties` con datasource H2, `ddl-auto=create-drop`, `NON_KEYWORDS=USER` y valores dummy para Cloudinary, rutas y JWT; anotado el test de contexto con `@ActiveProfiles("test")` y `@MockBean` de `ICloudinaryService`. README actualizado para reflejar el perfil `test`.
- **Archivos afectados:** `pom.xml`, `src/test/resources/application-test.properties`, `src/test/java/com/victordev/ferreclickbackend/FerreclickBackendApplicationTests.java`, `README.md`. Documentación de proceso: `PROJECT_PLAN.md`, `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `./mvnw clean test` y `./mvnw clean verify`, ambos con las ocho variables de entorno eliminadas del proceso. Ejecutados como `bash ./mvnw` porque `mvnw` no tiene permiso de ejecución.
- **Resultados:** BUILD SUCCESS; `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`; log confirma `profile "test"` activo y ningún error de DDL.
- **Commit y fusión:** `1974d38` — `test: add hermetic H2 profile for context load`; fusionado en `main` con `--ff-only`. El commit incluye solo `README.md`, `pom.xml`, el test de contexto y `application-test.properties`.
- **Pendientes/bloqueos:** T-03 queda desbloqueada. Hallazgo T-18 (`mvnw` modo `100644`) propuesto en el plan, pendiente de aprobación. Los documentos `PROJECT_*.md` se incorporan en un commit independiente.

### T-03 — Tests de caracterización

- **Estado:** completada, verificada, commiteada y fusionada en `main`.
- **Rama:** `test/t03-caracterizacion` (creada desde `main` en `ded4a93`).
- **Cambios realizados:** ocho clases de test que congelan el comportamiento heredado sin modificar `src/main`: sobrescritura de cantidad (commit `2e187bc`), pago simulado con carrito nuevo, rechazo de `ADMIN` envuelto en `UserRegistrationException`, semántica invertida de `isLegalUser`, authorities de rol+permisos, cuerpo de error `{status,message,timestamp}`, validaciones de DTO, contratos HTTP de `ProductController` y serialización `producId` de `Product`.
- **Archivos afectados:** `CartServiceImplTest`, `UserServiceImplTest`, `AuthServiceImplTest` (bajo `service/impl`); `UserAuthoritiesTest`, `ProductJsonContractTest` (bajo `persistence/entity`); `GlobalExceptionHandlerTest`; `DtoValidationTest` (bajo `DTOs/api`); `ProductControllerTest` (bajo `web/controller`). Documentación de proceso: `PROJECT_PROGRESS.md`, `PROJECT_PLAN.md`.
- **Tests ejecutados:** `bash ./mvnw -B -ntp -Dtest=CartServiceImplTest,AuthServiceImplTest,UserServiceImplTest,ProductControllerTest,GlobalExceptionHandlerTest,DtoValidationTest,UserAuthoritiesTest,ProductJsonContractTest test` (30 tests) y `env -u ... bash ./mvnw -B -ntp clean verify` con las ocho variables eliminadas (31 tests).
- **Resultados:** BUILD SUCCESS en ambos; 31 tests, 0 fallos, 0 errores, 0 omitidos. `contextLoads` sigue activo y usa el perfil `test`.
- **Commits:** `6f5c735` — `test: add characterization tests for inherited behavior` (ocho clases de test); `e2a59d2` — `docs: record T-03 results and propose T-19`. Fusión en `main` autorizada y ejecutada con `--ff-only`.
- **Hallazgo:** Spring avisa de que serialize `PageImpl` directamente no garantiza una estructura JSON estable (`ProductController.getAllProducts`). Se propone T-19, inicialmente condicionada a D6 porque estabilizar el formato cambiaría el contrato; tras A-17 solo procede en v1 si el JSON es idéntico. `producId` está en la entidad `Product`, no en `ProductResponse`; el test lo congela donde existe.
- **Pendientes/bloqueos:** ninguno para T-04; T-18 y T-19 siguen como propuestas no aprobadas.

### T-04 — Flyway y baseline de esquema

- **Estado:** completada, verificada, commiteada y fusionada en `main`.
- **Rama:** `feature/t04-flyway-baseline` (creada desde `main` en `b35cfcc`, con `origin/main` sin cambios nuevos tras `git fetch`).
- **Cambios realizados:** añadidas dependencias `flyway-core` y `flyway-mysql`; configuración común de Flyway en `application.properties` con `baseline-on-migrate=true` y `baseline-version=1`; creado `V1__baseline.sql` con las 10 tablas, columnas y FKs derivadas de las entidades actuales; `dev` mantiene `ddl-auto=update` como transición, mientras `prod` y `test` usan `validate`; añadido `FlywayBaselineTest` para comprobar que `V1` se aplica una sola vez y crea las 10 tablas. README y `AGENTS.md` actualizados para reflejar el nuevo manejo del esquema.
- **Archivos afectados:** `pom.xml`, `src/main/resources/application.properties`, `src/main/resources/application-dev.properties`, `src/main/resources/application-prod.properties`, `src/test/resources/application-test.properties`, `src/main/resources/db/migration/V1__baseline.sql`, `src/test/java/com/victordev/ferreclickbackend/persistence/FlywayBaselineTest.java`, `README.md`, `AGENTS.md`. Documentación de proceso: `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `env -u ... bash ./mvnw -B -ntp -Dtest=FlywayBaselineTest,FerreclickBackendApplicationTests test` (2 tests) y `env -u ... bash ./mvnw -B -ntp clean verify` (32 tests), con las ocho variables externas eliminadas del proceso.
- **Resultados:** BUILD SUCCESS en ambos; 32 tests, 0 fallos, 0 errores, 0 omitidos. El log confirma `Migrating schema "PUBLIC" to version "1 - baseline"`, `Successfully applied 1 migration` y que Hibernate arranca con `ddl-auto=validate` sin diferencias de esquema.
- **Commits:** `3a12dee` — `feat: add Flyway baseline migration` (implementación); este registro de seguimiento se incluye en el commit de documentación. Fusión en `main` autorizada y ejecutada con `--ff-only`. No se hizo push.
- **Pendientes/bloqueos:** no se pudo probar `V1` contra una copia de MySQL porque no hay servidor accesible; Flyway avisa de que H2 2.2.224 es más reciente que la versión soportada por la versión de Flyway gestionada por Spring Boot, sin impedir la migración. D3 y D8 quedaron resueltas posteriormente como A-06 y A-07; T-05 está desbloqueada.

### T-05 — Seed esencial de roles y permisos

- **Estado:** completada, verificada, commiteada y fusionada en `main`.
- **Rama:** `feature/t05-seed-roles-permisos` (creada desde `main`, sin cambios locales previos; `main` local 11 commits por delante de `origin/main`).
- **Cambios realizados:** creado `V2__seed_essential_data.sql` con los roles `CUSTOMER`/`ADMIN`, los 11 permisos usados en `@PreAuthorize` y la matriz de A-06 (5 asignaciones para `CUSTOMER`, 11 para `ADMIN`). Las inserciones usan `NOT EXISTS` para no duplicar filas en bases baselinadas que ya tuvieran roles o permisos. No se crean usuarios. Añadido `SeedEssentialDataTest` con 5 tests: conteo y aplicaciones de V2, idempotencia al reejecutar el script, ausencia de usuarios `ADMIN`, registro real de `CUSTOMER` con sus authorities y carrito inicial, y persistencia del bloqueo de registro con `ADMIN` aunque el rol exista. README actualizado: ya no afirma que faltan datos esenciales.
- **Archivos afectados:** `src/main/resources/db/migration/V2__seed_essential_data.sql`, `src/test/java/com/victordev/ferreclickbackend/persistence/SeedEssentialDataTest.java`, `README.md`. Documentación de proceso: `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `env -u ... bash ./mvnw -B -ntp -Dtest=SeedEssentialDataTest,FlywayBaselineTest test` (5 tests) y `env -u ... bash ./mvnw -B -ntp clean verify` (37 tests), con las ocho variables de entorno eliminadas del proceso. Las verificaciones usan `bash ./mvnw` por el modo `100644` de `mvnw` (T-18 pendiente).
- **Resultados:** BUILD SUCCESS en ambos. `clean verify`: 37 tests, 0 fallos, 0 errores, 0 omitidos. El log confirma `Migrating schema "PUBLIC" to version "2 - seed essential data"` y `Successfully applied 2 migrations`, con `ddl-auto=validate` sin diferencias de esquema. Un primer intento falló solo por consultar `flyway_schema_history` sin comillas en H2; se corrigió citando tabla y columnas, como en `FlywayBaselineTest`.
- **Commits:** `9acf637` — `feat: seed essential roles and permissions` (migración, test y README); este registro de seguimiento se incluye en el commit de documentación. Fusión en `main` autorizada y ejecutada con `--ff-only`. No se hizo push.
- **Pendientes/bloqueos:** no se pudo validar `V2` contra MySQL real; solo H2 2.2.224, con el mismo aviso de versión de Flyway registrado en T-04. Sin decisiones nuevas: D3 y D8 están resueltas (A-06/A-07).

### T-06 — Tests de integración de BD y analítica

- **Estado:** completada, verificada, commiteada y fusionada en `main`.
- **Rama:** `test/t06-integracion-bd-analitica` (creada desde `main` en `d64b970`, con `origin/main` sin cambios tras `git fetch`).
- **Cambios realizados:** añadidos `AnalyticsRepositoryTest` y `RelationshipCascadeTest` bajo `persistence/repository`. El primero usa un dataset de carritos completados y activos de 2024/2025 para congelar las tres consultas JPQL: ingresos solo de completados agrupados por mes sin año, top de productos con unidades de todos los carritos, y distribución por categorías con `COUNT(ci)` de todos los carritos. El segundo verifica los cascades existentes de `Cart`, `Product` y `ProductCategory` sin modificar los mapeos. Los tests usan `@DataJpaTest` con `Replace.NONE` para conservar la URL H2 configurada, necesaria porque `V1` crea `user` sin comillas y H2 lo trata como palabra reservada. No se añadieron archivos SQL ni datasets compartidos.
- **Archivos afectados:** `src/test/java/com/victordev/ferreclickbackend/persistence/repository/AnalyticsRepositoryTest.java`, `src/test/java/com/victordev/ferreclickbackend/persistence/repository/RelationshipCascadeTest.java`. Documentación de proceso: `PROJECT_PROGRESS.md`. No hay cambios en `src/main`.
- **Tests ejecutados:** `env -u ... bash ./mvnw -B -ntp -Dtest=AnalyticsRepositoryTest,RelationshipCascadeTest test` (6 tests) y `env -u ... bash ./mvnw -B -ntp clean verify` (43 tests), con las ocho variables externas eliminadas del proceso. Las verificaciones usan `bash ./mvnw` por el modo `100644` de `mvnw` (T-18 pendiente).
- **Resultados:** BUILD SUCCESS en ambos. `clean verify`: 43 tests, 0 fallos, 0 errores, 0 omitidos. El log confirma las dos migraciones de Flyway y `ddl-auto=validate` sin diferencias de esquema. Las tres consultas devolvieron los valores esperados y los tres escenarios de cascade pasaron.
- **Commits:** `ee62a35` — `test: add integration tests for analytics and cascades` (implementación); este registro de seguimiento se incluye en el commit de documentación. Fusión en `main` autorizada y ejecutada con `--ff-only`. No se hizo push.
- **Pendientes/bloqueos:** las consultas se validaron solo con H2 2.2.224, con el aviso de versión de Flyway ya registrado; no se dispone de MySQL real. Las inconsistencias de analítica quedaron documentadas como comportamiento heredado y su corrección quedó supeditada a T-10 y D4/D5. En ese momento D1, D2 y D4–D6 seguían pendientes; D7, D9, D4 y D5 se resolverían después como A-08, A-09, A-10 y A-11.

### T-07 — Perfil `prod` arrancable

- **Estado:** completada, verificada, commiteada y fusionada en `main`; sin push.
- **Rama:** `feature/t07-prod-arrancable` (creada desde `main` en `5510c2c`).
- **Cambios realizados:** `application-prod.properties` define `cloudinary.folder=${CLOUDINARY_FOLDER}` y usa `spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver` en lugar de la clave no estándar. `FileController` lleva `@Profile({"dev", "metrics"})` según A-08, de modo que `prod` no exige `MY_*_FOLDER_PATH`. `.gitignore` ignora `.env`. README documenta las variables `DB_*`, `CLOUDINARY_FOLDER`, el driver, la disponibilidad por perfiles de los endpoints de conteo y que `.env` no se carga automáticamente con Maven. Añadido `FileControllerProfileTest`, hermético, que comprueba la presencia del controlador en `dev`/`metrics` y su ausencia en `prod`/`test`. `FileService` no se modificó.
- **Archivos afectados:** `src/main/resources/application-prod.properties`, `src/main/java/com/victordev/ferreclickbackend/web/controller/FileController.java`, `.gitignore`, `README.md`, `src/test/java/com/victordev/ferreclickbackend/web/controller/FileControllerProfileTest.java`. Documentación de proceso: `PROJECT_PLAN.md`, `PROJECT_PROGRESS.md`, `PROJECT_DECISIONS.md` (A-08).
- **Tests ejecutados:** `env -u ... bash ./mvnw -B -ntp -Dtest=FileControllerProfileTest test` (2 tests) y `env -u ... bash ./mvnw -B -ntp clean verify` (45 tests), con las ocho variables externas eliminadas del proceso. Las verificaciones usan `bash ./mvnw` por el modo `100644` de `mvnw` (T-18 pendiente).
- **Resultados:** BUILD SUCCESS en ambos. `clean verify`: 45 tests, 0 fallos, 0 errores, 0 omitidos. El test de perfil confirma que el bean de `FileController` existe en `dev` y `metrics`, y no existe en `prod` ni en `test`.
- **Commits:** `ce519bd` (implementación) y de documentación. El usuario aprobó T-07 y autorizó commit y fusión en `main`, sin push.
- **Pendientes/bloqueos:** sin MySQL no se pudo ejecutar el arranque con `--spring.profiles.active=prod`, por lo que el criterio de aceptación de arranque real queda verificado solo de forma estática y con tests herméticos. La revalidación contra la base de Compose está prevista en T-15. El cliente web que consume `/api/contar-lineas*` deberá ajustarse fuera de este repositorio; en ese momento D1, D2 y D4–D6 seguían pendientes, y D9 quedó resuelta después como A-09.

### T-08 — Errores JWT fuera del advice

- **Estado:** completada, verificada, commiteada y fusionada en `main`; sin push.
- **Rama:** `fix/t08-jwt-filter-errors` (creada desde `main` en `c77ae90`).
- **Cambios realizados:** `JwtAuthenticationFilter` captura `AuthenticationException` —incluido `UsernameNotFoundException`— además de `JwtException`. En ese caso escribe `ErrorResponse` con `401` y `{status,message,timestamp}` directamente en la respuesta y detiene la cadena de filtros; no depende de `@RestControllerAdvice`. El `ObjectMapper` de Spring Boot se inyecta sin añadir dependencias. Se conservan sin cambios el registro y la continuación ante `JwtException`, y la continuación directa cuando no hay token.
- **Archivos afectados:** `src/main/java/com/victordev/ferreclickbackend/web/filter/JwtAuthenticationFilter.java`, `src/test/java/com/victordev/ferreclickbackend/web/filter/JwtAuthenticationFilterTest.java` (nuevo). Documentación de proceso: `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `env -u ... bash ./mvnw -B -ntp -Dtest=JwtAuthenticationFilterTest test` (4 tests) y `env -u ... bash ./mvnw -B -ntp clean verify` (49 tests), con las ocho variables externas eliminadas del proceso. Se usa `bash ./mvnw` por el modo `100644` de `mvnw` (T-18 pendiente).
- **Resultados:** BUILD SUCCESS en ambos; `clean verify`: 49 tests, 0 fallos, 0 errores, 0 omitidos. El test nuevo cubre usuario eliminado (401 JSON y cadena detenida), `JwtException` heredado, token ausente y token válido. `contextLoads` confirma que el filtro se construye con el `ObjectMapper` del contexto sin fallos de wiring. El aviso de `PageImpl` sigue siendo el ya registrado en T-03/T-19.
- **Commits:** `9c39cd4` — `fix: return 401 JSON for JWT authentication failures` (implementación y test); este registro de documentación. El usuario aprobó posteriormente el commit y la fusión en `main`, ejecutada con `--ff-only`. No se hizo push.
- **Pendientes/bloqueos al cierre de T-08:** ninguno para T-09 ni T-12. D9 quedó resuelta como A-09, por lo que T-09 estaba desbloqueada; T-10 y T-11 continuaban condicionadas por D4/D5 y D1/D2.

### T-09 — Comportamiento real de logout

- **Estado:** completada, verificada, commiteada y fusionada en `main`; sin push.
- **Rama:** `fix/t09-logout-real-behavior` (creada desde `main` en `9179eba`).
- **Cambios realizados:** `AuthServiceImpl` ya no inyecta `HttpSecurity`; `logout()` limpia el `SecurityContextHolder` y no revoca el JWT, conforme a A-09. Se conservan el endpoint `POST /api/auth/logout`, su cuerpo vacío y el resto del servicio. `AuthServiceImplTest` usa el constructor de cuatro argumentos y añade un test del contexto local. Nuevo `LogoutJwtReuseTest` cubre registro→login→logout→reutilización del JWT contra `GET /api/user/{userId}` con el perfil `test`. README: el comportamiento preservado ya no menciona el `HttpSecurity` inyectado.
- **Archivos afectados:** `src/main/java/com/victordev/ferreclickbackend/service/impl/AuthServiceImpl.java`, `src/test/java/com/victordev/ferreclickbackend/service/impl/AuthServiceImplTest.java`, `src/test/java/com/victordev/ferreclickbackend/web/controller/LogoutJwtReuseTest.java` (nuevo), `README.md`. Documentación de proceso: `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `env -u ... bash ./mvnw -B -ntp -Dtest=AuthServiceImplTest,LogoutJwtReuseTest test` (4 tests) y `env -u ... bash ./mvnw -B -ntp clean verify` (51 tests), con las ocho variables externas eliminadas del entorno. Se usa `bash ./mvnw` por el modo `100644` de `mvnw` (T-18 pendiente).
- **Resultados:** BUILD SUCCESS en ambos. `clean verify`: 51 tests, 0 fallos, 0 errores, 0 omitidos. El test de integración confirma que el JWT emitido sigue autorizando una petición protegida después del logout; el test unitario confirma que el contexto local queda limpio. Sin regresiones en los tests de caracterización ni en el filtro JWT. Persisten los avisos ya conocidos de Flyway/H2 y de serialización de `PageImpl`.
- **Commits:** `5964054` — `fix: make logout clear local context without revoking JWT` (implementación, tests y README); este registro de documentación. Fusión en `main` autorizada y ejecutada con `--ff-only`. No se hizo push.
- **Pendientes/bloqueos:** ninguno derivado de esta tarea. Sin cambios de contrato ni decisiones nuevas.

### T-10 — Consistencia de analítica

- **Estado:** completada, verificada, commiteada y fusionada en `main`; sin push.
- **Rama:** `feature/t10-consistencia-analitica` (creada desde `main` en `07348ef`, con `origin/main` sin cambios nuevos tras `git fetch`).
- **Cambios realizados:** los tres endpoints de `/api/analytics/**` exigen `hasAuthority('analytics:read')` según A-10. `V3__seed_analytics_read_permission.sql` siembra ese permiso de forma idempotente y lo asigna solo a `ADMIN`. Las consultas usan carritos `completed=true`: ingresos agrupados por `YEAR`/`MONTH`, top productos y categorías con `SUM(quantity)`, conservando `productName`, `totalSold` y `count`. `MonthlyRevenueDto` añade el campo aditivo `year`. `AnalyticsServiceImpl` mapea año, mes e importe y preserva `AnalyticsDataNotFoundException` para no convertir el `404` en un `500`. Para cumplir el `401` exigido para peticiones anónimas, `GlobalExceptionHandler` distingue el rechazo anónimo en analítica y mantiene `403` para usuarios autenticados y para el resto de endpoints. README actualizado con la migración, el acceso y la definición de métricas.
- **Archivos afectados:** `AnalyticsController`, `AnalyticsRepository`, `AnalyticsServiceImpl`, `MonthlyRevenueDto`, `GlobalExceptionHandler`, `V3__seed_analytics_read_permission.sql` (nuevo), `README.md`; tests `AnalyticsRepositoryTest`, `SeedEssentialDataTest`, `GlobalExceptionHandlerTest`, `AnalyticsServiceImplTest` (nuevo) y `AnalyticsAccessTest` (nuevo). Documentación de proceso: `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `env -u ... bash ./mvnw -B -ntp -Dtest=AnalyticsRepositoryTest,AnalyticsServiceImplTest,AnalyticsAccessTest,SeedEssentialDataTest,GlobalExceptionHandlerTest test` (24 tests) y `env -u ... bash ./mvnw -B -ntp clean verify` (61 tests), con las ocho variables externas eliminadas del entorno. Las verificaciones usan `bash ./mvnw` por el modo `100644` de `mvnw` (T-18 pendiente).
- **Resultados:** BUILD SUCCESS en ambos. `clean verify`: 61 tests, 0 fallos, 0 errores, 0 omitidos. El test de acceso confirma 401 anónimo, 403 `CUSTOMER` y 200 `ADMIN` con el cuerpo acordado; el test de repositorio confirma `(2024,1,20.0)`, `(2024,2,15.0)` y `(2025,1,10.0)`, además de 3 unidades por producto y 6/3 por categoría. El test de seed confirma 12 permisos, 17 asignaciones, `analytics:read` solo para `ADMIN` y la idempotencia de `V2`/`V3`.
- **Commits:** `27bffa7` — `fix: make analytics consistent and admin-only`. Fusionada en `main` con `--ff-only`; no se hizo push.
- **Pendientes/bloqueos:** la validación se realizó solo con H2 y `ddl-auto=validate`; no hay MySQL real en este entorno. El consumidor Angular debe ajustarse fuera de este repositorio por A-10. D6 permanece sin resolver para cualquier cambio de contrato adicional; `year` es el único campo aditivo autorizado.

### T-11 — Reglas de carrito

- **Estado:** completada, verificada, commiteada y fusionada en `main`; sin push.
- **Rama:** `refactor/t11-reglas-carrito` (creada desde `main` en `72d8d36`).
- **Cambios realizados:** renombrado `isLegalUser` a `isDifferentUser` en `IAuthService`, `AuthServiceImpl` y sus tests, conservando la semántica heredada (`true` significa usuario distinto). `CartServiceImpl` centraliza la comprobación en `verifyOwnership(userId, message)` y pasa el mensaje existente de cada operación, por lo que no cambian los textos de error. No se modificaron la sobrescritura de cantidad, el pago simulado, DTOs, endpoints ni esquema.
- **Archivos afectados:** `IAuthService.java`, `AuthServiceImpl.java`, `CartServiceImpl.java`, `AuthServiceImplTest.java`, `CartServiceImplTest.java`. Documentación de proceso: `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `env -u ... bash ./mvnw -B -ntp -Dtest=CartServiceImplTest,AuthServiceImplTest test` (9 tests) y `env -u ... bash ./mvnw -B -ntp clean verify` (61 tests), con las ocho variables externas eliminadas del entorno. Se usa `bash ./mvnw` por el modo `100644` de `mvnw` (T-18 pendiente).
- **Resultados:** BUILD SUCCESS en ambos. `clean verify`: 61 tests, 0 fallos, 0 errores, 0 omitidos. Sin regresiones en los tests de caracterización ni de integración. Persisten los avisos ya conocidos de Flyway/H2, `open-in-view` y serialización de `PageImpl`.
- **Commits:** `29855d4` — `refactor: clarify cart ownership check` (implementación y tests); `72fe6b1` — `docs: record T-11 completion` (seguimiento). Fusionados en `main` con `--ff-only`; no se hizo push.
- **Pendientes/bloqueos:** D10 sigue pendiente y fuera de alcance; no se añadió constraint de carrito activo único. T-12 quedó desbloqueada posteriormente por A-14/A-15/A-16.

### T-12 — Ciclo de vida de imágenes

- **Estado:** completada, verificada y commiteada; fusión autorizada, sin push.
- **Rama:** `fix/t12-ciclo-vida-imagenes` (creada desde `main` en `30bb030`).
- **Cambios realizados:** `ImageRepository` expone `deleteAllByUrl`; `ImageServiceImpl.deleteImage` elimina todas las filas con la URL exacta después de borrar el objeto remoto y propaga `DeleteImageException` si Cloudinary falla. `ProductServiceImpl.deleteProduct` borra primero la imagen y después la fila del producto, conservando `ProductException` para `DataIntegrityViolationException`; `updateProduct` ya eliminaba la URL anterior y ahora esa limpieza incluye la fila `Image`. `CloudinayServiceImpl.extractPublicId` deriva el `publicId` relativo a `cloudinary.folder`, ignora firma `s--...--`, transformaciones, versión (`v1` incluido), extensión de formato y query string, y falla explícitamente con `DeleteImageException` si no puede interpretar la URL. README actualizado: ya no afirma que la tabla `image` nunca se limpia.
- **Archivos afectados:** `ImageRepository`, `ImageServiceImpl`, `CloudinayServiceImpl`, `ProductServiceImpl`, `README.md`; nuevos tests `CloudinayServiceImplTest`, `ImageServiceImplTest`, `ImageRepositoryTest` y `ProductServiceImplTest`. Documentación de proceso: `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `env -u ... bash ./mvnw -B -ntp -Dtest=CloudinayServiceImplTest,ImageServiceImplTest,ImageRepositoryTest,ProductServiceImplTest test` (16 tests) y `env -u ... bash ./mvnw -B -ntp clean verify` (77 tests), sin MySQL, Cloudinary real ni variables de entorno. Se usa `bash ./mvnw` por el modo `100644` de `mvnw` (T-18 pendiente).
- **Resultados:** BUILD SUCCESS en ambos; `clean verify`: 77 tests, 0 fallos, 0 errores, 0 omitidos. Los tests cubren seis formatos de URL, tres URLs inválidas, carpeta vacía, borrado exacto de múltiples filas con H2, orden remoto→BD, conservación del producto ante fallo remoto y reemplazo de imagen. No hay regresiones en caracterización, analítica, seed ni contexto. Persisten los avisos ya conocidos de Flyway/H2, `open-in-view` y serialización de `PageImpl`.
- **Commit:** `1132f99` — `fix: clean up product image lifecycle` (implementación, tests y README); este registro de seguimiento se incluye en el commit de documentación. El usuario autorizó la fusión en `main`, que se ejecuta a continuación; no se hizo push.
- **Pendientes/bloqueos:** no se dispone de Cloudinary real ni de MySQL externo: el borrado remoto se verificó con `Uploader` mockeado y las URLs de ejemplo se contrastaron con el SDK 2.0.0, que genera `/v1/` por defecto y un query `_a`. No se añadió migración, FK, outbox ni cambio de contrato; no hay decisiones nuevas porque A-14/A-15/A-16 ya estaban aprobadas. D6 quedó resuelta posteriormente como A-17, por lo que T-13 quedó desbloqueada.

## Registro de decisiones previas a T-13

### A-17/A-18/A-19 — Contratos, CORS y Swagger

- **Estado:** decisiones registradas; T-13 sigue pendiente de ejecución.
- **Rama documental:** `docs/t13-decisiones` (creada desde `main` en `b1f00a6`).
- **Decisiones registradas:** A-17 resuelve D6 conservando los contratos v1 y trasladando la estandarización a una V2 separada propuesta como T-20; A-18 parametriza CORS con `CORS_ALLOWED_ORIGINS`, default `http://localhost:4200` en `dev`/`test` y exigencia de orígenes explícitos sin `*` en `prod`, con headers `Authorization`/`Content-Type` explícitos y `Location` expuesto; A-19 mantiene Swagger/OpenAPI público por ahora, sin restricción por perfil ni autoridad. La redacción inicial de A-18 con default `*` se revisó antes de ejecutar T-13.
- **Archivos afectados:** `PROJECT_PLAN.md`, `PROJECT_DECISIONS.md`, `PROJECT_PROGRESS.md`. No se modificaron `README.md`, `AGENTS.md`, código fuente ni configuración.
- **Tests ejecutados:** ninguno. La sesión es exclusivamente documental; no se generaron artefactos ni se descargaron dependencias.
- **Resultado:** T-13 queda desbloqueada y con criterios de aceptación actualizados: OpenAPI con esquema Bearer, documentación de irregularidades de v1, CORS parametrizado y Swagger público. No se cambia `producId`, ningún código de respuesta ni la serialización de páginas.
- **Pendientes/bloqueos:** D10 sigue pendiente; T-18, T-19 y T-20 son propuestas no aprobadas. Los orígenes reales de CORS no están disponibles, pero `prod` ya no puede arrancar con comodín: T-13 deberá exigir `CORS_ALLOWED_ORIGINS` y los despliegues tendrán que definirlo. `dev`/`test` conservan `http://localhost:4200` para no romper al consumidor conocido ni los tests. No se hizo commit ni push.

### T-13 — Contratos, OpenAPI y CORS

- **Estado:** completada, verificada, commiteada y fusionada en `main`; sin push.
- **Rama:** `feature/t13-api-openapi-cors` (creada desde `main` en `9a3870a`).
- **Commits:** `f421595` — `feat(api): add OpenAPI and configurable CORS`; `399277c` — `docs: record T-13 completion`. Fusión en `main` con `--ff-only`.
- **Cambios realizados:** añadida la dependencia `springdoc-openapi-starter-webmvc-ui` 2.6.0 y `OpenApiConfig` con el esquema `bearerAuth`, versión `v1` y descripción explícita de las irregularidades conservadas del contrato v1. CORS se externalizó a `app.cors.allowed-origins` con `CORS_ALLOWED_ORIGINS`: default `http://localhost:4200` en `dev`/`test`, variable obligatoria en `prod` y arranque fallido si falta o contiene `*`. Se conservaron métodos, headers declarados, `Location` expuesto y `allowCredentials=false`. Se retiró la configuración CORS embebida en `FerreclickBackendApplication` y el `@CrossOrigin` fijo de `FileController` para que toda la API use la configuración global. README actualizado con OpenAPI, CORS y contrato v1.
- **Archivos afectados:** `pom.xml`, `FerreclickBackendApplication.java`, `FileController.java`, `application-dev.properties`, `application-prod.properties`, `application-test.properties`, `README.md`; nuevos `config/CorsProperties.java`, `config/CorsConfig.java`, `config/OpenApiConfig.java` y tests `config/CorsConfigValidationTest.java`, `config/CorsConfigTest.java`, `config/OpenApiAvailabilityTest.java`.
- **Tests ejecutados:** `env -u ... bash ./mvnw -B -ntp -Dtest=CorsConfigValidationTest,CorsConfigTest,OpenApiAvailabilityTest test` (7 tests, tras corregir dos fallos de los tests nuevos por excepción envuelta y registro del controlador de prueba) y `env -u ... bash ./mvnw -B -ntp clean verify` (84 tests), sin MySQL, Cloudinary ni variables de entorno. Se usa `bash ./mvnw` por el modo `100644` de `mvnw` (T-18 pendiente).
- **Resultados:** BUILD SUCCESS en ambos. `clean verify`: 84 tests, 0 fallos, 0 errores, 0 omitidos. Los tests confirman rechazo de orígenes ausentes y de `*` en `prod`, aceptación de lista por comas, preflight con orígenes/métodos/headers esperados, `Location` expuesto, `/v3/api-docs` público con el esquema Bearer y rutas representativas, y `/swagger-ui/index.html` accesible sin autenticación. No hay regresiones en caracterización, analítica, seed ni contexto. Persisten los avisos ya conocidos de Flyway/H2, `open-in-view` y serialización de `PageImpl`.
- **Pendientes/bloqueos:** no se dispone de MySQL real ni se realizó arranque manual con `dev`/`prod`; la verificación quedó cubierta por tests herméticos y la revisión del JSON generado por `/v3/api-docs` en el test de contexto. Los despliegues deberán definir `CORS_ALLOWED_ORIGINS`. No se cambiaron `producId`, códigos, formatos ni paginación de v1. Commits `f421595` y `399277c`, fusionados en `main` con `--ff-only` y sin push. D10, T-18, T-19 y T-20 siguen sin aprobación.

### T-14 — Dockerfile multi-stage

- **Estado:** completada, verificada, commiteada y fusionada en `main`; sin push.
- **Rama:** `chore/t14-dockerfile-multistage` (creada desde `main`).
- **Cambios realizados:** añadido `Dockerfile` multi-stage. Etapa build: `maven:3.9.9-eclipse-temurin-17`, copia `.mvn/`, `mvnw`, `pom.xml`, `chmod +x mvnw && ./mvnw -B -ntp dependency:go-offline`, copia `src/` y ejecuta `./mvnw -B -ntp -DskipTests package`. Etapa runtime: `eclipse-temurin:17-jre`, usuario/grupo de sistema `app` no root, copia solo el JAR a `/app/app.jar` con `chown app:app`, `USER app`, `EXPOSE 8080`, `ENTRYPOINT ["java","-jar","/app/app.jar"]`. Añadido `.dockerignore` para `.git`, `.github`, IDE, `target/`, artefactos de build, `.mvn/wrapper/maven-wrapper.jar`, `.env`/`.env.*` con excepción `!.env.example`, `.DS_Store` y `Thumbs.db`. No se añadió Actuator; no se modificó el modo de `mvnw` en Git (T-18 sigue pendiente y separada).
- **Archivos afectados:** `Dockerfile`, `.dockerignore` (nuevos).
- **Tests ejecutados:** `docker build -t ferreclick-backend:dev .` (exitoso). Inspección de la imagen final: `docker image inspect` confirmó `User=app`, entrypoint JAR y puerto 8080; `docker run --rm --entrypoint sh ...` confirmó `uid=999(app)`, `/app` con solo `app.jar`, ausencia de `/workspace`, `/app/src`, `/app/.env` y ninguna coincidencia de `*.java`, `pom.xml`, `mvnw` o `src/` en el filesystem final.
- **Resultados:** criterios de aceptación de T-14 cumplidos: build exitoso e imagen final sin fuentes ni secretos. No se ejecutó `docker run` completo de la app porque requiere MySQL/variables externas; no se ejecutó `./mvnw clean verify` porque no hubo cambios en código Java.
- **Pendientes/bloqueos:** commit `9208454`, fusión en `main` completada; queda pendiente el push, que requiere autorización. T-18 aprobada por el usuario pero separada; el Dockerfile no depende de ella. T-15 se ejecutó después.

### T-15 — Docker Compose y variables

- **Estado:** completada, verificada, commiteada y fusionada en `main`; sin push.
- **Rama:** `chore/t15-docker-compose-variables` (creada desde `main` en `7a293af`).
- **Cambios realizados:** creado `docker-compose.yml` con `db` (MySQL 8.0, `mysqladmin ping`, volumen `mysql_data`) y `app` (`build: .`, `depends_on: condition: service_healthy`, `env_file: .env`, `SPRING_PROFILES_ACTIVE=prod`, puerto 8080). Creado `.env.example` con `DB_*` —incluida `DB_ROOT_PASSWORD`, usada solo por la inicialización del contenedor MySQL—, Cloudinary dummy, `EXPIRATION_IN_MINUTES`, `SECRET_KEY` de 43 bytes y `CORS_ALLOWED_ORIGINS=http://localhost:4200`; no incluye rutas `MY_*` según A-08. README actualizado: ya no afirma que faltan Dockerfile/Compose, documenta el arranque con Compose, el perfil `prod`, el healthcheck, el volumen y el carácter dummy de las credenciales de ejemplo.
- **Archivos afectados:** `docker-compose.yml`, `.env.example` (nuevos), `README.md`. Documentación de proceso: `PROJECT_PROGRESS.md`, `PROJECT_PLAN.md` (propuesta T-21).
- **Tests y verificaciones ejecutados:** `docker compose config` con `.env` copiado desde la plantilla; `docker compose down -v && docker compose up --build -d`; espera a `/v3/api-docs` y comprobación de logs; consulta SQL de `role` y `permission`; `POST /api/user/register` con `role=CUSTOMER` (201), `POST /api/auth/login` (200) y `GET /api/user/1` con el JWT (200); `/swagger-ui/index.html` (200); `env -u ... bash ./mvnw -B -ntp clean verify` sin las ocho variables externas.
- **Resultados:** BUILD SUCCESS; 84 tests, 0 fallos, 0 errores, 0 omitidos. Los logs confirman perfil `prod`, la migración de `db_hyt3` a las versiones 1, 2 y 3, `Successfully applied 3 migrations ... now at version v3` y `Started FerreclickBackendApplication`. MySQL devolvió los 2 roles y los 12 permisos sembrados. `db` pasó a `healthy` antes de iniciar `app`. No hay regresiones en caracterización, analítica, seed, CORS ni contexto.
- **Hallazgo:** `/api/contar-lineas` en `prod` y una ruta inexistente cualquiera devuelven `500` con el cuerpo genérico porque `@ExceptionHandler(Exception.class)` captura la excepción de “sin handler”. Es un comportamiento previo, no introducido por T-15. Se documenta como T-21 propuesta en `PROJECT_PLAN.md`; no se corrigió porque A-17 exige aprobación para cambiar contratos de v1.
- **Commit y fusión:** `2f8b657` — `feat(docker): add Compose stack with MySQL for T-15`. Fusión en `main` autorizada y ejecutada con `--ff-only`. No se hizo push.
- **Pendientes/bloqueos:** queda pendiente el push, que requiere autorización. Las credenciales de Cloudinary siguen siendo dummy, por lo que no se probaron subidas reales. En ese momento T-18 continuaba aprobada y pendiente; se ejecutó después. D10 sigue pendiente; T-19, T-20 y T-21 son propuestas no aprobadas.

### T-18 — Permiso de ejecución de `mvnw`

- **Estado:** completada, verificada y commiteada como `4b4402e`; fusión en `main` autorizada y ejecutada a continuación; sin push.
- **Rama:** `chore/t18-mvnw-executable` (creada desde `main` en `41ac054`).
- **Cambios realizados:** el modo versionado de `mvnw` pasó de `100644` a `100755` en el índice de Git. No se cambió el contenido del script, el working tree ni las dependencias. Los documentos `PROJECT_PLAN.md` y `PROJECT_PROGRESS.md` reflejan la ejecución.
- **Archivos afectados:** `mvnw` (solo metadatos). Documentación de proceso: `PROJECT_PLAN.md`, `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `env -u ... ./mvnw -B -ntp clean verify` con las ocho variables externas eliminadas (84 tests); no se añadieron tests porque la tarea solo cambia metadatos de Git. Verificaciones adicionales: `git ls-files -s mvnw`, `git diff --cached --summary`, `git diff --cached --check`, `git diff --check` y `./mvnw -v`.
- **Resultados:** el índice registra `100755 19529ddf8c6eaa08c5c75ff80652d21ce4b72f8c 0\tmvnw`; el diff en stage contiene solo `mode change 100644 => 100755 mvnw` y no hay errores de whitespace. `./mvnw -v` devolvió Maven 3.9.9 y Java 21 sin `bash` ni `chmod` adicionales; `clean verify` terminó en BUILD SUCCESS con 84 tests, 0 fallos, 0 errores y 0 omitidos. Persisten los avisos ya conocidos de Flyway/H2, `open-in-view` y serialización de `PageImpl`. Criterios de aceptación cumplidos.
- **Commit:** `4b4402e` — `chore: make mvnw executable for T-18` (solo cambio de modo). El usuario autorizó el commit y la fusión en `main`, que se ejecuta a continuación con `--ff-only`; no se hizo push.
- **Pendientes/bloqueos:** queda pendiente solo el push, que requiere autorización. T-16 ya puede usar `./mvnw` directamente. D10 sigue pendiente; T-19, T-20 y T-21 continúan como propuestas no aprobadas.

### T-16 — GitHub Actions CI

- **Estado:** completada; verificada en local y en GitHub mediante el trigger `push` a `main`. El trigger `pull_request` no se ejecutó por decisión del usuario.
- **Rama:** `ci/t16-github-actions-ci` (creada desde `main` en `994b7bf`).
- **Commit, fusión y push:** `5b8d850` — `ci: add GitHub Actions workflow`; fusión en `main` con `--ff-only` y publicación con `git push origin main` (`1131d9f..5b8d850`).
- **Cambios realizados:** añadido `.github/workflows/ci.yml` con `pull_request` y `push` a `main`, `permissions: contents: read` y un job `verify` en `ubuntu-latest`. El job usa `actions/checkout@v4`, `actions/setup-java@v4` con Temurin 17 y caché Maven, ejecuta `./mvnw -B -ntp clean verify` y `docker build -t ferreclick-backend:ci .`. No se publica la imagen ni se añaden secretos, lint, despliegue ni pasos ajenos al plan.
- **Archivos afectados:** `.github/workflows/ci.yml` (nuevo). Documentación de proceso: `PROJECT_PROGRESS.md`. Sin cambios en código Java, `pom.xml`, `Dockerfile`, configuración ni contratos.
- **Tests ejecutados:** `env -u ... ./mvnw -B -ntp clean verify` con las variables externas eliminadas (84 tests) y `docker build -t ferreclick-backend:ci .`. Verificaciones adicionales: `git diff --check` y `git diff --no-index --check /dev/null .github/workflows/ci.yml` sin errores de whitespace, y revisión manual del YAML.
- **Resultados:** `clean verify` terminó en BUILD SUCCESS con 84 tests, 0 fallos, 0 errores y 0 omitidos, sin MySQL, Cloudinary ni variables de entorno. El build de Docker terminó con `Successfully tagged ferreclick-backend:ci` (imagen `905d61d69ecd`); el workflow no publica imágenes. Persisten los avisos ya conocidos de Flyway/H2, `open-in-view` y serialización de `PageImpl`. No hay parser YAML instalado en el entorno (PyYAML y Ruby no disponibles), pero la ejecución real en GitHub validó la sintaxis del workflow: run `46223950545` (evento `push`, head `5b8d850`) terminó en `success`, con `Verify with Maven` y `Build Docker image` en verde.
- **Rama utilizada:** `ci/t16-github-actions-ci`, fusionada en `main`.
- **Pendientes/bloqueos:** no queda commit ni push pendiente para T-16. Limitación: el trigger `pull_request` no fue ejecutado; el usuario eligió verificar solo con push a `main`. Pendiente corregir en T-17 la frase desactualizada del README sobre el modo de `mvnw`. No hay decisiones técnicas nuevas: D10 sigue pendiente y T-19/T-20/T-21 continúan sin aprobación.

### T-22 — Constraint de carrito activo único por usuario

- **Estado:** completada y verificada; commiteada como `d49c650` y fusionada en `main` con `--ff-only`; sin push (no autorizado).
- **Rama:** `fix/t22-carrito-activo-unico` (creada desde `main` en `2091fba`).
- **Cambios realizados:** nueva `V4__single_active_cart_per_user.sql` que cierra los carritos activos duplicados conservando el más antiguo sin borrar `cart_item`, añade la columna generada `active_user_id` y un índice `UNIQUE` sobre ella. `CartServiceImpl.createCart` convierte la violación de integridad en `ActiveCartConflictException`; `processPaymentCart` hace `saveAndFlush` del carrito anterior antes de insertar el nuevo y propaga el conflicto sin envolverlo en `PaymentProcessingException`. `GlobalExceptionHandler` mapea la nueva excepción a `409` con `{status,message,timestamp}`. Se conservan la sobrescritura de cantidad, el pago simulado y el bloqueo de `ADMIN`.
- **Archivos afectados:** `V4__single_active_cart_per_user.sql` y `ActiveCartConflictException.java` (nuevos); `CartServiceImpl.java`, `GlobalExceptionHandler.java`, `README.md`; nuevos tests `ActiveCartConstraintMigrationTest.java` y `CartControllerTest.java`; actualizados `CartServiceImplTest.java` y `GlobalExceptionHandlerTest.java`. Documentación de proceso: `PROJECT_PROGRESS.md`. Sin cambios en la entidad `Cart`: Hibernate `validate` acepta la columna generada sin mapearla.
- **Tests ejecutados:** `env -u ... ./mvnw -B -ntp -Dtest=ActiveCartConstraintMigrationTest,CartServiceImplTest,GlobalExceptionHandlerTest,CartControllerTest test` (22 tests; los 3 de migración fallaron inicialmente) y `env -u ... ./mvnw -B -ntp clean verify` sin las ocho variables externas (91 tests), más validación manual en MySQL 8 con un contenedor temporal aislado.
- **Resultados:** `clean verify` BUILD SUCCESS con 91 tests, 0 fallos, 0 errores y 0 omitidos; los logs confirman `Successfully applied 4 migrations ... now at version v4` y `ddl-auto=validate` sin diferencias. En MySQL 8, `V4` cerró los duplicados conservando el carrito más antiguo y los 2 `cart_item`, creó `active_user_id ... VIRTUAL` con `UNIQUE KEY UQ_cart_active_user`, rechazó un segundo carrito activo con `ERROR 1062` y admitió varios carritos completados (`NULL`). Un arranque `prod` contra una base limpia aplicó V1–V4 y terminó en `Started FerreclickBackendApplication`; el contenedor y el proceso temporales se retiraron. Persisten los avisos ya conocidos de Flyway/H2, `open-in-view` y serialización de `PageImpl`.
- **Hallazgo de implementación:** H2 2.2.224 rechaza la cláusula `STORED` en columnas generadas. Se omitió `STORED`/`VIRTUAL`: H2 acepta la sintaxis y MySQL 8 aplica `VIRTUAL` por defecto, con índice único válido. No requirió nueva decisión.
- **Rama utilizada:** `fix/t22-carrito-activo-unico`; commit `d49c650` fusionado en `main` con `--ff-only`.
- **Pendientes/bloqueos:** ninguno funcional. No se probó contra la BD `db_hyt3` del perfil `dev` ni contra Compose; la validación en MySQL 8 usó un contenedor efímero. T-21 es la siguiente tarea del orden aprobado.

### Registro de aprobaciones del 2026-11-29 (solo documentación)

- **Estado:** decisiones y tareas registradas; sin código ni tests nuevos. Commit `2091fba` en `main`, sin push.
- **Rama:** `docs/approvals-d10-t19-t20-t21` (creada desde `main` en `0628b37`, con `origin/main` sin cambios tras `git fetch`).
- **Cambios realizados:** D10 quedó resuelta como **A-20** en `PROJECT_DECISIONS.md`: migración `V4` con columna generada e índice `UNIQUE`, limpieza conservando el carrito activo más antiguo y marcando los duplicados como `completed=true` sin borrar `cart_item`, y `409` controlado vía `GlobalExceptionHandler` al intentar un segundo carrito activo. T-19, T-20 y T-21 pasaron de propuestas a **aprobadas** en `PROJECT_PLAN.md`. Se añadió **T-22** como ejecución de A-20, con `V4`, `CartServiceImpl`, `GlobalExceptionHandler` y tests. Se registró el orden acordado **T-22 → T-21 → T-19 → T-20**, con `PagedModel` incluido en T-20 y DTO propio en T-19. Se alinearon las verificaciones de T-19/T-20/T-21 con `./mvnw` y se actualizaron criterios, riesgos, dependencias y tablas de `PROJECT_PLAN.md` y `PROJECT_PROGRESS.md`.
- **Archivos afectados:** `PROJECT_DECISIONS.md`, `PROJECT_PLAN.md`, `PROJECT_PROGRESS.md`. Sin cambios en `README.md`, código, `pom.xml`, configuración, migraciones ni contratos.
- **Verificaciones:** `git status --short --branch` y `git rev-parse HEAD origin/main` antes de crear la rama; working tree limpio y ambos en `0628b37`. `git diff --check` al cierre. No se ejecutó `clean verify` porque no hay cambios de código ni de configuración.
- **Pendientes/bloqueos:** commit `2091fba` en `main`, sin push autorizado. T-17 sigue pendiente y fuera de alcance por indicación del usuario. A-02 rige salvo las excepciones autorizadas en A-20 (409) y T-21 (404); A-17 sigue conservando el resto de contratos de v1.

### T-21 — Respuesta 404 para rutas inexistentes

- **Estado:** completada y verificada.
- **Rama:** `fix/t21-rutas-inexistentes-404` (creada desde `main` en `76e0d1c`, con el working tree limpio).
- **Cambios realizados:** `GlobalExceptionHandler` añade un handler específico para `NoResourceFoundException` y `NoHandlerFoundException` que devuelve `404` con `{status,message,timestamp}` y el mensaje fijo `No handler found for the requested path`. No se modificaron los handlers de dominio, los `@PreAuthorize`, CORS ni las respuestas de éxito de v1. README documenta la excepción autorizada y el `404` de `/api/contar-lineas*` en `prod`.
- **Archivos afectados:** `GlobalExceptionHandler.java`; nuevos `NotFoundRouteTest`, `DevNotFoundRouteTest` y `ProdNotFoundRouteTest` bajo `web/controller`; `README.md`. Documentación de proceso: `PROJECT_PROGRESS.md`. Sin cambios en `PROJECT_PLAN.md` ni `PROJECT_DECISIONS.md` porque la tarea y su excepción a A-17 ya estaban aprobadas.
- **Tests ejecutados:** `env -u ... ./mvnw -B -ntp -Dtest=NotFoundRouteTest,ProdNotFoundRouteTest test` antes del cambio (4 fallos por `500`, comportamiento heredado confirmado); después, `-Dtest=NotFoundRouteTest,DevNotFoundRouteTest,ProdNotFoundRouteTest,GlobalExceptionHandlerTest test` (15 tests) y `env -u ... ./mvnw -B -ntp clean verify` sin las ocho variables externas (96 tests). Los tests MVC usan perfiles `test`, `dev` y `prod`; en `prod` se define un valor dummy de `CORS_ALLOWED_ORIGINS`.
- **Resultados:** `clean verify` BUILD SUCCESS con 96 tests, 0 fallos, 0 errores y 0 omitidos. Los cinco tests nuevos cubren ruta inexistente en los tres perfiles, `/api/contar-lineas` en `prod` y la conservación del `404` de una excepción de dominio a través del advice. No hay regresiones en caracterización, analítica, seed, CORS ni contexto. Persisten los avisos ya conocidos de Flyway/H2, `open-in-view` y serialización de `PageImpl`.
- **Hallazgo de implementación:** en Spring Boot 3.3.5 una ruta sin handler es atendida por el resource handler de `/**` y lanza `NoResourceFoundException`, que el `@ExceptionHandler(Exception.class)` convertía en `500`. El nuevo handler cubre también `NoHandlerFoundException` para la configuración alternativa sin recursos estáticos; no requirió cambiar propiedades MVC ni añadir dependencias. No genera tarea nueva.
- **Rama utilizada:** `fix/t21-rutas-inexistentes-404`.
- **Pendientes/bloqueos:** ninguno funcional. No se hizo push. La siguiente tarea aprobada es T-19.

### T-19 — Serialización estable de páginas

- **Estado:** completada y verificada; commiteada como `f89bbd5` y fusionada en `main` con `--ff-only`; sin push (no autorizado).
- **Rama:** `refactor/t19-paginacion-estable` (creada desde `main` en `2fe0e6a`, con el working tree limpio y `origin/main` sin cambios tras `git fetch`).
- **Cambios realizados:** nuevo DTO genérico `DTOs/api/page/PageResponse` con `@JsonPropertyOrder` que reproduce el orden de propiedades del JSON heredado; los dos endpoints paginados de `ProductController` devuelven ese DTO en lugar de `Page<ProductResponse>`. Se conservan `content`, `pageable` —incluido `"INSTANCE"` en páginas no paginadas—, `sort` y el resto de claves, además de los `@PreAuthorize` y los parámetros `page`/`size`. `Pageable` y `Sort` se mantienen como tipos para no alterar la forma de sus objetos anidados. README alineado: ya no describe serialización directa de `PageImpl`.
- **Archivos afectados:** `PageResponse.java` (nuevo), `ProductController.java`, `ProductControllerTest.java` y `README.md`. Documentación de proceso: `PROJECT_PLAN.md` y `PROJECT_PROGRESS.md`. Sin cambios en servicios, repositorios, migraciones ni decisiones.
- **Tests ejecutados:** primero un volcado temporal para capturar el cuerpo real de los tres escenarios, convertido después en tres aserciones de cuerpo completo; `./mvnw -B -ntp -Dtest=ProductControllerTest test` (7 tests) y `env -u ... ./mvnw -B -ntp clean verify` sin las ocho variables externas (99 tests). Se usa `getContentAsString(StandardCharsets.UTF_8)` porque `MockHttpServletResponse` decodifica por defecto como ISO-8859-1.
- **Resultados:** BUILD SUCCESS en ambos; 99 tests, 0 fallos, 0 errores y 0 omitidos. El JSON de `GET /api/products` y `GET /api/products/category/{id}` coincide byte a byte con el capturado antes del cambio, incluido el caso no paginado. `grep` del log de `clean verify` devuelve 0 coincidencias de `WarningLoggingModifier`/`Serializing PageImpl`, frente al aviso presente antes del cambio. `git diff --check` sin errores. Persisten los avisos ya conocidos de Flyway/H2 y `open-in-view`.
- **Rama utilizada:** `refactor/t19-paginacion-estable`; commit `f89bbd5` fusionado en `main` con `--ff-only`.
- **Pendientes/bloqueos:** ninguno funcional. La siguiente tarea aprobada es T-20 (V2), que sí usará `PagedModel`; T-17 permanece diferida por indicación del usuario.

### Acuerdo de verificación de T-20 y T-23 (solo documentación)

- **Estado:** acuerdos registrados; sin código ni tests nuevos.
- **Rama:** `docs/t20-verificacion-y-t23-ci` (creada desde `main` en `dc4a155`, con `origin/main` sin cambios tras `git fetch`).
- **Cambios realizados:** T-20 incorpora una validación complementaria con MySQL 8 mediante Docker Compose, además del `clean verify` hermético que continúa siendo la puerta automática. Se aprueba T-23 para llevar MySQL efímero a CI en un job separado, sin modificar el job `verify` existente; el alcance detallado está en `PROJECT_PLAN.md`. No se crea ninguna decisión A-XX porque no cambian lógica de negocio, seguridad, datos ni contratos.
- **Archivos afectados:** `PROJECT_PLAN.md`, `PROJECT_PROGRESS.md`. Sin cambios en `README.md`, `AGENTS.md`, `PROJECT_DECISIONS.md`, código, configuración, CI ni migraciones.
- **Tests ejecutados:** ninguno. La sesión es exclusivamente documental; no se generaron artefactos ni se descargaron dependencias.
- **Verificaciones:** `git status --short --branch`, `git rev-parse HEAD origin/main` y `git fetch origin --prune` antes de crear la rama; working tree limpio y sin novedades en remoto. `git diff --check` al cierre.
- **Resultado en su momento:** T-20 quedó con verificación en dos niveles; T-23 quedó aprobada, pendiente de ejecución y sin contabilizarse en las 17 tareas originales. Su estado posterior consta en el registro de T-23.
- **Commit y fusión:** `036ac14` — `docs: record T-20 MySQL verification and approve T-23`, fusionado en `main` con `--ff-only`; sin push.
- **Pendientes/bloqueos:** se requiere autorización para ejecutar T-20; T-17 permanece diferida por indicación del usuario. El trigger `pull_request` de CI sigue sin probarse y su validación quedó diferida a T-23 con autorización explícita. Sin push autorizado.

### T-20 — Estandarización de contratos en V2

- **Estado:** completada y verificada; cometida como `d48749d` en `feature/t20-api-v2` y fusionada en `main` con `--ff-only`; sin push.
- **Rama:** `feature/t20-api-v2` (creada desde `main` en `4fde1cc`, con `origin/main` en `0628b37` y sin novedades tras `git fetch`).
- **Cambios realizados:** 23 rutas de negocio duplicadas bajo `/api/v2` en seis controladores (`auth`, `user`, `products`, `product-categories`, `cart`, `analytics`) con envelope `{"data": ...}`, identificador `id`, paginación `PagedModel` (`content`/`page`) y los códigos acordados en A-21: `201 + cuerpo + Location` para altas, `200 + cuerpo` para lecturas y actualizaciones y `204` sin cuerpo para `logout` y `pay`. `POST /api/v2/cart/add-product` devuelve `201` con cuerpo y `Location: /api/v2/cart/{userId}`. Los errores siguen usando `{status,message,timestamp}`. Se añadió `findUserIdByUsername` a `IUserService`/`UserServiceImpl` para el `Location` de registro; `OpenApiConfig` pasa a versión `v1+v2` y `README.md` documenta ambas superficies. No se tocó ningún controlador ni DTO de v1.
- **Hallazgos resueltos durante la verificación:** el primer `clean verify` falló en tres tests de caracterización de v1 porque el orden de las propiedades de `Sort` (`sorted`/`unsorted`) variaba según el orden de carga de clases de la JVM. Se añadió `StableSortSerializer` como `@JsonComponent` para fijar `empty`, `sorted` y `unsorted` sin cambiar claves ni valores. La validación real reveló además que el matcher de `WebSecurity` para `GET /api/user/{userId}` no cubría `/api/v2/user/{userId}`, dejando la ruta V2 pública; se extendió el matcher sin modificar v1 y se cubrió con `UserReadAuthorizationTest`.
- **Archivos afectados:** seis controladores nuevos en `web/controller/v2/`, DTOs en `DTOs/api/v2/`, `StableSortSerializer.java`, `WebSecurity.java`, `IUserService.java`, `UserServiceImpl.java`, `OpenApiConfig.java`, `README.md`, `PROJECT_DECISIONS.md`; nuevos `ApiV2ContractTest`, `ApiV2AuthorizationParityTest` y `UserReadAuthorizationTest`, y ajustes en `OpenApiAvailabilityTest` y `UserServiceImplTest`. Documentación de proceso: `PROJECT_PLAN.md` y `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `./mvnw -B -ntp -Dtest=ApiV2ContractTest,ApiV2AuthorizationParityTest test` (24 tests), `./mvnw -B -ntp -Dtest=OpenApiAvailabilityTest,UserServiceImplTest test`, `./mvnw -B -ntp -Dtest=UserReadAuthorizationTest test` (4 tests) y `./mvnw -B -ntp clean verify` sin MySQL externo ni secretos (129 tests).
- **Resultados herméticos:** BUILD SUCCESS; 129 tests, 0 fallos, 0 errores y 0 omitidos. El JSON paginado de v1 conserva el orden byte a byte con `{"empty":true,"sorted":false,"unsorted":true}`. Los tests de contrato congelan las 23 rutas V2, la paridad de `@PreAuthorize` con v1 y la autoridad `user:read` en la lectura de usuarios de ambas versiones.
- **Validación real complementaria:** `docker compose down -v && docker compose up --build -d` desde volumen vacío; los logs confirman perfil `prod`, MySQL 8.0 y `Successfully applied 4 migrations ... now at version v4`. Con JWT real se verificó: registro V2 `201` con `Location: /api/v2/user/1`, login `200`, lectura de usuario sin token `401` en v1 y V2 y con token `200` en ambas, listado v1 con `id` y paginación estable frente a V2 con `data.content`/`data.page` y `id` sin `producId` ni `_links`, `add-product` v1 `200` con `product.producId` frente a V2 `201` con `data.product.id` y `Location`, carritos v1/V2 `200` con sus respectivos identificadores, `pay` V2 `204` sin cuerpo, `logout` V2 `204` y v1 `200`, error V2 `404` con `{status,message,timestamp}` y `/v3/api-docs` con `v1+v2`. El stack se retiró con `docker compose down -v`.
- **Rama y commit:** `feature/t20-api-v2`; creada desde `4fde1cc`, con `origin/main` en `0628b37`. Commit `d48749d` — `feat(api): add standardized /api/v2 contract`; el usuario autorizó el commit y la fusión en `main`. No se hizo push.
- **Pendientes/bloqueos en su momento:** ninguno funcional. La fusión en `main` quedó ejecutada; el push sigue sin autorización. T-23 y T-24 quedaron aprobadas como siguientes tareas, sin orden fijo entre ellas. T-17 permanece diferida por indicación del usuario. El estado posterior de T-23 consta en su propio registro.

### T-23 — Integración de MySQL en CI

- **Estado:** completada, verificada localmente y verificada en GitHub; commiteada, fusionada en `main` y pusheada con autorización explícita.
- **Rama:** `ci/t23-mysql-integration` (creada desde `main` en `29d54f8`, con working tree limpio). Commit `7101bcb` — `ci: add MySQL 8 integration job`, fusionado en `main` con `--ff-only` y publicado como `0628b37..7101bcb`.
- **Cambios realizados:** `pom.xml` define `integration.excludedGroups=integration` y configura Surefire para excluir por tag en la puerta hermética. `application-integration.properties` añade un perfil MySQL con defaults dummy y `ddl-auto=validate`. `CiMySqlSmokeTest` comprueba `V1`–`V4`, el seed esencial, registro/login con JWT y rutas representativas de v1 y V2. `.github/workflows/ci.yml` conserva el job `verify` intacto y añade `mysql-integration` con `mysql:8.0`, healthcheck, credenciales dummy y el mismo trigger en `push` y `pull_request`. `README.md` documenta ambos jobs y cómo reproducir el de integración. No se modificaron contratos, lógica de negocio, migraciones, CORS ni `@PreAuthorize`.
- **Archivos afectados:** `.github/workflows/ci.yml`, `pom.xml`, `src/test/resources/application-integration.properties` (nuevo), `src/test/java/com/victordev/ferreclickbackend/integration/CiMySqlSmokeTest.java` (nuevo), `README.md`. Documentación de proceso: `PROJECT_PLAN.md`, `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `./mvnw -B -ntp clean verify` sin MySQL ni variables de entorno (129 tests); `DB_HOST=127.0.0.1 DB_PORT=3306 DB_NAME=ferreclick_ci DB_USER=root DB_PASSWORD=root CLOUDINARY_CLOUD_NAME=ci-cloud CLOUDINARY_API_KEY=ci-api-key CLOUDINARY_API_SECRET=ci-api-secret CLOUDINARY_FOLDER=ci-folder EXPIRATION_IN_MINUTES=60 SECRET_KEY=ci-secret-key-with-at-least-32-bytes CORS_ALLOWED_ORIGINS=http://localhost:4200 ./mvnw -B -ntp -Dgroups=integration -Dintegration.excludedGroups= test` contra un contenedor `mysql:8.0` efímero (2 tests). El contenedor se retiró con `docker rm -f t23-mysql`.
- **Resultados:** BUILD SUCCESS en ambas capas locales. El `clean verify` sigue con 129 tests, 0 fallos, 0 errores y 0 omitidos, sin el test etiquetado como `integration`. MySQL 8 respondió al healthcheck tras 16 s; el smoke test aplicó las cuatro migraciones y comprobó 2 roles, 12 permisos y 17 asignaciones, con los 5 permisos de `CUSTOMER` y `analytics:read` en `ADMIN`. Con un JWT real respondieron `GET /api/user/{userId}`, `POST /api/cart/add-product`, `GET /api/v2/user/{userId}`, `POST /api/v2/cart/add-product`, `GET /api/v2/cart/{userId}` y `GET /api/v2/products`. No se usó Cloudinary real ni publicaron imágenes. `git diff --check` sin errores. En GitHub, el run `46331528992` del 2026-11-29 terminó `success` con los jobs `Build and verify` y `MySQL 8 integration` en verde (https://github.com/VictorJoss/ferreclick-backend/actions/runs/46331528992).
- **Pendientes/bloqueos:** el trigger `pull_request` sigue sin validarse en GitHub porque no se abrió un PR de prueba; el evento `push` quedó verificado con ambos jobs en verde. No hay Decisiones nuevas ni cambios de estado funcional. La siguiente tarea aprobada, T-24, se ejecutó después y tiene su propio registro.

### T-24 — Corrección de `producId` a `productId` en v1

- **Estado:** completada, verificada, cometida como `96e6f0f`, fusionada en `main` con `--ff-only` y publicada en `origin/main` (`f653cb6..96e6f0f`).
- **Rama:** `feature/t24-productid-v1` (creada desde `main` en `f653cb6`, con `main` y `origin/main` alineados y árbol limpio).
- **Decisión aplicable:** A-22, excepción explícita a A-17: `productId` con ruptura seca y sin alias temporal; depende de T-20, ya completada.
- **Cambios realizados:** `Product.java` serializa el identificador como `productId` en lugar de `producId`; actualizados el javadoc de `CartProductResponse`, la descripción de v1 en `OpenApiConfig` y el README. V2 mantiene `id` y no incorpora `productId`. No se tocaron códigos de estado, `@PreAuthorize`, cuerpo de errores, paginación de T-19, lógica de negocio ni esquema; no hay migración nueva y Flyway sigue en `V4`.
- **Archivos afectados:** `Product.java`, `CartProductResponse.java`, `OpenApiConfig.java`, `README.md`; tests `ProductJsonContractTest`, `CartControllerTest` (dos nuevos tests para los endpoints de carrito de v1), `ApiV2ContractTest` y `CiMySqlSmokeTest`. Documentación de proceso: `PROJECT_PLAN.md` y `PROJECT_PROGRESS.md`.
- **Tests ejecutados:** `./mvnw -B -ntp -Dtest=ProductJsonContractTest,CartControllerTest,ApiV2ContractTest test` (27 tests), `./mvnw -B -ntp clean verify` sin MySQL ni secretos (131 tests) y `DB_*`/`CLOUDINARY_*`/`CORS_ALLOWED_ORIGINS=... ./mvnw -B -ntp -Dgroups=integration -Dintegration.excludedGroups= test` contra un contenedor efímero `mysql:8.0` (2 tests). El contenedor `t24-mysql` se retiró con `docker rm -f`.
- **Resultados:** BUILD SUCCESS en las tres ejecuciones; 0 fallos, 0 errores y 0 omitidos. Los tests confirman `productId` y ausencia de `producId` en `POST /api/cart/add-product` y `GET /api/cart/{userId}`, ausencia de `productId` en las respuestas V2, conservación del `409` de carrito activo, `404` de rutas inexistentes y paginación estable de v1. En MySQL 8 se aplicaron `V1`–`V4` (`now at version v4`) y las rutas v1/V2 respondieron con JWT real. `git diff --check` sin errores.
- **Pendientes/bloqueos:** sin bloqueos en el repositorio. Riesgo asumido y aprobado en A-22: ruptura del consumidor Angular, que debe migrarse fuera de este repositorio antes del despliegue. Sin decisiones nuevas. El trigger `pull_request` de CI sigue sin probarse.

### T-25 — Soporte de prueba manual con datos demo de desarrollo

- **Estado:** completada y verificada el 2026-11-29 en `feature/t25-manual-testing-seed`; pendiente de commit y fusión.
- **Decisión aplicable:** A-23. No modifica A-07: el registro público sigue rechazando `ADMIN`; la cuenta administrativa se crea sembrando la base de datos en `dev`.
- **Alcance acordado:** crear `scripts/dev-demo-seed.sql`, idempotente, con usuarios `cliente.demo@ferreclick.test` / `Cliente123` (`CUSTOMER`) y `admin.demo@ferreclick.test` / `Admin123` (`ADMIN`), contraseñas BCrypt, 5 categorías, 10 productos con URLs de imagen de ejemplo, enlaces producto↔categoría, un carrito activo por usuario y varios carritos completados con fechas repartidas para analítica. Añadir una sección **“Prueba manual”** en `README.md` con arranque de MySQL, variables de entorno del perfil `dev`, ejecución del script, login v1/V2, Swagger UI y comprobaciones por rol.
- **Restricciones:** sin nuevas migraciones Flyway (`V4` sigue vigente), sin cambios en `test` ni `prod`, sin cambios de contratos, DTOs,`@PreAuthorize` ni lógica de negocio. El alta de productos por API seguirá exigiendo Cloudinary real o un stub; el seed deja productos listos para carrito y analítica.
- **Archivos previstos:** `scripts/dev-demo-seed.sql`, `README.md` y documentación de proceso. No se prevé modificar código Java, `pom.xml`, `application*.properties` ni migraciones.
- **Cambios realizados:** `scripts/dev-demo-seed.sql` (nuevo) siembra de forma idempotente los dos usuarios con contraseñas BCrypt, 5 categorías, 10 productos con URLs de ejemplo, sus relaciones, un carrito activo por usuario y 6 carritos completados del cliente con fechas de junio a noviembre de 2026; `README.md` incorpora la sección **“Prueba manual con datos demo (`dev`)”** con arranque de MySQL, variables del perfil `dev`, aplicación del script, login v1/V2, Swagger UI, matriz de comprobaciones por rol y aviso sobre el `multipart` de `POST /api/products`. No se tocó código Java, `pom.xml`, properties ni migraciones.
- **Verificación ejecutada:** MySQL 8 efímero y app con perfil `dev`; Flyway aplicó `V1`–`V4`; el script se ejecutó dos veces con idénticos totales (2 usuarios, 5 categorías, 10 productos, 2 carritos activos, 6 completados); JWT de `CUSTOMER` y `ADMIN` con las autoridades esperadas; `GET/POST /api/cart` en `200`, `POST /api/products` y `/api/product-categories` y analítica en `403` para `CUSTOMER`, y en `200` para `ADMIN`; carrito v1 con `productId` y v2 con `id`; analítica con meses `[6..11]`. `./mvnw -B -ntp clean verify` pasó con 131 tests y `git diff --check` está limpio.
- **Pendientes/bloqueos:** commit, fusión y push pendientes de autorización explícita. T-17 sigue diferida por indicación del usuario. El trigger `pull_request` de CI sigue sin probarse.

## Historial de actualizaciones

| Fecha | Actualización |
|---|---|
| 2026-11-28 | Creación inicial del seguimiento. Plan aprobado; 17 tareas registradas como pendientes; fase 0 sin iniciar. |
| 2026-11-28 | T-01 completada en la rama `feature/t01-baseline-documentacion` (commit `cc1f32e`). README inicial, `AGENTS.md` versionado y `.gitignore` actualizado con autorización explícita. Fase 0: 1/3. |
| 2026-11-28 | T-01 fusionada en `main` con autorización del usuario. T-02 completada en `feature/t02-test-hermetico` y fusionada en `main` como `1974d38`: perfil `test` con H2, test hermético y verificación `clean test`/`clean verify` sin secretos. Fase 0: 2/3. Propuesta T-18 registrada. Los cuatro documentos `PROJECT_*.md` dejan de estar ignorados y se versionan por separado en `94bdd1d`. |
| 2026-11-28 | Documentación de seguimiento actualizada para reflejar que los `PROJECT_*.md` están versionados y que el riesgo de continuidad por `.gitignore` quedó resuelto. |
| 2026-11-28 | T-03 completada en `test/t03-caracterizacion`: 30 tests de caracterización + `clean verify` con 31 tests en verde y sin secretos. Commits `6f5c735` y `e2a59d2`, fusionados en `main`. Fase 0: 3/3. Propuesta T-19 por el aviso de serialización de `PageImpl`. |
| 2026-11-28 | T-04 completada en `feature/t04-flyway-baseline` (`3a12dee`): Flyway con baseline de esquema, `validate` en prod/test y `FlywayBaselineTest`. `clean verify` con 32 tests en verde y sin secretos. Fusionada en `main` con `--ff-only`. Fase 1: 1/3. Queda registrada la limitación de no haber probado contra MySQL real. |
| 2026-11-28 | D3 resuelta por el usuario: `CUSTOMER` recibe 5 permisos y `ADMIN` 11. Registrada como A-06 en `PROJECT_DECISIONS.md`; `PROJECT_PLAN.md` y `PROJECT_PROGRESS.md` actualizados. Sin cambios de código. |
| 2026-11-28 | D8 resuelta por el usuario: conservar el bloqueo de `ADMIN` en el registro público. Registrada como A-07; T-05 queda desbloqueada y T-11 mantiene la política heredada. Sin cambios de código. |
| 2026-11-28 | T-05 completada en `feature/t05-seed-roles-permisos`: `V2` siembra roles/permisos de forma idempotente y `SeedEssentialDataTest` cubre registro y authorities. `clean verify` con 37 tests en verde y sin secretos. Commits `9acf637` (implementación) y de documentación; fusionada en `main` con `--ff-only`, sin push. Fase 1: 2/3. |
| 2026-11-28 | T-06 completada en `test/t06-integracion-bd-analitica`: `AnalyticsRepositoryTest` congela las tres consultas JPQL y `RelationshipCascadeTest` cubre los cascades actuales. `clean verify` con 43 tests en verde y sin secretos. Commits `ee62a35` (implementación) y de documentación; fusionada en `main` con `--ff-only`, sin push. Fase 1: 3/3; fase 2 queda como siguiente. |
| 2026-11-28 | D7 resuelta por el usuario como A-08: `/api/contar-lineas*` queda limitado a `dev`/`metrics`; el cliente web se ajustará después fuera de este repositorio. Sin cambios de código en este registro. |
| 2026-11-28 | T-07 completada en `feature/t07-prod-arrancable` (`ce519bd`): driver JDBC estándar, `CLOUDINARY_FOLDER` en `prod`, `.env` ignorado y `FileController` condicionado por perfil. `clean verify` con 45 tests en verde y sin secretos. Commits de implementación y documentación; fusionada en `main` con `--ff-only`, sin push. Fase 2: 1/6. |
| 2026-11-28 | T-08 completada en `fix/t08-jwt-filter-errors` (`9c39cd4`): `AuthenticationException` responde 401 JSON fuera del advice y se mantiene el comportamiento anterior para `JwtException` y token ausente. `clean verify` con 49 tests en verde y sin secretos. Commiteada y fusionada en `main` con `--ff-only`, sin push. Fase 2: 2/6. |
| 2026-11-28 | D9 resuelta por el usuario como A-09: logout sin revocación, sin token store; T-09 quedó desbloqueada. Solo documentación, sin cambios de código. |
| 2026-11-28 | T-09 completada en `fix/t09-logout-real-behavior` (`5964054`): logout sin `HttpSecurity`, limpieza del contexto local y test de reutilización del JWT. `clean verify` con 51 tests en verde y sin secretos. Commiteada y fusionada en `main` con `--ff-only`, sin push. Fase 2: 3/6. |
| 2026-11-28 | D4 y D5 resueltas como A-10 y A-11: analítica solo para `ADMIN` con `analytics:read` en `V3`, y métricas basadas en carritos completados con ingresos por mes/año y categorías por unidades. Solo documentación de proceso en `docs/d4-d5-analytics-decisions`, sin cambios de código; commiteada y fusionada en `main` con `--ff-only`, sin push. T-10 queda desbloqueada. |
| 2026-11-28 | T-10 completada en `feature/t10-consistencia-analitica`: `analytics:read` restringe la analítica a `ADMIN`, `V3` siembra el permiso y las métricas usan carritos completados con `year` aditivo. `clean verify` con 61 tests en verde y sin secretos. Commit `27bffa7`, fusionada en `main` con `--ff-only`, sin push. Fase 2: 4/6. |
| 2026-11-28 | D1 y D2 resueltas por el usuario como A-12 y A-13: conservar la sobrescritura de cantidad y mantener el pago simulado. T-11 queda desbloqueada sin cambios de reglas de negocio. Solo documentación, sin código. |
| 2026-11-28 | D10 creada para el constraint de carrito activo único; se acuerda dejarla fuera de T-11 y evaluarla en una tarea futura. Sigue pendiente; sin cambios de esquema ni código. |
| 2026-11-28 | T-11 completada en `refactor/t11-reglas-carrito`: `isLegalUser` renombrado a `isDifferentUser` y comprobación de propiedad centralizada en `CartServiceImpl`. `clean verify` con 61 tests en verde y sin secretos. Commits `29855d4` y `72fe6b1`, fusionados en `main` con `--ff-only`, sin push; fase 2 queda 5/6. |
| 2026-11-28 | D11, D12 y D13 aprobadas por el usuario como A-14, A-15 y A-16: limpieza de `Image` en borrado y reemplazo, borrado remoto dentro de la transacción con rollback y `500`, y parser con transformaciones/versión/firma con fallo explícito. Solo documentación; T-12 queda desbloqueada sin iniciar. Commit `8d63145`, fusionado en `main` con `--ff-only`, sin push. |
| 2026-11-28 | T-12 completada en `fix/t12-ciclo-vida-imagenes` (`1132f99`): limpieza de filas `Image` por URL exacta, borrado remoto antes de tocar BD y parser de `publicId` con versión, transformación, firma y fallo explícito. `clean verify` con 77 tests en verde y sin secretos. Fusión en `main` autorizada, sin push; fase 2 completada. |
| 2026-11-28 | D6 resuelta por el usuario como A-17: conservar contratos v1 y estandarizar en V2 como tarea separada (T-20 propuesta). Se registran A-18 (CORS parametrizado por entorno) y A-19 (Swagger público por ahora). Solo documentación en `docs/t13-decisiones`; T-13 queda desbloqueada, sin código ni commit. |
| 2026-11-28 | A-18 se revisa antes de ejecutar T-13: se descarta el default global `*` por fail-open; `dev`/`test` usan `http://localhost:4200` y `prod` exige `CORS_ALLOWED_ORIGINS` sin comodín. Se actualizan `PROJECT_DECISIONS.md`, `PROJECT_PLAN.md`, `PROJECT_PROGRESS.md` y `PROJECT_AUDIT.md`; sin código ni commit. |
| 2026-11-28 | T-13 completada en `feature/t13-api-openapi-cors` (`f421595`) y documentada en `399277c`: springdoc con esquema Bearer, Swagger público, CORS parametrizado y fail-closed en `prod`, y contratos v1 documentados sin cambios. `clean verify` con 84 tests en verde y sin secretos. Fusionada en `main` con `--ff-only`, sin push; fase 3 completada. |
| 2026-11-28 | T-14 implementada y verificada en `chore/t14-dockerfile-multistage`: `Dockerfile` multi-stage (Maven 3.9.9/JDK 17, runtime JRE 17, usuario no root, solo JAR) y `.dockerignore`. `docker build -t ferreclick-backend:dev .` exitoso; inspección confirma imagen final sin fuentes ni secretos. Sin Actuator y sin cambio de modo de `mvnw` en Git. Commiteada como `9208454` y fusionada en `main` con `--ff-only`; sin push. Fase 4: 1/2. |
| 2026-11-28 | T-18 aprobada por el usuario para ejecución separada (sin tocar código en esta sesión). Se actualizan `PROJECT_PLAN.md` y `PROJECT_PROGRESS.md` para reflejar aprobación pendiente de ejecución; T-18 debe resolverse antes de T-16 y de la verificación final de T-17. No se actualiza `PROJECT_AUDIT.md`. |
| 2026-11-28 | T-15 completada en `chore/t15-docker-compose-variables` (`2f8b657`): Compose con MySQL 8 y app en `prod`, `.env.example` y README. `docker compose config` válido; arranque desde volúmenes vacíos con V1–V3, seed, registro `201`, login `200`, lectura con JWT `200` y `clean verify` con 84 tests en verde. Fusionada en `main` con `--ff-only`, sin push; fase 4 completada. |
| 2026-11-28 | Hallazgo de T-15 documentado como propuesta T-21 en `PROJECT_PLAN.md`: las rutas inexistentes responden `500` por el handler genérico. No se corrige sin aprobación porque A-17 conserva los contratos de v1. |
| 2026-11-28 | T-18 completada en `chore/t18-mvnw-executable` (`4b4402e`): modo de `mvnw` cambiado a `100755` en el índice, sin cambios de contenido; `./mvnw -v` y `clean verify` (84 tests) verificados sin `bash` ni `chmod`. Commit y fusión en `main` autorizados por el usuario; sin push; T-16 queda desbloqueada. |
| 2026-11-28 | T-16 completada en `ci/t16-github-actions-ci` (`5b8d850`): workflow con PR/push a `main`, JDK 17, `clean verify` (84 tests) y `docker build` sin publicar imagen. Commit y fusión en `main` con `--ff-only`; push autorizado a `origin/main` (`1131d9f..5b8d850`) que publicó también los commits pendientes anteriores. CI de GitHub: run `46223950545`, evento `push`, `success`; trigger `pull_request` no ejecutado por decisión del usuario. Fase 5 completada; siguiente T-17. |
| 2026-11-29 | El usuario aprueba D10: se aplica el constraint de carrito activo único con `V4`, columna generada e índice único; duplicados se limpian conservando el más antiguo sin borrar items; segundo carrito activo devuelve `409` controlado. Se registra como A-20, sin código. |
| 2026-11-29 | El usuario aprueba T-19 (DTO propio byte a byte en v1), T-20 (V2 con `/api/v2`, envelope `data`, `id`, `PagedModel` y todas las rutas de negocio) y T-21 (`404` para rutas inexistentes). Se crea T-22 para ejecutar A-20 y se acuerda el orden T-22 → T-21 → T-19 → T-20. Solo documentación en `PROJECT_DECISIONS.md`, `PROJECT_PLAN.md` y `PROJECT_PROGRESS.md`; sin commit ni push. |
| 2026-11-29 | T-22 completada en `fix/t22-carrito-activo-unico`: `V4` con columna generada e índice único, limpieza de duplicados sin borrar items y `409` controlado. `clean verify` con 91 tests en verde y validación adicional en MySQL 8 con arranque `prod` sobre base limpia. Commit `d49c650` fusionado en `main` con `--ff-only`; sin push. Siguiente tarea T-21. |
| 2026-11-29 | T-21 completada en `fix/t21-rutas-inexistentes-404`: handler de rutas no registradas en `GlobalExceptionHandler`, tests MVC con perfiles `test`, `dev` y `prod` y README actualizado. `clean verify` con 96 tests en verde y sin secretos; sin push. Siguiente tarea T-19. |
| 2026-11-29 | T-19 completada en `refactor/t19-paginacion-estable`: DTO `PageResponse` para los dos listados paginados, JSON de v1 congelado byte a byte en tres tests y README actualizado. `clean verify` con 99 tests en verde y sin secretos; desaparece el aviso de serialización de `PageImpl`. Commit `f89bbd5` fusionado en `main` con `--ff-only`, sin push. Siguiente tarea T-20. |
| 2026-11-29 | Se acuerda la validación real de T-20 con MySQL 8 mediante Docker Compose, complementaria al `clean verify` hermético, y se aprueba T-23 para integrar MySQL en CI en un job separado tras T-16 y T-20. Solo documentación en `PROJECT_PLAN.md` y `PROJECT_PROGRESS.md`; sin código. Commit `036ac14` fusionado en `main` con `--ff-only`; sin push. |
| 2026-11-29 | T-20 completada en `feature/t20-api-v2` (`d48749d`): 23 rutas V2 con envelope `data`, `id` y `PagedModel`, contrato v1 intacto, `StableSortSerializer` y paridad de `user:read`. `clean verify` con 129 tests en verde y validación real con MySQL 8 vía Docker Compose (V1–V4, JWT y rutas v1/V2). Commit y fusión en `main` autorizados por el usuario; sin push. Siguiente tarea T-23. |
| 2026-11-29 | El usuario pide una excepción a A-17 para corregir la errata `producId` en v1. Tras confirmar `productId` y ruptura seca, se registra A-22 y T-24 en `PROJECT_DECISIONS.md`, `PROJECT_PLAN.md` y `PROJECT_PROGRESS.md`. Solo documentación de proceso: sin código, sin README y sin commit. |
| 2026-11-29 | T-23 completada en `ci/t23-mysql-integration` (`7101bcb`): job `mysql-integration` con MySQL 8 efímero, perfil `integration`, `CiMySqlSmokeTest` y exclusión por tag del `clean verify` hermético. Verificado con 129 tests herméticos, 2 tests contra MySQL 8 real y run de GitHub `46331528992` `success` con ambos jobs en verde. Commit fusionado en `main` y pusheado a `origin/main`; el trigger `pull_request` sigue sin probarse. |
| 2026-11-29 | T-24 completada en `feature/t24-productid-v1` (desde `f653cb6`): `productId` en las respuestas de carrito de v1 con ruptura seca, V2 intacto con `id`. `clean verify` con 131 tests en verde y 2 tests contra MySQL 8 (Flyway en `V4`). Commit `96e6f0f`, fusión en `main` con `--ff-only` y push a `origin/main` (`f653cb6..96e6f0f`) autorizados; el trigger `pull_request` sigue sin probarse. |
| 2026-11-29 | El usuario aprueba A-23 y su ejecución como T-25: script SQL idempotente solo en `dev` con usuarios `CUSTOMER`/`ADMIN`, categorías, productos, carritos y analítica coherente, más una guía de prueba manual en el README. Sin migraciones nuevas ni cambios de contrato. En esa sesión solo se documentó el acuerdo. |
| 2026-11-29 | T-25 ejecutada en `feature/t25-manual-testing-seed`: `scripts/dev-demo-seed.sql` y sección de prueba manual en `README.md`. Validada con MySQL 8 (seed idempotente, ambos roles, `403` de `CUSTOMER`, `200` de `ADMIN`, analítica con meses `[6..11]`, Flyway en `V4`) y `clean verify` con 131 tests en verde. Sin código ni migraciones nuevas; pendiente de commit, fusión y push. |
