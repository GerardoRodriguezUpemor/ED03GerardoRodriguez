package org.upemor.agricola.controller;

import org.upemor.agricola.model.entity.*;
import org.upemor.agricola.model.repository.*;
import org.upemor.agricola.service.*;
import java.util.List;

/**
 * Controlador principal que orquesta la migración y replicación de datos.
 */
public class AppController {
    private final CSVReader csvReader = new CSVReader();
    private final MigracionService migracionService = new MigracionService();
    // private final ReplicaService replicaService = new ReplicaService(); // DESACTIVADO

    /**
     * Ejecuta el flujo completo de migración desde CSV a la base de datos.
     * @param csvPath Ruta del archivo CSV
     */
    public void ejecutarMigracion(String csvPath) {
        List<ZonaAgricola> zonas = csvReader.leerZonasAgricolas(csvPath);
        migracionService.migrar(zonas, new ZonaAgricolaRepository());
        // Repetir para otras entidades según sea necesario
    }

    /**
     * Ejecuta la replicación de datos entre bases de datos.
     * NOTA: Replicación a BD remota DESACTIVADA temporalmente
     */
    public void ejecutarReplica() {
        System.out.println("⚠️  Replicación a base de datos remota DESACTIVADA");
        System.out.println("ℹ️  Solo se replica a SQLite local");
        
        // DESACTIVADO TEMPORALMENTE - Replicación a BD remota
        // ZonaAgricolaRepository localRepo = new ZonaAgricolaRepository();
        // ZonaAgricolaRepository remoteRepo = new ZonaAgricolaRepository();
        // List<ZonaAgricola> zonas = localRepo.findAll();
        // replicaService.replicar(zonas, localRepo, remoteRepo, ReplicaService.ReplicaStrategy.LOCAL_TO_REMOTE);
        
        // Solo replicar a SQLite si es necesario
        // replicaService.replicar(zonas, localRepo, remoteRepo, ReplicaService.ReplicaStrategy.LOCAL_TO_SQLITE);
    }
}
