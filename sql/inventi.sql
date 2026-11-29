-- =====================================================================
-- InvenTI · Base de datos MySQL 8 (versión Beta)
-- Crea la base, el usuario de la aplicación, las tablas y datos de prueba.
-- Los datos de colaboradores y equipos son FICTICIOS: no son datos reales de la empresa.
-- =====================================================================
DROP DATABASE IF EXISTS inventi;
CREATE DATABASE inventi CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE inventi;

-- Usuario de la aplicación con permisos solo sobre esta base (cambia la contraseña en producción)
CREATE USER IF NOT EXISTS 'inventi_app'@'localhost' IDENTIFIED BY 'CambiaEstaContrasena#2026';
GRANT SELECT, INSERT, UPDATE ON inventi.* TO 'inventi_app'@'localhost';

CREATE TABLE usuario (
    id_usuario        INT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario    VARCHAR(40)  NOT NULL UNIQUE,
    nombre            VARCHAR(100) NOT NULL,
    contrasena_hash   VARCHAR(120) NOT NULL,
    rol               ENUM('ADMIN', 'CONSULTA') NOT NULL,
    intentos_fallidos INT NOT NULL DEFAULT 0,
    bloqueado_hasta   DATETIME NULL
);

CREATE TABLE colaborador (
    id_colaborador INT AUTO_INCREMENT PRIMARY KEY,
    nombre         VARCHAR(100) NOT NULL,
    area           VARCHAR(60)  NOT NULL,
    puesto         VARCHAR(80)  NULL,
    correo         VARCHAR(120) NOT NULL UNIQUE,
    activo         BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE equipo (
    id_equipo          INT AUTO_INCREMENT PRIMARY KEY,
    etiqueta           VARCHAR(20)  NOT NULL UNIQUE,
    tipo               VARCHAR(30)  NOT NULL,
    marca              VARCHAR(40)  NULL,
    modelo             VARCHAR(60)  NULL,
    numero_serie       VARCHAR(40)  NOT NULL UNIQUE,          -- RD-02: la serie no se repite
    sistema_operativo  VARCHAR(40)  NOT NULL,
    fecha_compra       DATE NULL,
    fin_garantia       DATE NULL,
    estado             ENUM('DISPONIBLE', 'ASIGNADO', 'EN_REPARACION', 'BAJA') NOT NULL DEFAULT 'DISPONIBLE',
    solucion_seguridad VARCHAR(60)  NULL,
    version_seguridad  VARCHAR(30)  NULL,
    notas              VARCHAR(300) NULL,
    CONSTRAINT chk_garantia CHECK (fin_garantia IS NULL OR fecha_compra IS NULL OR fin_garantia >= fecha_compra),
    INDEX idx_equipo_estado (estado),
    INDEX idx_equipo_garantia (fin_garantia)
);

CREATE TABLE asignacion (
    id_asignacion     INT AUTO_INCREMENT PRIMARY KEY,
    id_equipo         INT NOT NULL,
    id_colaborador    INT NOT NULL,
    fecha_entrega     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_devolucion  DATETIME NULL,
    estado_entrega    VARCHAR(150) NULL,
    estado_devolucion VARCHAR(150) NULL,
    entregado_por     VARCHAR(100) NOT NULL,
    -- RD-03: columna generada que solo tiene valor mientras la asignación está activa;
    -- el índice único impide dos asignaciones activas del mismo equipo
    equipo_activo     INT GENERATED ALWAYS AS (IF(fecha_devolucion IS NULL, id_equipo, NULL)) STORED,
    UNIQUE KEY uq_asignacion_activa (equipo_activo),
    CONSTRAINT fk_asignacion_equipo FOREIGN KEY (id_equipo) REFERENCES equipo (id_equipo),
    CONSTRAINT fk_asignacion_colaborador FOREIGN KEY (id_colaborador) REFERENCES colaborador (id_colaborador),
    INDEX idx_asignacion_colaborador (id_colaborador)
);

-- RF-05: bitácora de cambios
CREATE TABLE bitacora (
    id_bitacora INT AUTO_INCREMENT PRIMARY KEY,
    fecha       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    usuario     VARCHAR(40)  NOT NULL,
    accion      VARCHAR(20)  NOT NULL,
    entidad     VARCHAR(20)  NOT NULL,
    id_entidad  INT NOT NULL,
    detalle     VARCHAR(250) NULL
);

-- ---------------------------------------------------------------------
-- Usuarios de prueba (contraseñas cifradas con PBKDF2; ver README)
--   jvaldez  / Inventi#2026   → Administrador
--   jefe.ti  / Consulta#2026  → Consulta
-- ---------------------------------------------------------------------
INSERT INTO usuario (nombre_usuario, nombre, contrasena_hash, rol) VALUES
('jvaldez', 'Joel Valdez', '210000:NWKhXFCZy2e5L7OUxKdKfw==:z7v3aLuOYbZNoOLiUOOdBhDKZlKFjD5gz7+Oap58vfA=', 'ADMIN'),
('jefe.ti', 'Jefe de TI', '210000:ss7f6rI1+3ijVzrW2N5aOw==:oAnkYdgUQbjnXDlMqaHu91Uv7h0zNzvZheJgszPevvI=', 'CONSULTA');

-- Colaboradores ficticios
INSERT INTO colaborador (nombre, area, puesto, correo) VALUES
('Ana Torres Ruiz', 'Consultoría', 'Consultora Sr.', 'ana.torres@ejemplo.com'),
('Luis Méndez Ortega', 'Consultoría', 'Consultor Jr.', 'luis.mendez@ejemplo.com'),
('María Fernández Gil', 'Administración', 'Contadora', 'maria.fernandez@ejemplo.com'),
('Carlos Ramírez Soto', 'Dirección', 'Director de operaciones', 'carlos.ramirez@ejemplo.com'),
('Sofía Herrera Paz', 'Recursos Humanos', 'Analista de RH', 'sofia.herrera@ejemplo.com'),
('Diego Castillo Vega', 'Comercial', 'Ejecutivo de cuenta', 'diego.castillo@ejemplo.com');

-- Equipos ficticios (fechas relativas a hoy para que siempre haya garantías por vencer)
INSERT INTO equipo (etiqueta, tipo, marca, modelo, numero_serie, sistema_operativo, fecha_compra, fin_garantia, estado,
                    solucion_seguridad, version_seguridad) VALUES
('EA-LAP-001', 'Laptop', 'Dell', 'Latitude 5440', 'DL5440A001', 'Windows 11', DATE_SUB(CURDATE(), INTERVAL 20 MONTH), DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'ASIGNADO', 'Kaspersky', '12.6'),
('EA-LAP-002', 'Laptop', 'Dell', 'Latitude 5440', 'DL5440A002', 'Windows 11', DATE_SUB(CURDATE(), INTERVAL 20 MONTH), DATE_ADD(CURDATE(), INTERVAL 4 MONTH), 'ASIGNADO', 'Kaspersky', '12.6'),
('EA-LAP-003', 'Laptop', 'Lenovo', 'ThinkPad E14', 'LNE14B003', 'Windows 11', DATE_SUB(CURDATE(), INTERVAL 10 MONTH), DATE_ADD(CURDATE(), INTERVAL 14 MONTH), 'DISPONIBLE', 'Kaspersky', '12.6'),
('EA-MAC-001', 'Laptop', 'Apple', 'MacBook Air M2', 'C02MBA0001', 'macOS', DATE_SUB(CURDATE(), INTERVAL 23 MONTH), DATE_ADD(CURDATE(), INTERVAL 25 DAY), 'ASIGNADO', 'Kaspersky', '12.4'),
('EA-MAC-002', 'Laptop', 'Apple', 'MacBook Pro M3', 'C02MBP0002', 'macOS', DATE_SUB(CURDATE(), INTERVAL 6 MONTH), DATE_ADD(CURDATE(), INTERVAL 18 MONTH), 'DISPONIBLE', NULL, NULL),
('EA-ESC-001', 'Escritorio', 'HP', 'ProDesk 400 G9', 'HPPD400C01', 'Windows 10', DATE_SUB(CURDATE(), INTERVAL 36 MONTH), DATE_SUB(CURDATE(), INTERVAL 1 MONTH), 'EN_REPARACION', 'Kaspersky', '11.9'),
('EA-CEL-001', 'Celular', 'Apple', 'iPhone 15', 'F2LIP15001', 'iOS', DATE_SUB(CURDATE(), INTERVAL 11 MONTH), DATE_ADD(CURDATE(), INTERVAL 1 MONTH), 'ASIGNADO', NULL, NULL),
('EA-CEL-002', 'Celular', 'Samsung', 'Galaxy A55', 'R58SGA5502', 'Android', DATE_SUB(CURDATE(), INTERVAL 8 MONTH), DATE_ADD(CURDATE(), INTERVAL 4 MONTH), 'DISPONIBLE', 'Kaspersky', '11.1'),
('EA-TAB-001', 'Tableta', 'Apple', 'iPad 10', 'DMPIPAD001', 'iOS', DATE_SUB(CURDATE(), INTERVAL 30 MONTH), DATE_SUB(CURDATE(), INTERVAL 6 MONTH), 'BAJA', NULL, NULL);

-- Asignaciones ficticias: dos activas por equipo asignado y una ya devuelta para ver historial
INSERT INTO asignacion (id_equipo, id_colaborador, fecha_entrega, fecha_devolucion, estado_entrega, estado_devolucion, entregado_por) VALUES
(2, 2, DATE_SUB(NOW(), INTERVAL 19 MONTH), DATE_SUB(NOW(), INTERVAL 3 MONTH), 'Nuevo, con cargador', 'Buen estado', 'Joel Valdez'),
(1, 1, DATE_SUB(NOW(), INTERVAL 19 MONTH), NULL, 'Nuevo, con cargador', NULL, 'Joel Valdez'),
(2, 6, DATE_SUB(NOW(), INTERVAL 3 MONTH), NULL, 'Buen estado, con cargador', NULL, 'Joel Valdez'),
(4, 4, DATE_SUB(NOW(), INTERVAL 22 MONTH), NULL, 'Nuevo, con funda', NULL, 'Joel Valdez'),
(7, 5, DATE_SUB(NOW(), INTERVAL 10 MONTH), NULL, 'Nuevo, con funda y mica', NULL, 'Joel Valdez');
