-- Datos demo SOLO para prueba manual con el perfil `dev` (A-23 / T-25).
-- NO es una migración Flyway: ejecutar a mano DESPUÉS de arrancar la app,
-- cuando V1..V4 ya crearon el esquema y sembraron roles y permisos.
-- Idempotente: usa claves naturales (email, name, fecha de carrito) en lugar
-- de IDs fijos, por lo que puede reejecutarse sin duplicar filas.
--
-- Uso:
--   mysql -h127.0.0.1 -uroot -proot db_hyt3 < scripts/dev-demo-seed.sql
--
-- Contraseñas (BCrypt):
--   cliente.demo@ferreclick.test / Cliente123 -> CUSTOMER
--   admin.demo@ferreclick.test   / Admin123   -> ADMIN
-- El registro público sigue rechazando ADMIN (A-07); este script es la vía
-- controlada para crear esa cuenta en desarrollo.

SET NAMES utf8mb4;

-- ---------------------------------------------------------------------------
-- 1. Usuarios de demostración
-- ---------------------------------------------------------------------------

INSERT INTO user (name, username, email, password, role_id, enabled,
                  account_expired, account_locked, credentials_expired)
SELECT seed.name, seed.username, seed.email, seed.password, r.id, 1, 0, 0, 0
FROM (
    SELECT 'Ana Cliente' AS name,
           'ana.cliente' AS username,
           'cliente.demo@ferreclick.test' AS email,
           '$2b$10$qUeDwGkOj8gReY9TOEnvIOHaxS6WMNmw09aICtYM3xmfvZJFaqVBG' AS password,
           'CUSTOMER' AS role_name
    UNION ALL
    SELECT 'Carlos Administrador',
           'carlos.admin',
           'admin.demo@ferreclick.test',
           '$2b$10$7gBK2/V9XhqvfOV/R1PNd.aC6JzrF277vEM2rPlnGlZ0kTLgI6dEK',
           'ADMIN'
) AS seed
JOIN role r ON r.name = seed.role_name
WHERE NOT EXISTS (
    SELECT 1 FROM user existing WHERE existing.email = seed.email
);

SET @customer_id = (SELECT id FROM user WHERE email = 'cliente.demo@ferreclick.test' LIMIT 1);
SET @admin_id = (SELECT id FROM user WHERE email = 'admin.demo@ferreclick.test' LIMIT 1);

-- ---------------------------------------------------------------------------
-- 2. Categorías
-- ---------------------------------------------------------------------------

INSERT INTO product_category (name, description)
SELECT seed.name, seed.description
FROM (
    SELECT 'Herramientas manuales' AS name,
           'Martillos, destornilladores y herramientas de uso general.' AS description
    UNION ALL SELECT 'Pinturas y acabados',
                     'Pinturas, rodillos y accesorios para acabados.'
    UNION ALL SELECT 'Fontanería',
                     'Tuberías, válvulas y conexiones.'
    UNION ALL SELECT 'Electricidad',
                     'Cableado, interruptores y material eléctrico.'
    UNION ALL SELECT 'Seguridad y EPP',
                     'Guantes, gafas y equipos de protección personal.'
) AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM product_category existing WHERE existing.name = seed.name
);

-- ---------------------------------------------------------------------------
-- 3. Productos con imágenes de ejemplo (no requiere Cloudinary)
-- ---------------------------------------------------------------------------

INSERT INTO product (name, description, image, price)
SELECT seed.name, seed.description, seed.image, seed.price
FROM (
    SELECT 'Martillo de carpintero 16 oz' AS name,
           'Martillo de acero con mango de fibra de vidrio, 16 onzas.' AS description,
           'https://placehold.co/600x400/png?text=Martillo' AS image,
           12.50 AS price
    UNION ALL SELECT 'Destornillador Phillips #2',
                     'Destornillador con punta Phillips #2 y mango antideslizante.',
                     'https://placehold.co/600x400/png?text=Destornillador',
                     3.20
    UNION ALL SELECT 'Taladro percutor 750W',
                     'Taladro percutor con mandril de 13 mm y 750 W de potencia.',
                     'https://placehold.co/600x400/png?text=Taladro',
                     89.90
    UNION ALL SELECT 'Pintura látex blanca 1 L',
                     'Pintura látex mate blanca, rendimiento estimado de 12 m2 por litro.',
                     'https://placehold.co/600x400/png?text=Pintura',
                     14.95
    UNION ALL SELECT 'Rodillo de espuma 9"',
                     'Rodillo de espuma de 9 pulgadas para pintura látex.',
                     'https://placehold.co/600x400/png?text=Rodillo',
                     4.50
    UNION ALL SELECT 'Tubería PVC 1/2" x 3 m',
                     'Tubería rígida de PVC de 1/2 pulgada y 3 metros de longitud.',
                     'https://placehold.co/600x400/png?text=PVC',
                     6.80
    UNION ALL SELECT 'Válvula de bola 1/2"',
                     'Válvula de bola de latón de 1/2 pulgada con palanca.',
                     'https://placehold.co/600x400/png?text=Valvula',
                     9.30
    UNION ALL SELECT 'Cable THW 12 AWG x 30 m',
                     'Cobre THW calibre 12, rollo de 30 metros, 600 V.',
                     'https://placehold.co/600x400/png?text=Cable',
                     42.00
    UNION ALL SELECT 'Interruptor doble',
                     'Interruptor doble de 10 A para instalación empotrada.',
                     'https://placehold.co/600x400/png?text=Interruptor',
                     5.60
    UNION ALL SELECT 'Guantes de nitrilo talla M',
                     'Par de guantes de nitrilo talla M, resistentes a aceites y disolventes.',
                     'https://placehold.co/600x400/png?text=Guantes',
                     7.90
) AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM product existing WHERE existing.name = seed.name
);

