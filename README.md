# FerreClick

Backend REST para la gestión y exposición de un catálogo de productos de ferretería. FerreClick permite consultar productos y categorías, administrar el catálogo, gestionar carritos de compra y consultar métricas básicas de ventas.

La aplicación está desarrollada con Java y Spring Boot, utiliza MySQL para la persistencia y ofrece dos versiones de su API REST: un contrato original bajo `/api` y una segunda versión bajo `/api/v2`, con respuestas uniformes.

## Funcionalidades

### Cuentas y autenticación

- Registro público de usuarios con rol `CUSTOMER`.
- Autenticación mediante JWT.
- Contraseñas cifradas con BCrypt.
- Autorización basada en roles y permisos específicos.
- Consulta de información de usuarios protegida por autoridad.

El registro público no permite crear cuentas `ADMIN`. Este rol se asigna mediante la preparación de datos en la base de datos.

### Catálogo de productos

- Consulta pública de productos y categorías.
- Listados de productos con paginación.
- Consulta de productos por categoría.
- Creación, actualización y eliminación de productos.
- Creación, actualización y eliminación de categorías.
- Carga y gestión de imágenes mediante Cloudinary.

Las operaciones de escritura requieren permisos específicos. La creación y actualización de productos reciben información mediante `multipart/form-data`, incluyendo el archivo de imagen.

### Carrito de compra

- Consulta del carrito activo de un usuario.
- Incorporación de productos al carrito.
- Actualización de la cantidad de un producto.
- Eliminación de productos individuales.
- Vaciar el carrito.
- Finalización del proceso de compra mediante un checkout simulado.

Cada operación comprueba que el usuario autenticado sea propietario del carrito. Un usuario solo puede tener un carrito activo, restricción respaldada por un índice único en la base de datos.

Cuando se añade un producto que ya existe en el carrito, su cantidad se sobrescribe en lugar de acumularse.

El checkout marca el carrito como completado y crea uno nuevo para el usuario.

### Analítica

La aplicación proporciona tres métricas disponibles para usuarios con permisos de administración:

- **Ingresos mensuales:** agrupa los ingresos por año y mes.
- **Productos más añadidos:** identifica los productos con mayor cantidad de unidades incorporadas a los carritos.
- **Distribución por categoría:** muestra las unidades asociadas a cada categoría.

Las métricas consideran únicamente carritos completados. El cálculo de ingresos utiliza el precio actual del producto, no un precio histórico registrado al momento de la compra.

### Herramientas de desarrollo

Los perfiles `dev` y `metrics` incluyen dos endpoints para recorrer directorios configurados y contabilizar líneas de código. Estas rutas no están disponibles en el perfil `prod`.

---

## Tecnologías

Las versiones indicadas corresponden a las dependencias y configuraciones del repositorio.

| Categoría | Tecnología | Uso |
|---|---|---|
| Lenguaje | Java 17 | Desarrollo y ejecución de la aplicación. |
| Framework | Spring Boot 3.3.5 | Aplicación y configuración de sus componentes. |
| Construcción | Maven Wrapper 3.3.2 / Maven 3.9.9 | Gestión de dependencias, compilación y ejecución. |
| Persistencia | MySQL 8 | Base de datos relacional. |
| ORM | Spring Data JPA / Hibernate | Persistencia de entidades y consultas. |
| Migraciones | Flyway | Control de versiones del esquema y datos esenciales. |
| Seguridad | Spring Security | Autenticación y autorización. |
| Tokens | JJWT 0.12.6 | Generación y validación de JWT. |
| Contraseñas | BCrypt | Cifrado de contraseñas. |
| Imágenes | Cloudinary HTTP 2.0.0 | Almacenamiento y eliminación de imágenes. |
| Documentación API | springdoc-openapi 2.6.0 | Generación de documentación OpenAPI y Swagger UI. |
| Utilidades | Lombok | Reducción de código repetitivo. |
| Pruebas | JUnit 5, Mockito, AssertJ, Spring Security Test, H2 | Pruebas unitarias, web e integración. |
| Contenedores | Docker, Docker Compose | Construcción y ejecución del entorno contenerizado. |

---

## Arquitectura

La aplicación organiza las responsabilidades en capas. Los controladores reciben las solicitudes HTTP y delegan las operaciones a las interfaces de servicio. Las implementaciones contienen la lógica de negocio y utilizan repositorios Spring Data JPA para interactuar con MySQL.

La integración con Cloudinary se realiza desde los servicios encargados de gestionar las imágenes.

