-- ============================================================
-- SIGMUD - Sistema de Gestion Municipal Distrital
-- Municipalidad Distrital de Carmen Alto (Huamanga - Ayacucho)
-- ============================================================
-- SCRIPT PARA IMPORTAR DE FRENTE EN PostgreSQL
--
--   psql -U postgres -p 5433 -f database\SIGMUD_POSTGRES.sql
--
-- En pgAdmin: Query Tool > pegar este archivo > Execute (play).
-- Opcional, solo cambia el número de puerto de tu servidor.
--
-- NOTA pgAdmin: \gexec y \connect son comandos de psql. Si usas
-- pgAdmin, crea primero la base desde el menú (Databases > Create)
-- o con: psql -U postgres -p 5433 -c "CREATE DATABASE sigmud_carmenalto"
-- y ejecuta del archivo solo la parte de CREATE TABLE / INSERT,
-- conectado a la base sigmud_carmenalto.
--
-- No es necesario ejecutarlo: Spring Boot ya carga
-- src/main/resources/db/schema-postgres.sql al iniciar. Lo único
-- que PostgreSQL sí exige es que la base exista antes de arrancar
-- (por eso este archivo empieza con CREATE DATABASE).
-- Idempotente: se puede ejecutar varias veces.
-- ============================================================

-- Cambia 5433 por el puerto de tu servidor si es distinto.
\set ON_ERROR_STOP on

SELECT 'Creando base de datos...' AS paso;

-- CREATE DATABASE no puede ir dentro de IF NOT EXISTS: se protege
-- consultando pg_database primero.
SELECT 'CREATE DATABASE sigmud_carmenalto WITH ENCODING ''UTF8'''
WHERE NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = 'sigmud_carmenalto')
\gexec

\connect sigmud_carmenalto

-- ============================================================
-- ESQUEMA + DATOS DE PRUEBA
-- ============================================================

-- ------------------------------------------------------------
-- 1. usuario
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(150) NOT NULL,
    rol VARCHAR(15) NOT NULL,
    estado BOOLEAN DEFAULT TRUE,
    CONSTRAINT ck_usuario_rol CHECK (rol IN ('ADMIN','MESA_PARTES','RENTAS','FISCALIZACION','ALMACEN'))
);

-- ------------------------------------------------------------
-- 2. contribuyente  (PK natural: dni_ruc)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS contribuyente (
    dni_ruc VARCHAR(11) PRIMARY KEY,
    nombres_razon_social VARCHAR(150) NOT NULL,
    tipo_persona VARCHAR(10) NOT NULL,
    telefono VARCHAR(9),
    direccion VARCHAR(200),
    estado BOOLEAN DEFAULT TRUE,
    CONSTRAINT ck_contribuyente_tipo CHECK (tipo_persona IN ('NATURAL','JURIDICA'))
);

-- ------------------------------------------------------------
-- 3. tramite
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS tramite (
    id SERIAL PRIMARY KEY,
    dni_ruc_contribuyente VARCHAR(11) NOT NULL,
    area VARCHAR(20) NOT NULL,
    tipo_tramite VARCHAR(100) NOT NULL,
    descripcion TEXT,
    estado VARCHAR(15) NOT NULL,
    fecha_registro TIMESTAMP,
    CONSTRAINT ck_tramite_area CHECK (area IN ('RENTAS','DESARROLLO_URBANO','FISCALIZACION','REGISTRO_CIVIL')),
    CONSTRAINT ck_tramite_estado CHECK (estado IN ('PENDIENTE','EN_PROCESO','ATENDIDO','RECHAZADO')),
    CONSTRAINT fk_tramite_contribuyente FOREIGN KEY (dni_ruc_contribuyente)
        REFERENCES contribuyente(dni_ruc)
);

