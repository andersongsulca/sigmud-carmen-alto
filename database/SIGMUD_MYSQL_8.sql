-- ============================================================
-- SIGMUD - Sistema de Gestion Municipal Distrital
-- Municipalidad Distrital de Carmen Alto (Huamanga - Ayacucho)
-- ============================================================
-- SCRIPT PARA IMPORTAR DE FRENTE EN MySQL 8.0
--   A) mysql -u root -p < database/SIGMUD_MYSQL_8.sql
--   B) MySQL Workbench: File > Open SQL Script > Execute (rayo)
--   C) No ejecutar nada: Spring Boot ya carga db/schema.sql solo
--      (spring.sql.init.mode=always + createDatabaseIfNotExist=true)
-- Idempotente: CREATE TABLE IF NOT EXISTS + INSERT IGNORE
-- ============================================================

CREATE DATABASE IF NOT EXISTS sigmud_carmenalto
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE sigmud_carmenalto;

-- ============================================================
-- SIGMUD - Sistema de Gestión Municipal Distrital
-- Municipalidad Distrital de Carmen Alto
-- Provincia de Huamanga - Región Ayacucho - Perú
-- Script de creación de esquema y datos de prueba (MySQL 8.0)
-- ============================================================
-- Este script es idempotente: usa CREATE TABLE IF NOT EXISTS e
-- INSERT IGNORE, por lo que puede ejecutarse varias veces sin
-- duplicar información.
-- ============================================================

-- ------------------------------------------------------------
-- 1. TABLA: usuario
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,
    rol ENUM('ADMIN','MESA_PARTES','RENTAS','FISCALIZACION','ALMACEN') NOT NULL,
    estado BOOLEAN DEFAULT TRUE
);

-- ------------------------------------------------------------
-- 2. TABLA: contribuyente
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS contribuyente (
    dni_ruc VARCHAR(11) PRIMARY KEY,
    nombres_razon_social VARCHAR(150) NOT NULL,
    tipo_persona ENUM('NATURAL','JURIDICA') NOT NULL,
    telefono VARCHAR(9),
    direccion VARCHAR(200),
    estado BOOLEAN DEFAULT TRUE
);

-- ------------------------------------------------------------
-- 3. TABLA: tramite
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tramite (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dni_ruc_contribuyente VARCHAR(11) NOT NULL,
    area ENUM('RENTAS','DESARROLLO_URBANO','FISCALIZACION','REGISTRO_CIVIL') NOT NULL,
    tipo_tramite VARCHAR(100) NOT NULL,
    descripcion TEXT,
    estado ENUM('PENDIENTE','EN_PROCESO','ATENDIDO','RECHAZADO') NOT NULL,
    fecha_registro DATETIME,
    CONSTRAINT fk_tramite_contribuyente FOREIGN KEY (dni_ruc_contribuyente)
        REFERENCES contribuyente(dni_ruc)
);

-- ------------------------------------------------------------
-- 4. TABLA: reclamo
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS reclamo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dni_ruc_contribuyente VARCHAR(11) NOT NULL,
    descripcion TEXT,
    prioridad ENUM('BAJA','MEDIA','ALTA','CRITICA') NOT NULL,
    estado ENUM('PENDIENTE','EN_ATENCION','RESUELTO') NOT NULL,
    fecha_registro DATETIME,
    CONSTRAINT fk_reclamo_contribuyente FOREIGN KEY (dni_ruc_contribuyente)
        REFERENCES contribuyente(dni_ruc)
);

-- ------------------------------------------------------------
-- 5. TABLA: cita
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cita (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dni_ruc_contribuyente VARCHAR(11) NOT NULL,
    area VARCHAR(50) NOT NULL,
    funcionario VARCHAR(100) NOT NULL,
    ventanilla VARCHAR(10) NOT NULL,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    estado ENUM('PROGRAMADA','ATENDIDA','CANCELADA') NOT NULL,
    CONSTRAINT fk_cita_contribuyente FOREIGN KEY (dni_ruc_contribuyente)
        REFERENCES contribuyente(dni_ruc)
);

