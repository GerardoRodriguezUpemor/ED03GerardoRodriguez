# 📚 Repository Pattern - Abstracción de Datos

[← Volver a Patrones](../README.md) | [🏛️ Ver Arquitectura](../../ARQUITECTURA.md)

## 📖 **Definición del Patrón**

El **Repository Pattern** es un patrón de diseño que **encapsula la lógica de acceso a datos** proporcionando una interfaz uniforme para acceder a diferentes fuentes de datos (bases de datos, archivos, APIs, etc.). Actúa como una **capa de abstracción** entre la lógica de negocio y la capa de datos.

### 🎯 **Propósito en el Proyecto**

En ED03, Repository centraliza todas las operaciones CRUD (Create, Read, Update, Delete) y proporciona una **API limpia y consistente** para que los Controllers accedan a los datos sin conocer los detalles de la implementación de la base de datos.

---

## 💻 **Implementación en el Código**

### **📄 Archivo Base**: [`Repository.java`](../../../src/main/java/org/upemor/ed03/model/repository/Repository.java)

#### **🎨 Interfaz Repository (Abstracta)**
```java
public abstract class Repository<T extends Entity> {
    
    // 🔧 DEPENDENCIAS DEL REPOSITORY
    protected MiConexion myConnection;        // Singleton para conexiones
    protected PreparedStatement statment;     // Para queries SQL
    protected String queryCreate;             // Query INSERT
    protected String queryRead;               // Query SELECT por ID  
    protected String queryReadAll;            // Query SELECT *
    protected String queryUpdate;             // Query REPLACE/UPDATE
    protected String queryDelete;             // Query DELETE
    
    // 🏗️ CONSTRUCTOR - Inicialización de queries
    public Repository(String table, long parameters) {
        myConnection = MiConexion.getInstancia();  // Singleton
        initQueries(table, parameters);            // Genera queries
    }
    
    // 📝 API UNIFORME PARA CRUD
    public abstract boolean create(T obj) throws Exception;
    public abstract T read(long id) throws Exception;  
    public abstract List<T> readAll() throws Exception;
    public abstract boolean update(T obj) throws Exception;
    public abstract boolean delete(long id) throws Exception;
    
    // 🔧 PUNTOS DE EXTENSIÓN (Template Method)
    protected abstract T mappingObject(ResultSet rs) throws Exception;
    protected abstract void setStatementParameters(PreparedStatement statement, T obj, boolean objNew) throws Exception;
}
```

#### **🛠️ Implementación Específica**: [`ProductosRepository.java`](../../../src/main/java/org/upemor/ed03/model/repository/ProductosRepository.java)

