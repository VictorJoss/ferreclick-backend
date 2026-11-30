# ferreclick-backend

Backend de e-commerce construido con Spring Boot. Este README describe el estado **actual** del repositorio tras la incorporación de Flyway; las limitaciones listadas al final son conocidas y siguen pendientes de las siguientes tareas del plan.

## Stack

| Elemento | Versión / evidencia |
|---|---|
| Java | 17 (`pom.xml`, `java.version`) |
| Spring Boot | 3.3.5 (`spring-boot-starter-parent`) |
| Maven | Wrapper 3.9.9 (`distributionUrl` en `.mvn/wrapper/maven-wrapper.properties`) |
| Spring Web, Data JPA, Security y Validation | `pom.xml` |
| MySQL | `mysql-connector-j`; perfil `dev` apunta a `jdbc:mysql://localhost:3306/db_hyt3` |
| Cloudinary | `cloudinary-http5` 2.0.0 |
| JWT | JJWT 0.12.6 (`api`, `impl`, `jackson`) |
| Lombok | `pom.xml` |
| Flyway | `flyway-core` y `flyway-mysql`, gestionados por Spring Boot 3.3.5 |
| OpenAPI/Swagger | `springdoc-openapi-starter-webmvc-ui` 2.6.0 |
| Tests | JUnit 5, Spring Boot Test y `spring-security-test` |
| H2 | Base de datos en memoria para el perfil `test` |
| Docker / Compose | `Dockerfile` multi-stage y `docker-compose.yml` con MySQL 8 para desarrollo local |
| DevTools | `runtime`, opcional |

Hay un `Dockerfile` multi-stage y un `docker-compose.yml` para desarrollo local. CI ejecuta una verificación hermética y una integración contra MySQL 8 efímero. El esquema se gestiona con migraciones de Flyway y la API se documenta con OpenAPI/Swagger.

## Comandos

En Linux/macOS usa `./mvnw`; en Windows, `mvnw.cmd`. En este checkout `mvnw` tiene modo `100644`, por lo que también puede invocarse como `bash ./mvnw` hasta corregir el permiso.

```bash
# Arrancar con el perfil activo por defecto (dev)
./mvnw spring-boot:run

# Ejecutar todos los tests
./mvnw test

# Ejecutar únicamente el test de humo existente
./mvnw -Dtest=FerreclickBackendApplicationTests test

# Arrancar explícitamente con el perfil prod
./mvnw -Dspring-boot.run.profiles=prod spring-boot:run
```

`application.properties` fija `spring.profiles.active=dev`.

## Configuración

### Perfil `dev`

La base de datos es local y está fijada en `application-dev.properties`: `jdbc:mysql://localhost:3306/db_hyt3`, usuario `root`, contraseña `root`. Flyway aplica `V1__baseline.sql`, `V2__seed_essential_data.sql`, `V3__seed_analytics_read_permission.sql` y `V4__single_active_cart_per_user.sql` en bases vacías; durante la transición `spring.jpa.hibernate.ddl-auto=update` solo ajusta diferencias. En bases existentes Flyway registra un baseline en la versión 1, no reaplica el esquema y siembra roles y permisos de forma idempotente.

Variables de entorno obligatorias, sin valores por defecto:

| Variable | Uso |
|---|---|
| `CLOUDINARY_CLOUD_NAME` | Cloudinary |
| `CLOUDINARY_API_KEY` | Cloudinary |
| `CLOUDINARY_API_SECRET` | Cloudinary |
| `CLOUDINARY_FOLDER` | Cloudinary |
| `MY_JAVA_FOLDER_PATH` | Ruta absoluta usada por los endpoints de conteo de código |
| `MY_FRONT_FOLDER_PATH` | Ruta absoluta usada por los endpoints de conteo de código |
| `EXPIRATION_IN_MINUTES` | Caducidad del JWT |
| `SECRET_KEY` | Secreto JWT; debe tener al menos 32 bytes para HS256 |

`CORS_ALLOWED_ORIGINS` es opcional en `dev`: admite una lista de orígenes separada por comas y usa `http://localhost:4200` si no se define.

