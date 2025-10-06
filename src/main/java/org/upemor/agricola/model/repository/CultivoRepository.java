package org.upemor.agricola.model.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.upemor.agricola.model.entity.Cultivo;

/**
 * Repositorio específico para la entidad Cultivo.
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
public class CultivoRepository extends BaseRepository<Cultivo> {
    
    public CultivoRepository() {
        super("cultivo");
    }
    
    @Override
    protected Cultivo mapearEntidad(ResultSet rs) throws Exception {
        Cultivo cultivo = new Cultivo();
        cultivo.setId(rs.getLong("id"));
        cultivo.setCodigo(rs.getString("codigo"));
        cultivo.setNombre(rs.getString("nombre"));
        cultivo.setNombreCientifico(rs.getString("nombre_cientifico"));
        cultivo.setTipo(rs.getString("tipo"));
        cultivo.setDiasCiclo(rs.getInt("dias_ciclo"));
        return cultivo;
    }
    
    @Override
    protected void establecerParametrosInsert(PreparedStatement stmt, Cultivo entidad) throws Exception {
        stmt.setString(1, entidad.getCodigo());
        stmt.setString(2, entidad.getNombre());
        stmt.setString(3, entidad.getNombreCientifico());
        stmt.setString(4, entidad.getTipo());
        stmt.setInt(5, entidad.getDiasCiclo());
    }
    
    @Override
    protected void establecerParametrosUpdate(PreparedStatement stmt, Cultivo entidad) throws Exception {
        stmt.setString(1, entidad.getCodigo());
        stmt.setString(2, entidad.getNombre());
        stmt.setString(3, entidad.getNombreCientifico());
        stmt.setString(4, entidad.getTipo());
        stmt.setInt(5, entidad.getDiasCiclo());
        stmt.setLong(6, entidad.getId());
    }
    
    @Override
    protected long obtenerId(Cultivo entidad) {
        return entidad.getId();
    }
    
    @Override
    protected String construirSQLInsert() {
        return "INSERT INTO cultivo (codigo, nombre, nombre_cientifico, tipo, dias_ciclo) VALUES (?, ?, ?, ?, ?)";
    }
    
    @Override
    protected String construirSQLUpdate() {
        return "UPDATE cultivo SET codigo = ?, nombre = ?, nombre_cientifico = ?, tipo = ?, dias_ciclo = ? WHERE id = ?";
    }
}
