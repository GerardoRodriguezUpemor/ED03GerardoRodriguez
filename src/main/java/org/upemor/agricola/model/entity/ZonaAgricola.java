package org.upemor.agricola.model.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidad que representa una Zona Agrícola.
 * Una zona agrícola es una región geográfica donde se realizan actividades de cultivo.
 * 
 * Ejemplo: "Zona Norte", "Región del Bajío", "Valle de Guadalupe"
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ZonaAgricola {
    
    /**
     * Identificador único de la zona agrícola.
     * ID = 0 indica que es una nueva zona (no persistida aún en BD).
     * ID > 0 indica que es una zona existente (ya persistida en BD).
     */
    private long id;
    
    /**
     * Código único de la zona agrícola (ej: "ZN-001", "ZS-002")
     */
    private String codigo;
    
    /**
     * Nombre descriptivo de la zona agrícola
     */
    private String nombre;
    
    /**
     * Estado o provincia donde se ubica la zona
     */
    private String estado;
    
    /**
     * Superficie total de la zona en hectáreas
     */
    private double superficieHectareas;
}