### Perfil `prod`

`application-prod.properties` añade estas variables de base de datos:

| Variable | Uso |
|---|---|
| `DB_HOST` | Host de MySQL |
| `DB_PORT` | Puerto de MySQL |
| `DB_NAME` | Nombre de la base de datos |
| `DB_USER` | Usuario de MySQL |
| `DB_PASSWORD` | Contraseña de MySQL |

También requiere `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`, `CLOUDINARY_FOLDER`, `EXPIRATION_IN_MINUTES`, `SECRET_KEY` y `CORS_ALLOWED_ORIGINS`. `SECRET_KEY` debe tener al menos 32 bytes para HS256.

`CORS_ALLOWED_ORIGINS` es una lista separada por comas, no tiene valor por defecto en `prod` y no admite `*`: si falta o contiene el comodín, la aplicación falla en el arranque (A-18).

`cloudinary.folder` se define en `application-prod.properties` como `${CLOUDINARY_FOLDER}` y el driver JDBC usa la clave estándar `spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver`.

Los endpoints `/api/contar-lineas*` solo se registran en los perfiles `dev` y `metrics` (decisión A-08); por tanto, `MY_JAVA_FOLDER_PATH` y `MY_FRONT_FOLDER_PATH` no son necesarios en `prod`. Si se activa `metrics`, esas dos rutas deben proporcionarse externamente porque no existe `application-metrics.properties`. El cliente web que los consumía debe ajustarse fuera de este repositorio.

El esquema se gestiona con Flyway y Hibernate usa `ddl-auto=validate`, por lo que un desvío entre `V1`, `V2`, `V3`, `V4` o la base existente y las entidades impide el arranque.

Para ejecutar en local, exporta las variables en la shell o configúralas en el IDE. El archivo `.env` está ignorado por Git y no se carga automáticamente con `./mvnw`; en Compose se inyecta mediante `env_file`.

### Docker Compose (desarrollo local)

Copia la plantilla y arranca la pila. La aplicación usa el perfil `prod` y se conecta al servicio `db`; Flyway aplica `V1`, `V2`, `V3` y `V4` en una base vacía:

```bash
cp .env.example .env
docker compose up --build
docker compose down -v
```

`docker compose config` valida la configuración sin arrancar servicios. El servicio `db` usa MySQL 8, healthcheck `mysqladmin ping` y el volumen `mysql_data`; `app` espera a que la base esté sana, recibe las variables desde `.env` y publica el puerto 8080. `DB_ROOT_PASSWORD` solo inicializa MySQL dentro de Compose; la aplicación no lo utiliza.

Los valores de `.env.example` son dummy: permiten registrar usuarios y hacer login, pero las subidas reales a Cloudinary requieren credenciales propias en `.env`. Como `app` arranca en `prod`, `/api/contar-lineas*` no está disponible (A-08), no se montan rutas `MY_*` y `CORS_ALLOWED_ORIGINS` es obligatoria (A-18). Swagger/OpenAPI permanece público en todos los perfiles (A-19).

### Perfil `test`

Los tests usan `src/test/resources/application-test.properties`: H2 en memoria, Flyway aplicando `V1__baseline.sql`, `V2__seed_essential_data.sql`, `V3__seed_analytics_read_permission.sql` y `V4__single_active_cart_per_user.sql`, `ddl-auto=validate`, valores dummy para Cloudinary, rutas y JWT, y `app.cors.allowed-origins=${CORS_ALLOWED_ORIGINS:http://localhost:4200}`. Los tests que arrancan el contexto mockean `ICloudinaryService`, por lo que `./mvnw test` no necesita MySQL ni variables de entorno.

### CI

`.github/workflows/ci.yml` ejecuta dos jobs en `push` y `pull_request` a `main`:

