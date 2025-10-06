# 🔧 API y Mejoras - Evolución del Proyecto

[← Volver al README principal](../README.md) | [🚀 Ver Instalación](INSTALACION.md)

## 📖 Referencia de API Interna

### 🏛️ **Controller API**

#### **Controller\<R, E\>** - API Base Genérica

**Archivo**: [`src/main/java/org/upemor/ed03/controller/Controller.java`](../src/main/java/org/upemor/ed03/controller/Controller.java)

```java
public abstract class Controller<R extends Repository<E>, E extends Entity> {
    
    // ✅ Operaciones CRUD
    public boolean save(E obj) throws Exception;           // Crear o actualizar
    public List<E> getAll() throws Exception;              // Obtener todos
    public E getById(long id) throws Exception;            // Obtener por ID
    public E getByName(String name) throws Exception;      // Obtener por nombre
    public boolean delete(long id) throws Exception;       // Eliminar
    
    // 🔧 Métodos de extensión
    protected abstract boolean validate(E obj) throws Exception;  // Validaciones específicas
    public R getRepository();                              // Acceso al repositorio
}
```

#### **ProductosController** - API Específica de Productos

**Archivo**: [`src/main/java/org/upemor/ed03/controller/ProductosController.java`](../src/main/java/org/upemor/ed03/controller/ProductosController.java)

```java
public class ProductosController extends Controller<ProductosRepository, Productos> {
    
    // 🔍 Búsquedas especializadas
    public Productos getByPrecio(long precio) throws Exception;           // Buscar por precio exacto
    public Productos getByStock(int stock) throws Exception;              // Buscar por stock exacto
    public List<Productos> searchByName(String nombre) throws Exception;  // Búsqueda parcial por nombre
    
    // ✅ Validaciones implementadas
    // - Producto no nulo
    // - Nombre no vacío
    // - Precio >= 0
    // - Stock >= 0
}
```

### 🗃️ **Repository API**

#### **Repository\<T\>** - API Base de Persistencia

**Archivo**: [`src/main/java/org/upemor/ed03/model/repository/Repository.java`](../src/main/java/org/upemor/ed03/model/repository/Repository.java)

```java
public abstract class Repository<T extends Entity> {
    
    // 💾 Operaciones CRUD base
    public boolean create(T obj) throws Exception;         // INSERT
    public T read(long id) throws Exception;               // SELECT por ID
    public T readByName(String nombre) throws Exception;   // SELECT por nombre
    public List<T> readAll() throws Exception;             // SELECT todos
    public boolean update(T obj) throws Exception;         // UPDATE/REPLACE
    public boolean delete(long id) throws Exception;       // DELETE
    
    // 🔧 Métodos de extensión
    protected abstract T mappingObject(ResultSet rs) throws Exception;
    protected abstract void setStatementParameters(PreparedStatement statement, T obj, boolean objNew) throws Exception;
}
```

#### **ProductosRepository** - API Específica de Productos

**Archivo**: [`src/main/java/org/upemor/ed03/model/repository/ProductosRepository.java`](../src/main/java/org/upemor/ed03/model/repository/ProductosRepository.java)

```java
public class ProductosRepository extends Repository<Productos> {
    
    // 🔍 Búsquedas adicionales
    public Productos readByPrecio(long precio) throws Exception;           // WHERE precio = ?
    public Productos readByStock(int stock) throws Exception;              // WHERE stock = ?
    public List<Productos> searchByName(String nombre) throws Exception;   // WHERE nombre LIKE %?%
}
```

### 🔌 **Conexión API**

#### **MiConexion** - API de Base de Datos

**Archivo**: [`src/main/java/org/upemor/ed03/model/repository/MiConexion.java`](../src/main/java/org/upemor/ed03/model/repository/MiConexion.java)

