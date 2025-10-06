-- Script para crear la base de datos SQLite
-- Archivo: crear_bd.sql

-- Crear tabla productos
CREATE TABLE IF NOT EXISTS productos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    precio INTEGER NOT NULL,
    stock INTEGER NOT NULL
);

-- Insertar datos de ejemplo
INSERT INTO productos (nombre, precio, stock) VALUES 
    ('Laptop', 15000, 5),
    ('Mouse', 300, 20),
    ('Teclado', 500, 15),
    ('Monitor', 3000, 8),
    ('Audífonos', 800, 25),
    ('Webcam', 1200, 10),
    ('Impresora', 2500, 3),
    ('Router WiFi', 1800, 7),
    ('Disco Duro 1TB', 1400, 12),
    ('Memoria RAM 8GB', 900, 18);

-- Verificar datos insertados
SELECT COUNT(*) as total_productos FROM productos;
SELECT * FROM productos LIMIT 5;