- `verify`: `./mvnw -B -ntp clean verify` con el perfil `test`/H2, sin MySQL ni secretos, más `docker build`. Los tests etiquetados como `integration` quedan excluidos por la propiedad `integration.excludedGroups=integration` de `pom.xml`.
- `mysql-integration`: levanta un servicio efímero de MySQL 8 con credenciales dummy y ejecuta `./mvnw -B -ntp -Dgroups=integration -Dintegration.excludedGroups= test`. `CiMySqlSmokeTest` comprueba que Flyway aplica `V1`–`V4`, que el seed esencial existe y que las rutas representativas de v1 y V2 responden con un JWT real. No usa Cloudinary real ni publica imágenes.

Para reproducir el job de integración en local, arranca MySQL 8 con `MYSQL_ROOT_PASSWORD=root` y `MYSQL_DATABASE=ferreclick_ci`, define las mismas variables dummy del workflow y ejecuta el comando del job.

### Prueba manual con datos demo (`dev`)

`scripts/dev-demo-seed.sql` permite probar el backend con un usuario `CUSTOMER`, otro `ADMIN` y datos de negocio coherentes. Es un script manual, **no una migración Flyway**: Flyway sigue aplicando `V1`–`V4` y el seed no se ejecuta en `test` ni en `prod`. El registro público continúa rechazando `ADMIN` (A-07); la cuenta administrativa solo existe al sembrar la base de datos en desarrollo.

1. Arranca MySQL 8 en local:

   ```bash
   docker run -d --name ferreclick-manual \
     -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=db_hyt3 \
     -p 3306:3306 mysql:8.0
   ```

   Espera a que acepte conexiones:

   ```bash
   docker exec ferreclick-manual mysqladmin ping -h 127.0.0.1 -uroot -proot --silent
   ```

2. Exporta las variables del perfil `dev` y arranca la aplicación (usa `./mvnw`, no Compose, porque Compose ejecuta `prod`):

   ```bash
   export CLOUDINARY_CLOUD_NAME=dev-cloud
   export CLOUDINARY_API_KEY=dev-key
   export CLOUDINARY_API_SECRET=dev-secret
   export CLOUDINARY_FOLDER=dev-folder
   export MY_JAVA_FOLDER_PATH=/tmp/ferreclick/java
   export MY_FRONT_FOLDER_PATH=/tmp/ferreclick/front
   export EXPIRATION_IN_MINUTES=60
   export SECRET_KEY=manual-test-secret-key-with-at-least-32-bytes
   export CORS_ALLOWED_ORIGINS=http://localhost:4200
   mkdir -p "$MY_JAVA_FOLDER_PATH" "$MY_FRONT_FOLDER_PATH"

   ./mvnw spring-boot:run
   ```

   Espera a ver `Started FerreclickBackendApplication`; en ese momento Flyway ya creó el esquema y sembró roles y permisos.

3. Aplica el seed:

   ```bash
   mysql -h127.0.0.1 -uroot -proot db_hyt3 < scripts/dev-demo-seed.sql
   ```

   El script es idempotente y puede repetirse: inserta por claves naturales y no duplica filas.

4. Consulta los identificadores generados:

   ```bash
   mysql -h127.0.0.1 -uroot -proot db_hyt3 -e \
     "SELECT u.id, u.email, r.name AS role FROM user u JOIN role r ON r.id = u.role_id WHERE u.email LIKE '%.demo@ferreclick.test'; SELECT id, name, price FROM product;"
   ```

5. Inicia sesión con cada cuenta y copia el valor `jwt` de la respuesta:

   ```bash
   curl -s localhost:8080/api/auth/login \
     -H 'Content-Type: application/json' \
     -d '{"email":"cliente.demo@ferreclick.test","password":"Cliente123"}'

   curl -s localhost:8080/api/auth/login \
     -H 'Content-Type: application/json' \
     -d '{"email":"admin.demo@ferreclick.test","password":"Admin123"}'
   ```

   | Rol | Email | Contraseña |
   |---|---|---|
   | `CUSTOMER` | `cliente.demo@ferreclick.test` | `Cliente123` |
   | `ADMIN` | `admin.demo@ferreclick.test` | `Admin123` |

