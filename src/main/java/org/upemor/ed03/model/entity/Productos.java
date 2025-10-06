package org.upemor.ed03.model.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * Entidad que representa un producto en el sistema de inventario.
 * Extiende Entity heredando el atributo 'id'.
 * 
 * @author gera_
 */
@Getter
@Setter
public class Productos extends Entity{
    
    /** Nombre del producto (no puede estar vacío) */
    private String nombre;
    
    /** Precio del producto (debe ser >= 0) */
    private long precio;
    
    /** Cantidad en stock (debe ser >= 0) */
    private int stock;
    
    /**
     * Representación en cadena del producto.
     * @return El nombre del producto
     */
    @Override
    public String toString(){
        return nombre;
    }
}
