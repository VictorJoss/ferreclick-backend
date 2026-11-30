# Registro de decisiones — ferreclick-backend

> Historial de decisiones técnicas y pendientes del plan aprobado en [`PROJECT_PLAN.md`](PROJECT_PLAN.md).
> El estado de ejecución está en [`PROJECT_PROGRESS.md`](PROJECT_PROGRESS.md).

## 1. Estado del registro

| Categoría | Cantidad | Observación |
|---|---:|---|
| Decisiones aprobadas por el usuario | 23 | A-01..A-05 confirmadas al aprobar el plan; A-06 aprueba D3, A-07 aprueba D8, A-08 aprueba D7, A-09 aprueba D9, A-10 aprueba D4, A-11 aprueba D5, A-12 aprueba D1, A-13 aprueba D2, A-14 aprueba D11, A-15 aprueba D12, A-16 aprueba D13 y A-17 aprueba D6 el 2026-11-28; A-18 y A-19 son decisiones nuevas para T-13; A-20 aprueba D10, A-21 fija los códigos V2, A-22 autoriza `productId` en v1 y A-23 autoriza el soporte de prueba manual con datos demo de `dev`, todas el 2026-11-29. A-18 fue revisada antes de ejecutar T-13 para exigir orígenes explícitos en `prod` |
| Recomendaciones técnicas adoptadas en el plan | 6 | Aprobadas como dirección de trabajo; pendientes de ejecución |
| Decisiones pendientes | 0 | Ninguna |
| Decisiones pendientes resueltas | 13 | D3 aprobada como A-06; D8 aprobada como A-07; D7 aprobada como A-08; D9 aprobada como A-09; D4 aprobada como A-10; D5 aprobada como A-11; D1 aprobada como A-12; D2 aprobada como A-13; D11 aprobada como A-14; D12 aprobada como A-15; D13 aprobada como A-16; D6 aprobada como A-17; D10 aprobada como A-20 |

No quedan decisiones pendientes. D11, D12 y D13 se crearon al preparar T-12 y quedaron resueltas antes de tocar código. D6 quedó resuelta como A-17 antes de iniciar T-13; A-18 y A-19 son decisiones nuevas, no numeradas en el plan original, tomadas para desbloquear la ejecución de T-13. D10 quedó resuelta el 2026-11-29 como A-20 y su ejecución se registró como T-22. Las recomendaciones provisionales no son decisiones aprobadas salvo cuando se registran como A-XX.

## 2. Decisiones aprobadas

### A-01 — Aprobar el análisis y el plan por fases

- **Decisión:** ejecutar el plan de 17 tareas en fases pequeñas y sesiones independientes.
- **Alternativas consideradas:** ejecución única y masiva; reescritura completa.
- **Justificación:** el sistema existente contiene lógica que debe preservarse y el plan debe poder retomarse sin historial de conversación.
- **Consecuencias:** cada fase debe cerrarse con verificación; no se combinan cambios funcionales, estructurales y de infraestructura sin necesidad.

### A-02 — Preservar comportamiento y contratos hasta decisión explícita

- **Decisión:** conservar la lógica actual —incluyendo la sobrescritura de cantidad, el pago simulado, el bloqueo de `ADMIN`, `producId` y los formatos de éxito— salvo que una decisión pendiente autorice el cambio.
- **Alternativas consideradas:** corregir de inmediato las rarezas detectadas; eliminar contratos heredados sin evaluación.
- **Justificación:** el commit `2e187bc` muestra que la sobrescritura de cantidad fue intencional y el commit `2b02669` introdujo `producId`; no debe asumirse que son errores.
- **Consecuencias:** el README y los tests de caracterización deben documentar estos comportamientos tal como son.

### A-03 — No ampliar el alcance aprobado

- **Decisión:** no añadir inventario, órdenes, pasarela de pago, frontend, Kubernetes ni despliegue/productivización.
- **Alternativas consideradas:** completar “todas las funcionalidades esperadas” de un e-commerce; preparar infraestructura de producción.
- **Justificación:** no hay evidencia en el repositorio de esas capacidades ni requerimientos específicos aportados; el objetivo es CI, no CD.
- **Consecuencias:** cualquier necesidad nueva debe aprobarse primero como cambio de alcance.

### A-04 — Caracterizar antes de refactorizar

- **Decisión:** crear el perfil de test hermético y los tests de caracterización antes de T-08..T-12.
- **Alternativas consideradas:** corregir defectos directamente y añadir tests después.
- **Justificación:** existen comportamientos deliberados y otros dudosos; sin tests previos no puede demostrarse que una corrección no cambió reglas de negocio.
- **Consecuencias:** T-03 es prerrequisito de las correcciones; un cambio sin test de caracterización no debe considerarse listo.

### A-05 — Esta sesión es exclusivamente documental

- **Decisión:** persistir el plan en cuatro documentos Markdown; no implementar, no instalar dependencias, no crear ramas ni commits, no modificar `AGENTS.md` ni código fuente.
- **Alternativas consideradas:** empezar T-01 en la misma sesión.
- **Justificación:** restricción explícita de esta ejecución.
- **Consecuencias:** los cuatro documentos quedaron inicialmente sin seguimiento; se versionaron en `94bdd1d` al retirar las exclusiones de `.gitignore`. `AGENTS.md` permanece sin modificaciones.

### A-06 — Matriz de permisos por rol (D3)