6. Prueba desde `/swagger-ui/index.html` pulsando **Authorize** y enviando `Bearer <jwt>`, o con `curl` y la cabecera `Authorization: Bearer <jwt>`.

   | Rol | Debe devolver `200` | Debe devolver `403` |
   |---|---|---|
   | `CUSTOMER` | `GET /api/products`, `POST /api/cart/add-product`, `GET /api/cart/{customerId}`, `POST /api/cart/pay/{customerId}` | `POST /api/products`, `POST /api/product-categories`, `GET /api/analytics/monthly-revenue` |
   | `ADMIN` | Los anteriores más `GET /api/analytics/top-products`, `GET /api/analytics/category-distribution` y las rutas de productos/categorías | — |

   `POST /api/products` usa `multipart/form-data`. Si se envía sin los campos obligatorios, la validación responde `400` antes de la autorización; para comprobar el `403` de `CUSTOMER`, envía un cuerpo multipart válido.

   Ejemplo de carrito v1 (sustituye los IDs por los de tu base):

   ```bash
   curl -s localhost:8080/api/cart/add-product \
     -H 'Authorization: Bearer <jwt>' -H 'Content-Type: application/json' \
     -d '{"userId":1,"productId":1,"quantity":3}'
   ```

   La respuesta usa `productId`, no `producId` (A-22/T-24). En V2 usa `/api/v2/auth/login`, `/api/v2/cart/...` y el envelope `{ "data": ... }` con identificador `id`.

7. Los seis carritos completados del cliente tienen fechas de junio a noviembre de 2026, por lo que `GET /api/analytics/monthly-revenue` con el JWT de `ADMIN` muestra varios meses con ingresos, productos y categorías.

8. Al terminar:

   ```bash
   docker rm -f ferreclick-manual
   ```

El alta de productos desde la API con `ADMIN` sigue exigiendo credenciales reales de Cloudinary o un stub; los productos sembrados ya son suficientes para carrito, catálogo y analítica.

## Arquitectura

El flujo es `web/controller` → interfaces de servicio → `service/impl` → repositorios JPA, con DTOs en el paquete `DTOs` (mayúscula) y utilidades de conversión en `utils/DtoConverter`.

- La autenticación es JWT stateless mediante `Authorization: Bearer <token>`.
- `User` implementa `UserDetails`; las autoridades son `ROLE_CUSTOMER`/`ROLE_ADMIN` más los nombres de `Permission` leídos de base de datos.
- `WebSecurity` termina en `anyRequest().permitAll()`; la restricción efectiva está en las anotaciones `@PreAuthorize` de los controladores.
- `GlobalExceptionHandler` es el único lugar donde las excepciones de dominio se traducen a respuestas HTTP.
- CORS se configura globalmente desde `app.cors.allowed-origins`, sin `@CrossOrigin` fijo en controladores.

## Documentación de API y CORS

`/swagger-ui/index.html` y `/v3/api-docs` están disponibles sin autenticación en todos los perfiles (A-19). La UI define el esquema `bearerAuth` para enviar `Authorization: Bearer <JWT>` en los endpoints protegidos.

La documentación distingue dos superficies en el mismo esquema OpenAPI (`v1+v2`). El contrato v1 (`/api/...`) se describe tal como existe: códigos y formatos de éxito no uniformes y errores `{status, message, timestamp}`; no se aplica un envelope global (A-17). El identificador de producto en las respuestas de carrito de v1 es `productId` (A-22), mientras que V2 usa `id`. Los dos listados paginados usan el DTO propio `PageResponse`, que reproduce byte a byte el JSON que antes generaba `PageImpl`, sin depender de su estructura interna. El contrato V2 (`/api/v2/...`) se describe aparte con envelope `{ "data": ... }`, `PagedModel`, identificador `id` y códigos uniformes (T-20).

CORS usa `CORS_ALLOWED_ORIGINS` como lista separada por comas (A-18): `dev` y `test` usan `http://localhost:4200` por defecto, mientras `prod` exige la variable y rechaza `*`. Se mantienen los métodos `HEAD`, `GET`, `PUT`, `POST`, `DELETE` y `PATCH`; se declaran `Authorization` y `Content-Type` como headers permitidos, se expone `Location` y `allowCredentials` sigue en `false`.

