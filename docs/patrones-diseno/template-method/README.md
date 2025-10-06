# 📝 Template Method Pattern - Estructura CRUD Común

[← Volver a Patrones](../README.md) | [🏛️ Ver Arquitectura](../../ARQUITECTURA.md)

## 📖 **Definición del Patrón**

El **Template Method Pattern** es un patrón de diseño comportamental que **define el esqueleto de un algoritmo** en una clase base, permitiendo que las **subclases sobrescriban pasos específicos** sin cambiar la estructura general del algoritmo.

### 🎯 **Propósito en el Proyecto**

En ED03, Template Method se utiliza para **definir la estructura común de operaciones CRUD** mientras permite que cada Repository específico (como `ProductosRepository`) implemente los detalles particulares de mapeo y configuración de parámetros.

---

## 💻 **Implementación en el Código**

### **📄 Archivo Principal**: [`Repository.java`](../../../src/main/java/org/upemor/ed03/model/repository/Repository.java)

#### **🎨 Clase Template (Abstracta)**
```java
public abstract class Repository <T extends Entity> {
    
    // 🔧 MÉTODOS ABSTRACTOS - Puntos de extensión para subclases
    protected abstract T mappingObject(ResultSet rs) throws Exception;
    protected abstract void setStatementParameters(PreparedStatement statement, T obj, boolean objNew) throws Exception;
    
    // 📝 MÉTODOS TEMPLATE - Algoritmo común definido aquí
    public boolean create(T obj) throws Exception {
        try {
            statment = myConnection.conectar().prepareStatement(queryCreate);
            setStatementParameters(statment, obj, true);  // 👈 Llama método abstracto
            long resultado = statment.executeUpdate();
            return resultado >= 0;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage() + " in method: create");
            throw e;
        }
    }
    
    public T read(long id) throws Exception {
        try {
            statment = myConnection.conectar().prepareStatement(queryRead);
            statment.setLong(1, id);
            ResultSet rs = statment.executeQuery();
            T obj = null;
            while (rs.next()) {
                obj = mappingObject(rs);  // 👈 Llama método abstracto
            }
            return obj;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage() + " in method: read");
            throw e;
        }
    }
    
    // Otros métodos template: readAll(), update(), delete()...
}
```

#### **🛠️ Implementación Concreta**: [`ProductosRepository.java`](../../../src/main/java/org/upemor/ed03/model/repository/ProductosRepository.java)

```java
public class ProductosRepository extends Repository<Productos> {
    
    // 🎯 IMPLEMENTACIÓN 1: Mapeo ResultSet → Objeto
    @Override
    protected Productos mappingObject(ResultSet rs) throws Exception {
        Productos producto = new Productos();
        producto.setId(rs.getLong("id"));           // 📄 Campo específico de productos
        producto.setNombre(rs.getString("nombre")); // 📄 Campo específico de productos
        producto.setPrecio(rs.getLong("precio"));   // 📄 Campo específico de productos
        producto.setStock(rs.getInt("stock"));      // 📄 Campo específico de productos
        return producto;
    }
    
    // 🎯 IMPLEMENTACIÓN 2: Configuración de Parámetros SQL
    @Override
    protected void setStatementParameters(PreparedStatement statement, Productos obj, boolean objNew) throws Exception {
        if (!objNew) {
            // 📝 UPDATE: incluir ID
            statement.setLong(1, obj.getId());
            statement.setString(2, obj.getNombre());
            statement.setLong(3, obj.getPrecio());
            statement.setInt(4, obj.getStock());
        } else {
            // 📝 CREATE: sin ID (auto-incremento)
            statement.setString(1, obj.getNombre());
            statement.setLong(2, obj.getPrecio());
            statement.setInt(3, obj.getStock());
        }
    }
}
```

---

## 🧩 **Elementos del Patrón Template Method**

### **1. 📝 Clase Abstracta Template**
```java
public abstract class Repository <T extends Entity> {
    // Define la estructura común para todas las operaciones CRUD
}
```
- **Contiene** el algoritmo general (métodos template)
- **Define** puntos de extensión (métodos abstractos)
- **Reutiliza** código común entre todas las subclases