```java
public class MiConexion {
    
    // 🔄 Singleton
    public static MiConexion getInstancia() throws Exception;    // Obtener instancia única
    
    // 🔌 Gestión de conexiones
    public Connection conectar() throws Exception;               // Abrir conexión
    public boolean desconectar() throws Exception;              // Cerrar conexión
    
    // ⚙️ Configuraciones soportadas
    public static int SQLITE = 1;     // SQLite (predeterminado)
    public static int MARIADB = 2;    // MariaDB (alternativo)
}
```

---

## 🚀 Mejoras Sugeridas

### 1. **🔒 Gestión de Recursos Mejorada**

#### **Problema Actual**:
```java
// ❌ PreparedStatement no se cierra automáticamente
statment = myConnection.conectar().prepareStatement(query);
ResultSet rs = statment.executeQuery();
```

#### **Solución Recomendada**:
```java
// ✅ Try-with-resources para cierre automático
try (PreparedStatement statement = myConnection.conectar().prepareStatement(query);
     ResultSet rs = statement.executeQuery()) {
    
    // Procesamiento de resultados
    while(rs.next()) {
        // ...
    }
} // Se cierran automáticamente
```

#### **Implementación**:

**Modificar método base en Repository.java**:
```java
public T read(long id) throws Exception {
    String query = queryRead;
    try (PreparedStatement statement = myConnection.conectar().prepareStatement(query)) {
        statement.setLong(1, id);
        try (ResultSet rs = statement.executeQuery()) {
            T obj = null;
            while (rs.next()) {
                obj = mappingObject(rs);
            }
            return obj;
        }
    } catch (Exception e) {
        logger.error("Error reading entity with id {}: {}", id, e.getMessage());
        throw e;
    }
}
```

### 2. **📊 Sistema de Logging Profesional**

#### **Problema Actual**:
```java
// ❌ Logging primitivo con System.out
System.out.println("Error: " + e.getMessage());
```

#### **Solución Recomendada**:

**Agregar dependencia al `pom.xml`**:
```xml
<dependency>
    <groupId>org.slf4j</groupId>
    <artifactId>slf4j-api</artifactId>
    <version>2.0.9</version>
</dependency>
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId>
    <version>1.4.14</version>
</dependency>
```

**Implementar en clases**:
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProductosController extends Controller<ProductosRepository, Productos> {
    private static final Logger logger = LoggerFactory.getLogger(ProductosController.class);
    
    @Override
    protected boolean validate(Productos obj) throws Exception {
        logger.debug("Validating product: {}", obj.getNombre());
        
        if (obj == null) {
            logger.warn("Attempt to validate null product");
            throw new Exception("El producto no puede ser nulo");
        }
        
        logger.info("Product validation successful for: {}", obj.getNombre());
        return true;
    }
}
```

### 3. **🔄 Pool de Conexiones**

#### **Problema Actual**:
- Una sola conexión para toda la aplicación
- Posibles bloqueos en operaciones concurrentes

#### **Solución Recomendada**:

**Agregar HikariCP**:
```xml
<dependency>
    <groupId>com.zaxxer</groupId>
    <artifactId>HikariCP</artifactId>
    <version>5.1.0</version>
</dependency>
```

**Nueva clase ConnectionPool**:
```java
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class ConnectionPool {
    private static HikariDataSource dataSource;
    
    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:upework.db");
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        
        dataSource = new HikariDataSource(config);
    }
    
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
```

### 4. **🧪 Tests Unitarios**

#### **Estructura de Tests Sugerida**:

**Agregar dependencias de testing**:
```xml
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.10.1</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>5.8.0</version>
    <scope>test</scope>
