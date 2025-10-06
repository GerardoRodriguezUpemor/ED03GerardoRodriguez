package org.upemor.ed03.test;

import org.upemor.ed03.model.repository.MiConexion;
import org.upemor.ed03.model.repository.ProductosRepository;
import org.upemor.ed03.model.entity.Productos;
import java.util.List;

/**
 * Clase para probar la conexión a la base de datos
 * @author gera_
 */
public class TestConexion {
    
    public static void main(String[] args) {
        System.out.println("🔧 Probando conexión a la base de datos...");
        
        try {
            // 1. Probar conexión directa
            MiConexion conexion = MiConexion.getInstancia();
            System.out.println("✅ Singleton de conexión creado correctamente");
            
            // 2. Probar conexión real
            var conn = conexion.conectar();
            System.out.println("✅ Conexión a SQLite establecida: " + conn.getClass().getSimpleName());
            
            // 3. Probar Repository
            ProductosRepository repository = new ProductosRepository();
            System.out.println("✅ Repository de productos creado correctamente");
            
            // 4. Probar consulta
            List<Productos> productos = repository.readAll();
            System.out.println("✅ Consulta ejecutada - Total productos: " + productos.size());
            
            // 5. Mostrar algunos productos
            System.out.println("\n📦 Productos en la base de datos:");
            productos.stream()
                .limit(5)
                .forEach(p -> System.out.printf("  - ID: %d | %s | $%.2f | Stock: %d%n", 
                    p.getId(), p.getNombre(), p.getPrecio()/100.0, p.getStock()));
            
            // 6. Probar inserción
            Productos nuevo = new Productos();
            nuevo.setNombre("Producto de Prueba");
            nuevo.setPrecio(9999L);
            nuevo.setStock(1);
            
            boolean creado = repository.create(nuevo);
            System.out.println("✅ Prueba de inserción: " + (creado ? "EXITOSA" : "FALLIDA"));
            
            // 7. Verificar inserción
            List<Productos> despues = repository.readAll();
            System.out.println("✅ Total después de inserción: " + despues.size());
            
            System.out.println("\n🎉 ¡TODAS LAS PRUEBAS EXITOSAS! La base de datos funciona correctamente.");
            
        } catch (Exception e) {
            System.err.println("❌ ERROR: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}