```java
public class ProductosRepository extends Repository<Productos> {
    
    // 🏗️ CONSTRUCTOR ESPECÍFICO
    public ProductosRepository() {
        super("productos", 4);  // Tabla "productos", 4 columnas (id, nombre, precio, stock)
    }
    
    // 📝 IMPLEMENTACIÓN CRUD ESPECÍFICA
    
    // ✅ CREATE - Insertar nuevo producto
    @Override
    public boolean create(Productos obj) throws Exception {
        try {
            statment = myConnection.conectar().prepareStatement(queryCreate);
            setStatementParameters(statment, obj, true);
            long resultado = statment.executeUpdate();
            return resultado >= 0;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage() + " in method: create");
            throw e;
        }
    }
    
    // 📖 READ - Buscar producto por ID
    @Override
    public Productos read(long id) throws Exception {
        try {
            statment = myConnection.conectar().prepareStatement(queryRead);
            statment.setLong(1, id);
            ResultSet rs = statment.executeQuery();
            Productos obj = null;
            while (rs.next()) {
                obj = mappingObject(rs);
            }
            return obj;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage() + " in method: read");
            throw e;
        }
    }
    
    // 📚 READ ALL - Obtener todos los productos
    @Override
    public List<Productos> readAll() throws Exception {
        List<Productos> list = new ArrayList<>();
        try {
            statment = myConnection.conectar().prepareStatement(queryReadAll);
            ResultSet rs = statment.executeQuery();
            while (rs.next()) {
                Productos obj = mappingObject(rs);
                list.add(obj);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage() + " in method: readAll");
            throw e;
        }
        return list;
    }
    
    // 🔄 UPDATE - Actualizar producto existente
    @Override
    public boolean update(Productos obj) throws Exception {
        try {
            statment = myConnection.conectar().prepareStatement(queryUpdate);
            setStatementParameters(statment, obj, false);
            long resultado = statment.executeUpdate();
            return resultado >= 0;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage() + " in method: update");
            throw e;
        }
    }
    
    // 🗑️ DELETE - Eliminar producto por ID
    @Override
    public boolean delete(long id) throws Exception {
        try {
            statment = myConnection.conectar().prepareStatement(queryDelete);
            statment.setLong(1, id);
            long resultado = statment.executeUpdate();
            return resultado >= 0;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage() + " in method: delete");
            throw e;
        }
    }
    
    // 🗺️ MAPEO BD → OBJETO (Template Method)
    @Override
    protected Productos mappingObject(ResultSet rs) throws Exception {
        Productos producto = new Productos();
        producto.setId(rs.getLong("id"));
        producto.setNombre(rs.getString("nombre"));
        producto.setPrecio(rs.getLong("precio"));
        producto.setStock(rs.getInt("stock"));
        return producto;
    }
    
    // ⚙️ CONFIGURACIÓN PARÁMETROS SQL (Template Method)
    @Override
    protected void setStatementParameters(PreparedStatement statement, Productos obj, boolean objNew) throws Exception {
        if (!objNew) {
            // UPDATE: incluir ID
            statement.setLong(1, obj.getId());
            statement.setString(2, obj.getNombre());
            statement.setLong(3, obj.getPrecio());
            statement.setInt(4, obj.getStock());
        } else {
            // CREATE: sin ID (auto-incremento)
            statement.setString(1, obj.getNombre());
            statement.setLong(2, obj.getPrecio());
            statement.setInt(3, obj.getStock());
        }
    }
    
    // 🔍 BÚSQUEDAS ESPECÍFICAS - Métodos adicionales
    public List<Productos> findByPrecioRange(long minPrecio, long maxPrecio) throws Exception {
        List<Productos> list = new ArrayList<>();
        try {
            String query = "SELECT * FROM productos WHERE precio BETWEEN ? AND ?";
            statment = myConnection.conectar().prepareStatement(query);
            statment.setLong(1, minPrecio);
            statment.setLong(2, maxPrecio);
            ResultSet rs = statment.executeQuery();
            while (rs.next()) {
                list.add(mappingObject(rs));
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage() + " in method: findByPrecioRange");
            throw e;
        }
        return list;
    }
}
```

---

## 🧩 **Elementos del Repository Pattern**

### **1. 📋 Repository Interface/Abstract Class**
```java
public abstract class Repository<T extends Entity> {
    // Define el contrato común para todas las operaciones de datos
    
    // ✅ CRUD básico - Mismo para todas las entidades
    public abstract boolean create(T obj) throws Exception;
    public abstract T read(long id) throws Exception;
    public abstract List<T> readAll() throws Exception;
    public abstract boolean update(T obj) throws Exception;
    public abstract boolean delete(long id) throws Exception;
}
```

### **2. 🛠️ Concrete Repository**
```java
public class ProductosRepository extends Repository<Productos> {
    // Implementa operaciones específicas para la entidad Productos
    
    // ✅ Implementa CRUD básico
    // ✅ Añade búsquedas específicas
    // ✅ Maneja mapeo BD ↔ Objeto
}
```

### **3. 🎯 Domain Entity**
```java
public class Productos extends Entity {
    // Representa el objeto de dominio
    
    private Long id;
    private String nombre;
    private Long precio;
    private Integer stock;
    
    // getters & setters...
}
```

### **4. 🔗 Client (Controller)**
```java
public class ProductosController extends Controller {
    
    // ✅ Cliente usa Repository sin conocer implementación
    private ProductosRepository repository = new ProductosRepository();
    
    public List<Productos> obtenerTodosLosProductos() throws Exception {
        // ✅ API limpia - no conoce SQL, conexiones, etc.
        return repository.readAll();
    }
}
```

---

## 🔄 **Flujo de Datos Completo**

### **Operación READ (Ejemplo)**