### **2. 🔧 Métodos Abstractos (Puntos de Extensión)**
```java
// 🎯 PUNTO DE EXTENSIÓN 1: ¿Cómo mapear BD → Objeto?
protected abstract T mappingObject(ResultSet rs) throws Exception;

// 🎯 PUNTO DE EXTENSIÓN 2: ¿Cómo configurar parámetros SQL?
protected abstract void setStatementParameters(PreparedStatement statement, T obj, boolean objNew) throws Exception;
```

### **3. 📚 Métodos Template (Algoritmo Común)**
```java
// 📝 TEMPLATE METHOD 1: Estructura común para CREATE
public boolean create(T obj) throws Exception {
    // 1. Conectar a BD (común)
    // 2. Preparar statement (común)  
    // 3. Configurar parámetros (específico) ← setStatementParameters()
    // 4. Ejecutar query (común)
    // 5. Manejar resultado (común)
}

// 📝 TEMPLATE METHOD 2: Estructura común para READ
public T read(long id) throws Exception {
    // 1. Conectar a BD (común)
    // 2. Preparar statement (común)
    // 3. Configurar ID (común)
    // 4. Ejecutar query (común)
    // 5. Mapear resultado (específico) ← mappingObject()
    // 6. Retornar objeto (común)
}
```

### **4. 🛠️ Subclases Concretas**
```java
public class ProductosRepository extends Repository<Productos> {
    // Implementa los métodos abstractos con lógica específica de Productos
}
```

---

## 🔄 **Flujo de Ejecución Detallado**

### **Operación CREATE (Ejemplo)**

```mermaid
sequenceDiagram
    participant Controller as ProductosController
    participant Template as Repository<T>
    participant Concrete as ProductosRepository
    participant DB as Database

    Note over Controller,DB: 📝 TEMPLATE METHOD PATTERN en acción
    
    Controller->>Template: repository.create(producto)
    
    Note over Template: 🎯 MÉTODO TEMPLATE - Algoritmo común
    
    Template->>Template: 1. myConnection.conectar()
    Template->>Template: 2. prepareStatement(queryCreate)
    
    Template->>Concrete: 3. setStatementParameters(stmt, obj, true)
    Note over Concrete: 🔧 MÉTODO ABSTRACTO - Lógica específica
    Concrete->>Concrete: stmt.setString(1, nombre)
    Concrete->>Concrete: stmt.setLong(2, precio)  
    Concrete->>Concrete: stmt.setInt(3, stock)
    Concrete-->>Template: parámetros configurados
    
    Template->>DB: 4. stmt.executeUpdate()
    DB-->>Template: resultado
    
    Template->>Template: 5. return resultado >= 0
    Template-->>Controller: boolean success
```

### **Operación READ (Ejemplo)**

```mermaid
sequenceDiagram
    participant Controller as ProductosController
    participant Template as Repository<T>
    participant Concrete as ProductosRepository
    participant DB as Database

    Controller->>Template: repository.read(id)
    
    Note over Template: 🎯 MÉTODO TEMPLATE - Algoritmo común
    
    Template->>Template: 1. myConnection.conectar()
    Template->>Template: 2. prepareStatement(queryRead)
    Template->>Template: 3. setLong(1, id)
    Template->>DB: 4. executeQuery()
    DB-->>Template: ResultSet
    
    Template->>Concrete: 5. mappingObject(rs)
    Note over Concrete: 🔧 MÉTODO ABSTRACTO - Mapeo específico
    Concrete->>Concrete: producto.setId(rs.getLong("id"))
    Concrete->>Concrete: producto.setNombre(rs.getString("nombre"))
    Concrete->>Concrete: producto.setPrecio(rs.getLong("precio"))
    Concrete->>Concrete: producto.setStock(rs.getInt("stock"))
    Concrete-->>Template: Productos objeto
    
    Template-->>Controller: Productos
```

---

## 💡 **Ventajas de la Implementación**

### **✅ Reutilización de Código**
```java
// ✅ Algoritmo CRUD común para TODAS las entidades
public boolean create(T obj) throws Exception { 
    // Mismo código para Productos, Categorias, Usuarios, etc.
    statment = myConnection.conectar().prepareStatement(queryCreate);
    setStatementParameters(statment, obj, true);  // Solo esto cambia
    long resultado = statment.executeUpdate();
    return resultado >= 0;
}
```

### **✅ Consistencia de Estructura**
```java
// ✅ Todos los Repository siguen la misma estructura
// - Mismo manejo de errores
// - Misma lógica de conexión  
// - Mismo flujo de operaciones
// - Solo cambian los detalles específicos
```

### **✅ Facilidad de Extensión**
```java
// ✅ Agregar nueva entidad es muy sencillo
public class CategoriasRepository extends Repository<Categorias> {
    
    @Override
    protected Categorias mappingObject(ResultSet rs) throws Exception {
        // Solo implementar mapeo específico de Categorias
    }
    
    @Override  
    protected void setStatementParameters(PreparedStatement statement, Categorias obj, boolean objNew) throws Exception {
        // Solo configurar parámetros específicos de Categorias
    }
    
    // ✅ Automáticamente hereda: create(), read(), update(), delete(), readAll()
}
```

### **✅ Mantenimiento Centralizado**
```java
// ✅ Cambios en lógica común se aplican a TODOS los repositories
// Ejemplo: Mejorar manejo de errores solo en Repository<T>
public boolean create(T obj) throws Exception {
    try (PreparedStatement stmt = myConnection.conectar().prepareStatement(queryCreate)) {
        // ✅ Esta mejora aplica automáticamente a:
        // - ProductosRepository
        // - CategoriasRepository  
        // - Cualquier Repository futuro
    }
}
```

---

## 🎯 **Puntos de Extensión Específicos**

### **1. 🗺️ Mapeo ResultSet → Objeto**

| Entidad | Campos Específicos | Implementación |
|---------|-------------------|----------------|
| **Productos** | id, nombre, precio, stock | `producto.setNombre(rs.getString("nombre"))` |
| **Categorias** | id, nombre, descripcion | `categoria.setDescripcion(rs.getString("descripcion"))` |
| **Usuarios** | id, nombre, email, password | `usuario.setEmail(rs.getString("email"))` |

### **2. ⚙️ Configuración de Parámetros SQL**

#### **Para CREATE (objNew = true):**
```java
// ProductosRepository
statement.setString(1, obj.getNombre());    // Campo 1
statement.setLong(2, obj.getPrecio());      // Campo 2  
statement.setInt(3, obj.getStock());        // Campo 3

// CategoriasRepository  
statement.setString(1, obj.getNombre());       // Campo 1
statement.setString(2, obj.getDescripcion()); // Campo 2
```

#### **Para UPDATE (objNew = false):**
```java
// ProductosRepository
statement.setLong(1, obj.getId());          // ID primero para UPDATE
statement.setString(2, obj.getNombre());    
statement.setLong(3, obj.getPrecio());      
statement.setInt(4, obj.getStock());        

// CategoriasRepository
statement.setLong(1, obj.getId());             // ID primero para UPDATE
statement.setString(2, obj.getNombre());       
statement.setString(3, obj.getDescripcion()); 
```

---

## 🔧 **Queries Generadas Automáticamente**

### **Generación en Constructor:**
```java
private void initQueries(String table, long parameters) {
    // 📝 CREATE: INSERT INTO productos VALUES(NULL,?,?,?)
    queryCreate = "INSERT INTO " + table + " VALUES(NULL";
    for (int i = 1; i <= parameters - 1; i++) queryCreate += ",?";
    queryCreate += ")";
    
    // 📝 READ: SELECT * FROM productos WHERE id IN (?)
    queryRead = "SELECT * FROM " + table + " WHERE id IN (?)";
    
    // 📝 UPDATE: REPLACE INTO productos VALUES(?,?,?,?)  
    queryUpdate = "REPLACE INTO " + table + " VALUES(";
    for (int i = 1; i <= parameters; i++) queryUpdate += ",?";
    queryUpdate += ")";
    queryUpdate = queryUpdate.replace("(,?", "(?");
    
    // 📝 DELETE: DELETE FROM productos WHERE id IN (?)
    queryDelete = "DELETE FROM " + table + " WHERE id IN (?)";
}
```

### **Resultado para ProductosRepository:**
```sql
-- Para tabla "productos" con 4 parámetros (id, nombre, precio, stock)
queryCreate = "INSERT INTO productos VALUES(NULL,?,?,?)"     -- Sin ID
queryRead   = "SELECT * FROM productos WHERE id IN (?)"     -- Por ID
queryUpdate = "REPLACE INTO productos VALUES(?,?,?,?)"      -- Con ID  
queryDelete = "DELETE FROM productos WHERE id IN (?)"       -- Por ID
```

---

## ⚠️ **Limitaciones de la Implementación Actual**

### **❌ Queries Rígidas**
```java
// ❌ Solo permite queries básicas generadas automáticamente
// No soporta JOINs, subconsultas, o queries complejas
queryRead = "SELECT * FROM " + table + " WHERE id IN (?)";  // Muy básico
```

### **❌ Manejo de Recursos**
```java
// ❌ PreparedStatement y ResultSet no se cierran
public T read(long id) throws Exception {
    statment = myConnection.conectar().prepareStatement(queryRead);
    ResultSet rs = statment.executeQuery();
    // ... procesamiento ...
    // ❌ NUNCA se hace: rs.close(), statement.close()
}
```

### **❌ No Transacciones**
```java
// ❌ No hay soporte para transacciones
// Cada operación es independiente
```

---

## 🚀 **Mejoras Sugeridas**

### **1. Template Method con Hooks**
```java
public abstract class Repository<T extends Entity> {
    
    // ✅ Hooks opcionales para flexibilidad
    protected void beforeCreate(T obj) throws Exception { /* Hook vacío */ }
    protected void afterCreate(T obj) throws Exception { /* Hook vacío */ }
    
    public boolean create(T obj) throws Exception {
        try {
            beforeCreate(obj);  // ✅ Hook antes de crear
            
            statment = myConnection.conectar().prepareStatement(queryCreate);
            setStatementParameters(statment, obj, true);
            long resultado = statment.executeUpdate();
            
            afterCreate(obj);   // ✅ Hook después de crear
            
            return resultado >= 0;
        } catch (Exception e) {
            handleCreateError(obj, e);  // ✅ Hook para errores
            throw e;
        }
    }
    
    // ✅ Hook para manejo de errores (opcional)
    protected void handleCreateError(T obj, Exception e) throws Exception {
        // Implementación por defecto vacía
    }
}
```

### **2. Try-With-Resources Integration**
```java
public T read(long id) throws Exception {
    String query = queryRead;
    try (PreparedStatement stmt = myConnection.conectar().prepareStatement(query)) {
        stmt.setLong(1, id);
        try (ResultSet rs = stmt.executeQuery()) {
            T obj = null;
            while (rs.next()) {
                obj = mappingObject(rs);  // ✅ Template method call
            }
            return obj;
        }
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage() + " in method: read");
        throw e;
    }
}
```

### **3. Query Builder Pattern Integration**
```java
public abstract class Repository<T extends Entity> {
    
    // ✅ Template method con Query Builder
    public List<T> findBy(QueryBuilder builder) throws Exception {
        String query = builder.build();
        try (PreparedStatement stmt = myConnection.conectar().prepareStatement(query)) {
            builder.setParameters(stmt);  // ✅ Configuración externa
            try (ResultSet rs = stmt.executeQuery()) {
                List<T> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(mappingObject(rs));  // ✅ Template method
                }
                return results;
            }
        }
    }
}

// Uso:
QueryBuilder builder = QueryBuilder.select()
    .from("productos")  
    .where("precio").greaterThan(1000)
    .and("stock").greaterThan(0);
    
List<Productos> productos = repository.findBy(builder);
```

---

## 📊 **Comparación con Otros Patrones**

| Aspecto | Template Method | Strategy | Factory Method |
|---------|-----------------|----------|----------------|
| **Propósito** | Algoritmo común + puntos específicos | Algoritmos alternativos | Creación de objetos |
| **Estructura** | Herencia (is-a) | Composición (has-a) | Delegación |
| **Flexibilidad** | Compilación | Runtime | Runtime |
| **En ED03** | Repository CRUD | BD Selection | CREATE vs UPDATE |

---

## 📚 **Enlaces Relacionados**

- [🔄 Singleton Pattern](../singleton/) - Usado por Repository para MiConexion
- [🏭 Factory Method Pattern](../factory-method/) - Usado junto con Template Method
- [📚 Repository Pattern](../repository/) - Contexto general del Template Method
- [🗃️ Modelo de Datos](../../MODELO_DATOS.md) - Implementación completa

### **📖 Recursos Adicionales:**
- [Gang of Four - Template Method Pattern](https://en.wikipedia.org/wiki/Template_method_pattern)
- [Refactoring Guru - Template Method](https://refactoring.guru/design-patterns/template-method)

[← Volver a Patrones](../README.md)