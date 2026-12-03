-- Esquema inicial de la API de comercio electrónico.
-- Autor: Gustavo López

CREATE TABLE usuarios (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre        VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    rol           VARCHAR(20)  NOT NULL DEFAULT 'CLIENTE',
    creado_en     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_usuarios_email UNIQUE (email),
    CONSTRAINT ck_usuarios_rol CHECK (rol IN ('CLIENTE', 'ADMIN'))
);

CREATE TABLE productos (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre         VARCHAR(150)  NOT NULL,
    descripcion    VARCHAR(1000),
    precio         NUMERIC(12,2) NOT NULL,
    categoria      VARCHAR(60)   NOT NULL,
    stock          INTEGER       NOT NULL,
    activo         BOOLEAN       NOT NULL DEFAULT TRUE,
    creado_en      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    actualizado_en TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_productos_precio CHECK (precio >= 0),
    CONSTRAINT ck_productos_stock  CHECK (stock >= 0)
);

CREATE TABLE carrito_articulos (
    usuario_id  BIGINT  NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    producto_id BIGINT  NOT NULL REFERENCES productos(id),
    cantidad    INTEGER NOT NULL,
    PRIMARY KEY (usuario_id, producto_id),
    CONSTRAINT ck_carrito_cantidad CHECK (cantidad BETWEEN 1 AND 100)
);

CREATE TABLE pedidos (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    usuario_id BIGINT        NOT NULL REFERENCES usuarios(id),
    total      NUMERIC(12,2) NOT NULL,
    estado     VARCHAR(20)   NOT NULL DEFAULT 'CONFIRMADO',
    creado_en  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_pedidos_total  CHECK (total >= 0),
    CONSTRAINT ck_pedidos_estado CHECK (estado IN ('CONFIRMADO'))
);

CREATE TABLE pedido_articulos (
    pedido_id       BIGINT        NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
    producto_id     BIGINT        NOT NULL REFERENCES productos(id),
    cantidad        INTEGER       NOT NULL,
    precio_unitario NUMERIC(12,2) NOT NULL,
    PRIMARY KEY (pedido_id, producto_id),
    CONSTRAINT ck_pedido_art_cantidad CHECK (cantidad > 0),
    CONSTRAINT ck_pedido_art_precio   CHECK (precio_unitario >= 0)
);

CREATE INDEX idx_productos_categoria ON productos (categoria);
CREATE INDEX idx_productos_precio    ON productos (precio);
CREATE INDEX idx_pedidos_usuario     ON pedidos (usuario_id, id DESC);