-- ---------------------------------------------------------------------------
-- 4. Asociaciones producto <-> categoría
-- ---------------------------------------------------------------------------

INSERT INTO product_product_category (category_id, product_id)
SELECT c.id, p.id
FROM (
    SELECT 'Herramientas manuales' AS category_name, 'Martillo de carpintero 16 oz' AS product_name
    UNION ALL SELECT 'Herramientas manuales', 'Destornillador Phillips #2'
    UNION ALL SELECT 'Herramientas manuales', 'Taladro percutor 750W'
    UNION ALL SELECT 'Pinturas y acabados', 'Pintura látex blanca 1 L'
    UNION ALL SELECT 'Pinturas y acabados', 'Rodillo de espuma 9"'
    UNION ALL SELECT 'Fontanería', 'Tubería PVC 1/2" x 3 m'
    UNION ALL SELECT 'Fontanería', 'Válvula de bola 1/2"'
    UNION ALL SELECT 'Electricidad', 'Cable THW 12 AWG x 30 m'
    UNION ALL SELECT 'Electricidad', 'Interruptor doble'
    UNION ALL SELECT 'Seguridad y EPP', 'Guantes de nitrilo talla M'
) AS seed
JOIN product_category c ON c.name = seed.category_name
JOIN product p ON p.name = seed.product_name
WHERE NOT EXISTS (
    SELECT 1 FROM product_product_category ppc
    WHERE ppc.category_id = c.id AND ppc.product_id = p.id
);

-- ---------------------------------------------------------------------------
-- 5. Carritos activos (uno por usuario; V4 garantiza la unicidad)
-- ---------------------------------------------------------------------------

INSERT INTO cart (completed, created_date, user_id)
SELECT FALSE, NOW(), @customer_id
WHERE @customer_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cart c
      WHERE c.user_id = @customer_id AND c.completed = FALSE
  );

INSERT INTO cart (completed, created_date, user_id)
SELECT FALSE, NOW(), @admin_id
WHERE @admin_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cart c
      WHERE c.user_id = @admin_id AND c.completed = FALSE
  );

SET @customer_active_cart = (
    SELECT id FROM cart
    WHERE user_id = @customer_id AND completed = FALSE
    ORDER BY id LIMIT 1
);
SET @admin_active_cart = (
    SELECT id FROM cart
    WHERE user_id = @admin_id AND completed = FALSE
    ORDER BY id LIMIT 1
);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @customer_active_cart, p.id, 2
FROM product p
WHERE p.name = 'Martillo de carpintero 16 oz'
  AND @customer_active_cart IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cart_item ci
      WHERE ci.cart_id = @customer_active_cart AND ci.product_id = p.id
  );

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @customer_active_cart, p.id, 1
FROM product p
WHERE p.name = 'Pintura látex blanca 1 L'
  AND @customer_active_cart IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cart_item ci
      WHERE ci.cart_id = @customer_active_cart AND ci.product_id = p.id
  );

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @admin_active_cart, p.id, 1
FROM product p
WHERE p.name = 'Taladro percutor 750W'
  AND @admin_active_cart IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cart_item ci
      WHERE ci.cart_id = @admin_active_cart AND ci.product_id = p.id
  );

-- ---------------------------------------------------------------------------
-- 6. Carritos completados del cliente para poblar analítica por meses
-- ---------------------------------------------------------------------------

INSERT INTO cart (completed, created_date, user_id)
SELECT TRUE, d.created_date, @customer_id
FROM (
    SELECT '2026-06-15 10:15:00' AS created_date
    UNION ALL SELECT '2026-07-20 16:30:00'
    UNION ALL SELECT '2026-08-10 09:45:00'
    UNION ALL SELECT '2026-09-05 11:00:00'
    UNION ALL SELECT '2026-10-12 18:20:00'
    UNION ALL SELECT '2026-11-18 12:05:00'
) AS d
WHERE @customer_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM cart c
      WHERE c.user_id = @customer_id
        AND c.completed = TRUE
        AND c.created_date = d.created_date
  );

