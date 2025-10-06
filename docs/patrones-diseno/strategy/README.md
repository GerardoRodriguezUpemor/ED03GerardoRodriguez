# 🎯 Strategy Pattern - Selección de Base de Datos

[← Volver a Patrones](../README.md) | [🏛️ Ver Arquitectura](../../ARQUITECTURA.md)

## 📖 **Definición del Patrón**

El **Strategy Pattern** es un patrón de diseño comportamental que permite **seleccionar algoritmos dinámicamente** en tiempo de ejecución. Define una familia de algoritmos, los encapsula y los hace intercambiables sin modificar el código cliente.

### 🎯 **Propósito en el Proyecto**

En ED03, Strategy se utiliza para **alternar entre diferentes bases de datos** (SQLite y MariaDB) de manera transparente, permitiendo que la aplicación cambie de motor de BD sin afectar la lógica de negocio.

---

## 💻 **Implementación en el Código**

### **📄 Archivo Principal**: [`MiConexion.java`](../../../src/main/java/org/upemor/ed03/model/repository/MiConexion.java)

#### **🎨 Clase Context (MiConexion)**
```java
public class MiConexion {
    
    // 🔧 ESTRATEGIAS DISPONIBLES
    private static final String SQLITE_STRATEGY = "sqlite";
    private static final String MARIADB_STRATEGY = "mariadb";
    
    // ⚙️ CONFIGURACIÓN ACTUAL DE ESTRATEGIA
    private static String currentDB = SQLITE_STRATEGY;  // 📱 SQLite por defecto
    
    // 🎯 MÉTODO STRATEGY - Selecciona algoritmo de conexión
    public Connection conectar() throws Exception {
        switch (currentDB.toLowerCase()) {
            
            case SQLITE_STRATEGY:
                // 📱 ESTRATEGIA SQLITE - Base de datos local
                return DriverManager.getConnection("jdbc:sqlite:upework.db");
            
            case MARIADB_STRATEGY:  
                // 🌐 ESTRATEGIA MARIADB - Base de datos remota
                String url = "jdbc:mariadb://localhost:3306/upework";
                String user = "root";
                String password = "";
                return DriverManager.getConnection(url, user, password);
            
            default:
                // ⚠️ FALLBACK - Estrategia por defecto
                System.out.println("BD desconocida, usando SQLite por defecto");
                return DriverManager.getConnection("jdbc:sqlite:upework.db");
        }
    }
    
    // 🔄 CAMBIO DE ESTRATEGIA EN RUNTIME
    public static void setDatabaseType(String dbType) {
        currentDB = dbType;
        System.out.println("📊 BD cambiada a: " + dbType);
    }
    
    // 📊 CONSULTA DE ESTRATEGIA ACTUAL
    public static String getCurrentDatabase() {
        return currentDB;
    }
}
```

#### **🛠️ Uso desde Clientes**
```java
// 📱 Cambiar a SQLite (desarrollo local)
MiConexion.setDatabaseType("sqlite");
Connection conn = MiConexion.getInstancia().conectar();  // Conecta a SQLite

// 🌐 Cambiar a MariaDB (producción)
MiConexion.setDatabaseType("mariadb");
Connection conn = MiConexion.getInstancia().conectar();  // Conecta a MariaDB

// 🔍 Verificar estrategia actual
String dbActual = MiConexion.getCurrentDatabase();
System.out.println("Usando BD: " + dbActual);
```

---

## 🧩 **Elementos del Patrón Strategy**

### **1. 📋 Context (MiConexion)**
```java
public class MiConexion {
    // Mantiene una referencia a la estrategia actual
    private static String currentDB = SQLITE_STRATEGY;
    
    // Delega el trabajo a la estrategia seleccionada
    public Connection conectar() throws Exception {
        // Ejecuta el algoritmo de la estrategia actual
    }
}
```

### **2. 🎯 Strategy Interface (Implícita)**
```java
// 📝 INTERFACE CONCEPTUAL (No existe físicamente en el código)
public interface DatabaseStrategy {
    Connection connect() throws Exception;
    String getConnectionString();
    boolean requiresCredentials();
}
```

### **3. 🛠️ Concrete Strategies (Implementaciones)**

#### **📱 SQLite Strategy**
```java
// 🎯 ESTRATEGIA CONCRETA 1: SQLite (Local)
case SQLITE_STRATEGY:
    // ✅ Sin credenciales
    // ✅ Archivo local
    // ✅ Ideal para desarrollo/demo
    return DriverManager.getConnection("jdbc:sqlite:upework.db");
```

#### **🌐 MariaDB Strategy**
```java
// 🎯 ESTRATEGIA CONCRETA 2: MariaDB (Remoto)
case MARIADB_STRATEGY:
    // ✅ Con credenciales (user/password)
    // ✅ Servidor remoto
    // ✅ Ideal para producción
    String url = "jdbc:mariadb://localhost:3306/upework";
    String user = "root";
    String password = "";
    return DriverManager.getConnection(url, user, password);
```

---

## 🔄 **Flujo de Ejecución**

### **Cambio de Estrategia Dinámico**

```mermaid
sequenceDiagram
    participant App as Aplicación
    participant Context as MiConexion
    participant SQLite as SQLite Strategy
    participant MariaDB as MariaDB Strategy
    participant DB as Database

    Note over App,DB: 🎯 STRATEGY PATTERN - Cambio dinámico
    
    App->>Context: setDatabaseType("sqlite")
    Context->>Context: currentDB = "sqlite"
    
    App->>Context: conectar()
    Context->>Context: switch(currentDB)
    Context->>SQLite: DriverManager.getConnection("sqlite:...")
    SQLite->>DB: Conexión SQLite
    DB-->>SQLite: Connection
    SQLite-->>Context: Connection
    Context-->>App: Connection
    
    Note over App,DB: 🔄 Cambio de estrategia sin reiniciar
    
    App->>Context: setDatabaseType("mariadb")
    Context->>Context: currentDB = "mariadb"
    
    App->>Context: conectar()
    Context->>Context: switch(currentDB)
    Context->>MariaDB: DriverManager.getConnection("mariadb:...")
    MariaDB->>DB: Conexión MariaDB
    DB-->>MariaDB: Connection
    MariaDB-->>Context: Connection
    Context-->>App: Connection
```

### **Llamada desde Repository**

```mermaid
sequenceDiagram
    participant Repo as ProductosRepository
    participant Context as MiConexion
    participant Strategy as Current Strategy
    participant DB as Database

    Note over Repo,DB: 📚 Repository usa Strategy
    
    Repo->>Context: myConnection.conectar()
    Context->>Context: switch(currentDB)
    
    alt currentDB == "sqlite"
        Context->>Strategy: SQLite Strategy
        Strategy->>DB: jdbc:sqlite:upework.db
    else currentDB == "mariadb"
        Context->>Strategy: MariaDB Strategy  
        Strategy->>DB: jdbc:mariadb://localhost:3306/upework
    end
    
    DB-->>Strategy: Connection
    Strategy-->>Context: Connection
    Context-->>Repo: Connection
    
    Repo->>Repo: prepareStatement(query)
    Repo->>DB: executeQuery()
```

---

## 💡 **Ventajas de la Implementación**

### **✅ Intercambio Dinámico**
```java
// ✅ Cambiar BD sin reiniciar la aplicación
public void cambiarAProduccion() {
    MiConexion.setDatabaseType("mariadb");
    // ✅ Próxima operación usará MariaDB automáticamente
}

public void volverADesarrollo() {
    MiConexion.setDatabaseType("sqlite");
    // ✅ Próxima operación usará SQLite automáticamente
}
```

### **✅ Transparencia para Clientes**
```java
// ✅ Repository NO conoce qué BD se está usando
public class ProductosRepository extends Repository<Productos> {
    
    public List<Productos> readAll() throws Exception {
        // ✅ MISMO código funciona con SQLite O MariaDB
        statment = myConnection.conectar();  // Strategy decide internamente
        ResultSet rs = statment.executeQuery(queryReadAll);
        // ... procesamiento igual para ambas BD ...
    }
}
```

