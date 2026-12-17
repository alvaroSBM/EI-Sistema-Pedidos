-- Solo para la base de pruebas EI. Elimina y recrea únicamente las filas EI Demo.
USE pedidosdb;

DELETE r
FROM pedido_revision r
JOIN pedido p ON p.id = r.pedido_id
WHERE p.cliente = 'EI Demo';

DELETE FROM pedido
WHERE cliente = 'EI Demo';

INSERT INTO pedido (
    cliente,
    producto_codigo,
    producto_nombre,
    precio_unitario,
    cantidad,
    total,
    fecha,
    revisado
) VALUES
    ('EI Demo', 'LAP-001', 'Laptop', 2500.00, 1, 2500.00, NOW(), FALSE),
    ('EI Demo', 'MON-001', 'Monitor', 850.00, 1, 850.00, NOW(), FALSE);

SELECT id, cliente, producto_codigo, total, revisado
FROM pedido
WHERE cliente = 'EI Demo'
ORDER BY id;
