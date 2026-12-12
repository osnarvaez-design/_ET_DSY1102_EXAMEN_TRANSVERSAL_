DROP DATABASE IF EXISTS supermercado;
CREATE DATABASE supermercado CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE supermercado;

CREATE TABLE proveedor (
    rut          VARCHAR(12)  NOT NULL,
    razon_social VARCHAR(80)  NOT NULL,
    telefono     VARCHAR(9)   NOT NULL,
    CONSTRAINT pk_proveedor PRIMARY KEY (rut),
    CONSTRAINT ck_proveedor_telefono CHECK (CHAR_LENGTH(telefono) = 9)
);

CREATE TABLE producto (
    codigo                 VARCHAR(10)    NOT NULL,
    tipo                   VARCHAR(20)    NOT NULL,
    nombre                 VARCHAR(80)    NOT NULL,
    precio_base            DECIMAL(10,2)  NOT NULL,
    estado                 VARCHAR(20)    NOT NULL,
    rut_proveedor          VARCHAR(12)    NOT NULL,
    dias_vida_util         INT            NULL,
    requiere_refrigeracion BOOLEAN        NULL,
    peso_gramos            DECIMAL(10,2)  NULL,
    categoria              VARCHAR(30)    NULL,
    CONSTRAINT pk_producto PRIMARY KEY (codigo),
    CONSTRAINT fk_producto_proveedor FOREIGN KEY (rut_proveedor) REFERENCES proveedor (rut),
    CONSTRAINT ck_producto_tipo CHECK (tipo IN ('Perecible', 'No Perecible')),
    CONSTRAINT ck_producto_estado CHECK (estado IN ('Ingresado', 'En sala', 'Retirado')),
    CONSTRAINT ck_producto_precio CHECK (precio_base > 0 AND precio_base <= 1000000),
    CONSTRAINT ck_producto_dias CHECK (dias_vida_util BETWEEN 1 AND 365),
    CONSTRAINT ck_producto_peso CHECK (peso_gramos BETWEEN 10 AND 50000),
    CONSTRAINT ck_producto_categoria CHECK (categoria IN ('Abarrotes', 'Aseo', 'Bebidas'))
);

INSERT INTO proveedor (rut, razon_social, telefono) VALUES ('76123456-7', 'Distribuidora Sur', '912345678');
INSERT INTO proveedor (rut, razon_social, telefono) VALUES ('77987654-3', 'Lacteos del Valle', '987654321');

INSERT INTO producto (codigo, tipo, nombre, precio_base, estado, rut_proveedor, dias_vida_util, requiere_refrigeracion)
VALUES ('PRD-001', 'Perecible', 'Leche Entera 1L', 1000, 'En sala', '77987654-3', 15, TRUE);

INSERT INTO producto (codigo, tipo, nombre, precio_base, estado, rut_proveedor, peso_gramos, categoria)
VALUES ('PRD-002', 'No Perecible', 'Arroz Grado 1 5kg', 6000, 'Ingresado', '76123456-7', 5000, 'Abarrotes');