</dependency>
```

**Ejemplo de test para ProductosController**:
```java
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductosControllerTest {
    
    @Mock
    private ProductosRepository mockRepository;
    
    private ProductosController controller;
    
    @BeforeEach
    void setUp() {
        controller = new ProductosController();
        // Inyectar mock del repository
        ReflectionTestUtils.setField(controller, "repository", mockRepository);
    }
    
    @Test
    void testValidateProductValid() throws Exception {
        // Given
        Productos producto = new Productos();
        producto.setNombre("Test Product");
        producto.setPrecio(1000L);
        producto.setStock(5);
        
        // When & Then
        assertTrue(controller.validate(producto));
    }
    
    @Test
    void testValidateProductNullName() {
        // Given
        Productos producto = new Productos();
        producto.setNombre(null);
        
        // When & Then
        Exception exception = assertThrows(Exception.class, () -> {
            controller.validate(producto);
        });
        assertEquals("El nombre del producto no puede estar vacío", exception.getMessage());
    }
}
```

### 5. **📱 API REST para Arquitectura Desacoplada**

#### **Migración a Spring Boot**:

**Nueva estructura sugerida**:
```
📁 spring-boot-migration/
├── 📄 pom.xml (Spring Boot)
├── 📁 src/main/java/
│   └── 📁 org/upemor/ed03/
│       ├── 📄 ED03Application.java
│       ├── 📁 controller/
│       │   └── 📄 ProductosRestController.java
│       ├── 📁 service/
│       │   └── 📄 ProductosService.java
│       ├── 📁 repository/
│       │   └── 📄 ProductosJpaRepository.java
│       └── 📁 model/
│           └── 📄 Productos.java (@Entity)
```

**ProductosRestController ejemplo**:
```java
@RestController
@RequestMapping("/api/productos")
public class ProductosRestController {
    
    @Autowired
    private ProductosService productosService;
    