## Endpoints existentes

| Grupo | Rutas |
|---|---|
| Autenticación | `POST /api/auth/login`, `POST /api/auth/logout` |
| Usuarios | `POST /api/user/register`, `GET /api/user/{userId}` |
| Productos | `GET/POST/PUT /api/products`, `GET /api/products/{id}`, `GET /api/products/category/{categoryId}`, `DELETE /api/products/{productId}` |
| Categorías | `GET/POST/PUT /api/product-categories`, `GET /api/product-categories/{id}`, `DELETE /api/product-categories/{categoryId}` |
| Carrito | `POST /api/cart/add-product`, `GET /api/cart/{userId}`, `DELETE /api/cart/remove-product/{userId}/{productId}`, `DELETE /api/cart/remove-product/all/{userId}`, `POST /api/cart/pay/{userId}` |
| Analítica (solo `ADMIN`) | `GET /api/analytics/monthly-revenue`, `GET /api/analytics/top-products`, `GET /api/analytics/category-distribution` |
| Métricas de archivos | `GET /api/contar-lineas`, `GET /api/contar-lineas-java` |
| Documentación | `GET /swagger-ui/index.html`, `GET /v3/api-docs` |

La creación y actualización de productos usan `multipart/form-data` con un campo `image` de tipo `MultipartFile`, no JSON. Los listados de productos usan los parámetros `page` y `size`.

### Contrato V2 (`/api/v2`)

V2 expone las mismas 23 rutas de negocio que v1, con las mismas autoridades, pero no reutiliza sus formas de respuesta:

| Grupo | Rutas V2 |
|---|---|
| Autenticación | `POST /api/v2/auth/login`, `POST /api/v2/auth/logout` |
| Usuarios | `POST /api/v2/user/register`, `GET /api/v2/user/{userId}` |
| Productos | `GET/POST/PUT /api/v2/products`, `GET /api/v2/products/{id}`, `GET /api/v2/products/category/{categoryId}`, `DELETE /api/v2/products/{productId}` |
| Categorías | `GET/POST/PUT /api/v2/product-categories`, `GET /api/v2/product-categories/{id}`, `DELETE /api/v2/product-categories/{categoryId}` |
| Carrito | `POST /api/v2/cart/add-product`, `GET /api/v2/cart/{userId}`, `DELETE /api/v2/cart/remove-product/{userId}/{productId}`, `DELETE /api/v2/cart/remove-product/all/{userId}`, `POST /api/v2/cart/pay/{userId}` |
| Analítica | `GET /api/v2/analytics/monthly-revenue`, `GET /api/v2/analytics/top-products`, `GET /api/v2/analytics/category-distribution` |

Reglas del contrato:

- Toda respuesta de éxito con cuerpo usa `{"data": <payload>}`. Los errores no cambian: mantienen `{status, message, timestamp}` también en V2.
- Altas (`POST /user/register`, `POST /products`, `POST /product-categories`, `POST /cart/add-product`) devuelven `201`, cuerpo y cabecera `Location`. Lecturas y actualizaciones devuelven `200` con cuerpo. Borrados devuelven `204` sin cuerpo.
- Según A-21, `POST /auth/logout` y `POST /cart/pay/{userId}` son operaciones sin recurso propio y devuelven `204` sin cuerpo.
- Los dos listados de productos usan `org.springframework.data.web.PagedModel` dentro de `data`: `data.content` y `data.page`. En v1 la forma paginada se conserva byte a byte.
- El identificador de producto se expone como `id`, también dentro de las respuestas de carrito. En v1 se expone como `productId` en `POST /api/cart/add-product` y `GET /api/cart/{userId}` (A-22); ya no se usa `producId`.
- Creación y actualización de productos siguen siendo `multipart/form-data`, no JSON. El resto de entradas conserva los DTO y validaciones de v1.
- Swagger, `/v3/api-docs` y `/api/contar-lineas*` quedan fuera de V2. La migración del consumidor Angular se hace fuera de este repositorio.

