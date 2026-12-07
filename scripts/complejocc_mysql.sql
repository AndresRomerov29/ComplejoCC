-- =====================================================================
-- ComplejoCC - Base de datos (MySQL 8)
-- Crea la base de datos complejocc_db, sus tablas normalizadas y datos iniciales.
-- Patrón de tabla única para herencia (arriendo_cancha).
-- =====================================================================

DROP DATABASE IF EXISTS complejocc_db;
CREATE DATABASE complejocc_db CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE complejocc_db;

-- 1. Catálogo de tipos de cancha (Normalización 3FN)
CREATE TABLE tipo_cancha (
                             id_tipo     INT          NOT NULL,
                             descripcion VARCHAR(30)  NOT NULL,
                             CONSTRAINT pk_tipo_cancha PRIMARY KEY (id_tipo),
                             CONSTRAINT uq_tipo_cancha_descripcion UNIQUE (descripcion)
);

-- 2. Entidad relacionada: Arrendatarios
CREATE TABLE arrendatario (
                              rut             VARCHAR(12)  NOT NULL,
                              nombre_completo VARCHAR(100) NOT NULL,
                              telefono        VARCHAR(9)   NOT NULL,
                              tipo_cliente    VARCHAR(20)  NOT NULL,
                              CONSTRAINT pk_arrendatario PRIMARY KEY (rut),
                              CONSTRAINT ck_arrendatario_tipo CHECK (tipo_cliente IN ('Ocasional', 'Frecuente'))
);

-- 3. Arriendos registrados (Patrón de tabla única para las 3 subclases)
-- tipo_superficie y cantidad_jugadores se usan solo para Fútbol 7 (id_tipo = 1);
-- tipo_cierre y cantidad_palas se usan solo para Pádel (id_tipo = 2);
-- tipo_piso e iluminacion_nocturna se usan solo para Básquetbol (id_tipo = 3).
CREATE TABLE arriendo_cancha (
                                 codigo_arriendo      VARCHAR(8)  NOT NULL,
                                 id_tipo              INT         NOT NULL,
                                 rut_arrendatario     VARCHAR(12) NOT NULL,
                                 numero_cancha        INT         NOT NULL,
                                 cantidad_horas       INT         NOT NULL,
                                 fecha_reserva        DATE        NOT NULL,
                                 estado               VARCHAR(25) NOT NULL,
                                 precio_total         DOUBLE      NOT NULL,
                                 tipo_superficie      VARCHAR(30) NULL,
                                 cantidad_jugadores   INT         NULL,
                                 tipo_cierre          VARCHAR(20) NULL,
                                 cantidad_palas       INT         NULL,
                                 tipo_piso            VARCHAR(30) NULL,
                                 iluminacion_nocturna BOOLEAN     NULL,
                                 CONSTRAINT pk_arriendo_cancha PRIMARY KEY (codigo_arriendo),
                                 CONSTRAINT fk_arriendo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_cancha (id_tipo),
                                 CONSTRAINT fk_arriendo_arrendatario FOREIGN KEY (rut_arrendatario)
                                     REFERENCES arrendatario (rut) ON UPDATE CASCADE ON DELETE RESTRICT,
                                 CONSTRAINT ck_arriendo_cancha CHECK (numero_cancha BETWEEN 1 AND 10),
                                 CONSTRAINT ck_arriendo_horas CHECK (cantidad_horas BETWEEN 1 AND 4),
                                 CONSTRAINT ck_arriendo_estado CHECK (estado IN ('Agendada', 'Check-in', 'En juego', 'Tiempo finalizado'))
);

-- Datos iniciales de catálogo
INSERT INTO tipo_cancha (id_tipo, descripcion) VALUES (1, 'Fútbol 7');
INSERT INTO tipo_cancha (id_tipo, descripcion) VALUES (2, 'Pádel');
INSERT INTO tipo_cancha (id_tipo, descripcion) VALUES (3, 'Básquetbol');

-- Datos de prueba iniciales: Arrendatarios
INSERT INTO arrendatario (rut, nombre_completo, telefono, tipo_cliente)
VALUES ('12345678-5', 'Carlos Mendoza', '987654321', 'Frecuente');

INSERT INTO arrendatario (rut, nombre_completo, telefono, tipo_cliente)
VALUES ('19876543-2', 'Valentina Rojas', '912345678', 'Ocasional');

-- Datos de prueba iniciales: 1 arriendo por cada tipo de cancha
INSERT INTO arriendo_cancha (
    codigo_arriendo, id_tipo, rut_arrendatario, numero_cancha, cantidad_horas,
    fecha_reserva, estado, precio_total, tipo_superficie, cantidad_jugadores
) VALUES (
             'CAN-0190', 1, '12345678-5', 1, 2, '2026-12-10', 'Agendada', 64000, 'Pasto Natural', 14
         );

INSERT INTO arriendo_cancha (
    codigo_arriendo, id_tipo, rut_arrendatario, numero_cancha, cantidad_horas,
    fecha_reserva, estado, precio_total, tipo_cierre, cantidad_palas
) VALUES (
             'CAN-0191', 2, '19876543-2', 4, 1, '2026-12-10', 'Check-in', 24000, 'Vidrio', 4
         );

INSERT INTO arriendo_cancha (
    codigo_arriendo, id_tipo, rut_arrendatario, numero_cancha, cantidad_horas,
    fecha_reserva, estado, precio_total, tipo_piso, iluminacion_nocturna
) VALUES (
             'CAN-0192', 3, '12345678-5', 7, 2, '2026-12-11', 'Agendada', 52000, 'Madera', TRUE
         );