### **✅ Configuración Centralizada**
```java
// ✅ Un solo punto para cambiar toda la BD de la aplicación
public static void configurarBDPorAmbiente() {
    String ambiente = System.getProperty("ambiente", "desarrollo");
    
    switch (ambiente) {
        case "desarrollo":
            MiConexion.setDatabaseType("sqlite");   // ✅ Local, rápido
            break;
        case "testing":  
            MiConexion.setDatabaseType("mariadb");  // ✅ BD de pruebas
            break;
        case "produccion":
            MiConexion.setDatabaseType("mariadb");  // ✅ BD productiva
            break;
    }
}
```

### **✅ Fácil Extensión**
```java
// ✅ Agregar nueva BD es sencillo
public Connection conectar() throws Exception {
    switch (currentDB.toLowerCase()) {
        case SQLITE_STRATEGY:
            return DriverManager.getConnection("jdbc:sqlite:upework.db");
            
        case MARIADB_STRATEGY:
            return DriverManager.getConnection(mariadbUrl, user, password);
            
        // ✅ NUEVA ESTRATEGIA: PostgreSQL
        case "postgresql":
            String pgUrl = "jdbc:postgresql://localhost:5432/upework";
            return DriverManager.getConnection(pgUrl, "postgres", "admin");
            
        // ✅ NUEVA ESTRATEGIA: MySQL
        case "mysql":
            String mysqlUrl = "jdbc:mysql://localhost:3306/upework";
            return DriverManager.getConnection(mysqlUrl, "root", "");
    }
}
```

---

## 🔧 **Configuraciones de BD Específicas**

### **📱 SQLite Configuration**
```java
case SQLITE_STRATEGY:
    // 📊 CARACTERÍSTICAS:
    // ✅ Archivo único (upework.db)
    // ✅ Sin servidor dedicado
    // ✅ Ideal para desarrollo local
    // ✅ Transacciones ACID
    // ✅ Sin configuración de red
    
    return DriverManager.getConnection("jdbc:sqlite:upework.db");
```

**🎯 Casos de Uso para SQLite:**
- 🚀 Desarrollo local
- 🧪 Testing automatizado  
- 📱 Aplicaciones de escritorio
- 🎯 Demos y prototipos

### **🌐 MariaDB Configuration**
```java
case MARIADB_STRATEGY:
    // 📊 CARACTERÍSTICAS:
    // ✅ Servidor dedicado
    // ✅ Múltiples conexiones concurrentes
    // ✅ Ideal para producción
    // ✅ Backup y replicación
    // ✅ Performance optimizada
    
    String url = "jdbc:mariadb://localhost:3306/upework";
    String user = "root";
    String password = "";
    return DriverManager.getConnection(url, user, password);
```

**🎯 Casos de Uso para MariaDB:**
- 🏢 Entorno de producción
- 👥 Múltiples usuarios concurrentes
- 📈 Grandes volúmenes de datos
- 🔒 Seguridad empresarial

---

## ⚙️ **Parámetros y Configuración**

### **🔧 Variables de Configuración**
```java
public class DatabaseConfig {
    
    // 📱 SQLITE CONFIG
    public static final String SQLITE_URL = "jdbc:sqlite:upework.db";
    public static final String SQLITE_DRIVER = "org.sqlite.JDBC";
    
    // 🌐 MARIADB CONFIG
    public static final String MARIADB_HOST = "localhost";
    public static final String MARIADB_PORT = "3306"; 
    public static final String MARIADB_DATABASE = "upework";
    public static final String MARIADB_USER = "root";
    public static final String MARIADB_PASSWORD = "";
    public static final String MARIADB_DRIVER = "org.mariadb.jdbc.Driver";
    
    // 🎯 BUILDER FOR MARIADB URL
    public static String buildMariaDBUrl() {
        return String.format("jdbc:mariadb://%s:%s/%s", 
            MARIADB_HOST, MARIADB_PORT, MARIADB_DATABASE);
    }
}
```

### **🌍 Configuración por Ambiente**
```java
public enum DatabaseEnvironment {
    
    DEVELOPMENT("sqlite", DatabaseConfig.SQLITE_URL),
    TESTING("mariadb", DatabaseConfig.buildMariaDBUrl()),  
    PRODUCTION("mariadb", DatabaseConfig.buildMariaDBUrl());
    
    private final String strategy;
    private final String connectionUrl;
    
    DatabaseEnvironment(String strategy, String connectionUrl) {
        this.strategy = strategy;
        this.connectionUrl = connectionUrl;
    }
    
    // 🚀 Auto-configuración según ambiente
    public static void autoConfigureDatabase() {
        String env = System.getProperty("app.environment", "DEVELOPMENT");
        DatabaseEnvironment environment = DatabaseEnvironment.valueOf(env);
        MiConexion.setDatabaseType(environment.strategy);
    }
}
```