`/api/analytics/**` exige la autoridad `analytics:read`, asignada solo a `ADMIN` por `V3`: una petición anónima devuelve `401`, una de `CUSTOMER` devuelve `403` y una de `ADMIN` devuelve `200`. Las tres métricas usan solo carritos con `completed=true` como aproximación a compras; no representan pagos reales. Ingresos se agrupan por año y mes e incluyen el campo aditivo `year`; top productos y categorías suman unidades. Si no hay datos, se mantiene el `404` de `AnalyticsDataNotFoundException`.

## Estado conocido y limitaciones

- El esquema se crea con la migración `V1__baseline.sql` de Flyway. `dev` mantiene `ddl-auto=update` durante la transición; `prod` y `test` usan `validate`. En bases existentes Flyway registra un baseline en la versión 1 y no reaplica `V1`. `V4__single_active_cart_per_user.sql` impide un segundo carrito activo por usuario; al aplicarla se cierran los duplicados conservando el más antiguo y sin borrar `cart_item` (A-20).
- Los roles `CUSTOMER` y `ADMIN` y los 12 permisos usados en `@PreAuthorize` se siembran con `V2__seed_essential_data.sql` y `V3__seed_analytics_read_permission.sql` según las decisiones A-06 y A-10. `CUSTOMER` recibe 5 permisos y `ADMIN` 12; `analytics:read` solo se asigna a `ADMIN`. No se crean usuarios y el registro público sigue rechazando `ADMIN`.
- Los tests incluyen `FerreclickBackendApplicationTests.contextLoads`, pruebas de caracterización, `FlywayBaselineTest` y `SeedEssentialDataTest`; usan el perfil `test` con H2 y no dependen de MySQL ni de variables de entorno.
- `/api/auth/logout` no revoca el JWT emitido: el token sigue vigente hasta que expira.
- Las métricas de analítica son coherentes entre sí y usan carritos completados; `year` es el único campo aditivo autorizado. Según A-17, el resto de contratos de v1 se conserva; la estandarización quedó implementada en la superficie V2 separada de T-20.
- Al borrar un producto o reemplazar su imagen se elimina el objeto de Cloudinary antes de modificar la BD y se borran todas las filas de `image` con la URL exacta anterior (A-14/A-15). Si Cloudinary falla, se conservan producto y fila y se responde `500`; no hay atomicidad distribuida ni outbox. El `publicId` se deriva de URLs canónicas, con transformación, versión o firma; una URL no interpretable falla explícitamente (A-16).
- Los errores usan `{status, message, timestamp}` en v1 y en V2. Las respuestas de éxito de v1 no son uniformes y OpenAPI las documenta como tal; V2 añade el envelope y los códigos uniformes descritos arriba. Como excepciones autorizadas en v1, crear un segundo carrito activo devuelve `409` (A-20), una ruta no registrada devuelve `404` (T-21) y el identificador de producto de las respuestas de carrito se renombró de `producId` a `productId` con ruptura seca (A-22/T-24), en todos los perfiles. En `prod`, `/api/contar-lineas*` no está registrado (A-08) y por tanto responde `404`, no `500`. El consumidor Angular debe migrarse fuera de este repositorio antes del despliegue.

## Comportamientos a preservar

Salvo decisión explícita, se conservan estos comportamientos heredados:

- Añadir un producto existente al carrito **sobrescribe** la cantidad, no la acumula.
- `/api/cart/pay/{userId}` es un pago simulado: marca el carrito como completado y crea uno nuevo; no hay pasarela ni entidad `Order`.
- El registro con rol `ADMIN` está bloqueado.
- El logout limpia el contexto de seguridad local y no revoca el token: el JWT sigue vigente hasta expirar.
- Las visibilidades y formatos de respuesta actuales de v1 no se cambian sin aprobación; la superficie V2 fue aprobada explícitamente en T-20.
