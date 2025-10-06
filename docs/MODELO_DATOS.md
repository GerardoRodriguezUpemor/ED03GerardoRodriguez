# 🗃️ Modelo de Datos y Base de Datos

[← Volver al README principal](../README.md) | [🏛️ Ver Arquitectura](ARQUITECTURA.md)

## 📊 Esquema de Base de Datos

### 📋 **Tabla: productos**

**Archivo de esquema**: [`docs/SqLite_BaseDeDatos.sql`](../docs/SqLite_BaseDeDatos.sql)  
**Script de datos**: [`crear_bd.sql`](../crear_bd.sql)  
**Base de datos**: [`upework.db`](../upework.db)

```sql
CREATE TABLE productos (
    id INTEGER PRIMARY KEY,     -- Identificador único (auto-incremento)
    nombre TEXT NOT NULL,       -- Nombre del producto
    precio INTEGER NOT NULL,    -- Precio en centavos o unidad mínima
    stock INTEGER NOT NULL      -- Cantidad disponible en inventario
);
```

#### 📝 **Descripción de Campos**:

| Campo | Tipo | Restricciones | Descripción |
|-------|------|---------------|-------------|
| `id` | `INTEGER` | `PRIMARY KEY` | Identificador único auto-incremental |
| `nombre` | `TEXT` | `NOT NULL` | Nombre descriptivo del producto |
| `precio` | `INTEGER` | `NOT NULL` | Precio en centavos (ej: 1500 = $15.00) |
| `stock` | `INTEGER` | `NOT NULL` | Cantidad disponible en inventario |

#### 💾 **Datos de Ejemplo**:

```sql
INSERT INTO productos (nombre, precio, stock) VALUES 
    ('Laptop', 15000, 5),      -- $150.00
    ('Mouse', 300, 20),        -- $3.00
    ('Teclado', 500, 15),      -- $5.00
    ('Monitor', 3000, 8),      -- $30.00
    ('Audífonos', 800, 25);    -- $8.00
```

---

## 🏗️ Entidades del Modelo

### 1. **📦 Entity** (Clase Base Abstracta)

**Archivo**: [`src/main/java/org/upemor/ed03/model/entity/Entity.java`](../src/main/java/org/upemor/ed03/model/entity/Entity.java)

```java
@Getter @Setter
public abstract class Entity {
    protected long id;
}
```

#### 📋 **Características**:
- ✅ Clase base para todas las entidades
- ✅ Proporciona el campo `id` común
- ✅ Utiliza **Lombok** para getters/setters automáticos
- ✅ Diseño extensible para futuras entidades

### 2. **🛍️ Productos** (Entidad Principal)

**Archivo**: [`src/main/java/org/upemor/ed03/model/entity/Productos.java`](../src/main/java/org/upemor/ed03/model/entity/Productos.java)

```java
@Getter @Setter
public class Productos extends Entity {
    private String nombre;
    private long precio;
    private int stock;
    
    @Override
    public String toString() {
        return nombre;
    }
}
```

#### 📋 **Atributos**:

| Atributo | Tipo | Descripción | Validaciones |
|----------|------|-------------|--------------|
| `id` | `long` | Heredado de `Entity` | > 0 para updates |
| `nombre` | `String` | Nombre del producto | No nulo, no vacío |
| `precio` | `long` | Precio en centavos | ≥ 0 |
| `stock` | `int` | Cantidad disponible | ≥ 0 |

#### 🔧 **Métodos Especiales**:
- **`toString()`**: Retorna el nombre del producto (útil para ComboBox y listas)

---

## 🔗 Capa de Acceso a Datos (Repository)

### 1. **🔌 MiConexion** (Gestión de Conexiones)

**Archivo**: [`src/main/java/org/upemor/ed03/model/repository/MiConexion.java`](../src/main/java/org/upemor/ed03/model/repository/MiConexion.java)

#### 🎯 **Patrón Singleton**:
```java
private static MiConexion instancia;

public static MiConexion getInstancia() throws Exception {
    if(instancia == null)
        instancia = new MiConexion(SQLITE);
    return instancia;
}
```

#### 🗄️ **Soporte Multi-Base de Datos**:

| Base de Datos | Constante | Driver | URL |
|---------------|-----------|--------|-----|
| **SQLite** | `SQLITE = 1` | `org.sqlite.JDBC` | `jdbc:sqlite:upework.db` |
| **MariaDB** | `MARIADB = 2` | `org.mariadb.jdbc.Driver` | `jdbc:mariadb://localhost:3306/upeworkdb` |

#### ⚙️ **Configuraciones**:

**SQLite** (Predeterminada):
```java
private void cargarConfiguracionSqlite() {
    driverClass = "org.sqlite.JDBC";
    baseDeDatos = "upework.db";
    url = "jdbc:sqlite:" + baseDeDatos;
    // No requiere usuario/contraseña
}
```

**MariaDB** (Alternativa):
```java
private void cargarConfiguracionMariaDB() {
    driverClass = "org.mariadb.jdbc.Driver";
    servidor = "localhost";
    puerto = 3306;
    baseDeDatos = "upeworkdb";
    usuario = "root";
    contrasenia = "";
    url = "jdbc:mariadb://" + servidor + ":" + puerto + "/" + baseDeDatos;
}
```

### 2. **📚 Repository\<T\>** (Repositorio Genérico)

**Archivo**: [`src/main/java/org/upemor/ed03/model/repository/Repository.java`](../src/main/java/org/upemor/ed03/model/repository/Repository.java)

#### 🎨 **Patrón Template Method**:
```java
public abstract class Repository<T extends Entity> {
    // Métodos abstractos que deben implementar las subclases
    protected abstract T mappingObject(ResultSet rs) throws Exception;
    protected abstract void setStatementParameters(PreparedStatement statement, T obj, boolean objNew) throws Exception;
    
    // Métodos template implementados
    public boolean create(T obj) throws Exception { ... }
    public T read(long id) throws Exception { ... }
    public List<T> readAll() throws Exception { ... }
    public boolean update(T obj) throws Exception { ... }
    public boolean delete(long id) throws Exception { ... }
}
```

#### 📝 **Queries SQL Generadas Automáticamente**:

```java
private void initQueries(String table, long parameters) {
    queryCreate = "INSERT INTO " + table + " VALUES(NULL,?,?,?)";
    queryRead = "SELECT * FROM " + table + " WHERE id IN (?)";
    queryReadByName = "SELECT * FROM " + table + " WHERE nombre = (?)";
    queryReadAll = "SELECT * FROM " + table;
    queryUpdate = "REPLACE INTO " + table + " VALUES(?,?,?,?)";
    queryDelete = "DELETE FROM " + table + " WHERE id IN (?)";
}
```

### 3. **🛍️ ProductosRepository** (Repositorio Específico)

**Archivo**: [`src/main/java/org/upemor/ed03/model/repository/ProductosRepository.java`](../src/main/java/org/upemor/ed03/model/repository/ProductosRepository.java)

#### 🔄 **Implementación de Métodos Abstractos**:

**Mapeo ResultSet → Objeto**:
```java
@Override
protected Productos mappingObject(ResultSet rs) throws Exception {
    Productos producto = new Productos();
    producto.setId(rs.getLong("id"));
    producto.setNombre(rs.getString("nombre"));
    producto.setPrecio(rs.getLong("precio"));
    producto.setStock(rs.getInt("stock"));
    return producto;
}
```

**Configuración de Parámetros**:
```java
@Override
protected void setStatementParameters(PreparedStatement statement, Productos obj, boolean objNew) throws Exception {
    if (!objNew) {
        // Update: incluye ID
        statement.setLong(1, obj.getId());
        statement.setString(2, obj.getNombre());
        statement.setLong(3, obj.getPrecio());
        statement.setInt(4, obj.getStock());
    } else {
        // Create: sin ID (auto-incremento)
        statement.setString(1, obj.getNombre());
        statement.setLong(2, obj.getPrecio());
        statement.setInt(3, obj.getStock());
    }
}
```

#### 🔍 **Métodos de Búsqueda Especializados**:

| Método | Descripción | SQL Generado |
|--------|-------------|--------------|
| `readByPrecio(long precio)` | Busca producto por precio exacto | `SELECT * FROM productos WHERE precio = ?` |
| `readByStock(int stock)` | Busca producto por stock exacto | `SELECT * FROM productos WHERE stock = ?` |
| `searchByName(String nombre)` | Búsqueda parcial por nombre | `SELECT * FROM productos WHERE nombre LIKE ?` |

**Ejemplo de Búsqueda por Nombre**:
```java
public List<Productos> searchByName(String nombre) throws Exception {
    String query = "SELECT * FROM productos WHERE nombre LIKE ?";
    statement = myConnection.conectar().prepareStatement(query);
    statement.setString(1, "%" + nombre + "%");
    ResultSet rs = statement.executeQuery();
    
    List<Productos> productos = new LinkedList<>();
    while(rs.next()) {
        productos.add(mappingObject(rs));
    }
    return productos;
}
```

---

## 🔄 Operaciones CRUD

### ➕ **CREATE** - Crear Producto
```java
// En ProductosController
public boolean save(Productos producto) throws Exception {
    if(validate(producto)) {
        if(producto.getId() == 0) {
            return repository.create(producto);  // INSERT
        }
        return repository.update(producto);      // REPLACE
    }
    return false;
}
```

### 📖 **READ** - Leer Productos
```java
// Leer por ID
Productos producto = repository.read(1L);

// Leer todos
List<Productos> todos = repository.readAll();

// Buscar por nombre
List<Productos> resultados = repository.searchByName("Laptop");
```

### ✏️ **UPDATE** - Actualizar Producto
```java
// El mismo método save() detecta si es update por el ID > 0
producto.setId(1L);
producto.setPrecio(16000L);  // Nuevo precio
boolean actualizado = controller.save(producto);
```

### ❌ **DELETE** - Eliminar Producto
```java
boolean eliminado = controller.delete(1L);
```

---

## 📊 Diagrama de Relaciones

```mermaid
classDiagram
    class Entity {
        <<abstract>>
        #long id
        +getId()
        +setId()
    }
    
    class Productos {
        -String nombre
        -long precio  
        -int stock
        +toString() String
    }
    
    class Repository~T~ {
        <<abstract>>
        #MiConexion myConnection
        #String queryCreate
        #String queryRead
        #String queryUpdate
        #String queryDelete
        +create(T) boolean
        +read(long) T
        +update(T) boolean
        +delete(long) boolean
    }
    
    class ProductosRepository {
        +readByPrecio(long) Productos
        +readByStock(int) Productos
        +searchByName(String) List~Productos~
        #mappingObject(ResultSet) Productos
    }
    
    class MiConexion {
        <<singleton>>
        -static MiConexion instancia
        +getInstancia() MiConexion
        +conectar() Connection
        +desconectar() boolean
    }
    
    Entity <|-- Productos
    Repository <|-- ProductosRepository
    Repository --> MiConexion
    Repository --> Entity
    ProductosRepository --> Productos
```

---

## � Flujo Detallado de Conexiones

### 📊 **Arquitectura del Sistema de Conexiones**

```mermaid
graph TD
    A[ProductosController] --> B[ProductosRepository]
    B --> C[Repository Constructor]
    C --> D[MiConexion.getInstancia()]
    D --> E[new MiConexion(SQLITE)]
    E --> F[cargarConfiguracionSqlite()]
    F --> G[myConnection almacenado]
    
    H[Operación CRUD] --> I[myConnection.conectar()]
    I --> J{¿conexion == null?}
    J -->|Sí| K[DriverManager.getConnection()]
    J -->|No| L[Reutilizar Connection]
    K --> M[Connection creada]
    L --> M
    M --> N[PreparedStatement]
```

### 🚀 **Inicialización del Sistema (Lazy Loading)**

#### **1. Creación del Repository**
```java
// En ProductosController constructor
public ProductosController() throws Exception {
    this.repository = new ProductosRepository();  // 👈 INICIA EL PROCESO
}

// En ProductosRepository constructor
public ProductosRepository() throws Exception {
    super("productos", 4);  // 👈 Llama al constructor padre
}

// En Repository constructor
public Repository(String table, long parameters) throws Exception {
    myConnection = MiConexion.getInstancia();  // 👈 OBTIENE SINGLETON
    initQueries(table, parameters);
}
```

