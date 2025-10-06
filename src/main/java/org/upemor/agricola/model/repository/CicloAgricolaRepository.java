package org.upemor.agricola.model.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.upemor.agricola.model.entity.CicloAgricola;

/**
 * Repositorio específico para la entidad CicloAgricola.
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
public class CicloAgricolaRepository extends BaseRepository<CicloAgricola> {
    
    public CicloAgricolaRepository() {
        super("ciclo_agricola");
    }
    
    @Override
    protected CicloAgricola mapearEntidad(ResultSet rs) throws Exception {
        CicloAgricola ciclo = new CicloAgricola();
        ciclo.setId(rs.getLong("id"));
        ciclo.setCodigo(rs.getString("codigo"));
        ciclo.setDescripcion(rs.getString("descripcion"));
        ciclo.setAnio(rs.getInt("anio"));
        ciclo.setTipoCiclo(rs.getString("tipo_ciclo"));
        ciclo.setFechaInicio(rs.getString("fecha_inicio"));
        ciclo.setFechaFin(rs.getString("fecha_fin"));
        return ciclo;
    }
    
    @Override
    protected void establecerParametrosInsert(PreparedStatement stmt, CicloAgricola entidad) throws Exception {
        stmt.setString(1, entidad.getCodigo());
        stmt.setString(2, entidad.getDescripcion());
        stmt.setInt(3, entidad.getAnio());
        stmt.setString(4, entidad.getTipoCiclo());
        stmt.setString(5, entidad.getFechaInicio());
        stmt.setString(6, entidad.getFechaFin());
    }
    
    @Override
    protected void establecerParametrosUpdate(PreparedStatement stmt, CicloAgricola entidad) throws Exception {
        stmt.setString(1, entidad.getCodigo());
        stmt.setString(2, entidad.getDescripcion());
        stmt.setInt(3, entidad.getAnio());
        stmt.setString(4, entidad.getTipoCiclo());
        stmt.setString(5, entidad.getFechaInicio());
        stmt.setString(6, entidad.getFechaFin());
        stmt.setLong(7, entidad.getId());
    }
    
    @Override
    protected long obtenerId(CicloAgricola entidad) {
        return entidad.getId();
    }
    
    @Override
    protected String construirSQLInsert() {
        return "INSERT INTO ciclo_agricola (codigo, descripcion, anio, tipo_ciclo, fecha_inicio, fecha_fin) VALUES (?, ?, ?, ?, ?, ?)";
    }
    
    @Override
    protected String construirSQLUpdate() {
        return "UPDATE ciclo_agricola SET codigo = ?, descripcion = ?, anio = ?, tipo_ciclo = ?, fecha_inicio = ?, fecha_fin = ? WHERE id = ?";
    }
}
