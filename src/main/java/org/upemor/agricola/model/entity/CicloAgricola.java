package org.upemor.agricola.model.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidad que representa un Ciclo Agrícola.
 * Un ciclo agrícola es el período de tiempo en el que se realizan las actividades
 * de siembra, desarrollo y cosecha de cultivos.
 * 
 * Ejemplo: "Primavera-Verano 2024", "Otoño-Invierno 2024", "Perennes 2024"
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CicloAgricola {
    
    /**
     * Identificador único del ciclo agrícola.
     * ID = 0 indica que es un nuevo ciclo (no persistido aún en BD).
     * ID > 0 indica que es un ciclo existente (ya persistido en BD).
     */
    private long id;
    
    /**
     * Código único del ciclo (ej: "PV-2024", "OI-2024")
     */
    private String codigo;
    
    /**
     * Descripción del ciclo agrícola
     */
    private String descripcion;
    
    /**
     * Año del ciclo agrícola
     */
    private int anio;
    
    /**
     * Tipo de ciclo: PRIMAVERA_VERANO, OTONO_INVIERNO, PERENNES
     */
    private String tipoCiclo;
    
    /**
     * Fecha de inicio del ciclo (formato: YYYY-MM-DD)
     */
    private String fechaInicio;
    
    /**
     * Fecha de fin del ciclo (formato: YYYY-MM-DD)
     */
    private String fechaFin;
}