```mermaid
sequenceDiagram
    participant UI as ProductosDLG
    participant Controller as ProductosController  
    participant Repo as ProductosRepository
    participant Connection as MiConexion
    participant DB as Database

    Note over UI,DB: 📚 REPOSITORY PATTERN - Abstracción de datos
    
    UI->>Controller: obtenerTodosLosProductos()
    
    Note over Controller: 🎯 Lógica de negocio
    Controller->>Repo: repository.readAll()
    
    Note over Repo: 📚 Repository abstrae acceso a datos
    Repo->>Repo: prepareStatement(queryReadAll)
    Repo->>Connection: myConnection.conectar()
    Connection->>DB: Conexión (Strategy pattern)
    DB-->>Connection: Connection
    Connection-->>Repo: Connection
    
    Repo->>DB: statment.executeQuery()
    DB-->>Repo: ResultSet
    
    loop Para cada fila
        Repo->>Repo: mappingObject(rs)
        Note over Repo: 🗺️ BD → Objeto (Template Method)
        Repo->>Repo: new Productos()
        Repo->>Repo: setId(), setNombre(), setPrecio(), setStock()
    end
    
    Repo-->>Controller: List<Productos>
    Controller-->>UI: List<Productos>
    
    Note over UI: 🖼️ UI muestra datos sin conocer BD
```

### **Operación CREATE (Ejemplo)**

```mermaid
sequenceDiagram
    participant UI as ProductoModalDLG
    participant Controller as ProductosController
    participant Repo as ProductosRepository
    participant Connection as MiConexion
    participant DB as Database

    UI->>Controller: guardarProducto(producto)
    Controller->>Controller: validarDatos(producto)
    Controller->>Repo: repository.create(producto)
    
    Note over Repo: 📚 Repository maneja persistencia
    
    Repo->>Repo: prepareStatement(queryCreate)
    Note over Repo: queryCreate = "INSERT INTO productos VALUES(NULL,?,?,?)"
    
    Repo->>Connection: myConnection.conectar()
    Connection-->>Repo: Connection
    
    Repo->>Repo: setStatementParameters(stmt, producto, true)
    Note over Repo: 🔧 Template Method - Configuración específica
    Repo->>Repo: stmt.setString(1, producto.getNombre())
    Repo->>Repo: stmt.setLong(2, producto.getPrecio())
    Repo->>Repo: stmt.setInt(3, producto.getStock())
    
    Repo->>DB: stmt.executeUpdate()
    DB-->>Repo: rowsAffected
    
    Repo->>Repo: return rowsAffected >= 0
    Repo-->>Controller: boolean success
    Controller-->>UI: resultado
```

---

## 💡 **Ventajas del Repository Pattern**

### **✅ Abstracción de la Fuente de Datos**
```java
// ✅ Controller NO conoce si es SQLite, MariaDB, archivo, API...
public class ProductosController extends Controller {
    
    public List<Productos> buscarProductos() throws Exception {
        // ✅ Misma llamada funciona con cualquier implementación
        return repository.readAll();  
        // Puede ser: BD local, BD remota, archivo JSON, API REST...
    }
}
```

### **✅ Centralización de Queries**
```java
// ✅ Todas las queries SQL están en UN solo lugar
public class ProductosRepository extends Repository<Productos> {
    
    // ✅ Query complex centralizada
    public List<Productos> findProductosEnStock() throws Exception {
        String query = "SELECT * FROM productos WHERE stock > 0 ORDER BY nombre";
        // ... implementación ...
    }
    
    // ✅ Si cambia esquema BD, solo se modifica AQUÍ
    public List<Productos> findByCategoria(long categoriaId) throws Exception {
        String query = "SELECT p.* FROM productos p " +
                      "JOIN categorias c ON p.categoria_id = c.id " +
                      "WHERE c.id = ?";
        // ... implementación ...
    }
}
```