    @GetMapping
    public ResponseEntity<List<Productos>> getAllProductos() {
        return ResponseEntity.ok(productosService.findAll());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Productos> getProducto(@PathVariable Long id) {
        return productosService.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<Productos> createProducto(@Valid @RequestBody Productos producto) {
        Productos saved = productosService.save(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Productos> updateProducto(@PathVariable Long id, @Valid @RequestBody Productos producto) {
        return productosService.update(id, producto)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProducto(@PathVariable Long id) {
        if (productosService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
```

---

## 🔐 Mejoras de Seguridad

### 1. **🛡️ Validación de Entrada Robusta**

```java
@Component
public class ProductoValidator {
    
    public void validate(Productos producto) throws ValidationException {
        List<String> errors = new ArrayList<>();
        
        // Validación de nombre
        if (producto.getNombre() == null || producto.getNombre().trim().isEmpty()) {
            errors.add("El nombre es obligatorio");
        } else if (producto.getNombre().length() > 100) {
            errors.add("El nombre no puede exceder 100 caracteres");
        } else if (!producto.getNombre().matches("^[a-zA-ZÀ-ÿ\\s\\d]+$")) {
            errors.add("El nombre contiene caracteres no válidos");
        }
        
        // Validación de precio
        if (producto.getPrecio() < 0) {
            errors.add("El precio no puede ser negativo");
        } else if (producto.getPrecio() > 999999999L) {
            errors.add("El precio excede el límite máximo");
        }
        
        // Validación de stock
        if (producto.getStock() < 0) {
            errors.add("El stock no puede ser negativo");
        } else if (producto.getStock() > 999999) {
            errors.add("El stock excede el límite máximo");
        }
        
        if (!errors.isEmpty()) {
            throw new ValidationException(String.join(", ", errors));
        }
    }
}
```

### 2. **🔍 Sanitización SQL**

```java
public class SecureRepository<T extends Entity> extends Repository<T> {
    
    @Override
    public List<T> searchByName(String nombre) throws Exception {
        // Sanitizar entrada
        String sanitizedName = sanitizeInput(nombre);
        
        String query = "SELECT * FROM " + tableName + " WHERE nombre LIKE ? ESCAPE '\\'";
        try (PreparedStatement statement = myConnection.conectar().prepareStatement(query)) {
            // Escapar caracteres especiales de LIKE
            String escapedName = "%" + escapeLike(sanitizedName) + "%";
            statement.setString(1, escapedName);
            
            try (ResultSet rs = statement.executeQuery()) {
                List<T> resultados = new ArrayList<>();
                while(rs.next()) {
                    resultados.add(mappingObject(rs));
                }
                return resultados;
            }
        }
    }
    
    private String sanitizeInput(String input) {
        if (input == null) return "";
        return input.trim().replaceAll("[<>\"'&]", "");
    }
    
    private String escapeLike(String input) {
        return input.replace("\\", "\\\\")
                   .replace("%", "\\%")
                   .replace("_", "\\_");
    }
}
```

---

## 🎯 Optimizaciones de Rendimiento

### 1. **💾 Cache de Entidades**

```java
@Component
public class ProductosCacheService {
    private final Map<Long, Productos> cache = new ConcurrentHashMap<>();
    private final ProductosRepository repository;
    
    public Optional<Productos> findById(Long id) {
        // Buscar en cache primero
        Productos cached = cache.get(id);
        if (cached != null) {
            return Optional.of(cached);
        }
        
        // Buscar en base de datos
        try {
            Productos producto = repository.read(id);
            if (producto != null) {
                cache.put(id, producto);
            }
            return Optional.ofNullable(producto);
        } catch (Exception e) {
            logger.error("Error retrieving product {}: {}", id, e.getMessage());
            return Optional.empty();
        }
    }
    
    public void invalidate(Long id) {
        cache.remove(id);
    }
    
    public void clear() {
        cache.clear();
    }
}
```

### 2. **📊 Paginación**

```java
public class PaginatedProductsRepository extends ProductosRepository {
    
    public PaginatedResult<Productos> findAll(int page, int size) throws Exception {
        int offset = page * size;
        
        // Query para contar total
        String countQuery = "SELECT COUNT(*) FROM productos";
        int total;
        try (PreparedStatement countStmt = myConnection.conectar().prepareStatement(countQuery);
             ResultSet countRs = countStmt.executeQuery()) {
            total = countRs.getInt(1);
        }
        
        // Query paginada
        String query = "SELECT * FROM productos LIMIT ? OFFSET ?";
        List<Productos> productos = new ArrayList<>();
        
        try (PreparedStatement stmt = myConnection.conectar().prepareStatement(query)) {
            stmt.setInt(1, size);
            stmt.setInt(2, offset);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    productos.add(mappingObject(rs));
                }
            }
        }
        
        return new PaginatedResult<>(productos, page, size, total);
    }
}

public class PaginatedResult<T> {
    private final List<T> content;
    private final int page;
    private final int size;
    private final int totalElements;
    private final int totalPages;
    
    public PaginatedResult(List<T> content, int page, int size, int totalElements) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = (int) Math.ceil((double) totalElements / size);
    }
    
    // Getters...
}
```

---

## 🌐 Arquitectura Futura Sugerida

### **Microservicios con Spring Cloud**

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Gateway       │    │   Products      │    │   Inventory     │
│   (Spring       │────│   Service       │────│   Service       │
│   Cloud)        │    │   (CRUD)        │    │   (Stock)       │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         │                       │                       │
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Frontend      │    │   Config        │    │   Discovery     │
│   (React/Vue)   │    │   Server        │    │   (Eureka)      │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### **Frontend Moderno**

```javascript
// React component example
import React, { useState, useEffect } from 'react';
import axios from 'axios';

function ProductList() {
    const [productos, setProductos] = useState([]);
    const [loading, setLoading] = useState(true);
    
    useEffect(() => {
        fetchProductos();
    }, []);
    
    const fetchProductos = async () => {
        try {
            const response = await axios.get('/api/productos');
            setProductos(response.data);
        } catch (error) {
            console.error('Error fetching products:', error);
        } finally {
            setLoading(false);
        }
    };
    
    if (loading) return <div>Loading...</div>;
    
    return (
        <div className="product-list">
            <h2>Productos</h2>
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Nombre</th>
                        <th>Precio</th>
                        <th>Stock</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    {productos.map(producto => (
                        <tr key={producto.id}>
                            <td>{producto.id}</td>
                            <td>{producto.nombre}</td>
                            <td>${(producto.precio / 100).toFixed(2)}</td>
                            <td>{producto.stock}</td>
                            <td>
                                <button onClick={() => editProduct(producto.id)}>
                                    Editar
                                </button>
                                <button onClick={() => deleteProduct(producto.id)}>
                                    Eliminar
                                </button>
                            </td>
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}
```

---

## 📊 Métricas y Monitoreo

### **Integración con Micrometer**

```java
@Component
public class ProductMetrics {
    private final Counter productCreated;
    private final Counter productDeleted;
    private final Timer searchTimer;
    
    public ProductMetrics(MeterRegistry meterRegistry) {
        this.productCreated = Counter.builder("products.created")
            .description("Number of products created")
            .register(meterRegistry);
            
        this.productDeleted = Counter.builder("products.deleted")
            .description("Number of products deleted")
            .register(meterRegistry);
            
        this.searchTimer = Timer.builder("products.search.time")
            .description("Time taken to search products")
            .register(meterRegistry);
    }
    
    public void incrementCreated() {
        productCreated.increment();
    }
    
    public void incrementDeleted() {
        productDeleted.increment();
    }
    
    public Timer.Sample startSearchTimer() {
        return Timer.start();
    }
    
    public void recordSearchTime(Timer.Sample sample) {
        sample.stop(searchTimer);
    }
}
```

---

## 📚 Recursos Adicionales

### 📖 **Documentación Técnica**
- [Spring Boot Reference](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [JPA/Hibernate Guide](https://hibernate.org/orm/documentation/)
- [React Documentation](https://reactjs.org/docs/)

### 🛠️ **Herramientas de Desarrollo**
- **SonarQube**: Análisis de calidad de código
- **Docker**: Containerización de servicios
- **Kubernetes**: Orquestación de contenedores
- **Prometheus + Grafana**: Monitoreo y métricas

### 🔧 **Mejores Prácticas**
- **Clean Code** por Robert C. Martin
- **Domain-Driven Design** por Eric Evans
- **Microservices Patterns** por Chris Richardson

---

## 🎯 Roadmap de Evolución

### **Fase 1: Mejoras Inmediatas** (1-2 semanas)
- ✅ Implementar try-with-resources
- ✅ Agregar logging con SLF4J
- ✅ Crear tests unitarios básicos
- ✅ Mejorar validaciones

### **Fase 2: Modernización** (1 mes)
- 🔄 Migrar a Spring Boot
- 🔄 Implementar API REST
- 🔄 Agregar pool de conexiones
- 🔄 Implementar cache

### **Fase 3: Arquitectura Distribuida** (2-3 meses)
- 🏗️ Microservicios con Spring Cloud
- 🌐 Frontend React/Vue.js
- 📊 Monitoreo con Prometheus
- 🐳 Containerización con Docker

### **Fase 4: Producción** (6 meses)
- ☁️ Deploy en cloud (AWS/Azure/GCP)
- 🔐 Seguridad avanzada (OAuth2/JWT)
- 📈 Analytics y reporting
- 🚀 CI/CD automatizado

---

## 📚 Enlaces Relacionados

- [🏛️ Arquitectura](ARQUITECTURA.md) - Estructura actual del proyecto
- [⚙️ Controladores](CONTROLADORES.md) - Lógica de negocio implementada
- [🗃️ Modelo de Datos](MODELO_DATOS.md) - Entidades y persistencia
- [🚀 Instalación](INSTALACION.md) - Configuración del entorno

[← Volver al README principal](../README.md)