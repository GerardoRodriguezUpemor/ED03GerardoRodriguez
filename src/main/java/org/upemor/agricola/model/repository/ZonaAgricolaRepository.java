package org.upemor.agricola.model.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.upemor.agricola.model.entity.ZonaAgricola;

/**
 * Repositorio específico para la entidad ZonaAgricola.
 * Implementa las operaciones CRUD para zonas agrícolas en múltiples bases de datos.
 * 
 * Extiende BaseRepository implementando los métodos abstractos del patrón Template Method.
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
public class ZonaAgricolaRepository extends BaseRepository<ZonaAgricola> {
    
    /**
     * Constructor que inicializa el repositorio de zonas agrícolas.
     */
    public ZonaAgricolaRepository() {
        super("zona_agricola");
    }
    
    @Override
    protected ZonaAgricola mapearEntidad(ResultSet rs) throws Exception {
        ZonaAgricola zona = new ZonaAgricola();
        zona.setId(rs.getLong("id"));
        zona.setCodigo(rs.getString("codigo"));
        zona.setNombre(rs.getString("nombre"));
        zona.setEstado(rs.getString("estado"));
        zona.setSuperficieHectareas(rs.getDouble("superficie_hectareas"));
        return zona;
    }
    
    @Override
    protected void establecerParametrosInsert(PreparedStatement stmt, ZonaAgricola entidad) throws Exception {
        stmt.setString(1, entidad.getCodigo());
        stmt.setString(2, entidad.getNombre());
        stmt.setString(3, entidad.getEstado());
        stmt.setDouble(4, entidad.getSuperficieHectareas());
    }
    
    @Override
    protected void establecerParametrosUpdate(PreparedStatement stmt, ZonaAgricola entidad) throws Exception {
        stmt.setString(1, entidad.getCodigo());
        stmt.setString(2, entidad.getNombre());
        stmt.setString(3, entidad.getEstado());
        stmt.setDouble(4, entidad.getSuperficieHectareas());
        stmt.setLong(5, entidad.getId());
    }
    
    @Override
    protected long obtenerId(ZonaAgricola entidad) {
        return entidad.getId();
    }
    
    @Override
    protected String construirSQLInsert() {
        return "INSERT INTO zona_agricola (codigo, nombre, estado, superficie_hectareas) VALUES (?, ?, ?, ?)";
    }
    
    @Override
    protected String construirSQLUpdate() {
        return "UPDATE zona_agricola SET codigo = ?, nombre = ?, estado = ?, superficie_hectareas = ? WHERE id = ?";
    }
}