- **Decisión:** `CUSTOMER` recibe `user:read` y los cuatro permisos de carrito (`cart:add-product`, `cart:read`, `cart:remove-product`, `cart:pay`). `ADMIN` recibe los 11 permisos usados en el código: los anteriores más `product:create`, `product:update`, `product:delete`, `category:create`, `category:update` y `category:delete`.
- **Alternativas consideradas:** `ADMIN` sin permisos de carrito; `CUSTOMER` sin `user:read`; matriz personalizada por endpoint.
- **Justificación:** preserva el principio de menor privilegio para `CUSTOMER`, mantiene públicos los listados y detalles, y evita que `ADMIN` quede sin capacidades operativas al ser superconjunto de permisos existentes.
- **Consecuencias:** T-05 puede sembrar `role_permission` con esta matriz exacta; no se modifican `@PreAuthorize`, contratos ni lógica de negocio. D8 sigue independiente: el registro público continúa rechazando `ADMIN` hasta que se decida lo contrario. A-10 amplía posteriormente solo a `ADMIN` con `analytics:read` en una migración posterior; `CUSTOMER` conserva estos 5 permisos.

### A-07 — Política de registro con rol `ADMIN` (D8)

- **Decisión:** conservar el bloqueo actual: el registro público rechaza `ADMIN` en `EntityFinderServiceImpl.getRoleByName()`, y el error sigue envuelto como `UserRegistrationException` por `UserServiceImpl.registerUser()`.
- **Alternativas consideradas:** permitir `ADMIN` desde el registro público; mantener el bloqueo y añadir un flujo protegido de creación controlada.
- **Justificación:** preserva el comportamiento caracterizado en T-03 y evita que cualquier solicitante pueda autoasignarse privilegios administrativos. El flujo controlado sería funcionalidad nueva, fuera del alcance aprobado.
- **Consecuencias:** T-05 siembra el rol `ADMIN` para la matriz de A-06 pero no crea usuarios administradores; T-11 mantiene la política heredada. La creación de administradores queda para manipulación controlada de datos o una tarea futura aprobada. No se cambian DTOs, endpoints ni tests de caracterización.

### A-08 — Destino de `/api/contar-lineas*` en entornos desplegables (D7)

- **Decisión:** `FileController` solo se registra en los perfiles `dev` y `metrics`. En `prod` los endpoints `/api/contar-lineas` y `/api/contar-lineas-java` no están disponibles, y `MY_JAVA_FOLDER_PATH` / `MY_FRONT_FOLDER_PATH` dejan de ser obligatorias.
- **Alternativas consideradas:** mantener los endpoints en `prod` con volúmenes montados o valores por defecto; eliminar también `FileService`.
- **Justificación:** la utilidad se creó para desarrollo y depende de rutas absolutas del host; exponerla en `prod` sin esas rutas daría respuestas vacías engañosas. El cliente web que la consume se ajustará fuera de este repositorio.
- **Consecuencias:** T-07 condiciona el controlador por perfil y actualiza el README; T-15 no necesita montar volúmenes para estas rutas en `prod`. No se modifica la lógica de `FileService`, que permanece como bean sin uso en `prod`. Este cambio reduce la superficie pública en `prod` y debe comunicarse al consumidor web.

### A-09 — Logout sin revocación de JWT (D9)

- **Decisión:** conservar el comportamiento actual: `/api/auth/logout` solo limpia el contexto local y el JWT emitido sigue vigente hasta expirar. No se introduce blacklist ni token store.
- **Alternativas consideradas:** revocar tokens con una blacklist en memoria; revocarlos con un token store persistente y limpieza de expirados.
- **Justificación:** preserva contratos y comportamiento observado, y evita ampliar el alcance aprobado con almacenamiento de tokens. T-09 ya contemplaba documentar la no revocación como camino por defecto.
- **Consecuencias:** T-09 puede ejecutarse: quitar el `HttpSecurity` inútil de `AuthServiceImpl`, documentar el comportamiento real en el README y añadir el test de login→logout→reutilización. Cualquier revocación futura requiere una decisión de almacenamiento y una tarea nueva. No se cambian DTOs, endpoints, códigos de respuesta ni lógica de negocio.

### A-10 — Acceso a analítica restringido a `ADMIN` (D4)

- **Decisión:** `/api/analytics/**` exige la autoridad `analytics:read`, asignada exclusivamente al rol `ADMIN`. `CUSTOMER` no recibe ese permiso, por lo que las peticiones anónimas y las de `CUSTOMER` dejan de estar autorizadas.
- **Alternativas consideradas:** conservar `permitAll()`; exigir solo autenticación (`isAuthenticated()`); conceder `analytics:read` también a `CUSTOMER`.
- **Justificación:** los endpoints publican ingresos agregados y distribución de categorías, información de negocio que no debe ser pública; el consumidor web puede adaptarse enviando credenciales de administrador. Se preserva el menor privilegio definido en A-06 para `CUSTOMER`.
- **Consecuencias:** T-10 crea una migración `V3` con el permiso y su asignación a `ADMIN` (11 → 12 permisos y 16 → 17 asignaciones), sustituye los tres `@PreAuthorize("permitAll()")` por `hasAuthority('analytics:read')` y actualiza `SeedEssentialDataTest`. `WebSecurity` y su `anyRequest().permitAll()` no cambian: la restricción se aplica por seguridad de método. Hay que verificar 401 para petición anónima, 403 para `CUSTOMER` autenticado y 200 para `ADMIN`. El cliente Angular que consume métricas deberá ajustarse fuera de este repositorio. No se cambian rutas, DTOs ni códigos de respuesta.

