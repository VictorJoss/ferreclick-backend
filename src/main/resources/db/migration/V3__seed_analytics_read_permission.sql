-- A-10: analytics:read restringe /api/analytics/** al rol ADMIN.
-- La inserción es condicional para no duplicar filas en bases ya migradas.

INSERT INTO permission (name)
SELECT seed.name
FROM (
    SELECT 'analytics:read' AS name
) AS seed
WHERE NOT EXISTS (
    SELECT 1 FROM permission existing WHERE existing.name = seed.name
);

INSERT INTO role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM role r
CROSS JOIN permission p
WHERE r.name = 'ADMIN'
  AND p.name = 'analytics:read'
  AND NOT EXISTS (
      SELECT 1 FROM role_permission rp WHERE rp.role_id = r.id AND rp.permission_id = p.id
  );