```mermaid
flowchart LR
    C["Cliente HTTP"] --> S["Spring Security<br/>JwtAuthenticationFilter"]
    S --> CT["Controladores<br/>v1 y v2"]
    CT --> SV["Interfaces de servicio"]
    SV --> IM["Implementaciones<br/>service/impl"]
    IM --> RP["Repositorios<br/>Spring Data JPA"]
    RP --> DB[("MySQL")]
    IM --> CL["Cloudinary"]
    CT --> EH["GlobalExceptionHandler"]
```

### Organización por capas

| Capa | Responsabilidad |
|---|---|
| `web/controller` | Recepción de solicitudes HTTP y definición de endpoints. |
| `service` | Interfaces que definen las operaciones disponibles. |
| `service/impl` | Implementaciones de la lógica de negocio. |
| `persistence/entity` | Entidades JPA que representan el modelo de datos. |
| `persistence/repository` | Repositorios para el acceso a datos. |
| `DTOs` | Objetos utilizados para recibir y devolver información mediante la API. |
| `utils/DtoConverter` | Conversión entre entidades y DTO. |
| `exceptions` | Excepciones de dominio y tratamiento centralizado de errores. |
| `security` | Configuración de seguridad, autenticación y gestión de JWT. |

Los controladores de ambas versiones utilizan las mismas interfaces de servicio. La versión V2 modifica el formato de las respuestas HTTP, pero reutiliza la lógica de negocio existente.

### Flujo de una petición protegida

1. El cliente envía la solicitud con el encabezado `Authorization: Bearer <jwt>`.
2. `JwtAuthenticationFilter` extrae el token y obtiene su subject.
3. `UserDetailsService` carga el usuario correspondiente.
4. Si el token es válido para ese usuario, se construye el contexto de autenticación con las autoridades obtenidas de la base de datos.
5. Spring Security y las anotaciones `@PreAuthorize` verifican los permisos necesarios.
6. El servicio ejecuta la operación y accede a los repositorios o a Cloudinary cuando corresponde.
7. La aplicación devuelve la respuesta mediante el DTO correspondiente o procesa el error a través de `GlobalExceptionHandler`.

---

## Seguridad y autorización

La aplicación utiliza Spring Security con una configuración stateless y autenticación mediante JWT.

Entre sus características se encuentran:

- Protección de endpoints mediante autoridades.
- Contraseñas cifradas con BCrypt.
- CSRF desactivado.
- Autenticación sin sesiones de servidor.
- Permisos asociados a los roles almacenados en la base de datos.
- Validación del usuario asociado al token en cada petición protegida.

Los roles disponibles son:

- `CUSTOMER`
- `ADMIN`

Las autoridades se construyen a partir del rol y de los permisos asociados. Las migraciones asignan cinco permisos a `CUSTOMER` y doce a `ADMIN`, incluido `analytics:read`.

Las rutas de autenticación bajo `/api/auth/**` son públicas. Las rutas de consulta de usuarios utilizan la autoridad `user:read`. Las demás restricciones se definen mediante `@PreAuthorize` en los controladores.

El logout limpia el contexto de seguridad de la solicitud, pero no revoca el JWT emitido. Por tanto, el token continúa siendo válido hasta su expiración.

### Tratamiento de errores

`GlobalExceptionHandler` centraliza el manejo de excepciones y devuelve respuestas con la estructura:

```json
{
  "status": 400,
  "message": "Descripción del error",
  "timestamp": "2026-01-01T10:00:00"
}
```

Los principales códigos HTTP contemplados son:

| Código | Situaciones |
|---|---|
| `400` | Errores de validación, archivos vacíos o tipos de archivo no admitidos. |
| `401` | Credenciales incorrectas, usuario inexistente asociado al token o solicitudes anónimas a determinadas rutas protegidas. |
| `403` | El usuario autenticado no cuenta con los permisos necesarios. |
| `404` | Recurso inexistente, carrito activo o vacío no disponible, analítica sin datos o ruta no registrada. |
| `409` | Duplicidad de usuarios, productos o categorías; segundo carrito activo. |
| `500` | Errores generales, fallos de base de datos, Cloudinary o del checkout simulado. |

El entrypoint de seguridad devuelve `{"error":"No autorizado"}` cuando la solicitud no cuenta con autenticación. Esta respuesta se produce antes de llegar al controlador de excepciones.

---

## Versionado de la API

FerreClick expone dos contratos HTTP dentro de la misma aplicación.