### A-11 — Definición coherente de métricas de analítica (D5)

- **Decisión:** las tres métricas usan solo carritos con `completed=true`, interpretados como carritos cerrados por el pago simulado y **no como pagos reales**. Ingresos: `SUM(ci.quantity * p.price)` agrupado por `YEAR` y `MONTH`, con `year` añadido a `MonthlyRevenueDto`. Top productos: `SUM(ci.quantity)`. Distribución por categorías: `SUM(ci.quantity)` en lugar de `COUNT(ci)`. Las cifras se documentan como una aproximación basada en carritos; se conservan las claves JSON `productName`, `totalSold` y `count` sin renombrarlas.
- **Alternativas consideradas:** mantener la mezcla actual (ingresos completados, top y categorías con todos los carritos); incluir carritos activos en todas las métricas; contar filas de `cart_item` por categoría; renombrar `totalSold` a `totalAdded`.
- **Justificación:** no hay pasarela de pago ni entidad `Order` (A-03), y `completed=true` lo fija `/api/cart/pay/{userId}`; es la aproximación más cercana a una compra disponible y permite un único criterio en las tres consultas. Agrupar por año evita mezclar el mismo mes de ejercicios distintos. Conservar las claves evita romper al consumidor actual.
- **Consecuencias:** T-10 ajusta `AnalyticsRepository`, `MonthlyRevenueDto`, `AnalyticsServiceImpl`, las expectativas de `AnalyticsRepositoryTest` y añade cobertura de servicio y seguridad. El campo `year` es aditivo en v1; en ese momento **D6 seguía pendiente** para el resto de contratos (`producId`, formatos de éxito y posible envelope), y quedó resuelta después como A-17. Las listas vacías siguen traduciéndose en 404 mediante `AnalyticsDataNotFoundException`, caso más frecuente al filtrar por completados. README se actualizará al implementar T-10, no en esta sesión de decisión.

### A-12 — Cantidad al añadir producto existente (D1)

- **Decisión:** conservar la sobrescritura de cantidad. Si el producto ya está en el carrito activo, `CartServiceImpl` mantiene `setQuantity(quantity)`; no se acumula con la cantidad previa.
- **Alternativas consideradas:** acumular `getQuantity() + quantity`; conservar `setQuantity(quantity)`.
- **Justificación:** el commit `2e187bc` cambió deliberadamente de acumular a sobrescribir y A-02 exige preservar el comportamiento observado salvo decisión explícita. No hay evidencia de que el consumidor actual espere acumulación.
- **Consecuencias:** T-11 no modifica la regla de cantidad, mantiene el test de caracterización correspondiente y no cambia DTOs ni respuestas. Cualquier cambio futuro requiere una decisión nueva.

### A-13 — Pago simulado en `/api/cart/pay/{userId}` (D2)

- **Decisión:** conservar el checkout simulado: marcar el carrito activo como `completed=true` y crear un carrito nuevo y vacío. No se añaden entidad `Order`, pasarela de pago, secretos ni endpoints nuevos.
- **Alternativas consideradas:** mantener el cierre de carrito actual; integrar una pasarela real con órdenes persistentes.
- **Justificación:** no hay indicios de pagos ni órdenes en el repositorio y A-03 excluye ampliar el alcance aprobado. A-11 ya documenta que las métricas derivadas de carritos completados son una aproximación, no un pago real.
- **Consecuencias:** T-11 documenta el pago como simulado y preserva el contrato actual. No se crea migración de órdenes ni se introducen dependencias externas.

### A-14 — Limpieza de la fila `Image` (D11)

- **Decisión:** al eliminar un producto y al reemplazar su imagen en `updateProduct`, se borran la fila o las filas de `Image` cuya URL coincida exactamente con la URL anterior de `Product.image`. No se conservan filas como auditoría.
- **Alternativas consideradas:** borrar solo en `deleteProduct`; conservar todas las filas como registro histórico.
- **Justificación:** la tabla `image` no tiene relación con `product` y hoy solo se inserta, por lo que conservarla deja huérfanos y contradice el objetivo de T-12. La coincidencia por URL es el único vínculo disponible sin ampliar el esquema.
- **Consecuencias:** T-12 cubre ambos flujos; si existen varias filas con la misma URL se eliminan todas. No se crea migración, FK ni constraint; basta con un método de repositorio por URL y sus tests.

### A-15 — Orden y fallos del borrado remoto (D12)

- **Decisión:** mantener la eliminación en Cloudinary dentro de la transacción de `ProductServiceImpl`, haciendo explícito el borrado remoto antes del borrado en BD. Si Cloudinary falla, se propaga `DeleteImageException`, se revierten los cambios en BD y se responde `500` con `{status,message,timestamp}` según el mapeo actual.
- **Alternativas consideradas:** confirmar primero el borrado en BD y llamar a Cloudinary después; introducir un outbox con reintentos.
- **Justificación:** preserva el contrato de error existente y evita que un producto desaparezca cuando falla la eliminación remota. La alternativa asíncrona añadiría tablas y procesos fuera del alcance aprobado.
- **Consecuencias:** no se introduce cola ni estado persistente. El mecanismo cubre fallos de Cloudinary, no promete atomicidad distribuida ante un fallo de commit posterior. En ese momento D6 seguía pendiente y no se cambiaron formatos de respuesta; la decisión posterior fue A-17.