### **✅ Testabilidad Mejorada**
```java
// ✅ Fácil crear Mock Repository para testing
public class MockProductosRepository extends Repository<Productos> {
    
    private List<Productos> mockData = Arrays.asList(
        new Productos(1L, "Producto Test 1", 1000L, 10),
        new Productos(2L, "Producto Test 2", 2000L, 5)
    );
    
    @Override
    public List<Productos> readAll() throws Exception {
        return new ArrayList<>(mockData);  // ✅ Sin BD real
    }
    
    @Override
    public boolean create(Productos obj) throws Exception {
        mockData.add(obj);
        return true;  // ✅ Simula éxito siempre
    }
}

// ✅ Test unitario sin BD
@Test
public void testObtenerProductos() {
    ProductosController controller = new ProductosController();
    controller.setRepository(new MockProductosRepository());  // ✅ Mock injection
    
    List<Productos> productos = controller.obtenerTodosLosProductos();
    assertEquals(2, productos.size());  // ✅ Test predictible
}
```

### **✅ Mantenimiento Centralizado**
```java
// ✅ Cambios en lógica de acceso a datos están centralizados

// Antes: Lógica esparcida
public void crearProductoEnControlador() {
    Connection conn = DriverManager.getConnection("jdbc:sqlite...");  // ❌ Duplicado
    PreparedStatement stmt = conn.prepareStatement("INSERT...");      // ❌ Duplicado
    stmt.setString(1, producto.getNombre());                         // ❌ Duplicado
    // ... código repetido en cada Controller ...
}

// Después: Repository centralizado  
public void crearProductoConRepository() {
    repository.create(producto);  // ✅ Una línea, lógica centralizada
}
```

### **✅ Flexibilidad de Implementación**
```java
// ✅ Cambiar implementación sin afectar clientes
public interface IProductosRepository {
    List<Productos> readAll() throws Exception;
    boolean create(Productos obj) throws Exception;
}

// 📊 Implementación BD
public class DatabaseProductosRepository implements IProductosRepository {
    public List<Productos> readAll() throws Exception {
        // ... consulta BD ...
    }
}

// 📁 Implementación Archivo
public class FileProductosRepository implements IProductosRepository {
    public List<Productos> readAll() throws Exception {
        // ... leer de archivo JSON/XML ...
    }
}

// 🌐 Implementación API REST
public class RestProductosRepository implements IProductosRepository {
    public List<Productos> readAll() throws Exception {
        // ... llamada HTTP a API externa ...
    }
}
```

---

## 🔧 **Funcionalidades Específicas**

### **🎯 Queries Generadas Automáticamente**
```java
private void initQueries(String table, long parameters) {
    // ✅ CREATE: INSERT INTO productos VALUES(NULL,?,?,?)
    queryCreate = "INSERT INTO " + table + " VALUES(NULL";
    for (int i = 1; i <= parameters - 1; i++) {
        queryCreate += ",?";
    }
    queryCreate += ")";
    
    // ✅ READ: SELECT * FROM productos WHERE id IN (?)
    queryRead = "SELECT * FROM " + table + " WHERE id IN (?)";
    
    // ✅ READ ALL: SELECT * FROM productos
    queryReadAll = "SELECT * FROM " + table;
    
    // ✅ UPDATE: REPLACE INTO productos VALUES(?,?,?,?)
    queryUpdate = "REPLACE INTO " + table + " VALUES(";
    for (int i = 1; i <= parameters; i++) {
        queryUpdate += ",?";
    }
    queryUpdate += ")";
    queryUpdate = queryUpdate.replace("(,?", "(?");
    
    // ✅ DELETE: DELETE FROM productos WHERE id IN (?)
    queryDelete = "DELETE FROM " + table + " WHERE id IN (?)";
}
```

### **🔍 Búsquedas Específicas (Domain-Specific)**
```java
public class ProductosRepository extends Repository<Productos> {
    
    // ✅ BÚSQUEDA POR RANGO DE PRECIO
    public List<Productos> findByPrecioRange(long minPrecio, long maxPrecio) throws Exception {
        String query = "SELECT * FROM productos WHERE precio BETWEEN ? AND ?";
        // ... implementación ...
    }
    
    // ✅ BÚSQUEDA POR STOCK BAJO
    public List<Productos> findLowStock(int limite) throws Exception {
        String query = "SELECT * FROM productos WHERE stock <= ? ORDER BY stock ASC";
        // ... implementación ...
    }
    
    // ✅ BÚSQUEDA POR NOMBRE (LIKE)
    public List<Productos> findByNombreContains(String texto) throws Exception {
        String query = "SELECT * FROM productos WHERE nombre LIKE ? ORDER BY nombre";
        // ... implementación con '%' + texto + '%' ...
    }
    
    // ✅ TOP PRODUCTOS MÁS CAROS
    public List<Productos> findTopMasCaros(int limite) throws Exception {
        String query = "SELECT * FROM productos ORDER BY precio DESC LIMIT ?";
        // ... implementación ...
    }
}
```