-- ------------------------------------------------------------
-- 6. TABLA: puesto
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS puesto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    mercado VARCHAR(100) NOT NULL,
    sector ENUM('ABARROTES','CARNES','VERDURAS','ROPA','COMIDAS') NOT NULL,
    numero VARCHAR(10) NOT NULL,
    estado ENUM('DISPONIBLE','OCUPADO','INACTIVO') NOT NULL
);

-- ------------------------------------------------------------
-- 7. TABLA: asignacion_puesto
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS asignacion_puesto (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dni_comerciante VARCHAR(11) NOT NULL,
    id_puesto INT NOT NULL,
    giro_comercial VARCHAR(100),
    fecha_asignacion DATE,
    fecha_liberacion DATE NULL,
    CONSTRAINT fk_asignacion_puesto FOREIGN KEY (id_puesto)
        REFERENCES puesto(id)
);

-- ------------------------------------------------------------
-- 8. TABLA: material
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS material (
    codigo VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 0,
    unidad_medida VARCHAR(20)
);

-- ------------------------------------------------------------
-- 9. TABLA: movimiento_stock
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS movimiento_stock (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo_material VARCHAR(20) NOT NULL,
    tipo_movimiento ENUM('INGRESO','SALIDA') NOT NULL,
    cantidad INT NOT NULL,
    fecha DATETIME,
    area_solicitante VARCHAR(50),
    CONSTRAINT fk_movimiento_material FOREIGN KEY (codigo_material)
        REFERENCES material(codigo)
);

-- ============================================================
-- DATOS DE PRUEBA
-- ============================================================

-- Usuario administrador por defecto: admin / admin123
INSERT IGNORE INTO usuario (username, password, nombre_completo, rol, estado) VALUES
('admin', 'admin123', 'Administrador del Sistema', 'ADMIN', TRUE),
('mesapartes', 'mesa123', 'Rosa Palomino Vega', 'MESA_PARTES', TRUE),
('rentas', 'rentas123', 'Luis Chávez Rojas', 'RENTAS', TRUE),
('fiscalizacion', 'fiscal123', 'Ana Torres Soto', 'FISCALIZACION', TRUE),
('almacen', 'almacen123', 'Pedro Ccanto Milla', 'ALMACEN', TRUE);

-- 5 contribuyentes de ejemplo (vecinos de Carmen Alto)
INSERT IGNORE INTO contribuyente (dni_ruc, nombres_razon_social, tipo_persona, telefono, direccion, estado) VALUES
('70123456', 'Juan Quispe Mamani', 'NATURAL', '987654321', 'Jr. Lima 245, Carmen Alto', TRUE),
('71234567', 'María Flores Ccanto', 'NATURAL', '976543210', 'Av. Los Andes 120, Carmen Alto', TRUE),
('72345678', 'Carlos Sánchez Huamán', 'NATURAL', '965432109', 'Jr. Ayacucho 380, Carmen Alto', TRUE),
('20512345678', 'Comercial Los Andes S.A.C.', 'JURIDICA', '954321098', 'Av. Mariscal Cáceres 500, Carmen Alto', TRUE),
('20498765432', 'Distribuidora Carmen Alto E.I.R.L.', 'JURIDICA', '943210987', 'Jr. Bolívar 156, Carmen Alto', TRUE);

-- 10 puestos del Mercado Modelo de Carmen Alto
INSERT IGNORE INTO puesto (mercado, sector, numero, estado) VALUES
('Mercado Modelo de Carmen Alto', 'ABARROTES', 'A-01', 'DISPONIBLE'),
('Mercado Modelo de Carmen Alto', 'ABARROTES', 'A-02', 'DISPONIBLE'),
('Mercado Modelo de Carmen Alto', 'CARNES', 'C-01', 'DISPONIBLE'),
('Mercado Modelo de Carmen Alto', 'CARNES', 'C-02', 'DISPONIBLE'),
('Mercado Modelo de Carmen Alto', 'VERDURAS', 'V-01', 'DISPONIBLE'),
('Mercado Modelo de Carmen Alto', 'VERDURAS', 'V-02', 'DISPONIBLE'),
('Mercado Modelo de Carmen Alto', 'ROPA', 'R-01', 'DISPONIBLE'),
('Mercado Modelo de Carmen Alto', 'ROPA', 'R-02', 'DISPONIBLE'),
('Mercado Modelo de Carmen Alto', 'COMIDAS', 'K-01', 'DISPONIBLE'),
('Mercado Modelo de Carmen Alto', 'COMIDAS', 'K-02', 'DISPONIBLE');

