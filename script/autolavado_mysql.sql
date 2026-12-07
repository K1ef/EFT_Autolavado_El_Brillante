
-- Autolavado El Brillante - Script Base de datos

DROP DATABASE IF EXISTS autolavado_Elbrillante;
CREATE DATABASE autolavado_Elbrillante CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE autolavado_Elbrillante;

-- TABLA: TIPO_LAVADO
CREATE TABLE tipo_lavado (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_lavado PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_lavado_desc UNIQUE (descripcion)
);

-- TABLA: CLIENTE
CREATE TABLE cliente (
    rut              VARCHAR(12)  NOT NULL,
    nombre_completo  VARCHAR(80)  NOT NULL,
    telefono         VARCHAR(9)   NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

-- TABLA: SERVICIO_LAVADO
CREATE TABLE servicio_lavado (
    codigo_orden            VARCHAR(8)   NOT NULL,
    id_tipo                 INT          NOT NULL,
    rut_cliente             VARCHAR(12)  NOT NULL,
    tipo_vehiculo           VARCHAR(20)  NOT NULL,
    nivel_suciedad          VARCHAR(20)  NOT NULL,
    estado                  VARCHAR(20)  NOT NULL,
    tipo_secado             VARCHAR(20),
    cantidad_aromatizantes  INT,
    tipo_aspirado           VARCHAR(20),
    cantidad_asientos       INT,
    tipo_encerado           VARCHAR(30),
    capas_cera              INT,

    CONSTRAINT pk_servicio_lavado PRIMARY KEY (codigo_orden),
    CONSTRAINT fk_servicio_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_lavado (id_tipo),
    CONSTRAINT fk_servicio_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_estado_valido CHECK (estado IN ('En espera', 'Lavando', 'Secando', 'Entregado')),
    CONSTRAINT ck_aromatizantes CHECK (cantidad_aromatizantes IS NULL OR cantidad_aromatizantes BETWEEN 0 AND 3),
    CONSTRAINT ck_asientos CHECK (cantidad_asientos IS NULL OR cantidad_asientos BETWEEN 2 AND 7),
    CONSTRAINT ck_capas_cera CHECK (capas_cera IS NULL OR capas_cera BETWEEN 1 AND 3)
);

-- Datos iniciales de catálogo
INSERT INTO tipo_lavado (id_tipo, descripcion)
VALUES (1, 'Lavado Básico');
INSERT INTO tipo_lavado (id_tipo, descripcion)
VALUES (2, 'Lavado Completo');
INSERT INTO tipo_lavado (id_tipo, descripcion)
VALUES (3, 'Lavado Full');

-- Datos de prueba ficticios (C8)
INSERT INTO cliente (rut, nombre_completo, telefono)
VALUES('18456321-4', 'Camila Rojas Soto', '987654321');
INSERT INTO cliente (rut, nombre_completo, telefono)
VALUES('15987456-K', 'Matías Contreras Pérez', '912345678');


INSERT INTO servicio_lavado (codigo_orden, id_tipo, rut_cliente, tipo_vehiculo, nivel_suciedad, estado, tipo_secado, cantidad_aromatizantes)
VALUES ('LAV-0001', 1, '18456321-4', 'Auto', 'Normal', 'En espera', 'Manual', 2);

INSERT INTO servicio_lavado (codigo_orden, id_tipo, rut_cliente, tipo_vehiculo, nivel_suciedad, estado, tipo_aspirado, cantidad_asientos)
VALUES ('LAV-0002', 2, '15987456-K', 'SUV', 'Sucio', 'Lavando', 'Profundo', 5);