### A-16 — Formatos aceptados por `extractPublicId` (D13)

- **Decisión:** `extractPublicId` debe reconocer la URL canónica generada por `uploadFile` y sus variantes con segmentos de transformación, versión (`v...`) y firma (`s--...--`), obteniendo el `publicId` relativo a `cloudinary.folder`, preferiblemente con el helper del SDK de Cloudinary. Si la URL no puede interpretarse, se lanza `DeleteImageException` y no se borra nada.
- **Alternativas consideradas:** aceptar solo la URL canónica; omitir el borrado remoto cuando no se pueda interpretar la URL.
- **Justificación:** el parser actual puede extraer un `publicId` incorrecto y, como `getOptions` añade la carpeta, podría borrar otro objeto. Fallar explícitamente es más seguro que borrar de forma silenciosa.
- **Consecuencias:** T-12 añade tests para los formatos acordados y para una URL inválida; se conserva el `500` actual de `DeleteImageException` y no se cambian contratos.

### A-17 — Contratos de v1 y estandarización futura en V2 (D6)

- **Decisión:** conservar los contratos actuales de `/api/...` —`producId`, códigos de éxito mezclados, formatos directos, serialización de `PageImpl` y cuerpo de errores `{status,message,timestamp}`— y documentarlos tal como son en T-13. La estandarización se hará en una superficie **V2** separada, propuesta como T-20, no en v1 ni dentro de T-13.
- **Alternativas consideradas:** conservar y documentar v1; estandarizar directamente en v1; estandarizar en `/api/v2` desde T-13.
- **Justificación:** el usuario quiere estandarizar como buena práctica, pero aún no están definidos el envelope, la paginación, el renombrado de `producId` ni la migración del consumidor Angular. Cambiar v1 ahora rompería contratos caracterizados sin una ruta de migración acordada.
- **Consecuencias:** T-13 queda limitada a OpenAPI, documentación y CORS; no cambia `producId`, códigos, formatos ni paginación. T-19 solo tendría sentido en v1 si demuestra un JSON idéntico; si el formato debe cambiar, se absorbe en T-20. T-20 queda como propuesta no aprobada ni contabilizada en el total de 17 tareas. El campo aditivo `year` de A-11 se conserva. No se modifica código en esta sesión de decisión.

### A-18 — CORS parametrizado y fail-closed en `prod`

- **Decisión:** configurar los orígenes permitidos mediante `CORS_ALLOWED_ORIGINS`, una lista separada por comas. Los perfiles `dev` y `test` usan `http://localhost:4200` como valor por defecto; `prod` no tiene valor por defecto y la aplicación debe fallar en el arranque si la variable falta o si contiene `*`. T-13 hará explícitos los headers de petición `Authorization` y `Content-Type`, mantendrá los métodos actuales (`HEAD`, `GET`, `PUT`, `POST`, `DELETE`, `PATCH`), expondrá `Location` y dejará `allowCredentials=false` porque la autenticación es Bearer, no cookie.
- **Alternativas consideradas:** conservar el valor por defecto `*` de la redacción inicial de esta decisión; fijar una lista literal en código; restringir por perfil sin variable de entorno; mantener `*` en `allowedHeaders` sin declarar `Authorization`.
- **Justificación:** el usuario no puede aportar aún los dominios definitivos, pero externalizarlos es buena práctica. Un default global `*` sería fail-open: si nadie configura entorno en `prod`, la API quedaría abierta a cualquier origen sin aviso. `http://localhost:4200` cubre el consumidor Angular conocido y conserva tests herméticos; exigir la variable en `prod` obliga a decidir los orígenes reales antes de desplegar. `Authorization` deja de estar implícito y `Location` no pertenece a los headers CORS “safelisted”, por lo que hoy un frontend de otro origen no puede leerlo aunque `POST /api/product-categories` lo devuelve.
- **Consecuencias:** la implementación usará el valor por defecto solo en `dev`/`test` y exigirá la variable en `prod`, rechazando `*`; los tests que arranquen el contexto con perfil `prod` deberán aportar un valor dummy. El README documentará la variable, el separador por comas, los defaults de `dev`/`test` y la prohibición de `*` en `prod`. Esta redacción sustituye la inicial con valor por defecto `*` y quedó corregida el 2026-11-28, antes de ejecutar T-13. No se modifica `WebSecurity`, `anyRequest().permitAll()` ni los `@PreAuthorize`. No se modifica código en esta sesión de decisión.

### A-19 — Swagger/OpenAPI público por ahora

- **Decisión:** habilitar `/swagger-ui/index.html` y `/v3/api-docs` sin restricción por perfil ni por autoridad mientras no se decida lo contrario.
- **Alternativas consideradas:** público solo en `dev`, `test` y `metrics`, siguiendo el criterio de A-08; deshabilitarlo en `prod`; protegerlo con una autoridad específica.
- **Justificación:** es coherente con el `anyRequest().permitAll()` actual y con una UI que solo publica documentación; no existe una autoridad previa para las rutas de Swagger. El usuario eligió mantenerlo público “por ahora”.
- **Consecuencias:** T-13 configurará el esquema Bearer JWT para probar endpoints protegidos desde la UI y dejará las rutas de documentación accesibles en todos los perfiles. Queda registrada para revisión futura la conveniencia de restringir o deshabilitar Swagger en `prod`. No se cambian endpoints de negocio, DTOs ni reglas de autorización. No se modifica código en esta sesión de decisión.