-- 10 materiales de almacén
INSERT IGNORE INTO material (codigo, nombre, stock_actual, stock_minimo, unidad_medida) VALUES
('MAT-001', 'Cemento Portland 42.5kg', 120, 30, 'BOLSA'),
('MAT-002', 'Ladrillo pandereta', 3000, 500, 'UNIDAD'),
('MAT-003', 'Arena gruesa', 40, 10, 'M3'),
('MAT-004', 'Piedra chancada 1/2"', 25, 8, 'M3'),
('MAT-005', 'Fierro corrugado 1/2"', 60, 15, 'VARILLA'),
('MAT-006', 'Pintura látex blanco', 18, 5, 'GALON'),
('MAT-007', 'Tubería PVC 4"', 35, 10, 'TUBO'),
('MAT-008', 'Papel bond A4', 50, 20, 'MILLAR'),
('MAT-009', 'Tóner impresora HP', 4, 6, 'UNIDAD'),
('MAT-010', 'Guantes de trabajo', 22, 12, 'PAR');

-- Trámites de ejemplo
INSERT IGNORE INTO tramite (dni_ruc_contribuyente, area, tipo_tramite, descripcion, estado, fecha_registro) VALUES
('70123456', 'RENTAS', 'Licencia de funcionamiento', 'Solicitud de licencia para bodega', 'PENDIENTE', '2026-10-01 09:15:00'),
('71234567', 'DESARROLLO_URBANO', 'Licencia de construcción', 'Ampliación de vivienda segundo piso', 'EN_PROCESO', '2026-10-03 11:00:00'),
('20512345678', 'RENTAS', 'Constancia de no adeudo', 'Constancia para trámite bancario', 'ATENDIDO', '2026-10-05 08:30:00'),
('72345678', 'REGISTRO_CIVIL', 'Acta de nacimiento', 'Copia certificada de partida', 'PENDIENTE', '2026-10-06 10:45:00'),
('20498765432', 'FISCALIZACION', 'Autorización de anuncio', 'Letrero publicitario en fachada', 'RECHAZADO', '2026-10-07 16:20:00');

-- Reclamos de ejemplo
INSERT IGNORE INTO reclamo (dni_ruc_contribuyente, descripcion, prioridad, estado, fecha_registro) VALUES
('70123456', 'Buzón de desagüe colapsado en Jr. Lima', 'ALTA', 'PENDIENTE', '2026-10-08 07:30:00'),
('71234567', 'Poste de luz en mal estado, riesgo de caída', 'CRITICA', 'EN_ATENCION', '2026-10-08 08:10:00'),
('72345678', 'Acumulación de basura en la esquina', 'MEDIA', 'PENDIENTE', '2026-10-09 12:00:00'),
('20512345678', 'Vereda destruida frente al local', 'BAJA', 'RESUELTO', '2026-10-02 15:45:00');

-- Citas de ejemplo
INSERT IGNORE INTO cita (dni_ruc_contribuyente, area, funcionario, ventanilla, fecha, hora, estado) VALUES
('70123456', 'RENTAS', 'Luis Chávez Rojas', 'V1', '2026-11-10', '09:00:00', 'PROGRAMADA'),
('71234567', 'DESARROLLO_URBANO', 'Ing. Marta Ríos', 'V2', '2026-11-10', '10:00:00', 'PROGRAMADA'),
('72345678', 'REGISTRO_CIVIL', 'Rosa Palomino Vega', 'V3', '2026-11-11', '11:30:00', 'PROGRAMADA');

-- ============================================================
-- VERIFICACION RAPIDA DE DATOS CARGADOS
-- ============================================================
SELECT 'usuario' AS tabla, COUNT(*) AS registros FROM usuario
UNION ALL SELECT 'contribuyente', COUNT(*) FROM contribuyente
UNION ALL SELECT 'tramite', COUNT(*) FROM tramite
UNION ALL SELECT 'reclamo', COUNT(*) FROM reclamo
UNION ALL SELECT 'cita', COUNT(*) FROM cita
UNION ALL SELECT 'puesto', COUNT(*) FROM puesto
UNION ALL SELECT 'material', COUNT(*) FROM material;
