package org.upemor.agricola.service;

// import org.upemor.agricola.model.entity.*; // Eliminado porque no se usa
import org.upemor.agricola.model.repository.*;
import java.util.List;
import java.util.logging.Logger;

/**
 * Servicio encargado de replicar datos entre diferentes bases de datos.
 * Implementa el patrón Strategy para seleccionar el método de replicación.
 */
public class ReplicaService {
    private static final Logger logger = Logger.getLogger(ReplicaService.class.getName());

    public enum ReplicaStrategy {
        LOCAL_TO_REMOTE,
        REMOTE_TO_LOCAL,
        LOCAL_TO_SQLITE
    }

    /**
     * Replica una lista de entidades entre bases de datos usando la estrategia seleccionada.
     * @param entidades Lista de entidades a replicar
     * @param sourceRepo Repositorio origen
     * @param targetRepo Repositorio destino
     * @param strategy Estrategia de replicación
     * @param <T> Tipo de entidad
     */
    public <T> void replicar(List<T> entidades, BaseRepository<T> sourceRepo, BaseRepository<T> targetRepo, ReplicaStrategy strategy) {
        switch (strategy) {
            case LOCAL_TO_REMOTE:
            case REMOTE_TO_LOCAL:
            case LOCAL_TO_SQLITE:
                for (T entidad : entidades) {
                    try {
                        targetRepo.save(entidad);
                    } catch (Exception e) {
                        logger.warning("Error replicando entidad: " + entidad + " - " + e.getMessage());
                    }
                }
                break;
            default:
                throw new IllegalArgumentException("Estrategia de replicación no soportada: " + strategy);
        }
    }
}
