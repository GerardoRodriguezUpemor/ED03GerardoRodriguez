package org.upemor.ed03.controller;

import java.util.List;
import org.upemor.ed03.model.entity.Productos;
import org.upemor.ed03.model.repository.ProductosRepository;

/**
 * Controlador para la gestión de productos.
 * Implementa la lógica de negocio y validaciones específicas para productos.
 * Extiende Controller usando el patrón Template Method.
 * 
 * @author gera_
 */
public class ProductosController extends Controller<ProductosRepository, Productos> {
    
    /**
     * Constructor que inicializa el repositorio de productos
     * @throws Exception Si no se puede crear la conexión a la base de datos
     */
    public ProductosController() throws Exception {
        this.repository = new ProductosRepository();
    }
    
    /**
     * Valida que un producto cumpla con todas las reglas de negocio.
     * Verifica que:
     * - El producto no sea nulo
     * - El nombre no sea nulo ni vacío
     * - El precio no sea negativo
     * - El stock no sea negativo
     * 
     * @param obj Producto a validar
     * @return true si el producto es válido
     * @throws Exception Con mensaje descriptivo si alguna validación falla
     */
    @Override
    protected boolean validate(Productos obj) throws Exception {
        if (obj == null) {
            throw new Exception("❌ El producto no puede ser nulo");
        }
        if (obj.getNombre() == null || obj.getNombre().trim().isEmpty()) {
            throw new Exception("❌ El nombre del producto no puede estar vacío");
        }
        if (obj.getPrecio() < 0) {
            throw new Exception("❌ El precio del producto no puede ser negativo (valor: " + obj.getPrecio() + ")");
        }
        if (obj.getStock() < 0) {
            throw new Exception("❌ El stock del producto no puede ser negativo (valor: " + obj.getStock() + ")");
        }
        return true;
    }
    
    /**
     * Busca un producto por su precio exacto
     * @param precio Precio del producto a buscar
     * @return Producto con el precio especificado, o null si no existe
     * @throws Exception Si ocurre un error durante la búsqueda
     */
    public Productos getByPrecio(long precio) throws Exception {
        try {
            return repository.readByPrecio(precio);
        } catch (Exception e) {
            System.err.println("❌ Error en " + this.getClass().getSimpleName() 
                + ".getByPrecio(): " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Busca un producto por su cantidad de stock exacta
     * @param stock Cantidad de stock del producto a buscar
     * @return Producto con el stock especificado, o null si no existe
     * @throws Exception Si ocurre un error durante la búsqueda
     */
    public Productos getByStock(int stock) throws Exception {
        try {
            return repository.readByStock(stock);
        } catch (Exception e) {
            System.err.println("❌ Error en " + this.getClass().getSimpleName() 
                + ".getByStock(): " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Busca productos que contengan el nombre especificado (búsqueda parcial).
     * Utiliza búsqueda con LIKE para encontrar coincidencias parciales.
     * 
     * @param nombre Texto a buscar en el nombre de los productos (puede ser parcial)
     * @return Lista de productos que coinciden con el texto de búsqueda, vacía si no hay coincidencias
     * @throws Exception Si ocurre un error durante la búsqueda o si el nombre es nulo/vacío
     */
    public List<Productos> searchByName(String nombre) throws Exception {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new Exception("❌ El nombre de búsqueda no puede estar vacío");
        }
        try {
            return repository.searchByName(nombre);
        } catch (Exception e) {
            System.err.println("❌ Error en " + this.getClass().getSimpleName() 
                + ".searchByName(): " + e.getMessage());
            throw e;
        }
    }
}
