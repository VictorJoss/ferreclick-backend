-- A-20 / T-22: garantiza un único carrito activo por usuario.
-- Sintaxis compatible con MySQL 8 y H2: columna generada e índice único.
-- Sin la cláusula STORED/VIRTUAL, MySQL 8 usa VIRTUAL por defecto y H2 acepta la sintaxis.

-- 1. Conservar el carrito activo más antiguo y cerrar los duplicados sin borrar cart_item.
CREATE TABLE cart_active_duplicates (
    id BIGINT NOT NULL PRIMARY KEY
);

INSERT INTO cart_active_duplicates (id)
SELECT id
FROM (
    SELECT id, ROW_NUMBER() OVER (PARTITION BY user_id ORDER BY id) AS active_rank
    FROM cart
    WHERE completed = FALSE
      AND user_id IS NOT NULL
) ranked_carts
WHERE active_rank > 1;

UPDATE cart
SET completed = TRUE
WHERE id IN (SELECT id FROM cart_active_duplicates);

DROP TABLE cart_active_duplicates;

-- 2. La columna generada vale user_id solo para el carrito activo y NULL para los completados.
ALTER TABLE cart
    ADD COLUMN active_user_id BIGINT GENERATED ALWAYS AS (
        CASE WHEN completed = FALSE THEN user_id ELSE NULL END
    );

-- 3. MySQL 8 y H2 permiten varios NULL en un índice único.
CREATE UNIQUE INDEX UQ_cart_active_user ON cart (active_user_id);
