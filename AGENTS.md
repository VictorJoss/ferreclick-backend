# AGENTS.md

## Commands
- Use `./mvnw` (pins Maven 3.9.9); no repo lint/format/typecheck/codegen or CI config.
- Run: `./mvnw spring-boot:run`; test: `./mvnw test`; one test: `./mvnw -Dtest=FerreclickBackendApplicationTests test`.

## Local/test prerequisites
- `application.properties` activates `dev`: MySQL at `jdbc:mysql://localhost:3306/db_hyt3` (root/root).
- App startup with the default `dev` profile needs MySQL plus these env vars from `application-dev.properties` (no defaults): `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`, `CLOUDINARY_FOLDER`, `MY_JAVA_FOLDER_PATH`, `MY_FRONT_FOLDER_PATH`, `EXPIRATION_IN_MINUTES`, `SECRET_KEY`. `SECRET_KEY` must be >= 32 bytes for JJWT HS256. `./mvnw test` uses the hermetic `test` profile and needs neither MySQL nor these variables.
- `prod` additionally needs `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, but does not define `cloudinary.folder`; pass that property externally if using prod.
- Flyway manages the schema from `V1__baseline.sql`: `dev` keeps `ddl-auto=update` during the transition, while `prod` and `test` use `validate`. Existing databases are baselined at version 1; further schema changes require new migrations, not only entity edits.

## Architecture / auth
- Flow: `web/controller` -> `service` interfaces -> `service/impl`; `persistence/{entity,repository}`. DTO package is capitalized `DTOs` (`DTOs/api/...`, `DTOs/security`).
- Auth is stateless JWT via `Authorization: Bearer ...`. `User` implements `UserDetails`; authorities are `ROLE_CUSTOMER`/`ROLE_ADMIN` plus DB-provided `Permission.name` values.
- `WebSecurity` ends with `anyRequest().permitAll()`; enforcement is mostly controller `@PreAuthorize("hasAuthority('...')")`, so preserve those annotations on new endpoints. Roles/permissions are not seeded here; registration rejects `ADMIN` and needs an existing role row. `/api/auth/logout` does not revoke an issued JWT.
- `GlobalExceptionHandler` is the only place domain exceptions map to HTTP status/body; register new exceptions there or they become generic 500s.

## Request shapes
- Product create/update use `@ModelAttribute` with `MultipartFile image` (multipart/form-data), not JSON; product list endpoints use `page`/`size` params.
