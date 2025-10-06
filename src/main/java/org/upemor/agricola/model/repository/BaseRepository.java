package org.upemor.agricola.model.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
/**
 * Repositorio genérico abstracto que implementa el patrón Repository.
 * Define operaciones CRUD básicas que pueden ejecutarse en múltiples bases de datos.
 * 
 * Utiliza el patrón Template Method para definir el flujo de operaciones,
 * delegando los detalles específicos de cada entidad a las subclases.
 * 
 * @param <T> Tipo de la entidad que maneja este repositorio
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
public abstract class BaseRepository<T> {
    // ...existing code...
    
    protected ConexionBD conexionBD;
    protected String nombreTabla;
    
    /**
     * Constructor del repositorio base.
     * 
     * @param nombreTabla Nombre de la tabla en la base de datos
     */
    public BaseRepository(String nombreTabla) {
        this.nombreTabla = nombreTabla;
        this.conexionBD = ConexionBD.getInstance();
    }
    
    // ==================== MÉTODOS ABSTRACTOS (Template Method) ====================
    
    /**
     * Mapea un ResultSet a un objeto de la entidad.
     * Debe ser implementado por cada subclase específica.
     * 
     * @param rs ResultSet con los datos del registro
     * @return Objeto de la entidad con los datos del ResultSet
     * @throws Exception Si ocurre un error durante el mapeo
     */
    protected abstract T mapearEntidad(ResultSet rs) throws Exception;
    
    /**
     * Establece los parámetros del PreparedStatement para INSERT.
     * Debe ser implementado por cada subclase específica.
     * 
     * @param stmt PreparedStatement a configurar
     * @param entidad Objeto con los valores a insertar
     * @throws Exception Si ocurre un error al establecer los parámetros
     */
    protected abstract void establecerParametrosInsert(PreparedStatement stmt, T entidad) throws Exception;
    
    /**
     * Establece los parámetros del PreparedStatement para UPDATE.
     * Debe ser implementado por cada subclase específica.
     * 
     * @param stmt PreparedStatement a configurar
     * @param entidad Objeto con los valores a actualizar
     * @throws Exception Si ocurre un error al establecer los parámetros
     */
    protected abstract void establecerParametrosUpdate(PreparedStatement stmt, T entidad) throws Exception;
    
    /**
     * Obtiene el ID de la entidad.
     * 
     * @param entidad Entidad de la cual obtener el ID
     * @return ID de la entidad
     */
    protected abstract long obtenerId(T entidad);
    
    // ==================== OPERACIONES CRUD ====================
    
    /**
     * Inserta una nueva entidad en la base de datos especificada.
     * 
     * @param entidad Entidad a insertar
     * @param tipoBD Tipo de base de datos (MARIADB_LOCAL, SQLITE, MARIADB_REMOTO)
     * @return true si la inserción fue exitosa, false en caso contrario
     * @throws Exception Si ocurre un error durante la inserción
     */
    public boolean insertar(T entidad, int tipoBD) throws Exception {
        String sql = construirSQLInsert();
        Connection conn = conexionBD.getConexion(tipoBD);
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            establecerParametrosInsert(stmt, entidad);
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Registro insertado en " + nombreTabla);
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("❌ Error al insertar en " + nombreTabla + ": " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Consulta una entidad por su ID en la base de datos especificada.
     * 
     * @param id ID de la entidad a buscar
     * @param tipoBD Tipo de base de datos
     * @return Entidad encontrada o null si no existe
     * @throws Exception Si ocurre un error durante la consulta
     */
    public T consultarPorId(long id, int tipoBD) throws Exception {
        String sql = "SELECT * FROM " + nombreTabla + " WHERE id = ?";
        Connection conn = conexionBD.getConexion(tipoBD);
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearEntidad(rs);
                }
                return null;
            }
        } catch (Exception e) {
            System.err.println("❌ Error al consultar " + nombreTabla + " por ID: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Consulta todas las entidades de la tabla en la base de datos especificada.
     * 
     * @param tipoBD Tipo de base de datos
     * @return Lista de todas las entidades, vacía si no hay registros
     * @throws Exception Si ocurre un error durante la consulta
     */
    public List<T> consultarTodos(int tipoBD) throws Exception {
        String sql = "SELECT * FROM " + nombreTabla;
        Connection conn = conexionBD.getConexion(tipoBD);
        List<T> lista = new ArrayList<>();
        
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                lista.add(mapearEntidad(rs));
            }
            
            System.out.println("📋 Consultados " + lista.size() + " registros de " + nombreTabla);
            return lista;
        } catch (Exception e) {
            System.err.println("❌ Error al consultar todos de " + nombreTabla + ": " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Actualiza una entidad existente en la base de datos especificada.
     * 
     * @param entidad Entidad con los datos actualizados
     * @param tipoBD Tipo de base de datos
     * @return true si la actualización fue exitosa, false en caso contrario
     * @throws Exception Si ocurre un error durante la actualización
     */
    public boolean actualizar(T entidad, int tipoBD) throws Exception {
        String sql = construirSQLUpdate();
        Connection conn = conexionBD.getConexion(tipoBD);
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            establecerParametrosUpdate(stmt, entidad);
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Registro actualizado en " + nombreTabla);
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("❌ Error al actualizar " + nombreTabla + ": " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Elimina una entidad por su ID en la base de datos especificada.
     * 
     * @param id ID de la entidad a eliminar
     * @param tipoBD Tipo de base de datos
     * @return true si la eliminación fue exitosa, false en caso contrario
     * @throws Exception Si ocurre un error durante la eliminación
     */
    public boolean eliminar(long id, int tipoBD) throws Exception {
        String sql = "DELETE FROM " + nombreTabla + " WHERE id = ?";
        Connection conn = conexionBD.getConexion(tipoBD);
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                System.out.println("✅ Registro eliminado de " + nombreTabla);
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("❌ Error al eliminar de " + nombreTabla + ": " + e.getMessage());
            throw e;
        }
    }
    
    // ==================== MÉTODOS AUXILIARES ====================
    
    /**
     * Construye la sentencia SQL INSERT específica para la tabla.
     * Puede ser sobrescrita por subclases si necesitan un formato diferente.
     * 
     * @return Sentencia SQL INSERT
     */
    protected abstract String construirSQLInsert();
    
    /**
     * Construye la sentencia SQL UPDATE específica para la tabla.
     * Puede ser sobrescrita por subclases si necesitan un formato diferente.
     * 
     * @return Sentencia SQL UPDATE
     */
    protected abstract String construirSQLUpdate();
    
    /**
     * Cuenta el número de registros en la tabla.
     * 
     * @param tipoBD Tipo de base de datos
     * @return Número de registros
     * @throws Exception Si ocurre un error durante el conteo
     */
    public int contar(int tipoBD) throws Exception {
        String sql = "SELECT COUNT(*) as total FROM " + nombreTabla;
        Connection conn = conexionBD.getConexion(tipoBD);
        
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;
        } catch (Exception e) {
            System.err.println("❌ Error al contar registros de " + nombreTabla + ": " + e.getMessage());
            throw e;
        }
    }
    /**
     * Guarda una entidad en la base de datos local por defecto.
     * @param entidad Entidad a guardar
     */
    public void save(T entidad) {
        try {
            insertar(entidad, ConexionBD.MARIADB_LOCAL);
        } catch (Exception e) {
            System.err.println("Error al guardar entidad: " + e.getMessage());
        }
    }

    /**
     * Obtiene todas las entidades de la base de datos local por defecto.
     * @return Lista de entidades
     */
    public java.util.List<T> findAll() {
        try {
            return consultarTodos(ConexionBD.MARIADB_LOCAL);
        } catch (Exception e) {
            System.err.println("Error al consultar entidades: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }
}
