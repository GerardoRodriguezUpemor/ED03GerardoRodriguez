package org.upemor.agricola.model.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase Singleton para gestionar las conexiones a múltiples bases de datos.
 * 
 * Soporta tres tipos de conexiones:
 * 1. MariaDB/MySQL Local - Para desarrollo y pruebas locales
 * 2. SQLite - Para base de datos embebida y portátil
 * 3. MariaDB Remoto - Para producción en servidor remoto
 * 
 * Implementa el patrón Singleton para garantizar una única instancia
 * de gestión de conexiones en toda la aplicación.
 * 
 * @author Sofia Perez
 * @author Gerardo Rodriguez
 */
public class ConexionBD {
    
    // ==================== CONSTANTES DE TIPOS DE BD ====================
    
    /** Tipo de conexión: MariaDB/MySQL Local */
    public static final int MARIADB_LOCAL = 1;
    
    /** Tipo de conexión: SQLite embebido */
    public static final int SQLITE = 2;
    
    /** Tipo de conexión: MariaDB Remoto */
    public static final int MARIADB_REMOTO = 3;
    
    // ==================== SINGLETON INSTANCE ====================
    
    /** Instancia única de ConexionBD (Singleton) */
    private static ConexionBD instance;
    
    // ==================== CONEXIONES ====================
    
    private Connection conexionLocal;
    private Connection conexionSQLite;
    private Connection conexionRemota;
    
    // ==================== CONFIGURACIÓN DE CONEXIONES ====================
    
    // MariaDB Local (XAMPP)
    private static final String MARIADB_LOCAL_URL = "jdbc:mariadb://localhost:3306/agricola_local";
    private static final String MARIADB_LOCAL_USER = "root";
    private static final String MARIADB_LOCAL_PASSWORD = "";
    
    // SQLite
    private static final String SQLITE_URL = "jdbc:sqlite:agricola.db";
    
    // MariaDB Remoto (DESACTIVADO TEMPORALMENTE)
    // private static final String MARIADB_REMOTO_URL = "jdbc:mariadb://servidor-remoto.com:3306/agricola_db";
    // private static final String MARIADB_REMOTO_USER = "usuario_remoto";
    // private static final String MARIADB_REMOTO_PASSWORD = "password_remoto";
    
    // ==================== CONSTRUCTOR PRIVADO (SINGLETON) ====================
    
    /**
     * Constructor privado para prevenir instanciación directa (patrón Singleton).
     */
    private ConexionBD() {
        System.out.println("🔧 Inicializando gestor de conexiones a bases de datos...");
    }
    
    /**
     * Obtiene la instancia única de ConexionBD (patrón Singleton).
     * Si no existe, la crea por primera vez.
     * 
     * @return Instancia única de ConexionBD
     */
    public static ConexionBD getInstance() {
        if (instance == null) {
            synchronized (ConexionBD.class) {
                if (instance == null) {
                    instance = new ConexionBD();
                    System.out.println("✅ Gestor de conexiones creado exitosamente");
                }
            }
        }
        return instance;
    }
    
    // ==================== MÉTODOS DE CONEXIÓN ====================
    
    /**
     * Obtiene o crea la conexión a MariaDB Local.
     * Implementa reconexión automática si la conexión está cerrada.
     * 
     * @return Conexión activa a MariaDB Local
     * @throws SQLException Si no se puede establecer la conexión
     */
    public Connection getConexionLocal() throws SQLException {
        if (conexionLocal == null || conexionLocal.isClosed()) {
            System.out.println("🔌 Conectando a MariaDB Local...");
            try {
                Class.forName("org.mariadb.jdbc.Driver");
                conexionLocal = DriverManager.getConnection(
                    MARIADB_LOCAL_URL, 
                    MARIADB_LOCAL_USER, 
                    MARIADB_LOCAL_PASSWORD
                );
                System.out.println("✅ Conexión a MariaDB Local establecida");
            } catch (ClassNotFoundException e) {
                System.err.println("❌ Error: Driver de MariaDB no encontrado");
                throw new SQLException("Driver de MariaDB no disponible", e);
            }
        }
        return conexionLocal;
    }
    
    /**
     * Obtiene o crea la conexión a SQLite.
     * Implementa reconexión automática si la conexión está cerrada.
     * 
     * @return Conexión activa a SQLite
     * @throws SQLException Si no se puede establecer la conexión
     */
    public Connection getConexionSQLite() throws SQLException {
        if (conexionSQLite == null || conexionSQLite.isClosed()) {
            System.out.println("🔌 Conectando a SQLite...");
            try {
                Class.forName("org.sqlite.JDBC");
                conexionSQLite = DriverManager.getConnection(SQLITE_URL);
                System.out.println("✅ Conexión a SQLite establecida");
            } catch (ClassNotFoundException e) {
                System.err.println("❌ Error: Driver de SQLite no encontrado");
                throw new SQLException("Driver de SQLite no disponible", e);
            }
        }
        return conexionSQLite;
    }
    
