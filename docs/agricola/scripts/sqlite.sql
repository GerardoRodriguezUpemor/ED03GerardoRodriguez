-- ============================================
-- SCRIPT SQL PARA SQLITE
-- Base de datos agrícola - Copia local
-- ============================================

-- Tabla: zona_agricola
CREATE TABLE IF NOT EXISTS zona_agricola (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo TEXT NOT NULL UNIQUE,
    nombre TEXT NOT NULL,
    estado TEXT NOT NULL,
    superficie_hectareas REAL NOT NULL,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT DEFAULT CURRENT_TIMESTAMP
);

-- Tabla: cultivo
CREATE TABLE IF NOT EXISTS cultivo (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo TEXT NOT NULL UNIQUE,
    nombre TEXT NOT NULL,
    nombre_cientifico TEXT,
    tipo TEXT,
    dias_ciclo INTEGER NOT NULL,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT DEFAULT CURRENT_TIMESTAMP
);

-- Tabla: origen_volumen
CREATE TABLE IF NOT EXISTS origen_volumen (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo TEXT NOT NULL UNIQUE,
    descripcion TEXT NOT NULL,
    tipo TEXT NOT NULL,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT DEFAULT CURRENT_TIMESTAMP
);

-- Tabla: ciclo_agricola
CREATE TABLE IF NOT EXISTS ciclo_agricola (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo TEXT NOT NULL UNIQUE,
    descripcion TEXT NOT NULL,
    anio INTEGER NOT NULL,
    tipo_ciclo TEXT NOT NULL,
    fecha_inicio TEXT,
    fecha_fin TEXT,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT DEFAULT CURRENT_TIMESTAMP
);

-- Tabla: siembra
CREATE TABLE IF NOT EXISTS siembra (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo TEXT NOT NULL UNIQUE,
    zona_agricola_id INTEGER NOT NULL,
    cultivo_id INTEGER NOT NULL,
    ciclo_agricola_id INTEGER NOT NULL,
    origen_volumen_id INTEGER NOT NULL,
    fecha_siembra TEXT NOT NULL,
    fecha_cosecha_estimada TEXT,
    superficie_sembrada REAL NOT NULL,
    volumen_esperado REAL,
    volumen_real REAL,
    estado TEXT NOT NULL,
    created_at TEXT DEFAULT CURRENT_TIMESTAMP,
    updated_at TEXT DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (zona_agricola_id) REFERENCES zona_agricola(id) ON DELETE CASCADE,
    FOREIGN KEY (cultivo_id) REFERENCES cultivo(id) ON DELETE CASCADE,
    FOREIGN KEY (ciclo_agricola_id) REFERENCES ciclo_agricola(id) ON DELETE CASCADE,
    FOREIGN KEY (origen_volumen_id) REFERENCES origen_volumen(id) ON DELETE CASCADE
);

-- Índices para mejorar rendimiento
CREATE INDEX IF NOT EXISTS idx_siembra_zona ON siembra(zona_agricola_id);
CREATE INDEX IF NOT EXISTS idx_siembra_cultivo ON siembra(cultivo_id);
CREATE INDEX IF NOT EXISTS idx_siembra_ciclo ON siembra(ciclo_agricola_id);
CREATE INDEX IF NOT EXISTS idx_siembra_fecha ON siembra(fecha_siembra);
CREATE INDEX IF NOT EXISTS idx_ciclo_anio ON ciclo_agricola(anio);

-- Datos de ejemplo
INSERT OR IGNORE INTO zona_agricola (codigo, nombre, estado, superficie_hectareas) VALUES
('Z1', 'Zona de riego agrícola 1', 'Activo', 1500.50),
('Z2', 'Zona de riego agrícola 2', 'Activo', 2300.75),
('Z3', 'Zona de riego agrícola 3', 'Activo', 1800.00);

INSERT OR IGNORE INTO cultivo (codigo, nombre, nombre_cientifico, tipo, dias_ciclo) VALUES
('C1', 'Maíz', 'Zea mays', 'Cereal', 120),
('C2', 'Trigo', 'Triticum aestivum', 'Cereal', 150),
('C3', 'Café', 'Coffea arabica', 'Perenne', 365);

INSERT OR IGNORE INTO origen_volumen (codigo, descripcion, tipo) VALUES
('OR1', 'Pozo', 'Subterráneo'),
('OR2', 'Presa', 'Superficial'),
('OR3', 'Rios', 'Superficial');

INSERT OR IGNORE INTO ciclo_agricola (codigo, descripcion, anio, tipo_ciclo, fecha_inicio, fecha_fin) VALUES
('CIC1', 'Primavera', 2024, 'Primavera', '01/03/2024', '31/05/2024'),
('CIC2', 'Verano', 2024, 'Verano', '01/06/2024', '31/08/2024'),
('CIC3', 'Otoño', 2024, 'Otoño', '01/09/2024', '30/11/2024');