### A-20 — Carrito activo único por usuario (D10)

- **Decisión:** garantizar en base de datos que cada usuario tenga como máximo un carrito no completado. Se añadirá una migración nueva `V4`, sin editar `V1`–`V3`, con una columna generada que valga `user_id` cuando `completed = 0` y `NULL` en caso contrario, más un índice `UNIQUE` sobre esa columna. Los duplicados existentes se limpiarán conservando el carrito activo más antiguo de cada usuario y marcando los demás como `completed=true`, sin borrar filas de `cart_item`. Si se intenta crear un segundo carrito activo, la API devolverá un error controlado `409` con el cuerpo `{status, message, timestamp}` mediante `GlobalExceptionHandler`.
- **Alternativas consideradas:** mantener la convención actual del servicio sin constraint; índice parcial nativo (no soportado por MySQL 8); tabla separada de carrito activo, más invasiva porque obligaría a cambiar `createCart`, `pay` y el modelo de entidades; borrar los carritos duplicados o fusionar sus items.
- **Justificación:** el usuario considera buena práctica aplicar el constraint en BD. La columna generada funciona en MySQL 8 y en H2, mantiene `ddl-auto=validate` y evita tocar migraciones ya aplicadas. Conservar el carrito más antiguo y marcar los otros como completados preserva el historial y no destruye items; la fusión de items exigiría una regla de negocio nueva no aprobada. Un `409` controlado es preferible a dejar que la violación del índice se convierta en un `500` genérico.
- **Consecuencias:** esta decisión es una excepción explícita a A-17: introduce un nuevo código de error en v1. No cambia la sobrescritura de cantidad (A-12), el pago simulado (A-13) ni el bloqueo de `ADMIN` (A-07). `processPaymentCart` debe marcar el carrito anterior como completado antes de crear el nuevo dentro de la misma transacción. La ejecución se registró como **T-22** y debe hacerse antes de T-20. No se modifica código en esta sesión de decisión.

### A-21 — Clasificación de los POST sin recurso propio en V2 (T-20)

- **Decisión:** en `/api/v2`, `POST /auth/logout` y `POST /cart/pay/{userId}` devuelven `204` sin cuerpo; `POST /cart/add-product` devuelve `201` con `{ "data": ... }` y cabecera `Location` al carrito del usuario. El usuario lo confirmó el 2026-11-29.
- **Alternativas consideradas:** devolver `200` en los tres casos; devolver `201` en los tres; tratar `pay` como actualización con `200` y cuerpo.
- **Justificación:** `logout` y `pay` son acciones que no crean un recurso direccionable, por lo que `204` evita un cuerpo vacío clasificado como éxito con representación. `add-product` sí crea un ítem en el carrito y encaja con la regla aprobada de `201 + body + Location`; el `Location` apunta al carrito porque no existe una ruta V2 para un ítem individual.
- **Consecuencias:** v1 no cambia: `/api/auth/logout` sigue respondiendo `200` sin cuerpo y `/api/cart/add-product` sigue respondiendo `200` con su cuerpo directo. No se revoca el JWT en logout (A-09) ni se introduce pago real (A-13). La decisión se aplica solo a T-20 y queda congelada en los tests de contrato V2 y en el README.

### A-22 — Corrección de `producId` a `productId` en v1 (excepción a A-17)

- **Decisión:** corregir en v1 el nombre JSON `producId` a `productId`, con ruptura seca: sin alias temporal ni periodo de convivencia. El cambio afecta solo a la serialización de la entidad `Product` en `POST /api/cart/add-product` y `GET /api/cart/{userId}`; la columna de base de datos sigue siendo `id` y no requiere migración. V2 conserva `id` y no incorpora `productId`. El usuario aprobó la excepción el 2026-11-29 y la ejecución se registró como T-24.
- **Alternativas consideradas:** conservar `producId` según A-17; emitir `producId` y `productId` durante una transición; renombrar a `id` para igualar v1 y V2.
- **Justificación:** `producId` es una errata del contrato heredado que el usuario considera inaceptable. Una transición dual mantendría la errata visible y añadiría complejidad sin fecha de retirada acordada; `productId` corrige el typo conservando el estilo de los DTOs de carrito, mientras que `id` ampliaría el cambio más allá de la errata.
- **Consecuencias:** excepción explícita a A-17: esos dos cuerpos de carrito de v1 dejan de ser idénticos byte a byte. No cambian códigos de estado, `@PreAuthorize`, cuerpo de errores ni el JSON paginado congelado por T-19. El consumidor Angular debe migrarse fuera de este repositorio antes del despliegue. En la sesión de decisión solo se documentó, sin modificar código ni README; T-24 quedó aprobada y fue ejecutada y verificada el 2026-11-29 (detalle en `PROJECT_PROGRESS.md`).

### A-23 — Soporte de prueba manual con datos demo solo en `dev`