    /**
     * Obtiene o crea la conexión a MariaDB Remoto.
     * Implementa reconexión automática si la conexión está cerrada.
     * 
     * ⚠️  CONEXIÓN REMOTA DESACTIVADA TEMPORALMENTE
     * 
     * @return Conexión activa a MariaDB Remoto
     * @throws SQLException Si no se puede establecer la conexión
     */
    public Connection getConexionRemota() throws SQLException {
        // DESACTIVADO TEMPORALMENTE - Conexión a BD remota
        System.out.println("⚠️  Conexión a MariaDB Remoto DESACTIVADA");
        throw new SQLException("Conexión remota desactivada temporalmente");
        
        /* CÓDIGO ORIGINAL - DESACTIVADO
        if (conexionRemota == null || conexionRemota.isClosed()) {
            System.out.println("🔌 Conectando a MariaDB Remoto...");
            try {
                Class.forName("org.mariadb.jdbc.Driver");
                conexionRemota = DriverManager.getConnection(
                    MARIADB_REMOTO_URL, 
                    MARIADB_REMOTO_USER, 
                    MARIADB_REMOTO_PASSWORD
                );
                System.out.println("✅ Conexión a MariaDB Remoto establecida");
            } catch (ClassNotFoundException e) {
                System.err.println("❌ Error: Driver de MariaDB no encontrado");
                throw new SQLException("Driver de MariaDB no disponible", e);
            }
        }
        return conexionRemota;
        */
    }
    
    /**
     * Obtiene una conexión según el tipo especificado.
     * 
     * @param tipo Tipo de conexión (MARIADB_LOCAL, SQLITE, MARIADB_REMOTO)
     * @return Conexión correspondiente al tipo solicitado
     * @throws SQLException Si no se puede establecer la conexión
     * @throws IllegalArgumentException Si el tipo de conexión no es válido
     */
    public Connection getConexion(int tipo) throws SQLException {
        switch (tipo) {
            case MARIADB_LOCAL:
                return getConexionLocal();
            case SQLITE:
                return getConexionSQLite();
            case MARIADB_REMOTO:
                return getConexionRemota();
            default:
                throw new IllegalArgumentException("❌ Tipo de conexión no válido: " + tipo);
        }
    }
    
    // ==================== MÉTODOS DE VERIFICACIÓN ====================
    
    /**
     * Verifica si la conexión local está activa.
     * 
     * @return true si la conexión está activa, false en caso contrario
     */
    public boolean isConexionLocalActiva() {
        try {
            return conexionLocal != null && !conexionLocal.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Verifica si la conexión SQLite está activa.
     * 
     * @return true si la conexión está activa, false en caso contrario
     */
    public boolean isConexionSQLiteActiva() {
        try {
            return conexionSQLite != null && !conexionSQLite.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    /**
     * Verifica si la conexión remota está activa.
     * 
     * @return true si la conexión está activa, false en caso contrario
     */
    public boolean isConexionRemotaActiva() {
        try {
            return conexionRemota != null && !conexionRemota.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    // ==================== MÉTODOS DE CIERRE ====================
    
    /**
     * Cierra todas las conexiones activas.
     * Debe llamarse al finalizar la aplicación.
     */
    public void cerrarTodasConexiones() {
        System.out.println("🔌 Cerrando todas las conexiones...");
        
        cerrarConexion(conexionLocal, "MariaDB Local");
        cerrarConexion(conexionSQLite, "SQLite");
        cerrarConexion(conexionRemota, "MariaDB Remoto");
        
        System.out.println("✅ Todas las conexiones cerradas");
    }
    
    /**
     * Cierra una conexión específica de forma segura.
     * 
     * @param conexion Conexión a cerrar
     * @param nombre Nombre descriptivo de la conexión (para logging)
     */
    private void cerrarConexion(Connection conexion, String nombre) {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                    System.out.println("✅ Conexión a " + nombre + " cerrada");
                }
            } catch (SQLException e) {
                System.err.println("⚠️ Error al cerrar conexión a " + nombre + ": " + e.getMessage());
            }
        }
    }
    
    // ==================== INFORMACIÓN DE DEBUGGING ====================
    
    /**
     * Obtiene información del estado de todas las conexiones.
     * Útil para debugging y monitoreo.
     * 
     * @return String con información detallada de todas las conexiones
     */
    public String getInfoConexiones() {
        StringBuilder info = new StringBuilder();
        info.append("📊 Estado de Conexiones:\n");
        info.append("  - MariaDB Local: ").append(isConexionLocalActiva() ? "✅ Activa" : "❌ Inactiva").append("\n");
        info.append("  - SQLite:        ").append(isConexionSQLiteActiva() ? "✅ Activa" : "❌ Inactiva").append("\n");
        info.append("  - MariaDB Remoto: ").append(isConexionRemotaActiva() ? "✅ Activa" : "❌ Inactiva").append("\n");
        return info.toString();
    }
}