SET @cart_jun = (SELECT id FROM cart WHERE user_id = @customer_id AND completed = TRUE AND created_date = '2026-06-15 10:15:00' LIMIT 1);
SET @cart_jul = (SELECT id FROM cart WHERE user_id = @customer_id AND completed = TRUE AND created_date = '2026-07-20 16:30:00' LIMIT 1);
SET @cart_aug = (SELECT id FROM cart WHERE user_id = @customer_id AND completed = TRUE AND created_date = '2026-08-10 09:45:00' LIMIT 1);
SET @cart_sep = (SELECT id FROM cart WHERE user_id = @customer_id AND completed = TRUE AND created_date = '2026-09-05 11:00:00' LIMIT 1);
SET @cart_oct = (SELECT id FROM cart WHERE user_id = @customer_id AND completed = TRUE AND created_date = '2026-10-12 18:20:00' LIMIT 1);
SET @cart_nov = (SELECT id FROM cart WHERE user_id = @customer_id AND completed = TRUE AND created_date = '2026-11-18 12:05:00' LIMIT 1);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_jun, p.id, 1 FROM product p
WHERE p.name = 'Taladro percutor 750W' AND @cart_jun IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_jun AND ci.product_id = p.id);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_jun, p.id, 2 FROM product p
WHERE p.name = 'Guantes de nitrilo talla M' AND @cart_jun IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_jun AND ci.product_id = p.id);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_jul, p.id, 3 FROM product p
WHERE p.name = 'Pintura látex blanca 1 L' AND @cart_jul IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_jul AND ci.product_id = p.id);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_jul, p.id, 2 FROM product p
WHERE p.name = 'Rodillo de espuma 9"' AND @cart_jul IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_jul AND ci.product_id = p.id);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_aug, p.id, 4 FROM product p
WHERE p.name = 'Tubería PVC 1/2" x 3 m' AND @cart_aug IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_aug AND ci.product_id = p.id);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_aug, p.id, 2 FROM product p
WHERE p.name = 'Válvula de bola 1/2"' AND @cart_aug IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_aug AND ci.product_id = p.id);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_sep, p.id, 1 FROM product p
WHERE p.name = 'Cable THW 12 AWG x 30 m' AND @cart_sep IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_sep AND ci.product_id = p.id);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_sep, p.id, 3 FROM product p
WHERE p.name = 'Interruptor doble' AND @cart_sep IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_sep AND ci.product_id = p.id);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_oct, p.id, 2 FROM product p
WHERE p.name = 'Martillo de carpintero 16 oz' AND @cart_oct IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_oct AND ci.product_id = p.id);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_oct, p.id, 5 FROM product p
WHERE p.name = 'Destornillador Phillips #2' AND @cart_oct IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_oct AND ci.product_id = p.id);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_nov, p.id, 4 FROM product p
WHERE p.name = 'Guantes de nitrilo talla M' AND @cart_nov IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_nov AND ci.product_id = p.id);

INSERT INTO cart_item (cart_id, product_id, quantity)
SELECT @cart_nov, p.id, 2 FROM product p
WHERE p.name = 'Pintura látex blanca 1 L' AND @cart_nov IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM cart_item ci WHERE ci.cart_id = @cart_nov AND ci.product_id = p.id);

-- ---------------------------------------------------------------------------
-- 7. Resumen de la siembra
-- ---------------------------------------------------------------------------

SELECT 'demo_users' AS entity, COUNT(*) AS total
FROM user WHERE email IN ('cliente.demo@ferreclick.test', 'admin.demo@ferreclick.test')
UNION ALL
SELECT 'demo_categories', COUNT(*) FROM product_category
WHERE name IN ('Herramientas manuales', 'Pinturas y acabados', 'Fontanería', 'Electricidad', 'Seguridad y EPP')
UNION ALL
SELECT 'demo_products', COUNT(*) FROM product
WHERE name IN (
    'Martillo de carpintero 16 oz', 'Destornillador Phillips #2', 'Taladro percutor 750W',
    'Pintura látex blanca 1 L', 'Rodillo de espuma 9"', 'Tubería PVC 1/2" x 3 m',
    'Válvula de bola 1/2"', 'Cable THW 12 AWG x 30 m', 'Interruptor doble',
    'Guantes de nitrilo talla M'
)
UNION ALL
SELECT 'active_carts', COUNT(*) FROM cart
WHERE completed = FALSE AND user_id IN (@customer_id, @admin_id)
UNION ALL
SELECT 'completed_carts', COUNT(*) FROM cart
WHERE completed = TRUE AND user_id = @customer_id;