### **📊 Agregaciones y Estadísticas**
```java
public class ProductosRepository extends Repository<Productos> {
    
    // ✅ CONTAR TOTAL DE PRODUCTOS
    public long countTotal() throws Exception {
        String query = "SELECT COUNT(*) as total FROM productos";
        // ... retorna número total ...
    }
    
    // ✅ VALOR TOTAL DEL INVENTARIO
    public long calcularValorInventario() throws Exception {
        String query = "SELECT SUM(precio * stock) as valor_total FROM productos";
        // ... retorna suma precio*stock ...
    }
    
    // ✅ PRECIO PROMEDIO
    public double calcularPrecioPromedio() throws Exception {
        String query = "SELECT AVG(precio) as promedio FROM productos";
        // ... retorna precio promedio ...
    }
    
    // ✅ PRODUCTO MÁS Y MENOS CARO
    public Productos findMasCaro() throws Exception {
        String query = "SELECT * FROM productos ORDER BY precio DESC LIMIT 1";
        // ... retorna producto con precio máximo ...
    }
}
```

---

## ⚠️ **Limitaciones de la Implementación Actual**

### **❌ No hay Interface Repository**
```java
// ❌ Repository es clase abstracta, no interface
public abstract class Repository<T extends Entity> {
    // ❌ Dificulta testing con mocks
    // ❌ Acopla implementación concreta
}

// ✅ MEJOR DISEÑO:
public interface IRepository<T extends Entity> {
    boolean create(T obj) throws Exception;
    T read(long id) throws Exception;
    List<T> readAll() throws Exception;
    boolean update(T obj) throws Exception;  
    boolean delete(long id) throws Exception;
}
```

### **❌ Manejo de Recursos Deficiente**
```java
// ❌ PreparedStatement y ResultSet no se cierran
public T read(long id) throws Exception {
    statment = myConnection.conectar().prepareStatement(queryRead);
    ResultSet rs = statment.executeQuery();
    // ... procesamiento ...
    // ❌ NUNCA se hace: rs.close(), statment.close()
}
```

### **❌ No Paginación**
```java
// ❌ readAll() puede retornar millones de registros
public List<T> readAll() throws Exception {
    // ❌ Sin LIMIT, OFFSET
    // ❌ Potencial OutOfMemoryError con tablas grandes
}
```

### **❌ No Transacciones**
```java
// ❌ Cada operación es independiente
public boolean createMultiple(List<T> objects) throws Exception {
    for (T obj : objects) {
        create(obj);  // ❌ Si falla una, las anteriores quedan persistidas
    }
    // ❌ No hay rollback automático
}
```

### **❌ Queries Rígidas**
```java
// ❌ Solo acepta queries básicas generadas
// No soporta:
// - JOINs complejos
// - Subconsultas  
// - CTEs (Common Table Expressions)
// - Funciones de ventana
// - Indexes hints
```

---

## 🚀 **Mejoras Sugeridas**

### **1. Repository Interface + Generic Implementation**
```java
public interface IRepository<T extends Entity> {
    // ✅ Contrato limpio
    boolean create(T obj) throws Exception;
    T read(long id) throws Exception;
    List<T> readAll() throws Exception;
    Page<T> readAll(Pageable pageable) throws Exception;  // ✅ Con paginación
    boolean update(T obj) throws Exception;
    boolean delete(long id) throws Exception;
    
    // ✅ Búsquedas flexibles
    List<T> findBy(Specification<T> spec) throws Exception;
    long count() throws Exception;
    boolean exists(long id) throws Exception;
}

public abstract class AbstractRepository<T extends Entity> implements IRepository<T> {
    // ✅ Implementación base común
    // ✅ Template methods
    // ✅ Try-with-resources  
    // ✅ Manejo de errores centralizado
}
```

