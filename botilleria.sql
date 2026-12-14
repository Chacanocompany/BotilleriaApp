DROP
DATABASE IF EXISTS botilleria;
CREATE
DATABASE botilleria
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_spanish_ci;
USE
botilleria;

CREATE TABLE categoria
(
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(50) NOT NULL,
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
);

CREATE TABLE producto
(
    id_producto      INT AUTO_INCREMENT PRIMARY KEY,
    codigo           VARCHAR(30)  NOT NULL,
    nombre           VARCHAR(100) NOT NULL,
    id_categoria     INT          NOT NULL,
    precio_compra    INT          NOT NULL,
    precio_venta     INT          NOT NULL,
    stock            INT          NOT NULL DEFAULT 0,
    stock_minimo     INT          NOT NULL DEFAULT 5,
    activo           BOOLEAN      NOT NULL DEFAULT TRUE,
    tipo             VARCHAR(20)  NOT NULL,
    grado_alcoholico DECIMAL(4, 1) NULL,
    volumen_ml       INT NULL,
    CONSTRAINT uq_producto_codigo UNIQUE (codigo),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria)
        REFERENCES categoria (id_categoria),
    CONSTRAINT ck_producto_precios CHECK (precio_compra > 0 AND precio_venta > 0),
    CONSTRAINT ck_producto_stock CHECK (stock >= 0)
);

CREATE TABLE venta
(
    id_venta   INT AUTO_INCREMENT PRIMARY KEY,
    fecha      DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total      INT         NOT NULL,
    medio_pago VARCHAR(20) NOT NULL DEFAULT 'EFECTIVO',
    CONSTRAINT ck_venta_medio_pago
        CHECK (medio_pago IN ('EFECTIVO', 'DEBITO', 'CREDITO', 'TRANSFERENCIA'))
);

CREATE TABLE detalle_venta
(
    id_detalle_venta INT AUTO_INCREMENT PRIMARY KEY,
    id_venta         INT NOT NULL,
    id_producto      INT NOT NULL,
    cantidad         INT NOT NULL,
    precio_unitario  INT NOT NULL,
    subtotal         INT NOT NULL,
    CONSTRAINT fk_det_venta_venta FOREIGN KEY (id_venta)
        REFERENCES venta (id_venta) ON DELETE CASCADE,
    CONSTRAINT fk_det_venta_producto FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto),
    CONSTRAINT ck_det_venta_cantidad CHECK (cantidad > 0)
);

INSERT INTO categoria (nombre)
VALUES ('Cerveza'),
       ('Vino'),
       ('Destilado'),
       ('Bebida');

INSERT INTO producto (codigo, nombre, id_categoria, precio_compra, precio_venta,
                      stock, stock_minimo, tipo, grado_alcoholico, volumen_ml)
VALUES ('CER-001', 'Cerveza Lager 470cc', 1, 700, 1200, 48, 12, 'ALCOHOL', 4.5, 470),
       ('CER-002', 'Cerveza IPA 330cc', 1, 900, 1600, 24, 6, 'ALCOHOL', 6.5, 330),
       ('VIN-001', 'Vino Cabernet 750cc', 2, 2800, 4990, 15, 5, 'ALCOHOL', 13.5, 750),
       ('DES-001', 'Pisco 35 grados 700cc', 3, 4500, 7490, 10, 3, 'ALCOHOL', 35.0, 700),
       ('DES-002', 'Ron añejo 750cc', 3, 6000, 9990, 6, 3, 'ALCOHOL', 40.0, 750),
       ('BEB-001', 'Bebida cola 1.5L', 4, 900, 1690, 30, 10, 'BEBIDA', NULL, 1500),
       ('VIN-002', 'Santa Helena 2000cc', 2, 1100, 2000, 35, 8, 'ALCOHOL', 12.0, 2000);

INSERT INTO venta (total, medio_pago)
VALUES (3801, 'DEBITO');

INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal)
VALUES (1, 1, 2, 1200, 2400),
       (1, 6, 1, 1690, 1690);

SELECT codigo, nombre, tipo, grado_alcoholico, volumen_ml
FROM producto;