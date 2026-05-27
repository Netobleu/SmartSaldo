INSERT INTO usuarios (nome, email, senha, ativo)
SELECT 'Ivony Neto', 'ivony@example.com', '$2a$10$3QGk8DZyR3dDqHv.pOW0Ju7aKp5xJkmp/7mw1xJQ8ry59M35JxHXu', TRUE
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios WHERE email = 'ivony@example.com'
);

INSERT INTO usuarios_roles (usuario_id, role_id)
SELECT u.id, r.id
FROM usuarios u
JOIN roles r ON r.nome = 'ROLE_USER'
WHERE u.email = 'ivony@example.com'
  AND NOT EXISTS (
      SELECT 1
      FROM usuarios_roles ur
      WHERE ur.usuario_id = u.id
        AND ur.role_id = r.id
  );