-- ------------------------------------------------------------
-- 4. reclamo
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS reclamo (
    id SERIAL PRIMARY KEY,
    dni_ruc_contribuyente VARCHAR(11) NOT NULL,
    descripcion TEXT,
    prioridad VARCHAR(10) NOT NULL,
    estado VARCHAR(15) NOT NULL,
    fecha_registro TIMESTAMP,
    CONSTRAINT ck_reclamo_prioridad CHECK (prioridad IN ('BAJA','MEDIA','ALTA','CRITICA')),
    CONSTRAINT ck_reclamo_estado CHECK (estado IN ('PENDIENTE','EN_ATENCION','RESUELTO')),
    CONSTRAINT fk_reclamo_contribuyente FOREIGN KEY (dni_ruc_contribuyente)
        REFERENCES contribuyente(dni_ruc)
);

-- ------------------------------------------------------------
-- 5. cita
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cita (
    id SERIAL PRIMARY KEY,
    dni_ruc_contribuyente VARCHAR(11) NOT NULL,
    area VARCHAR(50) NOT NULL,
    funcionario VARCHAR(100) NOT NULL,
    ventanilla VARCHAR(10) NOT NULL,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    estado VARCHAR(15) NOT NULL,
    CONSTRAINT ck_cita_estado CHECK (estado IN ('PROGRAMADA','ATENDIDA','CANCELADA')),
    CONSTRAINT fk_cita_contribuyente FOREIGN KEY (dni_ruc_contribuyente)
        REFERENCES contribuyente(dni_ruc)
);

-- ------------------------------------------------------------
-- 6. puesto
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS puesto (
    id SERIAL PRIMARY KEY,
    mercado VARCHAR(100) NOT NULL,
    sector VARCHAR(15) NOT NULL,
    numero VARCHAR(10) NOT NULL,
    estado VARCHAR(15) NOT NULL,
    CONSTRAINT ck_puesto_sector CHECK (sector IN ('ABARROTES','CARNES','VERDURAS','ROPA','COMIDAS')),
    CONSTRAINT ck_puesto_estado CHECK (estado IN ('DISPONIBLE','OCUPADO','INACTIVO'))
);

-- ------------------------------------------------------------
-- 7. asignacion_puesto
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS asignacion_puesto (
    id SERIAL PRIMARY KEY,
    dni_comerciante VARCHAR(11) NOT NULL,
    id_puesto INT NOT NULL,
    giro_comercial VARCHAR(100),
    fecha_asignacion DATE,
    fecha_liberacion DATE NULL,
    CONSTRAINT fk_asignacion_puesto FOREIGN KEY (id_puesto)
        REFERENCES puesto(id)
);

-- ------------------------------------------------------------
-- 8. material  (PK natural: codigo)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS material (
    codigo VARCHAR(20) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    stock_actual INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 0,
    unidad_medida VARCHAR(20)
);

-- ------------------------------------------------------------
-- 9. movimiento_stock
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS movimiento_stock (
    id SERIAL PRIMARY KEY,
    codigo_material VARCHAR(20) NOT NULL,
    tipo_movimiento VARCHAR(10) NOT NULL,
    cantidad INT NOT NULL,
    fecha TIMESTAMP,
    area_solicitante VARCHAR(50),
    CONSTRAINT ck_movimiento_tipo CHECK (tipo_movimiento IN ('INGRESO','SALIDA')),
    CONSTRAINT fk_movimiento_material FOREIGN KEY (codigo_material)
        REFERENCES material(codigo)
);

-- ============================================================
-- DATOS DE PRUEBA (solo si la tabla esta vacia)
-- ============================================================

-- Usuario administrador por defecto: admin / admin123
INSERT INTO usuario (username, password, nombre_completo, rol, estado)
SELECT * FROM (VALUES
    ('admin', 'admin123', 'Administrador del Sistema', 'ADMIN', TRUE),
    ('mesapartes', 'mesa123', 'Rosa Palomino Vega', 'MESA_PARTES', TRUE),
    ('rentas', 'rentas123', 'Luis Chávez Rojas', 'RENTAS', TRUE),
    ('fiscalizacion', 'fiscal123', 'Ana Torres Soto', 'FISCALIZACION', TRUE),
    ('almacen', 'almacen123', 'Pedro Ccanto Milla', 'ALMACEN', TRUE)
) AS v
WHERE NOT EXISTS (SELECT 1 FROM usuario);