---

## ⚠️ **Limitaciones de la Implementación Actual**

### **❌ Strategy Interface Faltante**
```java
// ❌ No existe una interfaz Strategy formal
// Todas las estrategias están hardcoded en un switch

// ✅ MEJOR DISEÑO:
public interface DatabaseStrategy {
    Connection connect() throws Exception;
    String getDriverClass();
    boolean requiresCredentials();
    String getDescription();
}
```

### **❌ Configuración Hardcoded**
```java
// ❌ Credenciales y URLs están hardcodeadas
case MARIADB_STRATEGY:
    String url = "jdbc:mariadb://localhost:3306/upework";  // ❌ Hardcoded
    String user = "root";                                  // ❌ Hardcoded  
    String password = "";                                  // ❌ Hardcoded
```

### **❌ No Validación de Estrategias**
```java
// ❌ No valida si la BD está disponible antes de usar
public static void setDatabaseType(String dbType) {
    currentDB = dbType;  // ❌ Acepta cualquier string
    // ❌ No verifica si la estrategia existe
    // ❌ No prueba la conexión
}
```

### **❌ Pool de Conexiones**
```java
// ❌ Cada llamada a conectar() crea nueva conexión
public Connection conectar() throws Exception {
    return DriverManager.getConnection(...);  // ❌ Nueva conexión siempre
    // ❌ No reutiliza conexiones existentes
    // ❌ No controla número máximo de conexiones
}
```

---

## 🚀 **Mejoras Sugeridas**

### **1. Strategy Interface Formal**
```java
public interface DatabaseStrategy {
    Connection connect() throws Exception;
    String getDriverClass();
    boolean requiresCredentials();
    String getDescription();
    void validateConfiguration() throws Exception;
}

public class SQLiteStrategy implements DatabaseStrategy {
    
    private final String dbPath;
    
    public SQLiteStrategy(String dbPath) {
        this.dbPath = dbPath;
    }
    
    @Override
    public Connection connect() throws Exception {
        return DriverManager.getConnection("jdbc:sqlite:" + dbPath);
    }
    
    @Override
    public String getDriverClass() {
        return "org.sqlite.JDBC";
    }
    
    @Override
    public boolean requiresCredentials() {
        return false;  // SQLite no necesita credenciales
    }
    
    @Override
    public String getDescription() {
        return "SQLite local database at " + dbPath;
    }
    
    @Override
    public void validateConfiguration() throws Exception {
        File dbFile = new File(dbPath);
        if (!dbFile.exists()) {
            throw new Exception("SQLite database file not found: " + dbPath);
        }
    }
}
```

### **2. Context Mejorado con Strategy Objects**
```java
public class MiConexion {
    
    private static Map<String, DatabaseStrategy> strategies = new HashMap<>();
    private static DatabaseStrategy currentStrategy;
    
    // ✅ Registro de estrategias disponibles
    static {
        strategies.put("sqlite", new SQLiteStrategy("upework.db"));
        strategies.put("mariadb", new MariaDBStrategy("localhost", 3306, "upework", "root", ""));
    }
    
    // ✅ Cambio de estrategia con validación
    public static void setDatabaseStrategy(String strategyName) throws Exception {
        DatabaseStrategy strategy = strategies.get(strategyName.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown database strategy: " + strategyName);
        }
        
        // ✅ Validar configuración antes de cambiar
        strategy.validateConfiguration();
        
        currentStrategy = strategy;
        System.out.println("✅ Database strategy changed to: " + strategy.getDescription());
    }
    
    // ✅ Conexión delegada a la estrategia actual
    public Connection conectar() throws Exception {
        if (currentStrategy == null) {
            setDatabaseStrategy("sqlite");  // ✅ Default strategy
        }
        return currentStrategy.connect();
    }
}
```