| Característica | V1 | V2 |
|---|---|---|
| Prefijo | `/api` | `/api/v2` |
| Lógica de negocio | Compartida | Compartida |
| Formato de respuestas | Depende del endpoint | Envelope uniforme `data` |
| Errores | Formato común | Formato común |
| Códigos HTTP | Comportamiento original | Códigos más homogéneos |

### V1: contrato original

Las respuestas conservan los formatos definidos originalmente en cada controlador. Por esta razón, no todos los endpoints utilizan la misma estructura.

### V2: contrato uniforme

Las respuestas exitosas que contienen información utilizan un objeto `data` como envoltura.

Por ejemplo, el login devuelve:

**V1**

```json
{
  "jwt": "eyJhbGciOi..."
}
```

**V2**

```json
{
  "data": {
    "jwt": "eyJhbGciOi..."
  }
}
```

En V2, las altas devuelven `201` y `Location`, mientras que las operaciones de eliminación y aquellas que no devuelven un recurso propio utilizan `204` sin cuerpo.

---

## Estructura del proyecto

```text
.
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── .env.example
├── scripts/
│   └── dev-demo-seed.sql
├── .github/
│   └── workflows/
│       └── ci.yml
└── src/
    ├── main/
    │   ├── java/
    │   │   └── com/victordev/ferreclickbackend/
    │   │       ├── config/
    │   │       ├── DTOs/
    │   │       │   ├── api/
    │   │       │   └── security/
    │   │       ├── exceptions/
    │   │       ├── persistence/
    │   │       │   ├── entity/
    │   │       │   └── repository/
    │   │       ├── security/
    │   │       ├── service/
    │   │       │   └── impl/
    │   │       ├── utils/
    │   │       └── web/
    │   │           └── controller/
    │   │               └── v2/
    │   └── resources/
    │       ├── application.properties
    │       ├── application-dev.properties
    │       ├── application-prod.properties
    │       └── db/
    │           └── migration/
    └── test/
        ├── java/
        └── resources/
            ├── application-test.properties
            └── application-integration.properties
```

---

## Requisitos previos

### Ejecución local

- JDK 17.
- MySQL 8.
- Git.

El repositorio incluye Maven Wrapper, por lo que no es necesario instalar Maven globalmente.

Para probar operaciones que cargan imágenes reales también se necesitan credenciales propias de Cloudinary.

### Ejecución con Docker

- Docker.
- Docker Compose.

En este caso no es necesario instalar JDK, Maven ni MySQL localmente, porque Compose levanta los servicios necesarios.

---

## Configuración del entorno

### Perfiles de Spring

La aplicación activa `dev` por defecto desde `application.properties`.

| Perfil | Base de datos | `ddl-auto` | Características |
|---|---|---|---|
| `dev` | MySQL local (`db_hyt3`) | `update` | Perfil predeterminado. Incluye `FileController`. |
| `prod` | MySQL configurada mediante variables `DB_*` | `validate` | Utilizado por Docker Compose. No incluye `FileController`. |
| `test` | H2 en memoria | `validate` | Utilizado por la suite de pruebas. |
| `integration` | MySQL `ferreclick_ci` por defecto | `validate` | Reservado para pruebas de integración con MySQL. |
| `metrics` | Sin configuración propia | — | Habilita las rutas de conteo de líneas. |

### Variables de entorno

| Variable | Perfiles | Uso |
|---|---|---|
| `CLOUDINARY_CLOUD_NAME` | `dev`, `prod` | Nombre del entorno de Cloudinary. |
| `CLOUDINARY_API_KEY` | `dev`, `prod` | Clave de API. |
| `CLOUDINARY_API_SECRET` | `dev`, `prod` | Secreto de API. |
| `CLOUDINARY_FOLDER` | `dev`, `prod` | Carpeta de destino de las imágenes. |
| `MY_JAVA_FOLDER_PATH` | `dev`, `metrics` | Directorio analizado por el contador de líneas Java. |
| `MY_FRONT_FOLDER_PATH` | `dev`, `metrics` | Directorio analizado por el contador de líneas. |
| `EXPIRATION_IN_MINUTES` | `dev`, `prod` | Tiempo de expiración del JWT. |
| `SECRET_KEY` | `dev`, `prod` | Secreto utilizado para firmar los JWT. |
| `CORS_ALLOWED_ORIGINS` | `dev`, `prod` | Orígenes permitidos para solicitudes CORS. |
| `DB_HOST` | `prod` | Host de MySQL. |
| `DB_PORT` | `prod` | Puerto de MySQL. |
| `DB_NAME` | `prod` | Nombre de la base de datos. |
| `DB_USER` | `prod` | Usuario de conexión. |
| `DB_PASSWORD` | `prod` | Contraseña de conexión. |

