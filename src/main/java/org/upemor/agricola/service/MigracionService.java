package org.upemor.agricola.service;

import org.upemor.agricola.model.entity.*;
import org.upemor.agricola.model.repository.*;
import java.util.List;
import java.util.logging.Logger;

/**
 * Servicio encargado de migrar datos desde archivos CSV a las bases de datos.
 * Implementa el patrón Factory Method para seleccionar el repositorio destino.
 */
public class MigracionService {
    private static final Logger logger = Logger.getLogger(MigracionService.class.getName());

    /**
     * Migra una lista de entidades a la base de datos correspondiente.
     * @param entidades Lista de entidades a migrar
     * @param repository Repositorio destino
     * @param <T> Tipo de entidad
     */
    public <T> void migrar(List<T> entidades, BaseRepository<T> repository) {
        for (T entidad : entidades) {
            try {
                repository.save(entidad);
            } catch (Exception e) {
                logger.warning("Error migrando entidad: " + entidad + " - " + e.getMessage());
            }
        }
    }

    /**
     * Factory Method para obtener el repositorio adecuado según la clase de la entidad.
     */
    @SuppressWarnings("unchecked")
    public <T> BaseRepository<T> getRepository(Class<T> clazz) {
        if (clazz.equals(ZonaAgricola.class)) {
            return (BaseRepository<T>) new ZonaAgricolaRepository();
        } else if (clazz.equals(Cultivo.class)) {
            return (BaseRepository<T>) new CultivoRepository();
        } else if (clazz.equals(OrigenVolumen.class)) {
            return (BaseRepository<T>) new OrigenVolumenRepository();
        } else if (clazz.equals(CicloAgricola.class)) {
            return (BaseRepository<T>) new CicloAgricolaRepository();
        } else if (clazz.equals(Siembra.class)) {
            return (BaseRepository<T>) new SiembraRepository();
        } else {
            throw new IllegalArgumentException("No existe repositorio para la clase: " + clazz.getSimpleName());
        }
    }
}