-- 5 contribuyentes de ejemplo (vecinos de Carmen Alto)
INSERT INTO contribuyente (dni_ruc, nombres_razon_social, tipo_persona, telefono, direccion, estado)
SELECT * FROM (VALUES
    ('70123456', 'Juan Quispe Mamani', 'NATURAL', '987654321', 'Jr. Lima 245, Carmen Alto', TRUE),
    ('71234567', 'María Flores Ccanto', 'NATURAL', '976543210', 'Av. Los Andes 120, Carmen Alto', TRUE),
    ('72345678', 'Carlos Sánchez Huamán', 'NATURAL', '965432109', 'Jr. Ayacucho 380, Carmen Alto', TRUE),
    ('20512345678', 'Comercial Los Andes S.A.C.', 'JURIDICA', '954321098', 'Av. Mariscal Cáceres 500, Carmen Alto', TRUE),
    ('20498765432', 'Distribuidora Carmen Alto E.I.R.L.', 'JURIDICA', '943210987', 'Jr. Bolívar 156, Carmen Alto', TRUE)
) AS v
WHERE NOT EXISTS (SELECT 1 FROM contribuyente);

-- 10 puestos del Mercado Modelo de Carmen Alto
INSERT INTO puesto (mercado, sector, numero, estado)
SELECT * FROM (VALUES
    ('Mercado Modelo de Carmen Alto', 'ABARROTES', 'A-01', 'DISPONIBLE'),
    ('Mercado Modelo de Carmen Alto', 'ABARROTES', 'A-02', 'DISPONIBLE'),
    ('Mercado Modelo de Carmen Alto', 'CARNES', 'C-01', 'DISPONIBLE'),
    ('Mercado Modelo de Carmen Alto', 'CARNES', 'C-02', 'DISPONIBLE'),
    ('Mercado Modelo de Carmen Alto', 'VERDURAS', 'V-01', 'DISPONIBLE'),
    ('Mercado Modelo de Carmen Alto', 'VERDURAS', 'V-02', 'DISPONIBLE'),
    ('Mercado Modelo de Carmen Alto', 'ROPA', 'R-01', 'DISPONIBLE'),
    ('Mercado Modelo de Carmen Alto', 'ROPA', 'R-02', 'DISPONIBLE'),
    ('Mercado Modelo de Carmen Alto', 'COMIDAS', 'K-01', 'DISPONIBLE'),
    ('Mercado Modelo de Carmen Alto', 'COMIDAS', 'K-02', 'DISPONIBLE')
) AS v
WHERE NOT EXISTS (SELECT 1 FROM puesto);

-- 10 materiales de almacén (MAT-009 queda en stock crítico a propósito)
INSERT INTO material (codigo, nombre, stock_actual, stock_minimo, unidad_medida)
SELECT * FROM (VALUES
    ('MAT-001', 'Cemento Portland 42.5kg', 120, 30, 'BOLSA'),
    ('MAT-002', 'Ladrillo pandereta', 3000, 500, 'UNIDAD'),
    ('MAT-003', 'Arena gruesa', 40, 10, 'M3'),
    ('MAT-004', 'Piedra chancada 1/2"', 25, 8, 'M3'),
    ('MAT-005', 'Fierro corrugado 1/2"', 60, 15, 'VARILLA'),
    ('MAT-006', 'Pintura látex blanco', 18, 5, 'GALON'),
    ('MAT-007', 'Tubería PVC 4"', 35, 10, 'TUBO'),
    ('MAT-008', 'Papel bond A4', 50, 20, 'MILLAR'),
    ('MAT-009', 'Tóner impresora HP', 4, 6, 'UNIDAD'),
    ('MAT-010', 'Guantes de trabajo', 22, 12, 'PAR')
) AS v(codigo, nombre, stock_actual, stock_minimo, unidad_medida)
WHERE NOT EXISTS (SELECT 1 FROM material);