`SECRET_KEY` debe tener al menos 32 bytes para el algoritmo HS256.

En `dev`, si no se especifica `CORS_ALLOWED_ORIGINS`, se utiliza `http://localhost:4200`. En `prod` la variable es obligatoria y no se permite utilizar `*`.

El archivo `.env.example` contiene valores ficticios para configurar el entorno de Docker Compose. Debe copiarse a `.env` antes de ejecutar Compose.

Maven no carga automáticamente el archivo `.env`. Para ejecutar la aplicación con `./mvnw`, las variables deben estar exportadas en la terminal o configuradas desde el IDE.

---

## Base de datos y migraciones

Flyway administra la evolución del esquema y los datos esenciales de la aplicación.

Las migraciones incluidas son:

| Migración | Descripción |
|---|---|
| `V1__baseline.sql` | Creación del esquema inicial con diez tablas. |
| `V2__seed_essential_data.sql` | Inserción de roles y once permisos. |
| `V3__seed_analytics_read_permission.sql` | Incorporación del permiso de lectura de analítica para `ADMIN`. |
| `V4__single_active_cart_per_user.sql` | Restricción para garantizar un único carrito activo por usuario. |

La configuración utiliza `baseline-on-migrate=true` y `baseline-version=1`.

En bases de datos existentes, Flyway registra el baseline correspondiente antes de aplicar las migraciones pendientes.

Los perfiles `prod` y `test` utilizan `ddl-auto=validate` para comprobar que el esquema coincida con las entidades.

### Modelo de datos

```mermaid
erDiagram
    USER ||--o{ CART : posee
    USER }o--|| ROLE : tiene
    ROLE ||--o{ ROLE_PERMISSION : asigna
    ROLE_PERMISSION }o--|| PERMISSION : referencia
    CART ||--o{ CART_ITEM : contiene
    PRODUCT ||--o{ CART_ITEM : aparece_en
    PRODUCT ||--o{ PRODUCT_PRODUCT_CATEGORY : pertenece_a
    PRODUCT_CATEGORY ||--o{ PRODUCT_PRODUCT_CATEGORY : agrupa
```

| Entidad | Responsabilidad |
|---|---|
| `User` | Credenciales, estado de la cuenta y rol del usuario. Implementa `UserDetails`. |
| `Role` | Roles disponibles en el sistema. |
| `Permission` | Permisos asociados a cada rol. |
| `Role_Permission` | Relación entre roles y permisos. |
| `Cart` | Carritos de compra y su estado de finalización. |
| `CartItem` | Productos y cantidades asociados a un carrito. |
| `Product` | Información de los productos del catálogo. |
| `ProductCategory` | Categorías disponibles. |
| `Product_ProductCategory` | Relación entre productos y categorías. |
| `Image` | URLs de las imágenes almacenadas en Cloudinary. |

La migración V4 resuelve la existencia de carritos activos duplicados conservando el más antiguo y añade una columna generada `active_user_id`, respaldada por el índice único `UQ_cart_active_user`.

Esta restricción se implementa directamente en la base de datos y no mediante una anotación JPA.

---

## Instalación y ejecución local

### 1. Clonar el repositorio

```bash
git clone <URL_DEL_REPOSITORIO>
cd ferreclick-backend
```

### 2. Configurar las variables de entorno

Los siguientes valores son ficticios y permiten arrancar la aplicación sin utilizar credenciales reales de Cloudinary.

```bash
export CLOUDINARY_CLOUD_NAME=dev-cloud
export CLOUDINARY_API_KEY=dev-key
export CLOUDINARY_API_SECRET=dev-secret
export CLOUDINARY_FOLDER=dev-folder

export MY_JAVA_FOLDER_PATH=/tmp/ferreclick/java
export MY_FRONT_FOLDER_PATH=/tmp/ferreclick/front

export EXPIRATION_IN_MINUTES=60
export SECRET_KEY=local-only-secret-key-with-at-least-32-bytes
export CORS_ALLOWED_ORIGINS=http://localhost:4200

mkdir -p "$MY_JAVA_FOLDER_PATH" "$MY_FRONT_FOLDER_PATH"
```

### 3. Iniciar MySQL

Si ya tienes MySQL 8 ejecutándose y configurado para la aplicación, puedes utilizar esa instancia.

De lo contrario, puedes levantar una instancia temporal con Docker:

```bash
docker run -d --name ferreclick-manual \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=db_hyt3 \
  -p 3306:3306 \
  mysql:8.0
```

Comprueba que MySQL esté disponible:

```bash
docker exec ferreclick-manual \
  mysqladmin ping -h 127.0.0.1 -uroot -proot --silent
```

### 4. Ejecutar la aplicación

Desde la raíz del proyecto:

```bash
./mvnw spring-boot:run
```

Espera a que aparezca el mensaje:

```text
Started FerreclickBackendApplication
```

Al arrancar, Flyway aplicará las migraciones pendientes y preparará el esquema junto con los roles y permisos esenciales.

---

## Entorno de demostración y pruebas manuales

El repositorio incluye `scripts/dev-demo-seed.sql`, un script para preparar información de demostración en el perfil `dev`.

Este script permite probar las operaciones principales de la aplicación con usuarios, productos, categorías y carritos previamente preparados.

### Datos incluidos

El script prepara:

- Un usuario `CUSTOMER`.
- Un usuario `ADMIN`.
- Cinco categorías.
- Diez productos.
- Seis carritos completados con fechas entre junio y noviembre de 2026.

Los datos permiten probar el catálogo, las operaciones del carrito y las métricas de analítica.

**Consideraciones:**

- El script es manual; no forma parte de las migraciones de Flyway.
- No se ejecuta automáticamente al iniciar la aplicación.
- No se ejecuta en los perfiles `test` ni `prod`.
- Es idempotente: utiliza claves naturales para evitar duplicar los registros al ejecutarlo nuevamente.
- El registro público continúa creando únicamente usuarios `CUSTOMER`. La cuenta `ADMIN` existe porque se incorpora mediante este script.

### 1. Preparar MySQL

Si todavía no has iniciado la base de datos, utiliza el comando indicado en la sección de ejecución local:

```bash
docker run -d --name ferreclick-manual \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=db_hyt3 \
  -p 3306:3306 \
  mysql:8.0
```

Espera a que esté disponible:

```bash
docker exec ferreclick-manual \
  mysqladmin ping -h 127.0.0.1 -uroot -proot --silent
```

### 2. Configurar el perfil `dev`

Exporta las variables necesarias:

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
```

Inicia la aplicación:

```bash
./mvnw spring-boot:run
```

Para esta demostración utiliza `./mvnw spring-boot:run`, no Docker Compose. Compose configura la aplicación con el perfil `prod`.

Espera el mensaje `Started FerreclickBackendApplication` antes de continuar.

### 3. Cargar los datos de demostración

Con la aplicación iniciada y las migraciones aplicadas, ejecuta:

```bash
mysql -h127.0.0.1 -uroot -proot db_hyt3 \
  < scripts/dev-demo-seed.sql
```

### 4. Consultar los identificadores

Puedes consultar los usuarios y productos creados mediante:

```bash
mysql -h127.0.0.1 -uroot -proot db_hyt3 -e \
  "SELECT u.id, u.email, r.name AS role
   FROM user u
   JOIN role r ON r.id = u.role_id
   WHERE u.email LIKE '%.demo@ferreclick.test';

   SELECT id, name, price FROM product;"
```

### 5. Iniciar sesión

El script proporciona las siguientes cuentas:

| Rol | Correo | Contraseña |
|---|---|---|
| `CUSTOMER` | `cliente.demo@ferreclick.test` | `Cliente123` |
| `ADMIN` | `admin.demo@ferreclick.test` | `Admin123` |

Para obtener el JWT de `CUSTOMER`:

```bash
curl -s localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"cliente.demo@ferreclick.test","password":"Cliente123"}'
```

Para obtener el JWT de `ADMIN`:

```bash
curl -s localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"admin.demo@ferreclick.test","password":"Admin123"}'
```

Utiliza el JWT devuelto en las solicitudes protegidas:

```http
Authorization: Bearer <jwt>
```

También puedes utilizar el botón **Authorize** de Swagger UI e introducir el valor `Bearer <jwt>`.

### 6. Comprobar los permisos

La siguiente tabla resume algunas operaciones que puedes probar con cada rol:

| Operación | CUSTOMER | ADMIN |
|---|---|---|
| Consultar productos | `200` | Permitido |
| Añadir productos al carrito | `200` | Permitido |
| Consultar carrito propio | `200` | Permitido |
| Finalizar compra | `200` | Permitido |
| Crear productos | `403` | Permitido |
| Crear categorías | `403` | Permitido |
| Consultar analítica | `403` | Permitido |

Para probar una operación administrativa con `CUSTOMER`, utiliza una solicitud válida. Por ejemplo, `POST /api/products` recibe `multipart/form-data`; si faltan campos obligatorios, la validación puede devolver `400` antes de que se comprueben los permisos.

### 7. Probar operaciones del carrito

Con el JWT de `CUSTOMER`, puedes añadir un producto al carrito:

```bash
curl -s localhost:8080/api/cart/add-product \
  -H 'Authorization: Bearer <jwt>' \
  -H 'Content-Type: application/json' \
  -d '{"userId":1,"productId":1,"quantity":3}'
