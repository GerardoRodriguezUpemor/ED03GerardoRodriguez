-- Esquema de base de datos para SQLite
-- Archivo: docs/SqLite_BaseDeDatos.sql

-- ============================================
-- ESQUEMA DE BASE DE DATOS PARA ED03
-- Sistema de Inventario de Productos
-- ============================================

-- Crear tabla productos
CREATE TABLE productos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,  -- Clave primaria auto-incremental
    nombre TEXT NOT NULL,                  -- Nombre del producto (requerido)
    precio INTEGER NOT NULL,               -- Precio en centavos (requerido)
    stock INTEGER NOT NULL                 -- Cantidad en inventario (requerido)
);

-- Índices para mejorar performance
CREATE INDEX IF NOT EXISTS idx_productos_nombre ON productos(nombre);
CREATE INDEX IF NOT EXISTS idx_productos_precio ON productos(precio);
CREATE INDEX IF NOT EXISTS idx_productos_stock ON productos(stock);

-- ============================================
-- DATOS DE EJEMPLO PARA TESTING
-- ============================================

-- Limpiar datos existentes (opcional)
-- DELETE FROM productos;

-- Insertar productos de ejemplo
INSERT OR REPLACE INTO productos (id, nombre, precio, stock) VALUES 
    (1, 'Laptop Gaming MSI', 25000, 3),
    (2, 'Mouse Logitech MX Master', 1200, 15),
    (3, 'Teclado Mecánico RGB', 1800, 8),
    (4, 'Monitor 4K 27"', 8500, 5),
    (5, 'Audífonos Sony WH-1000XM4', 4500, 12),
    (6, 'Webcam 1080p', 800, 20),
    (7, 'Impresora HP LaserJet', 3200, 4),
    (8, 'Router WiFi 6', 2100, 7),
    (9, 'Disco SSD 1TB', 2800, 10),
    (10, 'Memoria RAM DDR4 16GB', 1600, 25);

-- ============================================
-- CONSULTAS DE VERIFICACIÓN
-- ============================================

-- Verificar que se creó correctamente
SELECT 'Total de productos:' as info, COUNT(*) as cantidad FROM productos;
SELECT 'Productos con stock bajo:' as info, COUNT(*) as cantidad FROM productos WHERE stock <= 5;
SELECT 'Producto más caro:' as info, nombre, precio FROM productos ORDER BY precio DESC LIMIT 1;
SELECT 'Producto más barato:' as info, nombre, precio FROM productos ORDER BY precio ASC LIMIT 1;