- **Decisión:** permitir la prueba manual con dos cuentas sembradas directamente en base de datos: `cliente.demo@ferreclick.test` / `Cliente123` con rol `CUSTOMER`, y `admin.demo@ferreclick.test` / `Admin123` con rol `ADMIN`, ambas con contraseña BCrypt. Un script `scripts/dev-demo-seed.sql`, idempotente y ejecutado manualmente después de arrancar con el perfil `dev`, insertará categorías, productos con URLs de imagen de ejemplo, enlaces producto↔categoría, un carrito activo por usuario y varios carritos completados con fechas repartidas para que `analytics` tenga datos coherentes. La guía de arranque, login, uso desde Swagger y comprobaciones por rol se documentará en `README.md`. No se crea ninguna migración nueva: Flyway permanece en `V4`; no cambian `test`, `prod`, contratos ni lógica de negocio.
- **Alternativas consideradas:** un `CommandLineRunner` activado por una propiedad de desarrollo; un endpoint para promover usuarios a `ADMIN`; una migración `V5` con datos demo.
- **Justificación:** A-07 mantiene el bloqueo de `ADMIN` en el registro público, así que hace falta manipulación controlada de datos para probar ese rol. Sembrar por SQL evita añadir código, superficie HTTP o banderas de perfil, y evita depender de Cloudinary para generar productos de ejemplo. Los datos demo no deben mezclarse con migraciones ni con perfiles automatizados.
- **Consecuencias:** T-25 quedó ejecutada y verificada el 2026-11-29: se creó el script idempotente y la sección de prueba manual en el README, sin tocar código, migraciones ni perfiles automatizados. El alta de productos por API con `ADMIN` seguirá exigiendo credenciales reales de Cloudinary o un stub; el seed cubre el resto del flujo. La verificación confirmó el login de ambos roles, el `403` de `CUSTOMER` en productos/categorías/analítica y el acceso de `ADMIN`, además de `clean verify` en verde y Flyway en `V4`. Queda pendiente de commit, fusión y push, que requieren autorización explícita.

## 3. Recomendaciones técnicas adoptadas en el plan

Estas recomendaciones forman parte del plan aprobado, pero aún no están ejecutadas. Pueden ajustarse si la ejecución aporta evidencia contraria, sin cambiar el alcance aprobado.

### R-01 — Flyway con baseline y seed esencial (T-04, T-05)

- **Recomendación:** sustituir la dependencia implícita de `ddl-auto=update` por migraciones versionadas; sembrar roles y permisos; usar `validate` en prod/test tras la transición.
- **Alternativas:** mantener `ddl-auto=update` con `data.sql`; no hacer nada y documentar la configuración manual.
- **Justificación:** actualmente una instalación nueva no puede registrar usuarios ni autorizar; `data.sql` sin constraints únicos no es idempotente de forma fiable.
- **Consecuencias:** hay que revisar `V1` contra BDs existentes antes de activar `validate`; la matriz de permisos quedó definida en A-06.

### R-02 — Perfil `test` hermético con H2 (T-02)

- **Recomendación:** H2 en memoria, propiedades dummy para Cloudinary/JWT/folders y mock de `ICloudinaryService`.
- **Alternativas:** exigir MySQL real en CI; usar Testcontainers MySQL desde el inicio.
- **Justificación:** `contextLoads` hoy depende de MySQL y ocho variables; sin aislamiento no puede existir CI estable.
- **Consecuencias:** posible desvío H2/MySQL, mitigado con `JPQL` y con T-06; Testcontainers queda como capa opcional.

### R-03 — Docker multi-stage y Compose con MySQL (T-14, T-15)

- **Recomendación:** imagen JRE 17 no root, `.dockerignore`, Compose con `db` + `app`, healthcheck, volumen y `.env.example`.
- **Alternativas:** ejecutar solo con Java local y MySQL del host.
- **Justificación:** las variables y rutas absolutas actuales atan el sistema al entorno original.
- **Consecuencias:** hay que gestionar secretos vía `.env` —ignorado por Git— y decidir el destino de los endpoints de métricas (D7).

### R-04 — CI sin despliegue (T-16)

- **Recomendación:** GitHub Actions para PR y `main` con `./mvnw -B -ntp clean verify` y `docker build` sin push.
- **Alternativas:** incluir publicación de imágenes o despliegue.
- **Justificación:** el objetivo aprobado es Continuous Integration, no Continuous Delivery/Deployment.
- **Consecuencias:** ningún step de CI debe requerir secretos de Cloudinary ni MySQL externo.

### R-05 — OpenAPI sin cambiar contratos (T-13)

- **Recomendación:** añadir `springdoc-openapi-starter-webmvc-ui`, documentar el contrato real y ajustar CORS; no introducir envelope global.
- **Alternativas:** estandarizar respuestas de inmediato; no documentar API.
- **Justificación:** hay un consumidor Angular externo y el contrato actual incluye particularidades como `producId`.
- **Consecuencias:** la documentación reflejará irregularidades de v1 porque A-17 autoriza conservarlas; la estandarización se valorará en T-20 para V2. A-18 y A-19 fijan CORS y la visibilidad de Swagger para T-13.

### R-06 — Correcciones puntuales y logging por defecto (T-08..T-12)

- **Recomendación:** corregir filtro JWT, logout documentado, analítica, carrito e imágenes con cambios pequeños; no refactorizar `GlobalExceptionHandler` ni `FileService` en este plan.
- **Alternativas:** refactor masivo de servicios y excepciones; añadir configuración de logging.
- **Justificación:** las clases grandes no son el riesgo principal frente a la falta de reproducibilidad y de tests.
- **Consecuencias:** quedan mejoras P3 explícitamente fuera del alcance: logging, nombres mixtos y limpieza de duplicación no crítica.

## 4. Decisiones pendientes