```

En el contrato original, la propiedad que identifica el producto en la respuesta es `productId`.

En V2, la misma operación utiliza el endpoint:

```text
POST /api/v2/cart/add-product
```

La respuesta se encuentra dentro del envelope `data` y el identificador del producto se representa como `id`.

### 8. Consultar analítica

Con el JWT de `ADMIN`, puedes consultar:

```bash
curl -s localhost:8080/api/analytics/monthly-revenue \
  -H 'Authorization: Bearer <jwt>'
```

También están disponibles:

```text
GET /api/analytics/top-products
GET /api/analytics/category-distribution
```

Los carritos completados incluidos en el script permiten consultar ingresos agrupados en varios meses, así como las métricas de productos y categorías.

### 9. Limpiar el entorno

Si utilizaste el contenedor temporal creado para esta demostración, puedes eliminarlo con:

```bash
docker rm -f ferreclick-manual
```

Ten en cuenta que la creación de productos con imágenes requiere credenciales reales de Cloudinary. Los productos incluidos en el script son suficientes para probar el catálogo, el carrito y la analítica sin realizar nuevas cargas de imágenes.

---

## Ejecución mediante Docker Compose

El proyecto incluye un `Dockerfile` multi-stage que compila la aplicación utilizando Maven y Java 17, y posteriormente ejecuta el JAR en una imagen de Java Runtime.

La aplicación se ejecuta con un usuario sin privilegios.

`docker-compose.yml` define dos servicios:

| Servicio | Responsabilidad |
|---|---|
| `db` | MySQL 8, con healthcheck y volumen persistente `mysql_data`. |
| `app` | Aplicación Spring Boot, que espera a que MySQL esté disponible y utiliza el perfil `prod`. |

### 1. Preparar variables de entorno

```bash
cp .env.example .env
```

Edita `.env` y configura los valores correspondientes a tu entorno.

### 2. Validar la configuración

```bash
docker compose config
```

### 3. Construir e iniciar los servicios

```bash
docker compose up --build
```

### 4. Consultar los logs

```bash
docker compose logs -f app
```

### 5. Detener los servicios

```bash
docker compose down
```

Para detener los servicios y eliminar también los datos persistidos de MySQL:

```bash
docker compose down -v
```

Este último comando elimina el volumen `mysql_data`. La siguiente ejecución comenzará con una base de datos vacía.

**Consideraciones:**

- Docker Compose fuerza el perfil `prod`.
- `DB_ROOT_PASSWORD` se utiliza para inicializar MySQL dentro de Compose; la aplicación no utiliza esa variable.
- `CORS_ALLOWED_ORIGINS` es obligatoria en `prod`.
- Las rutas de conteo de líneas no están disponibles en este perfil.

---

## API REST

La documentación de la API se genera mediante springdoc-openapi a partir del código de la aplicación.

Una vez iniciada la aplicación, puedes acceder a:

| Recurso | URL |
|---|---|
| Swagger UI | `http://localhost:8080/swagger-ui/index.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |

Ambos recursos son públicos en todos los perfiles.

La configuración `OpenApiConfig` define el esquema `bearerAuth` para documentar la autenticación mediante JWT.

### Endpoints V1

Prefijo: `/api`

