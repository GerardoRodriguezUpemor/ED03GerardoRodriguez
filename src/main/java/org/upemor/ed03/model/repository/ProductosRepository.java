package org.upemor.ed03.model.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.LinkedList;
import org.upemor.ed03.model.entity.Productos;

/**
 * Repositorio específico para la entidad Productos.
 * Extiende Repository implementando los métodos abstractos del patrón Template Method
 * y agregando métodos de búsqueda específicos para productos.
 * 
 * @author gera_
 */
public class ProductosRepository extends Repository<Productos> {
    
    /**
     * Constructor que inicializa el repositorio de productos
     * @throws Exception Si no se puede establecer la conexión a la base de datos
     */
    public ProductosRepository() throws Exception {
        super("productos", 4); // tabla "productos" con 4 campos: id, nombre, precio, stock
    }

    /**
     * Mapea un ResultSet a un objeto Productos.
     * Implementa el método abstracto de Repository (patrón Template Method).
     * 
     * @param rs ResultSet con los datos del producto
     * @return Objeto Productos con los datos del ResultSet
     * @throws Exception Si ocurre un error durante el mapeo
     */
    @Override
    protected Productos mappingObject(ResultSet rs) throws Exception {
        Productos producto = new Productos();
        producto.setId(rs.getLong("id"));
        producto.setNombre(rs.getString("nombre"));
        producto.setPrecio(rs.getLong("precio"));
        producto.setStock(rs.getInt("stock"));
        return producto;
    }

    /**
     * Establece los parámetros del PreparedStatement con los valores del objeto.
     * Implementa el método abstracto de Repository (patrón Template Method).
     * 
     * @param statement PreparedStatement a configurar
     * @param obj Objeto Productos con los valores
     * @param objNew true si es un CREATE (sin ID), false si es un UPDATE (con ID)
     * @throws Exception Si ocurre un error al establecer los parámetros
     */
    @Override
    protected void setStatementParameters(PreparedStatement statement, Productos obj, boolean objNew) throws Exception {
        if (!objNew) {
            // Si es un UPDATE, incluimos el ID en la primera posición
            statement.setLong(1, obj.getId());
            statement.setString(2, obj.getNombre());
            statement.setLong(3, obj.getPrecio());
            statement.setInt(4, obj.getStock());
        } else {
            // Si es un CREATE, no incluimos el ID (es auto-incremento)
            statement.setString(1, obj.getNombre());
            statement.setLong(2, obj.getPrecio());
            statement.setInt(3, obj.getStock());
        }
    }
    
    /**
     * Busca un producto por su precio exacto.
     * 
     * @param precio Precio del producto a buscar
     * @return Primer producto encontrado con ese precio, o null si no existe
     * @throws Exception Si ocurre un error durante la consulta
     */
    public Productos readByPrecio(long precio) throws Exception {
        String query = "SELECT * FROM productos WHERE precio = ?";
        try (PreparedStatement statement = myConnection.conectar().prepareStatement(query)) {
            statement.setLong(1, precio);
            try (ResultSet rs = statement.executeQuery()) {
                Productos obj = null;
                while(rs.next()) {
                    obj = mappingObject(rs);
                }
                return obj;
            }
        } catch (Exception e) {
            System.err.println("❌ Error en " + this.getClass().getSimpleName() 
                + ".readByPrecio(): " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Busca un producto por su cantidad de stock exacta.
     * 
     * @param stock Cantidad de stock del producto a buscar
     * @return Primer producto encontrado con ese stock, o null si no existe
     * @throws Exception Si ocurre un error durante la consulta
     */
    public Productos readByStock(int stock) throws Exception {
        String query = "SELECT * FROM productos WHERE stock = ?";
        try (PreparedStatement statement = myConnection.conectar().prepareStatement(query)) {
            statement.setInt(1, stock);
            try (ResultSet rs = statement.executeQuery()) {
                Productos obj = null;
                while(rs.next()) {
                    obj = mappingObject(rs);
                }
                return obj;
            }
        } catch (Exception e) {
            System.err.println("❌ Error en " + this.getClass().getSimpleName() 
                + ".readByStock(): " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Busca productos cuyo nombre contenga el texto especificado (búsqueda parcial con LIKE).
     * Permite buscar productos de forma flexible sin necesidad de coincidir exactamente.
     * 
     * @param nombre Texto a buscar en el nombre (puede ser parcial, ej: "Lap" encuentra "Laptop")
     * @return Lista de productos que contienen el texto en su nombre, vacía si no hay coincidencias
     * @throws Exception Si ocurre un error durante la consulta
     */
    public List<Productos> searchByName(String nombre) throws Exception {
        String query = "SELECT * FROM productos WHERE nombre LIKE ?";
        try (PreparedStatement statement = myConnection.conectar().prepareStatement(query)) {
            statement.setString(1, "%" + nombre + "%");
            try (ResultSet rs = statement.executeQuery()) {
                List<Productos> productos = new LinkedList<>();
                while(rs.next()) {
                    Productos obj = mappingObject(rs);
                    productos.add(obj);
                }
                return productos;
            }
        } catch (Exception e) {
            System.err.println("❌ Error en " + this.getClass().getSimpleName() 
                + ".searchByName(): " + e.getMessage());
            throw e;
        }
    }
}