#### **2. Primera Llamada al Singleton**
```java
// EN MiConexion.getInstancia() - PRIMERA VEZ
public static MiConexion getInstancia() throws Exception {
    if(instancia == null)                    // ✅ TRUE la primera vez
        instancia = new MiConexion(SQLITE);  // 👈 CREA INSTANCIA
    return instancia;
}

// Constructor privado ejecutado
private MiConexion(int tipoManejador) throws Exception {
    switch(tipoManejador) {
        case 1 -> cargarConfiguracionSqlite();  // 👈 SIEMPRE se ejecuta
        // case 2 nunca se ejecuta
    }
}
```

### 🔌 **Apertura Real de la Conexión (Just-In-Time)**

#### **Primera Operación de Base de Datos**
```java
// Usuario hace clic en "Buscar" -> eventoBotonBuscar()
List<Productos> productos = controller.getAll();  // 👈 PRIMERA OPERACIÓN BD

// En Repository.readAll()
public List<T> readAll() throws Exception {
    statment = myConnection.conectar().prepareStatement(queryReadAll);  // 👈 AQUÍ SE ABRE
    //         ↑ PRIMERA LLAMADA A conectar()
}

// EN MiConexion.conectar() - PRIMERA VEZ
public Connection conectar() throws Exception {
    if(conexion == null) {                                              // ✅ TRUE
        Class.forName(driverClass);                                    // ✅ Cargar "org.sqlite.JDBC"
        conexion = DriverManager.getConnection(url,usuario,contrasenia); // 👈 APERTURA REAL
        // url = "jdbc:sqlite:upework.db"
    }
    return conexion;
}
```

### 🔄 **Operaciones Subsecuentes (Reutilización)**

```java
// Usuario busca "Laptop" -> eventoBotonBuscar()
List<Productos> filtrados = controller.searchByName("Laptop");

// En ProductosRepository.searchByName()
public List<Productos> searchByName(String nombre) throws Exception {
    statment = myConnection.conectar().prepareStatement(query);  // 👈 REUTILIZACIÓN
    //         ↑ SEGUNDA+ LLAMADA A conectar()
}

// EN MiConexion.conectar() - VECES SIGUIENTES
public Connection conectar() throws Exception {
    if(conexion == null) {        // ❌ FALSE - ya existe
        // No se ejecuta
    }
    return conexion;              // ✅ RETORNA CONEXIÓN EXISTENTE
}
```

### ⏰ **Timeline de Ejecución**

```mermaid
sequenceDiagram
    participant App as ED03.main()
    participant UI as PrincipalDlg
    participant View as ProductosDLG
    participant Ctrl as ProductosController
    participant Repo as Repository
    participant Conn as MiConexion
    participant DB as SQLite

    Note over App,DB: 🚀 FASE 1: INICIALIZACIÓN (Sin conexión BD)
    
    App->>UI: new PrincipalDlg()
    UI->>View: new ProductosDLG()
    View->>Ctrl: new ProductosController()
    Ctrl->>Repo: new ProductosRepository()
    Repo->>Conn: MiConexion.getInstancia()
    
    Note over Conn: ✅ Singleton creado, configuración SQLite lista
    Note over Conn: ❌ Pero NO hay conexión BD todavía
    
    Conn-->>Repo: MiConexion instance
    Repo-->>Ctrl: ProductosRepository ready
    Ctrl-->>View: Controller ready
    View-->>UI: Panel ready
    UI-->>App: App iniciada
    
    Note over App,DB: 🔌 FASE 2: PRIMERA OPERACIÓN BD (Apertura real)
    
    App->>View: Usuario clic "Buscar"
    View->>Ctrl: controller.getAll()
    Ctrl->>Repo: repository.readAll()
    Repo->>Conn: myConnection.conectar()
    
    Note over Conn: ⚡ AQUÍ se abre la conexión por primera vez
    Conn->>DB: DriverManager.getConnection("jdbc:sqlite:upework.db")
    DB-->>Conn: Connection establecida
    Conn-->>Repo: Connection
    
    Repo->>DB: PreparedStatement + executeQuery()
    DB-->>Repo: ResultSet
    Repo-->>Ctrl: List<Productos>
    Ctrl-->>View: Datos
    View-->>App: Tabla actualizada
    
    Note over App,DB: 🔄 FASE 3: OPERACIONES SIGUIENTES (Reutilización)
    
    App->>View: Usuario busca "Laptop"
    View->>Ctrl: controller.searchByName("Laptop")
    Ctrl->>Repo: repository.searchByName()
    Repo->>Conn: myConnection.conectar()
    
    Note over Conn: ♻️ Reutiliza conexión existente (NO abre nueva)
    Conn-->>Repo: Misma Connection
    
    Repo->>DB: Nuevo PreparedStatement + executeQuery()
    DB-->>Repo: ResultSet filtrado
    Repo-->>Ctrl: List<Productos>
    Ctrl-->>View: Datos filtrados
    View-->>App: Tabla actualizada
```