Las opciones y recomendaciones de esta sección son **propuestas**, no decisiones tomadas.

| ID | Pregunta concreta | Opciones | Recomendación provisional | Consecuencia si no se resuelve | Estado |
|---|---|---|---|---|---|
| D1 | ¿La cantidad al añadir un producto existente debe sobrescribirse o acumularse? | Conservar `setQuantity(quantity)`; acumular `getQuantity() + quantity` | Resuelta por A-12: conservar sobrescritura | T-11 mantiene la regla y el test de caracterización | Resuelta el 2026-11-28 |
| D2 | ¿`/api/cart/pay/{userId}` es un checkout simulado o debe integrar pasarela/órdenes? | Mantener cierre de carrito + nuevo carrito; añadir pasarela y `Order` | Resuelta por A-13: mantener simulado | T-11 documenta el pago como simulado | Resuelta el 2026-11-28 |
| D3 | ¿Cuál es la matriz exacta de permisos por `CUSTOMER` y `ADMIN`? | Permisos mínimos por rol; `ADMIN` con todos; matriz personalizada | Resuelta por A-06 | T-05 ya puede definir asignaciones definitivas | Resuelta el 2026-11-28 |
| D4 | ¿`/api/analytics/**` debe seguir siendo público? | `permitAll()`; exigir autoridad; exigir solo autenticación | Resuelta por A-10 | T-10 añade `analytics:read` solo para `ADMIN` | Resuelta el 2026-11-28 |
| D5 | ¿“Top productos/categorías” mide lo añadido al carrito o lo comprado? ¿Las categorías cuentan filas o unidades? | Incluir carritos activos; solo completados; `COUNT(ci)` vs `SUM(ci.quantity)` | Resuelta por A-11 | T-10 unifica criterios, añade año y documenta la aproximación | Resuelta el 2026-11-28 |
| D6 | ¿Conservar `producId` y respuestas de éxito actuales o introducir envelope estandarizado? | Conservar; estandarizar en `/api/v2`; estandarizar en v1 | Resuelta por A-17: conservar v1 y documentarlo; cualquier envelope solo en V2 (T-20 propuesta) | T-13 documenta formatos sin cambiarlos | Resuelta el 2026-11-28 |
| D7 | ¿Conservar `/api/contar-lineas*` en producción? | Mantener; mover a perfil `dev`/`metrics`; eliminar | Resuelta por A-08 | T-15 no monta volúmenes para estas rutas en `prod` | Resuelta el 2026-11-28 |
| D8 | ¿Debe permitirse registro con rol `ADMIN`? | Bloqueo actual; creación controlada por otro flujo; registro abierto | Resuelta por A-07 | T-05/T-11 mantienen la política heredada | Resuelta el 2026-11-28 |
| D9 | ¿El logout debe revocar el JWT o solo limpiar el contexto local? | Documentar no revocación; añadir blacklist/token store | Resuelta por A-09 | T-09 documenta la no revocación y elimina la configuración inútil | Resuelta el 2026-11-28 |
| D10 | ¿Debe garantizarse un único carrito activo por usuario a nivel de base de datos? | Mantener la convención actual del servicio; índice parcial/generated column; tabla separada de carrito activo | Resuelta por A-20: columna generada + índice `UNIQUE` en `V4`, limpieza sin borrar items y error `409` controlado | Implementación en T-22; el resto del comportamiento de carrito se conserva | Resuelta el 2026-11-29 como A-20 |
| D11 | ¿Se elimina la fila `Image` al borrar producto o al reemplazar imagen? | Borrar en ambos flujos; solo en `deleteProduct`; conservar filas | Resuelta por A-14: borrar en ambos por URL exacta | T-12 cubre `deleteProduct` y `updateProduct` | Resuelta el 2026-11-28 |
| D12 | ¿Qué ocurre si falla Cloudinary al borrar una imagen? | Borrado remoto en transacción con rollback; confirmar BD primero; outbox con reintentos | Resuelta por A-15: remoto en transacción, rollback y `500` | T-12 mantiene el mapeo de errores actual | Resuelta el 2026-11-28 |
| D13 | ¿Qué formatos de URL acepta `extractPublicId`? | Canónica y variantes; solo canónica; omitir borrado si falla el parseo | Resuelta por A-16: canónica + transformación/versión/firma, fallo explícito | T-12 añade tests del parser y evita borrados erróneos | Resuelta el 2026-11-28 |

> D9 no estaba numerado en el plan original: T-09 hacía referencia a una “decisión pendiente sobre logout” sin ID. Se registra aquí para darle seguimiento sin eliminar ni renombrar D1–D8. Quedó resuelta el 2026-11-28 como A-09.

> D10 se creó el 2026-11-28 al resolver D1/D2. T-11 dejó explícitamente fuera el constraint de carrito activo único: hoy no existe en `V1` y `getActiveCart()` solo toma el primer carrito no completado con `findFirst()`. El 2026-11-29 se resolvió como A-20: migración `V4`, conservación del carrito activo más antiguo, marcado de los duplicados como completados sin borrar items y `409` controlado ante un segundo carrito activo.

> D11, D12 y D13 se crearon el 2026-11-28 al preparar T-12. No estaban numeradas en el plan original; quedaron resueltas como A-14, A-15 y A-16 antes de modificar código.

> D6 quedó resuelta el 2026-11-28 como A-17, antes de iniciar T-13. El usuario eligió conservar los contratos de v1 y estandarizar en una V2 futura, aprobada después como T-20.

