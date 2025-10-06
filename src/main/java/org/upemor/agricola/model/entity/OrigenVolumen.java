package org.upemor.agricola.model.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidad que representa el Origen del Volumen de producción.
 * Define la procedencia o fuente de donde proviene el volumen de producción agrícola.
 * 
 * Ejemplo: "Producción Local", "Importación", "Cooperativa Regional"
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class OrigenVolumen {
    
    /**
     * Identificador único del origen de volumen.
     * ID = 0 indica que es un nuevo origen (no persistido aún en BD).
     * ID > 0 indica que es un origen existente (ya persistido en BD).
     */
    private long id;
    
    /**
     * Código único del origen (ej: "ORI-001", "IMP-002")
     */
    private String codigo;
    
    /**
     * Descripción del origen del volumen
     */
    private String descripcion;
    
    /**
     * Tipo de origen: LOCAL, REGIONAL, NACIONAL, IMPORTADO
     */
    private String tipo;
}