| Método | Endpoint | Descripción | Autorización |
|---|---|---|---|
| POST | `/api/auth/login` | Autenticación y generación de JWT. | Pública |
| POST | `/api/auth/logout` | Limpia el contexto de seguridad. | Pública |
| POST | `/api/user/register` | Registro de usuario `CUSTOMER`. | Pública |
| GET | `/api/user/{userId}` | Consulta de usuario. | `user:read` |
| GET | `/api/products` | Listado paginado de productos. | Pública |
| GET | `/api/products/{id}` | Consulta de producto por ID. | Pública |
| POST | `/api/products` | Creación de producto. | `product:create` |
| GET | `/api/products/category/{categoryId}` | Productos por categoría. | Pública |
| PUT | `/api/products` | Actualización de producto. | `product:update` |
| DELETE | `/api/products/{productId}` | Eliminación de producto. | `product:delete` |
| GET | `/api/product-categories` | Listado de categorías. | Pública |
| GET | `/api/product-categories/{id}` | Consulta de categoría. | Pública |
| POST | `/api/product-categories` | Creación de categoría. | `category:create` |
| PUT | `/api/product-categories` | Actualización de categoría. | `category:update` |
| DELETE | `/api/product-categories/{categoryId}` | Eliminación de categoría. | `category:delete` |
| POST | `/api/cart/add-product` | Añadir o actualizar cantidad de producto. | `cart:add-product` |
| GET | `/api/cart/{userId}` | Consulta del carrito activo. | `cart:read` |
| DELETE | `/api/cart/remove-product/{userId}/{productId}` | Eliminar producto del carrito. | `cart:remove-product` |
| DELETE | `/api/cart/remove-product/all/{userId}` | Vaciar carrito. | `cart:remove-product` |
| POST | `/api/cart/pay/{userId}` | Finalizar el carrito mediante checkout simulado. | `cart:pay` |
| GET | `/api/analytics/monthly-revenue` | Ingresos agrupados por año y mes. | `analytics:read` |
| GET | `/api/analytics/top-products` | Productos más añadidos. | `analytics:read` |
| GET | `/api/analytics/category-distribution` | Distribución de unidades por categoría. | `analytics:read` |
| GET | `/api/contar-lineas` | Conteo de líneas del directorio configurado. | Pública, `dev`/`metrics` |
| GET | `/api/contar-lineas-java` | Conteo de líneas Java del directorio configurado. | Pública, `dev`/`metrics` |

Los endpoints de creación y actualización de productos utilizan `multipart/form-data`. La carga de imágenes requiere un campo `image`.

Los listados de productos admiten los parámetros `page` y `size`.

### Endpoints V2

Prefijo: `/api/v2`

Las rutas de negocio mantienen los mismos verbos, parámetros y autoridades que sus equivalentes en V1.

La diferencia principal está en la estructura de las respuestas y en la homogeneización de los códigos HTTP.

| Método | Endpoint | Respuesta exitosa | Autorización |
|---|---|---|---|
| POST | `/api/v2/auth/login` | `200`, con `data.jwt`. | Pública |
| POST | `/api/v2/auth/logout` | `204`, sin cuerpo. | Pública |
| POST | `/api/v2/user/register` | `201`, `Location` y `data` con `id`. | Pública |
| GET | `/api/v2/user/{userId}` | `200`, con `data`. | `user:read` |
| GET | `/api/v2/products` | `200`, con `data.content` y `data.page`. | Pública |
| GET | `/api/v2/products/{id}` | `200`, con `data`. | Pública |
| POST | `/api/v2/products` | `201`, `Location` y `data`. | `product:create` |
| GET | `/api/v2/products/category/{categoryId}` | `200`, con paginación en `data`. | Pública |
| PUT | `/api/v2/products` | `200`, con `data`. | `product:update` |
| DELETE | `/api/v2/products/{productId}` | `204`, sin cuerpo. | `product:delete` |
| GET | `/api/v2/product-categories` | `200`, con `data`. | Pública |
| GET | `/api/v2/product-categories/{id}` | `200`, con `data`. | Pública |
| POST | `/api/v2/product-categories` | `201`, `Location` y `data`. | `category:create` |
| PUT | `/api/v2/product-categories` | `200`, con `data`. | `category:update` |
| DELETE | `/api/v2/product-categories/{categoryId}` | `204`, sin cuerpo. | `category:delete` |
| POST | `/api/v2/cart/add-product` | `201`, `Location` y `data`. | `cart:add-product` |
| GET | `/api/v2/cart/{userId}` | `200`, con `data`. | `cart:read` |
| DELETE | `/api/v2/cart/remove-product/{userId}/{productId}` | `204`, sin cuerpo. | `cart:remove-product` |
| DELETE | `/api/v2/cart/remove-product/all/{userId}` | `204`, sin cuerpo. | `cart:remove-product` |
| POST | `/api/v2/cart/pay/{userId}` | `204`, sin cuerpo. | `cart:pay` |
| GET | `/api/v2/analytics/monthly-revenue` | `200`, con `data` como lista. | `analytics:read` |
| GET | `/api/v2/analytics/top-products` | `200`, con `data` como lista. | `analytics:read` |
| GET | `/api/v2/analytics/category-distribution` | `200`, con `data` como lista. | `analytics:read` |

