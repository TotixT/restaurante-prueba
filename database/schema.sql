CREATE TABLE IF NOT EXISTS clientes (
    id          BIGSERIAL       PRIMARY KEY,
    nombre      VARCHAR(100)    NOT NULL,
    apellido    VARCHAR(100)    NOT NULL,
    email       VARCHAR(150)    NOT NULL UNIQUE,
    telefono    VARCHAR(20),
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS productos (
    id          BIGSERIAL           PRIMARY KEY,
    nombre      VARCHAR(150)        NOT NULL,
    precio      NUMERIC(12, 2)      NOT NULL CHECK (precio > 0),
    stock       INT                 NOT NULL CHECK (stock >= 0),
    activo      BOOLEAN             NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP           NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP           NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS pedidos (
    id          BIGSERIAL       PRIMARY KEY,
    cliente_id  BIGINT          NOT NULL REFERENCES clientes(id),
    estado      VARCHAR(20)     NOT NULL DEFAULT 'CREADO'
                                CHECK (estado IN ('CREADO', 'EN_PREPARACION', 'ENTREGADO', 'CANCELADO')),
    total       NUMERIC(12, 2)  NOT NULL DEFAULT 0 CHECK (total >= 0),
    created_at  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS detalle_pedido (
    id              BIGSERIAL       PRIMARY KEY,
    pedido_id       BIGINT          NOT NULL REFERENCES pedidos(id),
    producto_id     BIGINT          NOT NULL REFERENCES productos(id),
    cantidad        INT             NOT NULL CHECK (cantidad > 0),
    precio_unitario NUMERIC(12, 2)  NOT NULL CHECK (precio_unitario > 0),
    subtotal        NUMERIC(12, 2)  NOT NULL CHECK (subtotal > 0),
    CONSTRAINT uq_pedido_producto UNIQUE (pedido_id, producto_id)
);

-- Índices
CREATE INDEX IF NOT EXISTS idx_pedidos_cliente_id        ON pedidos(cliente_id);
CREATE INDEX IF NOT EXISTS idx_pedidos_estado            ON pedidos(estado);
CREATE INDEX IF NOT EXISTS idx_productos_activo          ON productos(activo);
CREATE INDEX IF NOT EXISTS idx_detalle_pedido_pedido_id  ON detalle_pedido(pedido_id);
CREATE INDEX IF NOT EXISTS idx_detalle_pedido_producto_id ON detalle_pedido(producto_id);

-- Datos de prueba
INSERT INTO clientes (nombre, apellido, email, telefono) VALUES
('Juan', 'García', 'juan.garcia@email.com', '3001234567'),
('María', 'López', 'maria.lopez@email.com', '3109876543'),
('Carlos', 'Martínez', 'carlos.martinez@email.com', '3205551234');

INSERT INTO productos (nombre, precio, stock, activo) VALUES
('Hamburguesa Clásica',  15000, 50, TRUE),
('Pizza Margherita',     25000, 30, TRUE),
('Gaseosa 500ml',         4000, 100, TRUE),
('Papas Fritas Grandes',  8000, 40, TRUE),
('Perro Caliente',       10000, 25, TRUE),
('Agua Mineral',          2500, 80, TRUE),
('Combo Especial',       35000,  0, TRUE),
('Sopa del Día',         12000, 15, FALSE);