### ⚠️ **Problemas Identificados en el Flujo**

#### **1. Memory Leaks - Resources No Cerrados**
```java
// ❌ PROBLEMÁTICO - En todos los métodos Repository
public T read(long id) throws Exception {
    statment = myConnection.conectar().prepareStatement(queryRead);
    statment.setLong(1, id);
    ResultSet rs = statment.executeQuery();
    // ... procesamiento ...
    return obj;
    // ❌ PreparedStatement y ResultSet NUNCA se cierran
}
```

#### **2. Timing de Apertura vs Expectativa**
```java
// ❌ MALENTENDIDO COMÚN
// La gente piensa que la conexión se abre aquí:
MiConexion.getInstancia();  // ❌ NO - Solo crea el objeto

// ✅ REALIDAD - Se abre aquí:
myConnection.conectar();    // ✅ SÍ - Primera operación real de BD
```

#### **3. Una Sola Conexión Global**
- ✅ **Ventaja**: Eficiente para aplicación single-user
- ❌ **Desventaja**: Cuello de botella en concurrencia
- ❌ **Riesgo**: Si la conexión se pierde, toda la app falla

### 🔧 **Solución Recomendada: Try-With-Resources**

```java
// ✅ SOLUCIÓN CORRECTA
public T read(long id) throws Exception {
    String query = queryRead;
    try (PreparedStatement stmt = myConnection.conectar().prepareStatement(query)) {
        stmt.setLong(1, id);
        try (ResultSet rs = stmt.executeQuery()) {
            T obj = null;
            while (rs.next()) {
                obj = mappingObject(rs);
            }
            return obj;
        }
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage()
        + " in class " + this.getClass().getName()
        + " in method: read");
        throw e;
    }
    // ✅ PreparedStatement y ResultSet se cierran automáticamente
}
```

---

## �💡 Ventajas del Diseño

### ✅ **Flexibilidad de Base de Datos**
- Soporte para SQLite y MariaDB
- Fácil cambio entre proveedores
- Configuración centralizada

### ✅ **Reutilización de Código**
- Repository genérico para operaciones comunes
- Template Method para especialización
- Entidad base con ID común

### ✅ **Lazy Loading Eficiente**
- Conexión se abre solo cuando se necesita
- No desperdicia recursos en inicialización
- Patrón Singleton para una sola instancia

### ✅ **Type Safety**
- Uso de Generics (`Repository<T>`)
- Compilación segura de tipos
- IntelliSense mejorado en IDEs

### ✅ **Mantenibilidad**
- Separación clara de responsabilidades
- Queries SQL generadas automáticamente
- Métodos especializados por entidad

### ❌ **Áreas de Mejora Identificadas**
- Memory leaks por resources no cerrados
- Una sola conexión para toda la aplicación
- No preparado para concurrencia
- Falta manejo de timeouts de conexión

---

## 📚 Enlaces Relacionados

- [🏛️ Arquitectura](ARQUITECTURA.md) - Patrones y estructura MVC
- [⚙️ Controladores](CONTROLADORES.md) - Lógica de negocio y validaciones
- [🖼️ Interfaz de Usuario](INTERFAZ_USUARIO.md) - Componentes GUI
- [🚀 Instalación](INSTALACION.md) - Configuración de base de datos

[← Volver al README principal](../README.md)