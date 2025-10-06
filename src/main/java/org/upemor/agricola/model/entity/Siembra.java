package org.upemor.agricola.model.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidad que representa una Siembra.
 * Una siembra es el registro de una actividad agrícola que relaciona
 * una zona, un cultivo, un ciclo y el volumen de producción esperado/obtenido.
 * 
 * Esta es la entidad principal que integra todas las demás.
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Siembra {
    
    /**
     * Identificador único de la siembra.
     * ID = 0 indica que es una nueva siembra (no persistida aún en BD).
     * ID > 0 indica que es una siembra existente (ya persistida en BD).
     */
    private long id;
    
    /**
     * Código único de la siembra (ej: "SIE-2024-001")
     */
    private String codigo;
    
    /**
     * ID de la zona agrícola donde se realiza la siembra
     */
    private long zonaAgricolaId;
    
    /**
     * ID del cultivo sembrado
     */
    private long cultivoId;
    
    /**
     * ID del ciclo agrícola al que pertenece esta siembra
     */
    private long cicloAgricolaId;
    
    /**
     * ID del origen del volumen de producción
     */
    private long origenVolumenId;
    
    /**
     * Fecha de siembra (formato: YYYY-MM-DD)
     */
    private String fechaSiembra;
    
    /**
     * Fecha estimada de cosecha (formato: YYYY-MM-DD)
     */
    private String fechaCosechaEstimada;
    
    /**
     * Superficie sembrada en hectáreas
     */
    private double superficieSembrada;
    
    /**
     * Volumen de producción esperado en toneladas
     */
    private double volumenEsperado;
    
    /**
     * Volumen de producción real obtenido en toneladas (null hasta cosechar)
     */
    private Double volumenReal;
    
    /**
     * Estado de la siembra: PLANIFICADA, SEMBRADA, EN_DESARROLLO, COSECHADA
     */
    private String estado;
}
