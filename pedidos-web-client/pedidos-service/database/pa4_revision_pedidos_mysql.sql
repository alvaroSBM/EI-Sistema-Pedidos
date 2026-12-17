-- Migración reproducible para instalaciones existentes de pedidosdb.
ALTER TABLE pedido
    ADD COLUMN IF NOT EXISTS revisado BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE IF NOT EXISTS pedido_revision (
    id BIGINT NOT NULL AUTO_INCREMENT,
    pedido_id BIGINT NOT NULL,
    observacion VARCHAR(500) NOT NULL,
    fecha_revision DATETIME NOT NULL,
    CONSTRAINT pk_pedido_revision PRIMARY KEY (id),
    CONSTRAINT uq_pedido_revision_pedido UNIQUE (pedido_id),
    CONSTRAINT fk_pedido_revision_pedido
        FOREIGN KEY (pedido_id) REFERENCES pedido (id)
) ENGINE=InnoDB;
