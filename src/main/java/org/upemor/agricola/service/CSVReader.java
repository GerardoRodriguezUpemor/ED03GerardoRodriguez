package org.upemor.agricola.service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.upemor.agricola.model.entity.*;

/**
 * Servicio para leer y procesar archivos CSV con datos agrícolas.
 * Formato CSV: fechaDeSiembra,zonaAgricolaNombre,cultivoNombre,cicloAgricolaNombre,
 * Superficie sembrada,Superficie cosechada,producción,valorProduccion,volumenAplicado,origenVolumen
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
public class CSVReader {
    
    private List<ZonaAgricola> zonasAgricolas;
    private List<Cultivo> cultivos;
    private List<OrigenVolumen> origenes;
    private List<CicloAgricola> ciclos;
    private List<Siembra> siembras;
    private Map<String, ZonaAgricola> zonasMap;
    private Map<String, Cultivo> cultivosMap;
    private Map<String, OrigenVolumen> origenesMap;
    private Map<String, CicloAgricola> ciclosMap;
    
    public CSVReader() {
        this.zonasAgricolas = new ArrayList<>();
        this.cultivos = new ArrayList<>();
        this.origenes = new ArrayList<>();
        this.ciclos = new ArrayList<>();
        this.siembras = new ArrayList<>();
        this.zonasMap = new HashMap<>();
        this.cultivosMap = new HashMap<>();
        this.origenesMap = new HashMap<>();
        this.ciclosMap = new HashMap<>();
    }
    
    public List<ZonaAgricola> leerZonasAgricolas(String csvPath) {
        leerCSV(csvPath);
        return new ArrayList<>(zonasMap.values());
    }
    
    public List<Cultivo> leerCultivos(String csvPath) {
        leerCSV(csvPath);
        return new ArrayList<>(cultivosMap.values());
    }
    
    public List<OrigenVolumen> leerOrigenes(String csvPath) {
        leerCSV(csvPath);
        return new ArrayList<>(origenesMap.values());
    }
    
    public List<CicloAgricola> leerCiclosAgricolas(String csvPath) {
        leerCSV(csvPath);
        return new ArrayList<>(ciclosMap.values());
    }
    
    public List<Siembra> leerSiembras(String csvPath) {
        leerCSV(csvPath);
        return new ArrayList<>(siembras);
    }
    
    public boolean leerCSV(String rutaArchivo) {
        System.out.println("📖 Leyendo CSV: " + rutaArchivo);
        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            boolean primeraLinea = true;
            int lineaNum = 0;
            long idCounter = 1;
            
            while ((linea = br.readLine()) != null) {
                lineaNum++;
                if (primeraLinea) {
                    primeraLinea = false;
                    continue;
                }
                
                try {
                    String[] datos = linea.split(",");
                    if (datos.length < 10) continue;
                    
                    String zonaNombre = datos[1].trim();
                    if (!zonasMap.containsKey(zonaNombre)) {
                        ZonaAgricola zona = new ZonaAgricola();
                        zona.setId(idCounter++);
                        zona.setCodigo("Z" + (zonasMap.size() + 1));
                        zona.setNombre(zonaNombre);
                        zona.setEstado("Activo");
                        zona.setSuperficieHectareas(0.0);
                        zonasMap.put(zonaNombre, zona);
                    }
                    
                    String cultivoNombre = datos[2].trim();
                    if (!cultivosMap.containsKey(cultivoNombre)) {
                        Cultivo cultivo = new Cultivo();
                        cultivo.setId(idCounter++);
                        cultivo.setCodigo("C" + (cultivosMap.size() + 1));
                        cultivo.setNombre(cultivoNombre);
                        cultivo.setNombreCientifico(cultivoNombre + " sp.");
                        cultivo.setTipo("Comercial");
                        cultivo.setDiasCiclo(120);
                        cultivosMap.put(cultivoNombre, cultivo);
                    }
                    
                    String cicloNombre = datos[3].trim();
                    if (!ciclosMap.containsKey(cicloNombre)) {
                        CicloAgricola ciclo = new CicloAgricola();
                        ciclo.setId(idCounter++);
                        ciclo.setCodigo("CIC" + (ciclosMap.size() + 1));
                        ciclo.setDescripcion(cicloNombre);
                        int anio = extractYear(datos[0].trim());
                        ciclo.setAnio(anio);
                        ciclo.setTipoCiclo(cicloNombre);
                        ciclo.setFechaInicio("01/01/" + anio);
                        ciclo.setFechaFin("31/12/" + anio);
                        ciclosMap.put(cicloNombre, ciclo);
                    }
                    
                    String origenNombre = datos[9].trim();
                    if (!origenesMap.containsKey(origenNombre)) {
                        OrigenVolumen origen = new OrigenVolumen();
                        origen.setId(idCounter++);
                        origen.setCodigo("OR" + (origenesMap.size() + 1));
                        origen.setDescripcion(origenNombre);
                        origen.setTipo("Fuente Hídrica");
                        origenesMap.put(origenNombre, origen);
                    }
                    
                    Siembra siembra = new Siembra();
                    siembra.setId(idCounter++);
                    siembra.setCodigo("S" + lineaNum);
                    siembra.setZonaAgricolaId(zonasMap.get(zonaNombre).getId());
                    siembra.setCultivoId(cultivosMap.get(cultivoNombre).getId());
                    siembra.setCicloAgricolaId(ciclosMap.get(cicloNombre).getId());
                    siembra.setOrigenVolumenId(origenesMap.get(origenNombre).getId());
                    siembra.setFechaSiembra(datos[0].trim());
                    siembra.setFechaCosechaEstimada(datos[0].trim());
                    siembra.setSuperficieSembrada(parseDouble(datos[4].trim()));
                    siembra.setVolumenEsperado(parseDouble(datos[8].trim()));
                    siembra.setVolumenReal(parseDouble(datos[6].trim()));
                    siembra.setEstado("Completada");
                    siembras.add(siembra);
                } catch (Exception e) {
                    System.err.println("❌ Error línea " + lineaNum + ": " + e.getMessage());
                }
            }
            
            zonasAgricolas = new ArrayList<>(zonasMap.values());
            cultivos = new ArrayList<>(cultivosMap.values());
            origenes = new ArrayList<>(origenesMap.values());
            ciclos = new ArrayList<>(ciclosMap.values());
            
            System.out.println("✅ CSV leído exitosamente:");
            System.out.println("   📍 Zonas: " + zonasAgricolas.size());
            System.out.println("   🌾 Cultivos: " + cultivos.size());
            System.out.println("   💧 Orígenes: " + origenes.size());
            System.out.println("   🔄 Ciclos: " + ciclos.size());
            System.out.println("   🌱 Siembras: " + siembras.size());
            return true;
        } catch (Exception e) {
            System.err.println("❌ Error al leer CSV: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private int extractYear(String fecha) {
        try {
            return Integer.parseInt(fecha.split("/")[2]);
        } catch (Exception e) {
            return 2024;
        }
    }
    
    private double parseDouble(String valor) {
        try {
            return Double.parseDouble(valor);
        } catch (Exception e) {
            return 0.0;
        }
    }
    
    public List<ZonaAgricola> getZonasAgricolas() { return zonasAgricolas; }
    public List<Cultivo> getCultivos() { return cultivos; }
    public List<OrigenVolumen> getOrigenes() { return origenes; }
    public List<CicloAgricola> getCiclos() { return ciclos; }
    public List<Siembra> getSiembras() { return siembras; }
}
