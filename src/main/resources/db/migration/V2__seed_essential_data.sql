-- Seed esencial de roles y permisos usados por el registro y las autorizaciones.
-- No crea usuarios: el rol ADMIN se siembra pero nadie puede autoasignarselo.
-- La matriz de asignaciones sigue la decisión A-06.
-- Las inserciones son condicionales para no duplicar filas en bases ya existentes.

INSERT INTO role (name)
SELECT seed.name
FROM (
    SELECT 'CUSTOMER' AS name
    UNION ALL SELECT 'ADMIN'
) AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM role existing WHERE existing.name = seed.name
);

INSERT INTO permission (name)
SELECT seed.name
FROM (
    SELECT 'user:read' AS name
    UNION ALL SELECT 'cart:add-product'
    UNION ALL SELECT 'cart:read'
    UNION ALL SELECT 'cart:remove-product'
    UNION ALL SELECT 'cart:pay'
    UNION ALL SELECT 'product:create'
    UNION ALL SELECT 'product:update'
    UNION ALL SELECT 'product:delete'
    UNION ALL SELECT 'category:create'
    UNION ALL SELECT 'category:update'
    UNION ALL SELECT 'category:delete'
) AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM permission existing WHERE existing.name = seed.name
);

INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM role r
CROSS JOIN permission p
WHERE r.name = 'CUSTOMER'
  AND p.name IN ('user:read', 'cart:add-product', 'cart:read', 'cart:remove-product', 'cart:pay')
  AND NOT EXISTS (
      SELECT 1 FROM role_permission rp WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );

INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM role r
CROSS JOIN permission p
WHERE r.name = 'ADMIN'
  AND p.name IN (
      'user:read', 'cart:add-product', 'cart:read', 'cart:remove-product', 'cart:pay',
      'product:create', 'product:update', 'product:delete',
      'category:create', 'category:update', 'category:delete'
  )
  AND NOT EXISTS (
      SELECT 1 FROM role_permission rp WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );
