package org.upemor.ed03.model.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * Clase abstracta base para todas las entidades del sistema.
 * Define el atributo común 'id' que todas las entidades deben tener.
 * 
 * @author gera_
 */
@Getter
@Setter
public abstract class Entity {
    
    /**
     * Identificador único de la entidad.
     * ID = 0 indica que es una nueva entidad (no persistida aún en BD).
     * ID > 0 indica que es una entidad existente (ya persistida en BD).
     */
    protected long id;
}