### **2. Query Builder Integration**
```java
public class ProductosRepository extends AbstractRepository<Productos> {
    
    // ✅ Query builder fluente
    public List<Productos> findProductos() {
        return QueryBuilder.select()
            .from("productos")
            .where("stock").greaterThan(0)
            .and("precio").between(1000, 5000)
            .orderBy("nombre")
            .limit(20)
            .build()
            .execute(this::mappingObject);
    }
    
    // ✅ Criteria API
    public List<Productos> findByCriteria(ProductoCriteria criteria) {
        CriteriaBuilder cb = new CriteriaBuilder("productos");
        
        if (criteria.getNombre() != null) {
            cb.and("nombre").like("%" + criteria.getNombre() + "%");
        }
        if (criteria.getPrecioMin() != null) {
            cb.and("precio").greaterThanOrEqual(criteria.getPrecioMin());
        }
        if (criteria.getPrecioMax() != null) {
            cb.and("precio").lessThanOrEqual(criteria.getPrecioMax());
        }
        
        return cb.execute(this::mappingObject);
    }
}
```

### **3. Transaction Support**
```java
public interface ITransactionalRepository<T extends Entity> extends IRepository<T> {
    
    // ✅ Soporte para transacciones
    <R> R executeInTransaction(TransactionCallback<T, R> callback) throws Exception;
}

public class ProductosRepository extends AbstractRepository<Productos> 
    implements ITransactionalRepository<Productos> {
    
    // ✅ Operación transaccional
    public boolean createProductoConStock(Productos producto, List<MovimientoStock> movimientos) throws Exception {
        return executeInTransaction(tx -> {
            // 1. Crear producto
            boolean productoCreated = tx.create(producto);
            if (!productoCreated) return false;
            
            // 2. Crear movimientos de stock
            for (MovimientoStock mov : movimientos) {
                mov.setProductoId(producto.getId());
                boolean movCreated = stockRepository.create(mov);
                if (!movCreated) {
                    tx.rollback();  // ✅ Rollback automático
                    return false;
                }
            }
            
            tx.commit();  // ✅ Commit explícito
            return true;
        });
    }
}
```

### **4. Connection Pool + Resource Management**
```java
public abstract class AbstractRepository<T extends Entity> implements IRepository<T> {
    
    protected final ConnectionPool connectionPool;
    
    // ✅ Template method con manejo correcto de recursos
    protected <R> R executeQuery(String query, QueryParameterSetter setter, ResultMapper<R> mapper) throws Exception {
        try (Connection conn = connectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            setter.setParameters(stmt);  // ✅ Configurar parámetros
            
            try (ResultSet rs = stmt.executeQuery()) {
                return mapper.map(rs);   // ✅ Mapear resultado
            }
        } catch (SQLException e) {
            logger.error("Error executing query: " + query, e);
            throw new RepositoryException("Database error", e);
        }
    }
    
    // ✅ Implementación READ con recursos manejados
    @Override
    public T read(long id) throws Exception {
        return executeQuery(queryRead, 
            stmt -> stmt.setLong(1, id),
            rs -> {
                if (rs.next()) {
                    return mappingObject(rs);
                }
                return null;
            });
    }
}
```

### **5. Pagination Support**
```java
public class Page<T> {
    private final List<T> content;
    private final long totalElements;
    private final int pageNumber;
    private final int pageSize;
    
    // constructors, getters...
    
    public boolean hasNext() { return (pageNumber + 1) * pageSize < totalElements; }
    public boolean hasPrevious() { return pageNumber > 0; }
}

public class Pageable {
    private final int page;
    private final int size;
    private final String sortBy;
    private final String direction;
    
    // factory methods
    public static Pageable of(int page, int size) { ... }
    public static Pageable of(int page, int size, String sortBy) { ... }
}

// Uso:
Pageable pageable = Pageable.of(0, 20, "nombre");  // Página 0, 20 elementos, ordenar por nombre
Page<Productos> productos = repository.readAll(pageable);
```

---

## 📊 **Comparación con Otros Patterns**