> A-22, aprobada el 2026-11-29, es una excepción posterior a A-17: corrige `producId` a `productId` en v1 con ruptura seca y se ejecutará en T-24. No reactiva D6 ni modifica la superficie V2 acordada en T-20.

> A-18 y A-19 son decisiones nuevas del 2026-11-28 para T-13: CORS parametrizado por `CORS_ALLOWED_ORIGINS` con default `http://localhost:4200` en `dev`/`test` y sin valor por defecto en `prod`, donde `*` está prohibido; Swagger/OpenAPI queda público por ahora. A-18 se revisó antes de ejecutar T-13 para evitar un default fail-open. A-20 resuelve D10 el 2026-11-29 y no sustituye a A-18 ni a A-19.

## 5. Historial de decisiones

| Fecha | Registro |
|---|---|
| 2026-11-28 | Aprobación del análisis y del plan. Se registran A-01..A-05, R-01..R-06 y D1–D9. No se resuelve ninguna decisión pendiente. |
| 2026-11-28 | El usuario aprueba D3 con la matriz `CUSTOMER` 5 permisos / `ADMIN` 11 permisos. Se registra como A-06; D3 pasa a estado resuelta. |
| 2026-11-28 | El usuario aprueba D8: conservar el bloqueo de `ADMIN` en el registro público. Se registra como A-07; D8 pasa a estado resuelta. |
| 2026-11-28 | El usuario aprueba D7: mover `/api/contar-lineas*` a los perfiles `dev`/`metrics`, sabiendo que el cliente web se ajustará después. Se registra como A-08; D7 pasa a estado resuelta. |
| 2026-11-28 | El usuario aprueba D9: logout sin revocación; el JWT sigue vigente hasta expirar y no se añade token store. Se registra como A-09; D9 pasa a estado resuelta. Sin cambios de código. |
| 2026-11-28 | El usuario aprueba D4: `/api/analytics/**` exige `analytics:read` solo para `ADMIN`. Se registra como A-10; D4 pasa a estado resuelta. Sin cambios de código. |
| 2026-11-28 | El usuario aprueba D5: todas las métricas usan carritos completados como aproximación, ingresos por mes/año y categorías por unidades, conservando las claves JSON. Se registra como A-11; D5 pasa a estado resuelta. D6 sigue pendiente. Sin cambios de código. |
| 2026-11-28 | El usuario aprueba D1 y D2: conservar la sobrescritura de cantidad y mantener el pago simulado. Se registran como A-12 y A-13. T-11 queda desbloqueada sin cambios de reglas de negocio. |
| 2026-11-28 | Se crea D10 para el constraint de carrito activo único y se acuerda dejarlo fuera de T-11. Sigue pendiente; no se modifica código ni esquema. |
| 2026-11-28 | El usuario aprueba D11, D12 y D13: limpieza de `Image` en borrado y reemplazo, borrado remoto dentro de la transacción con rollback y `500`, y parser con transformaciones/versión/firma con fallo explícito. Se registran como A-14, A-15 y A-16. T-12 queda desbloqueada; solo documentación, sin código. |
| 2026-11-28 | El usuario resuelve D6: conservar contratos de v1 y estandarizar en V2 como tarea separada (A-17, T-20 propuesta). Además decide parametrizar CORS con `CORS_ALLOWED_ORIGINS` (A-18) y mantener Swagger/OpenAPI público por ahora (A-19). Solo documentación; T-13 queda desbloqueada sin cambiar contratos. |
| 2026-11-28 | A-18 se revisa antes de ejecutar T-13: se descarta el default global `*`; `dev`/`test` usan `http://localhost:4200` y `prod` exige orígenes explícitos sin comodín. T-13 queda con política CORS fail-closed. Solo documentación. |
| 2026-11-29 | El usuario aprueba D10 y se registra como A-20: constraint de carrito activo único en `V4` mediante columna generada e índice único, limpieza conservando el carrito más antiguo sin borrar items, y `409` controlado al crear un segundo carrito activo. No quedan decisiones pendientes. Sin cambios de código. |
| 2026-11-29 | El usuario confirma A-21: `logout` y `pay` devuelven `204` sin cuerpo en V2 y `add-product` devuelve `201` con cuerpo y `Location` al carrito. Clasificación aplicada en T-20; v1 no cambia. |
| 2026-11-29 | El usuario solicita una excepción a A-17 y aprueba A-22: corregir `producId` a `productId` en v1 con ruptura seca, sin alias temporal, afectando solo a `POST /api/cart/add-product` y `GET /api/cart/{userId}`. V2 mantiene `id`. En esa sesión solo se documentó el proceso; T-24 fue ejecutada y verificada posteriormente el mismo día. |
| 2026-11-29 | El usuario aprueba A-23: soporte de prueba manual mediante un script SQL de datos demo solo en `dev`, con un usuario `CUSTOMER` y otro `ADMIN`, categorías, productos, carritos y analítica coherente; sin migraciones nuevas, sin cambios de contrato y sin tocar `test`/`prod`. Se registra T-25 como aprobada; en esa sesión solo se documentó el acuerdo. |
| 2026-11-29 | T-25 ejecutada y verificada: `scripts/dev-demo-seed.sql` y guía de prueba manual en `README.md`, probados contra MySQL 8 con ambos roles y con `clean verify` en verde. Sin código ni migraciones nuevas; pendiente de commit, fusión y push. |