### **3. Configuration Management**
```java
public class DatabaseConfiguration {
    
    // ✅ Configuración desde properties
    private static Properties loadConfiguration() {
        Properties props = new Properties();
        try (InputStream is = DatabaseConfiguration.class.getResourceAsStream("/database.properties")) {
            props.load(is);
        } catch (IOException e) {
            System.out.println("⚠️ No database.properties found, using defaults");
        }
        return props;
    }
    
    // ✅ Auto-configuración inteligente
    public static void autoConfigureDatabase() {
        Properties config = loadConfiguration();
        
        String environment = config.getProperty("app.environment", "development");
        String dbType = config.getProperty(environment + ".database.type", "sqlite");
        
        try {
            MiConexion.setDatabaseStrategy(dbType);
            System.out.println("✅ Auto-configured for " + environment + " environment");
        } catch (Exception e) {
            System.out.println("❌ Auto-configuration failed: " + e.getMessage());
            System.out.println("🔄 Falling back to SQLite");
            try {
                MiConexion.setDatabaseStrategy("sqlite");
            } catch (Exception fallbackError) {
                System.out.println("💥 Critical error: Cannot initialize any database strategy");
                throw new RuntimeException(fallbackError);
            }
        }
    }
}
```

### **4. Connection Pool Strategy**
```java
public class MariaDBPoolStrategy implements DatabaseStrategy {
    
    private HikariDataSource dataSource;
    
    public MariaDBPoolStrategy(String host, int port, String database, String user, String password) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mariadb://" + host + ":" + port + "/" + database);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(10);
        config.setConnectionTimeout(30000);
        this.dataSource = new HikariDataSource(config);
    }
    
    @Override
    public Connection connect() throws Exception {
        return dataSource.getConnection();  // ✅ Pool de conexiones
    }
    
    @Override
    public String getDescription() {
        return "MariaDB with HikariCP connection pool";
    }
}
```

---

## 📊 **Comparación con Otros Patrones**

| Aspecto | Strategy | Template Method | Factory Method |
|---------|----------|-----------------|----------------|
| **Propósito** | Algoritmos intercambiables | Estructura común | Creación de objetos |
| **Cambio** | Runtime | Compilación | Runtime |
| **Estructura** | Composición | Herencia | Delegación |
| **En ED03** | BD Selection | CRUD Structure | CREATE/UPDATE |
| **Flexibilidad** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐ |

---

## 🎯 **Escenarios de Uso**

### **🚀 Desarrollo Local**
```java
// ✅ SQLite para desarrollo rápido
MiConexion.setDatabaseType("sqlite");
// - Sin configuración de servidor
// - Base de datos en archivo local
// - Ideal para pruebas rápidas
```

### **🧪 Testing Automatizado**
```java
// ✅ Base de datos en memoria para tests
MiConexion.setDatabaseType("sqlite_memory");
// - BD creada/destruida en cada test
// - Muy rápida
// - Sin persistencia entre tests
```

### **🏢 Producción**
```java
// ✅ MariaDB para producción
MiConexion.setDatabaseType("mariadb");
// - Servidor dedicado
// - Pool de conexiones
// - Backup y replicación
// - Múltiples usuarios concurrentes
```

### **🔧 Migración de Datos**
```java
// ✅ Cambio dinámico para migración
public void migrarDatos() {
    // 1. Leer de SQLite
    MiConexion.setDatabaseType("sqlite");
    List<Productos> datos = productosRepository.readAll();
    
    // 2. Escribir a MariaDB
    MiConexion.setDatabaseType("mariadb"); 
    for (Productos producto : datos) {
        productosRepository.create(producto);
    }
}
```

---

## 📚 **Enlaces Relacionados**

- [🔄 Singleton Pattern](../singleton/) - MiConexion es Singleton con Strategy
- [📝 Template Method Pattern](../template-method/) - Repository usa Strategy para conexiones
- [🏭 Factory Method Pattern](../factory-method/) - Complementa Strategy
- [🗃️ Modelo de Datos](../../MODELO_DATOS.md) - Esquemas para diferentes BD

### **📖 Recursos Adicionales:**
- [Gang of Four - Strategy Pattern](https://en.wikipedia.org/wiki/Strategy_pattern)
- [Refactoring Guru - Strategy](https://refactoring.guru/design-patterns/strategy)

[← Volver a Patrones](../README.md)