| Aspecto | Repository | DAO | Active Record |
|---------|------------|-----|---------------|
| **Propósito** | Abstracción colección | Acceso a datos | ORM simplificado |
| **Complexity** | Media | Baja | Alta |
| **Testing** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐ |
| **Domain Focus** | ⭐⭐⭐⭐⭐ | ⭐⭐ | ⭐⭐⭐ |
| **En ED03** | ✅ Usado | ❌ No usado | ❌ No usado |

---

## 🎯 **Casos de Uso Específicos**

### **📊 Reportes y Estadísticas**
```java
public class ProductosRepository extends Repository<Productos> {
    
    // ✅ REPORTE INVENTARIO POR CATEGORÍA
    public List<ReporteInventario> generarReporteInventario() throws Exception {
        String query = """
            SELECT 
                c.nombre as categoria,
                COUNT(p.id) as total_productos,
                SUM(p.stock) as stock_total,
                SUM(p.precio * p.stock) as valor_total
            FROM productos p
            LEFT JOIN categorias c ON p.categoria_id = c.id  
            GROUP BY c.id, c.nombre
            ORDER BY valor_total DESC
        """;
        // ... implementación ...
    }
}
```

### **🔍 Búsquedas Complejas**
```java
public class ProductosRepository extends Repository<Productos> {
    
    // ✅ BÚSQUEDA AVANZADA CON FILTROS MÚLTIPLES
    public List<Productos> busquedaAvanzada(FiltroProductos filtro) throws Exception {
        StringBuilder query = new StringBuilder("SELECT * FROM productos WHERE 1=1");
        List<Object> parametros = new ArrayList<>();
        
        if (filtro.getNombre() != null) {
            query.append(" AND nombre LIKE ?");
            parametros.add("%" + filtro.getNombre() + "%");
        }
        
        if (filtro.getPrecioMin() != null) {
            query.append(" AND precio >= ?");
            parametros.add(filtro.getPrecioMin());
        }
        
        if (filtro.getPrecioMax() != null) {
            query.append(" AND precio <= ?");
            parametros.add(filtro.getPrecioMax());
        }
        
        if (filtro.getStockMinimo() != null) {
            query.append(" AND stock >= ?");
            parametros.add(filtro.getStockMinimo());
        }
        
        query.append(" ORDER BY " + filtro.getOrdenarPor() + " " + filtro.getDireccion());
        
        // ... ejecutar query con parámetros dinámicos ...
    }
}
```

### **📦 Operaciones en Lote**
```java
public class ProductosRepository extends Repository<Productos> {
    
    // ✅ INSERCIÓN EN LOTE (BATCH)
    public boolean createBatch(List<Productos> productos) throws Exception {
        String query = "INSERT INTO productos (nombre, precio, stock) VALUES (?, ?, ?)";
        
        try (Connection conn = myConnection.conectar();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            conn.setAutoCommit(false);  // ✅ Transacción manual
            
            for (Productos producto : productos) {
                stmt.setString(1, producto.getNombre());
                stmt.setLong(2, producto.getPrecio());
                stmt.setInt(3, producto.getStock());
                stmt.addBatch();  // ✅ Agregar al batch
            }
            
            int[] results = stmt.executeBatch();  // ✅ Ejecutar todo junto
            conn.commit();  // ✅ Confirmar transacción
            
            return Arrays.stream(results).allMatch(r -> r > 0);
        }
    }
}
```

---

## 📚 **Enlaces Relacionados**

- [📝 Template Method Pattern](../template-method/) - Repository usa Template Method para CRUD
- [🎯 Strategy Pattern](../strategy/) - Repository usa Strategy para BD
- [🔄 Singleton Pattern](../singleton/) - Repository usa Singleton para conexiones
- [🏭 Factory Method Pattern](../factory-method/) - Complementa Repository
- [🏛️ Arquitectura MVC](../../ARQUITECTURA.md) - Repository en capa Model

### **📖 Recursos Adicionales:**
- [Martin Fowler - Repository Pattern](https://martinfowler.com/eaaCatalog/repository.html)
- [Evans, Eric - Domain-Driven Design](https://www.amazon.com/Domain-Driven-Design-Tackling-Complexity-Software/dp/0321125215)

[← Volver a Patrones](../README.md)