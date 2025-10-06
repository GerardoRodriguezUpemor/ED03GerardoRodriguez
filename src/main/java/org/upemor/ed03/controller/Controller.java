package org.upemor.ed03.controller;

import java.util.List;
import lombok.Getter;
import org.upemor.ed03.model.entity.Entity;
import org.upemor.ed03.model.repository.Repository;

/**
 * Controlador genérico abstracto que implementa el patrón Template Method.
 * Define la estructura común de operaciones CRUD para todas las entidades,
 * delegando validaciones específicas a las subclases.
 * 
 * @param <R> Tipo del repositorio que extiende Repository
 * @param <E> Tipo de la entidad que extiende Entity
 * @author gera_
 */
public abstract class Controller<R extends Repository<E>,E extends Entity> {
    
    @Getter
    protected R repository;
    
    /**
     * Método abstracto de validación que debe ser implementado por las subclases.
     * Define las reglas de negocio específicas para cada tipo de entidad.
     * 
     * @param obj Objeto a validar
     * @return true si el objeto es válido
     * @throws Exception Con mensaje descriptivo si alguna validación falla
     */
    protected abstract boolean validate(E obj) throws Exception;

    /**
     * Guarda un objeto (CREATE o UPDATE según tenga ID).
     * Valida el objeto y delega al repositorio usando el patrón Factory Method.
     * Si ID = 0: crea un nuevo registro (CREATE)
     * Si ID > 0: actualiza el registro existente (UPDATE)
     * 
     * @param obj Objeto a guardar
     * @return true si se guardó correctamente, false si falló la validación o el guardado
     * @throws Exception Si ocurre un error durante la validación o el guardado
     */
    public boolean save (E obj) throws Exception {
        try{
            if(validate(obj)){
                if(obj.getId() == 0){
                    return repository.create(obj);
                }
                return repository.update(obj);
            }
            return false;
        }
        catch (Exception e) {
            System.err.println("❌ Error en " + this.getClass().getSimpleName() 
                + ".save(): " + e.getMessage());
            throw e;
        }
    }

    /**
     * Obtiene todos los registros de la entidad
     * @return Lista con todos los registros, vacía si no hay ninguno
     * @throws Exception Si ocurre un error durante la consulta
     */
    public List<E> getAll() throws Exception {
        try {
                return repository.readAll();
            }catch (Exception e) {
            System.err.println("❌ Error en " + this.getClass().getSimpleName() 
                + ".getAll(): " + e.getMessage());
            throw e;
        }
    } 

    /**
     * Busca un registro por su ID
     * @param id Identificador del registro
     * @return Objeto encontrado, o null si no existe
     * @throws Exception Si ocurre un error durante la consulta
     */
    public E getById(long id) throws Exception {
        try {
                return repository.read(id);
            }catch (Exception e) {
            System.err.println("❌ Error en " + this.getClass().getSimpleName() 
                + ".getById(): " + e.getMessage());
            throw e;
        }
    } 
    
    /**
     * Busca un registro por su nombre (búsqueda exacta)
     * @param name Nombre del registro a buscar
     * @return Objeto encontrado, o null si no existe
     * @throws Exception Si ocurre un error durante la consulta
     */
    public E getByName(String name) throws Exception {
        try {
                return repository.readByName(name);
            }catch (Exception e) {
            System.err.println("❌ Error en " + this.getClass().getSimpleName() 
                + ".getByName(): " + e.getMessage());
            throw e;
        }
    } 
    
    /**
     * Elimina un registro por su ID.
     * Primero verifica que el registro exista antes de intentar eliminarlo.
     * 
     * @param id Identificador del registro a eliminar
     * @return true si se eliminó correctamente, false si no existe
     * @throws Exception Si ocurre un error durante la eliminación
     */
    public boolean delete(long id) throws Exception{
        try {
            E obj = getById(id);
            if(obj != null){
                return repository.delete(id);
            } else {
                System.err.println("⚠️ Objeto con ID " + id + " no encontrado para eliminar");
                return false;
            }   
        } catch (Exception e) {
            System.err.println("❌ Error en " + this.getClass().getSimpleName() 
                + ".delete(): " + e.getMessage());
            throw e;
        }
    }  
}