-- Trámites de ejemplo
INSERT INTO tramite (dni_ruc_contribuyente, area, tipo_tramite, descripcion, estado, fecha_registro)
SELECT * FROM (VALUES
    ('70123456', 'RENTAS', 'Licencia de funcionamiento', 'Solicitud de licencia para bodega', 'PENDIENTE', TIMESTAMP '2026-10-01 09:15:00'),
    ('71234567', 'DESARROLLO_URBANO', 'Licencia de construcción', 'Ampliación de vivienda segundo piso', 'EN_PROCESO', TIMESTAMP '2026-10-03 11:00:00'),
    ('20512345678', 'RENTAS', 'Constancia de no adeudo', 'Constancia para trámite bancario', 'ATENDIDO', TIMESTAMP '2026-10-05 08:30:00'),
    ('72345678', 'REGISTRO_CIVIL', 'Acta de nacimiento', 'Copia certificada de partida', 'PENDIENTE', TIMESTAMP '2026-10-06 10:45:00'),
    ('20498765432', 'FISCALIZACION', 'Autorización de anuncio', 'Letrero publicitario en fachada', 'RECHAZADO', TIMESTAMP '2026-10-07 16:20:00')
) AS v
WHERE NOT EXISTS (SELECT 1 FROM tramite);

-- Reclamos de ejemplo
INSERT INTO reclamo (dni_ruc_contribuyente, descripcion, prioridad, estado, fecha_registro)
SELECT * FROM (VALUES
    ('70123456', 'Buzón de desagüe colapsado en Jr. Lima', 'ALTA', 'PENDIENTE', TIMESTAMP '2026-10-08 07:30:00'),
    ('71234567', 'Poste de luz en mal estado, riesgo de caída', 'CRITICA', 'EN_ATENCION', TIMESTAMP '2026-10-08 08:10:00'),
    ('72345678', 'Acumulación de basura en la esquina', 'MEDIA', 'PENDIENTE', TIMESTAMP '2026-10-09 12:00:00'),
    ('20512345678', 'Vereda destruida frente al local', 'BAJA', 'RESUELTO', TIMESTAMP '2026-10-02 15:45:00')
) AS v
WHERE NOT EXISTS (SELECT 1 FROM reclamo);

-- Citas de ejemplo
INSERT INTO cita (dni_ruc_contribuyente, area, funcionario, ventanilla, fecha, hora, estado)
SELECT * FROM (VALUES
    ('70123456', 'RENTAS', 'Luis Chávez Rojas', 'V1', DATE '2026-11-10', TIME '09:00:00', 'PROGRAMADA'),
    ('71234567', 'DESARROLLO_URBANO', 'Ing. Marta Ríos', 'V2', DATE '2026-11-10', TIME '10:00:00', 'PROGRAMADA'),
    ('72345678', 'REGISTRO_CIVIL', 'Rosa Palomino Vega', 'V3', DATE '2026-11-11', TIME '11:30:00', 'PROGRAMADA')
) AS v
WHERE NOT EXISTS (SELECT 1 FROM cita);

-- ============================================================
-- VERIFICACION RAPIDA
-- ============================================================
SELECT 'usuario' AS tabla, COUNT(*) AS registros FROM usuario
UNION ALL SELECT 'contribuyente', COUNT(*) FROM contribuyente
UNION ALL SELECT 'tramite', COUNT(*) FROM tramite
UNION ALL SELECT 'reclamo', COUNT(*) FROM reclamo
UNION ALL SELECT 'cita', COUNT(*) FROM cita
UNION ALL SELECT 'puesto', COUNT(*) FROM puesto
UNION ALL SELECT 'material', COUNT(*) FROM material;
