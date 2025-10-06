package org.upemor.agricola.model.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.upemor.agricola.model.entity.OrigenVolumen;

/**
 * Repositorio específico para la entidad OrigenVolumen.
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
public class OrigenVolumenRepository extends BaseRepository<OrigenVolumen> {
    
    public OrigenVolumenRepository() {
        super("origen_volumen");
    }
    
    @Override
    protected OrigenVolumen mapearEntidad(ResultSet rs) throws Exception {
        OrigenVolumen origen = new OrigenVolumen();
        origen.setId(rs.getLong("id"));
        origen.setCodigo(rs.getString("codigo"));
        origen.setDescripcion(rs.getString("descripcion"));
        origen.setTipo(rs.getString("tipo"));
        return origen;
    }
    
    @Override
    protected void establecerParametrosInsert(PreparedStatement stmt, OrigenVolumen entidad) throws Exception {
        stmt.setString(1, entidad.getCodigo());
        stmt.setString(2, entidad.getDescripcion());
        stmt.setString(3, entidad.getTipo());
    }
    
    @Override
    protected void establecerParametrosUpdate(PreparedStatement stmt, OrigenVolumen entidad) throws Exception {
        stmt.setString(1, entidad.getCodigo());
        stmt.setString(2, entidad.getDescripcion());
        stmt.setString(3, entidad.getTipo());
        stmt.setLong(4, entidad.getId());
    }
    
    @Override
    protected long obtenerId(OrigenVolumen entidad) {
        return entidad.getId();
    }
    
    @Override
    protected String construirSQLInsert() {
        return "INSERT INTO origen_volumen (codigo, descripcion, tipo) VALUES (?, ?, ?)";
    }
    
    @Override
    protected String construirSQLUpdate() {
        return "UPDATE origen_volumen SET codigo = ?, descripcion = ?, tipo = ? WHERE id = ?";
    }
}
