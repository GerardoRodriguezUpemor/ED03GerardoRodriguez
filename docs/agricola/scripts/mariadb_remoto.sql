-- ============================================
-- SCRIPT SQL PARA MARIADB REMOTO
-- Base de datos agrícola - Réplica en nube
-- ============================================

-- Crear base de datos
CREATE DATABASE IF NOT EXISTS agricola_remoto;
USE agricola_remoto;

-- Tabla: zona_agricola
CREATE TABLE IF NOT EXISTS zona_agricola (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(200) NOT NULL,
    estado VARCHAR(50) NOT NULL,
    superficie_hectareas DOUBLE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_codigo (codigo),
    INDEX idx_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla: cultivo
CREATE TABLE IF NOT EXISTS cultivo (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(200) NOT NULL,
    nombre_cientifico VARCHAR(200),
    tipo VARCHAR(100),
    dias_ciclo INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_codigo (codigo),
    INDEX idx_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla: origen_volumen
CREATE TABLE IF NOT EXISTS origen_volumen (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(200) NOT NULL,
    tipo VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_codigo (codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla: ciclo_agricola
CREATE TABLE IF NOT EXISTS ciclo_agricola (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(200) NOT NULL,
    anio INT NOT NULL,
    tipo_ciclo VARCHAR(100) NOT NULL,
    fecha_inicio VARCHAR(20),
    fecha_fin VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_codigo (codigo),
    INDEX idx_anio (anio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla: siembra
CREATE TABLE IF NOT EXISTS siembra (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    zona_agricola_id BIGINT NOT NULL,
    cultivo_id BIGINT NOT NULL,
    ciclo_agricola_id BIGINT NOT NULL,
    origen_volumen_id BIGINT NOT NULL,
    fecha_siembra VARCHAR(20) NOT NULL,
    fecha_cosecha_estimada VARCHAR(20),
    superficie_sembrada DOUBLE NOT NULL,
    volumen_esperado DOUBLE,
    volumen_real DOUBLE,
    estado VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (zona_agricola_id) REFERENCES zona_agricola(id) ON DELETE CASCADE,
    FOREIGN KEY (cultivo_id) REFERENCES cultivo(id) ON DELETE CASCADE,
    FOREIGN KEY (ciclo_agricola_id) REFERENCES ciclo_agricola(id) ON DELETE CASCADE,
    FOREIGN KEY (origen_volumen_id) REFERENCES origen_volumen(id) ON DELETE CASCADE,
    INDEX idx_codigo (codigo),
    INDEX idx_zona (zona_agricola_id),
    INDEX idx_cultivo (cultivo_id),
    INDEX idx_ciclo (ciclo_agricola_id),
    INDEX idx_fecha (fecha_siembra),
    INDEX idx_estado (estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Vista para consultas de reporte
CREATE OR REPLACE VIEW v_siembras_detalle AS
SELECT 
    s.id,
    s.codigo,
    z.nombre AS zona_nombre,
    c.nombre AS cultivo_nombre,
    ci.descripcion AS ciclo_nombre,
    ci.anio AS ciclo_anio,
    o.descripcion AS origen_nombre,
    s.fecha_siembra,
    s.superficie_sembrada,
    s.volumen_esperado,
    s.volumen_real,
    s.estado,
    s.created_at
FROM siembra s
INNER JOIN zona_agricola z ON s.zona_agricola_id = z.id
INNER JOIN cultivo c ON s.cultivo_id = c.id
INNER JOIN ciclo_agricola ci ON s.ciclo_agricola_id = ci.id
INNER JOIN origen_volumen o ON s.origen_volumen_id = o.id;

-- Datos de ejemplo
INSERT INTO zona_agricola (codigo, nombre, estado, superficie_hectareas) VALUES
('Z1', 'Zona de riego agrícola 1', 'Activo', 1500.50),
('Z2', 'Zona de riego agrícola 2', 'Activo', 2300.75),
('Z3', 'Zona de riego agrícola 3', 'Activo', 1800.00)
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

INSERT INTO cultivo (codigo, nombre, nombre_cientifico, tipo, dias_ciclo) VALUES
('C1', 'Maíz', 'Zea mays', 'Cereal', 120),
('C2', 'Trigo', 'Triticum aestivum', 'Cereal', 150),
('C3', 'Café', 'Coffea arabica', 'Perenne', 365)
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

INSERT INTO origen_volumen (codigo, descripcion, tipo) VALUES
('OR1', 'Pozo', 'Subterráneo'),
('OR2', 'Presa', 'Superficial'),
('OR3', 'Rios', 'Superficial')
ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion);

INSERT INTO ciclo_agricola (codigo, descripcion, anio, tipo_ciclo, fecha_inicio, fecha_fin) VALUES
('CIC1', 'Primavera', 2024, 'Primavera', '01/03/2024', '31/05/2024'),
('CIC2', 'Verano', 2024, 'Verano', '01/06/2024', '31/08/2024'),
('CIC3', 'Otoño', 2024, 'Otoño', '01/09/2024', '30/11/2024')
ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion);

COMMIT;
