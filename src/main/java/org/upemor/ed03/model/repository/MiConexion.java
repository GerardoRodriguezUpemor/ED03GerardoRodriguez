package org.upemor.ed03.model.repository;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * Gestor de conexiones a base de datos implementando el patrón Singleton.
 * Soporta SQLite y MariaDB con cambio dinámico entre ambos.
 * 
 * @author gera_
 */
public class MiConexion {
    // Constantes para tipos de base de datos
    public static final int SQLITE = 1;
    public static final int MARIADB = 2;
    
    // Configuración de conexión
    private String url;
    private String driverClass;
    private String servidor;
    private long puerto;
    private String baseDeDatos;
    private String usuario;
    private String contrasenia;
    
    // Singleton
    private static MiConexion instancia;
    private static int tipoBDActual = SQLITE;
    
    /**
     * Obtiene la instancia única de MiConexion (Singleton).
     * @return Instancia de MiConexion
     * @throws Exception si hay error en la configuración
     */
    public static MiConexion getInstancia() throws Exception{
        if(instancia == null) {
            instancia = new MiConexion(tipoBDActual);
        }
        return instancia;
    }
    
    /**
     * Cambia el tipo de base de datos.
     * NOTA: Requiere reiniciar la aplicación para que tome efecto.
     * @param tipo SQLITE o MARIADB
     */
    public static void setTipoBD(int tipo) {
        tipoBDActual = tipo;
        instancia = null; // Forzar recreación con nuevo tipo
    }
    
    /**
     * Constructor privado (Singleton).
     * @param tipoManejador Tipo de base de datos (SQLITE o MARIADB)
     * @throws Exception si el tipo de manejador no está configurado
     */
    private MiConexion(int tipoManejador) throws Exception{
        switch(tipoManejador){
            case 1 -> cargarConfiguracionSqlite();
            case 2 -> cargarConfiguracionMariaDB();
            default -> throw new Exception("El manejador seleccionado no esta configurado");
        }
    }
    
    private void cargarConfiguracionSqlite(){
        driverClass = "org.sqlite.JDBC";
        servidor = "";
        puerto = 0;
        baseDeDatos = "upework.db";
        usuario = "";
        contrasenia = "";
        url = "jdbc:sqlite:"+baseDeDatos;
    }
    
    private void cargarConfiguracionMariaDB(){
        driverClass = "org.mariadb.jdbc.Driver";
        servidor = "localhost";
        puerto = 3306;
        baseDeDatos = "upeworkdb";
        usuario = "root";
        contrasenia = "";
        url = "jdbc:mariadb://"+servidor+":"+puerto+"/"+baseDeDatos;
    }
    
    private Connection conexion;
    
    /**
     * Establece una conexión con la base de datos.
     * Implementa lazy loading: solo conecta cuando es necesario.
     * @return Conexión activa a la base de datos
     * @throws Exception si hay error al conectar
     */
    public Connection conectar() throws Exception{
        try{
            if(conexion == null || conexion.isClosed()){
                Class.forName(driverClass);
                conexion = DriverManager.getConnection(url, usuario, contrasenia);
                System.out.println("✅ Conexión establecida: " + baseDeDatos);
            }
            return conexion;
        }catch(Exception ex){
            System.err.println("❌ Error al conectar: " + this.getClass().getSimpleName() + " => " + ex.getMessage());
            throw ex;
        }
    }
    
    /**
     * Verifica si la conexión está activa.
     * @return true si la conexión está activa, false en caso contrario
     */
    public boolean isConectado() {
        try {
            return conexion != null && !conexion.isClosed();
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Cierra la conexión actual a la base de datos.
     * @return true si se cerró correctamente, false en caso contrario
     * @throws Exception si hay error al cerrar
     */
    public boolean desconectar() throws Exception{
        try{
            if(conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("✅ Conexión cerrada correctamente");
            }
            return true;
        }catch(Exception ex){
            System.err.println("❌ Error al desconectar: " + this.getClass().getSimpleName() + " => " + ex.getMessage());
            throw ex;
        }
    }
    
    /**
     * Obtiene información sobre la conexión actual.
     * @return String con información de la conexión
     */
    public String getInfoConexion() {
        return String.format("BD: %s | URL: %s | Driver: %s | Conectado: %s", 
            baseDeDatos, url, driverClass, isConectado() ? "Sí" : "No");
    }
}