### Ejemplos de solicitudes

**Autenticación V1**

```bash
curl -s localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"cliente.demo@ferreclick.test","password":"Cliente123"}'
```

Respuesta:

```json
{
  "jwt": "..."
}
```

**Autenticación V2**

```bash
curl -s localhost:8080/api/v2/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"cliente.demo@ferreclick.test","password":"Cliente123"}'
```

Respuesta:

```json
{
  "data": {
    "jwt": "..."
  }
}
```

**Añadir un producto al carrito en V1**

```bash
curl -s localhost:8080/api/cart/add-product \
  -H 'Authorization: Bearer <jwt>' \
  -H 'Content-Type: application/json' \
  -d '{"userId":1,"productId":1,"quantity":3}'
```

Ejemplo de respuesta:

```json
{
  "product": {
    "productId": 1,
    "name": "Martillo"
  },
  "quantity": 3
}
```

**Añadir un producto al carrito en V2**

```bash
curl -s localhost:8080/api/v2/cart/add-product \
  -H 'Authorization: Bearer <jwt>' \
  -H 'Content-Type: application/json' \
  -d '{"userId":1,"productId":1,"quantity":3}'
```

La respuesta utiliza el envelope `data` y el identificador del producto se representa como `id`.

**Crear un producto**

La creación de productos utiliza `multipart/form-data`. El campo `image` es obligatorio y `categoryIds` admite una lista de identificadores.

```bash
curl -s -X POST localhost:8080/api/products \
  -H 'Authorization: Bearer <jwt>' \
  -F 'name=Martillo' \
  -F 'description=Martillo de 500 g' \
  -F 'price=12.50' \
  -F 'categoryIds=1' \
  -F 'categoryIds=2' \
  -F 'image=@/tmp/martillo.jpg'
```

---

## Pruebas

El proyecto dispone de pruebas unitarias, pruebas web con MockMvc, pruebas de integración herméticas y una prueba específica contra MySQL.

### Suite de pruebas

La ejecución habitual utiliza:

```bash
./mvnw test
```

La suite utiliza el perfil `test`, H2 en memoria y Flyway para aplicar las migraciones V1 a V4.

No requiere una instancia de MySQL ni credenciales reales de Cloudinary. Los tests que cargan el contexto utilizan mocks de `ICloudinaryService`.

Las pruebas cubren:

- Validación de DTO.
- Autoridades y permisos de usuarios.
- Servicios de usuarios, productos, imágenes, Cloudinary, carritos y analítica.
- Autenticación y filtro JWT.
- Manejo de excepciones.
- Paginación y contratos HTTP.
- Configuración CORS.
- Paridad de autorizaciones entre V1 y V2.
- Migraciones y consultas de repositorios.
- Cascadas y restricciones de persistencia.
- Reutilización del JWT después del logout.
- Disponibilidad pública de OpenAPI.

### Pruebas de integración con MySQL

`CiMySqlSmokeTest` está etiquetado como `integration` y se excluye de la ejecución habitual de `./mvnw test` mediante la propiedad `integration.excludedGroups`.

Para ejecutarlo localmente con los valores predeterminados del perfil `integration`:

```bash
./mvnw -B -ntp \
  -Dgroups=integration \
  -Dintegration.excludedGroups= \
  test
```

Esta prueba comprueba las migraciones, los datos esenciales y rutas representativas de ambas versiones utilizando MySQL y un JWT real.

### Integración continua

El workflow `.github/workflows/ci.yml` contiene dos jobs:

| Job | Responsabilidad |
|---|---|
| `verify` | Ejecuta `clean verify` y construye la imagen Docker. |
| `mysql-integration` | Levanta una instancia temporal de MySQL 8 y ejecuta las pruebas de integración. |

El comando utilizado por el job `verify` es:

```bash
./mvnw -B -ntp clean verify
```

El job `mysql-integration` inyecta valores de prueba y ejecuta la suite etiquetada como `integration`.


---

## Alcance funcional

FerreClick implementa la gestión del catálogo, las categorías, la autenticación, los carritos de compra y un conjunto de métricas básicas.

El proceso de compra es simulado y no incluye una pasarela de pago. Tampoco existe un módulo de inventario ni una entidad de órdenes de compra.

Estas consideraciones delimitan el alcance de las funcionalidades implementadas y permiten distinguir las operaciones disponibles de aquellas que no forman parte de la aplicación.