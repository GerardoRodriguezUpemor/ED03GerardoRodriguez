package org.upemor.agricola.model.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidad que representa un Cultivo Agrícola.
 * Un cultivo es un tipo de planta que se siembra para producción agrícola.
 * 
 * Ejemplo: "Maíz", "Trigo", "Frijol", "Aguacate"
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Cultivo {
    
    /**
     * Identificador único del cultivo.
     * ID = 0 indica que es un nuevo cultivo (no persistido aún en BD).
     * ID > 0 indica que es un cultivo existente (ya persistido en BD).
     */
    private long id;
    
    /**
     * Código único del cultivo (ej: "MAIZ-001", "TRIGO-002")
     */
    private String codigo;
    
    /**
     * Nombre común del cultivo
     */
    private String nombre;
    
    /**
     * Nombre científico del cultivo (ej: "Zea mays" para maíz)
     */
    private String nombreCientifico;
    
    /**
     * Tipo de cultivo: CEREAL, LEGUMBRE, FRUTAL, HORTALIZA, etc.
     */
    private String tipo;
    
    /**
     * Días aproximados desde siembra hasta cosecha
     */
    private int diasCiclo;
}
