package org.upemor.agricola.model.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import org.upemor.agricola.model.entity.Siembra;

/**
 * Repositorio específico para la entidad Siembra.
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
public class SiembraRepository extends BaseRepository<Siembra> {
    
    public SiembraRepository() {
        super("siembra");
    }
    
    @Override
    protected Siembra mapearEntidad(ResultSet rs) throws Exception {
        Siembra siembra = new Siembra();
        siembra.setId(rs.getLong("id"));
        siembra.setCodigo(rs.getString("codigo"));
        siembra.setZonaAgricolaId(rs.getLong("zona_agricola_id"));
        siembra.setCultivoId(rs.getLong("cultivo_id"));
        siembra.setCicloAgricolaId(rs.getLong("ciclo_agricola_id"));
        siembra.setOrigenVolumenId(rs.getLong("origen_volumen_id"));
        siembra.setFechaSiembra(rs.getString("fecha_siembra"));
        siembra.setFechaCosechaEstimada(rs.getString("fecha_cosecha_estimada"));
        siembra.setSuperficieSembrada(rs.getDouble("superficie_sembrada"));
        siembra.setVolumenEsperado(rs.getDouble("volumen_esperado"));
        
        // volumen_real puede ser NULL
        double volumenReal = rs.getDouble("volumen_real");
        siembra.setVolumenReal(rs.wasNull() ? null : volumenReal);
        
        siembra.setEstado(rs.getString("estado"));
        return siembra;
    }
    
    @Override
    protected void establecerParametrosInsert(PreparedStatement stmt, Siembra entidad) throws Exception {
        stmt.setString(1, entidad.getCodigo());
        stmt.setLong(2, entidad.getZonaAgricolaId());
        stmt.setLong(3, entidad.getCultivoId());
        stmt.setLong(4, entidad.getCicloAgricolaId());
        stmt.setLong(5, entidad.getOrigenVolumenId());
        stmt.setString(6, entidad.getFechaSiembra());
        stmt.setString(7, entidad.getFechaCosechaEstimada());
        stmt.setDouble(8, entidad.getSuperficieSembrada());
        stmt.setDouble(9, entidad.getVolumenEsperado());
        
        if (entidad.getVolumenReal() != null) {
            stmt.setDouble(10, entidad.getVolumenReal());
        } else {
            stmt.setNull(10, java.sql.Types.DOUBLE);
        }
        
        stmt.setString(11, entidad.getEstado());
    }
    
    @Override
    protected void establecerParametrosUpdate(PreparedStatement stmt, Siembra entidad) throws Exception {
        stmt.setString(1, entidad.getCodigo());
        stmt.setLong(2, entidad.getZonaAgricolaId());
        stmt.setLong(3, entidad.getCultivoId());
        stmt.setLong(4, entidad.getCicloAgricolaId());
        stmt.setLong(5, entidad.getOrigenVolumenId());
        stmt.setString(6, entidad.getFechaSiembra());
        stmt.setString(7, entidad.getFechaCosechaEstimada());
        stmt.setDouble(8, entidad.getSuperficieSembrada());
        stmt.setDouble(9, entidad.getVolumenEsperado());
        
        if (entidad.getVolumenReal() != null) {
            stmt.setDouble(10, entidad.getVolumenReal());
        } else {
            stmt.setNull(10, java.sql.Types.DOUBLE);
        }
        
        stmt.setString(11, entidad.getEstado());
        stmt.setLong(12, entidad.getId());
    }
    
    @Override
    protected long obtenerId(Siembra entidad) {
        return entidad.getId();
    }
    
    @Override
    protected String construirSQLInsert() {
        return "INSERT INTO siembra (codigo, zona_agricola_id, cultivo_id, ciclo_agricola_id, origen_volumen_id, " +
               "fecha_siembra, fecha_cosecha_estimada, superficie_sembrada, volumen_esperado, volumen_real, estado) " +
               "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }
    
    @Override
    protected String construirSQLUpdate() {
        return "UPDATE siembra SET codigo = ?, zona_agricola_id = ?, cultivo_id = ?, ciclo_agricola_id = ?, " +
               "origen_volumen_id = ?, fecha_siembra = ?, fecha_cosecha_estimada = ?, superficie_sembrada = ?, " +
               "volumen_esperado = ?, volumen_real = ?, estado = ? WHERE id = ?";
    }
}
