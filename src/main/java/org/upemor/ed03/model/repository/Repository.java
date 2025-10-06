package org.upemor.ed03.model.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.LinkedList;
import org.upemor.ed03.model.entity.Entity;

/**
 * Repositorio genérico abstracto que proporciona operaciones CRUD para entidades.
 * Implementa el patrón Template Method para permitir personalización en subclases.
 * 
 * @param <T> Tipo de entidad que extiende de Entity
 * @author gera_
 */
public abstract class Repository <T extends Entity> {
    
    protected MiConexion myConnection;
    
    // Queries SQL generadas automáticamente
    protected String queryCreate;       // INSERT INTO tabla VALUES(?.....?)
    protected String queryRead;         // SELECT * FROM tabla WHERE id IN (?)
    protected String queryReadByName;   // SELECT * FROM tabla WHERE nombre = (?)
    protected String queryUpdate;       // REPLACE INTO tabla VALUES(?....?)
    protected String queryDelete;       // DELETE FROM tabla WHERE id IN (?)
    protected String queryReadAll;      // SELECT * FROM tabla

    
    protected abstract T mappingObject(ResultSet rs) throws Exception;
    protected abstract void setStatementParameters(PreparedStatement statement, T obj, boolean objNew)throws Exception;
    
    public Repository(String table, long parameters) throws Exception{
        try {
            myConnection = MiConexion.getInstancia(); 
            initQueries(table, parameters);
        } catch (Exception e) {
            System.out.println("Error: "+e.getMessage()
            +" in class"+this.getClass().getName()
            +" in method: Repository Constructor");
            throw e;
        }
    }
    
    private void initQueries(String table, long parameters){
        queryCreate = "INSERT INTO "+table+" VALUES(NULL";
            for (int i=1;i<=parameters-1;i++)queryCreate +=",?";
        queryCreate += ")";
        queryRead = "SELECT * FROM "+table+" WHERE id IN (?)";
        queryReadByName = "SELECT * FROM "+table+" WHERE nombre = (?)";
        queryReadAll = "SELECT * FROM "+table+"";
        queryUpdate = "REPLACE INTO "+table+" VALUES(";
            for (int i=1;i<=parameters;i++)queryUpdate +=",?";
        queryUpdate += ")";
        queryUpdate = queryUpdate.replace("(,?","(?");
        queryDelete = "DELETE FROM "+table+" WHERE id IN (?)";
    }
    
    /**
     * Crea una nueva entidad en la base de datos.
     * @param obj Objeto a crear
     * @return true si la creación fue exitosa, false en caso contrario
     * @throws Exception si ocurre un error durante la operación
     */
    public boolean create(T obj) throws Exception{
        try (PreparedStatement stmt = myConnection.conectar().prepareStatement(queryCreate)) {
            setStatementParameters(stmt, obj, true);
            int resultado = stmt.executeUpdate();
            return resultado > 0;
        } catch (Exception e) {
            System.err.println("Error in class " + this.getClass().getSimpleName() 
                + " in method: create() - " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Lee una entidad por su ID.
     * @param id ID de la entidad a buscar
     * @return La entidad encontrada o null si no existe
     * @throws Exception si ocurre un error durante la operación
     */
    public T read(long id) throws Exception{
        try (PreparedStatement stmt = myConnection.conectar().prepareStatement(queryRead)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                T obj = null;
                while (rs.next()) {
                    obj = mappingObject(rs);
                }
                return obj;
            }
        } catch (Exception e) {
            System.err.println("Error in class " + this.getClass().getSimpleName() 
                + " in method: read(" + id + ") - " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Lee una entidad por su nombre.
     * @param nombre Nombre de la entidad a buscar
     * @return La entidad encontrada o null si no existe
     * @throws Exception si ocurre un error durante la operación
     */
    public T readByName(String nombre) throws Exception{
        try (PreparedStatement stmt = myConnection.conectar().prepareStatement(queryReadByName)) {
            stmt.setString(1, nombre);
            try (ResultSet rs = stmt.executeQuery()) {
                T obj = null;
                while (rs.next()) {
                    obj = mappingObject(rs);
                }
                return obj;
            }
        } catch (Exception e) {
            System.err.println("Error in class " + this.getClass().getSimpleName() 
                + " in method: readByName(" + nombre + ") - " + e.getMessage());
            throw e;
        }
    }
    

    /**
     * Lee todas las entidades de la base de datos.
     * @return Lista con todas las entidades
     * @throws Exception si ocurre un error durante la operación
     */
    public List<T> readAll() throws Exception{
        List<T> list = new LinkedList<>();
        try (PreparedStatement stmt = myConnection.conectar().prepareStatement(queryReadAll);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                T obj = mappingObject(rs);
                list.add(obj);
            }
            return list;
        } catch (Exception e) {
            System.err.println("Error in class " + this.getClass().getSimpleName() 
                + " in method: readAll() - " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Actualiza una entidad existente en la base de datos.
     * @param obj Objeto a actualizar (debe tener ID válido)
     * @return true si la actualización fue exitosa, false en caso contrario
     * @throws Exception si el ID es inválido o ocurre un error durante la operación
     */
    public boolean update(T obj) throws Exception{
        if(obj.getId() <= 0) {
            throw new IllegalArgumentException("No se puede actualizar: ID inválido (" + obj.getId() + ")");
        }
        try (PreparedStatement stmt = myConnection.conectar().prepareStatement(queryUpdate)) {
            setStatementParameters(stmt, obj, false);
            int resultado = stmt.executeUpdate();
            return resultado > 0;
        } catch (Exception e) {
            System.err.println("Error in class " + this.getClass().getSimpleName() 
                + " in method: update(id=" + obj.getId() + ") - " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Elimina una entidad por su ID.
     * @param id ID de la entidad a eliminar
     * @return true si se eliminó correctamente, false si no se encontró la entidad
     * @throws Exception si ocurre un error durante la operación
     */
    public boolean delete(long id) throws Exception{
        try (PreparedStatement stmt = myConnection.conectar().prepareStatement(queryDelete)) {
            stmt.setLong(1, id);
            int resultado = stmt.executeUpdate();
            return resultado > 0; // Devuelve true si se eliminó al menos una fila
        } catch (Exception e) {
            System.err.println("Error in class " + this.getClass().getSimpleName() 
                + " in method: delete(" + id + ") - " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Guarda una entidad (crea si es nueva, actualiza si ya existe).
     * Determina automáticamente la operación basándose en el ID.
     * @param obj Objeto a guardar
     * @return true si la operación fue exitosa, false en caso contrario
     * @throws Exception si ocurre un error durante la operación
     */
    public boolean save(T obj) throws Exception {
        if (obj.getId() <= 0) {
            // ID inválido o 0 = CREATE
            return create(obj);
        } else {
            // ID válido = UPDATE
            return update(obj);
        }
    }
    
}