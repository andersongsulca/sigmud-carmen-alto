CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    telefono VARCHAR(20),
    foto VARCHAR(255),
    rol_id BIGINT NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    intentos_fallidos INT DEFAULT 0,
    ultimo_acceso TIMESTAMP NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (rol_id) REFERENCES roles(id)
);

INSERT INTO roles (nombre) VALUES ('ADMINISTRADOR') ON DUPLICATE KEY UPDATE nombre=nombre;
INSERT INTO roles (nombre) VALUES ('SECRETARIO') ON DUPLICATE KEY UPDATE nombre=nombre;
INSERT INTO roles (nombre) VALUES ('MESA_PARTES') ON DUPLICATE KEY UPDATE nombre=nombre;
INSERT INTO roles (nombre) VALUES ('ALMACENERO') ON DUPLICATE KEY UPDATE nombre=nombre;
INSERT INTO roles (nombre) VALUES ('INSPECTOR') ON DUPLICATE KEY UPDATE nombre=nombre;
INSERT INTO roles (nombre) VALUES ('CIUDADANO') ON DUPLICATE KEY UPDATE nombre=nombre;

INSERT INTO usuarios (username, password, nombre, email, rol_id, activo) 
SELECT 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'Administrador Principal', 'admin@carmenalto.gob.pe', id, TRUE
FROM roles WHERE nombre = 'ADMINISTRADOR'
ON DUPLICATE KEY UPDATE username=username;