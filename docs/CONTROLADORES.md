# ⚙️ Controladores - Lógica de Negocio

[← Volver al README principal](../README.md) | [🗃️ Ver Modelo de Datos](MODELO_DATOS.md)

## 🎯 Arquitectura de Controladores

Los controladores forman la **capa de lógica de negocio** en la arquitectura MVC, actuando como intermediarios entre las vistas y los repositorios de datos.

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│      View       │───►│   Controller    │───►│   Repository    │
│   (Usuario)     │◄───│ (Validaciones)  │◄───│    (Datos)      │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

---

## 🏗️ Controlador Base Genérico

### **📄 Controller\<R, E\>** (Clase Abstracta)

**Archivo**: [`src/main/java/org/upemor/ed03/controller/Controller.java`](../src/main/java/org/upemor/ed03/controller/Controller.java)

#### 🎨 **Diseño Genérico**:
```java
public abstract class Controller<R extends Repository<E>, E extends Entity> {
    @Getter
    protected R repository;
    
    protected abstract boolean validate(E obj) throws Exception;
}
```

#### 📋 **Parámetros de Tipo**:
- **`R extends Repository<E>`**: Tipo de repositorio que maneja la entidad
- **`E extends Entity`**: Tipo de entidad que gestiona el controlador

#### 🔧 **Métodos Implementados**:

| Método | Propósito | Lógica de Negocio |
|--------|-----------|-------------------|
| `save(E obj)` | Crear o actualizar entidad | Valida → Determina operación → Ejecuta |
| `getAll()` | Obtener todas las entidades | Manejo de excepciones centralizado |
| `getById(long id)` | Obtener entidad por ID | Validación de existencia |
| `getByName(String name)` | Obtener entidad por nombre | Búsqueda exacta por nombre |
| `delete(long id)` | Eliminar entidad | Verificación de existencia antes de eliminar |

#### 💾 **Método `save()` - Lógica de Persistencia**:

```java
public boolean save(E obj) throws Exception {
    try {
        if(validate(obj)) {
            if(obj.getId() == 0) {
                return repository.create(obj);  // INSERT - Nueva entidad
            }
            return repository.update(obj);      // UPDATE - Entidad existente
        }
        return false;
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage()
        + " in class " + this.getClass().getName()
        + " in method: guardar");
        throw e;
    }
}
```

**🔄 Flujo de Decisión**:
1. **Validar** objeto con reglas de negocio
2. **Si ID == 0** → Es nueva entidad → **CREATE**
3. **Si ID > 0** → Es entidad existente → **UPDATE**
4. **Retornar** resultado de la operación

#### 🗑️ **Método `delete()` - Eliminación Segura**:

```java
public boolean delete(long id) throws Exception {
    try {
        E obj = getById(id);
        if(obj != null) {
            return repository.delete(id);
        } else {
            System.out.println("Object with id " + id + " not found");
            return false;
        }   
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage()
        + " in class " + this.getClass().getName()
        + " in method: delete");
        throw e;
    }
}
```

**🔍 Validación Previa**:
- Verifica que la entidad existe antes de eliminar
- Evita operaciones SQL innecesarias
- Proporciona feedback claro sobre entidades no encontradas

---

## 🛍️ Controlador de Productos

### **📄 ProductosController** (Implementación Específica)

**Archivo**: [`src/main/java/org/upemor/ed03/controller/ProductosController.java`](../src/main/java/org/upemor/ed03/controller/ProductosController.java)

#### 🏗️ **Constructor e Inicialización**:
```java
public class ProductosController extends Controller<ProductosRepository, Productos> {
    
    public ProductosController() throws Exception {
        this.repository = new ProductosRepository();
    }
}
```

#### ✅ **Sistema de Validaciones**:

```java
@Override
protected boolean validate(Productos obj) throws Exception {
    if (obj == null) {
        throw new Exception("El producto no puede ser nulo");
    }
    if (obj.getNombre() == null || obj.getNombre().trim().isEmpty()) {
        throw new Exception("El nombre del producto no puede estar vacío");
    }
    if (obj.getPrecio() < 0) {
        throw new Exception("El precio del producto no puede ser negativo");
    }
    if (obj.getStock() < 0) {
        throw new Exception("El stock del producto no puede ser negativo");
    }
    return true;
}
```

#### 🔍 **Reglas de Validación**:

| Campo | Regla | Excepción |
|-------|-------|-----------|
| **Objeto** | No nulo | `"El producto no puede ser nulo"` |
| **Nombre** | No nulo, no vacío, sin espacios solo | `"El nombre del producto no puede estar vacío"` |
| **Precio** | ≥ 0 | `"El precio del producto no puede ser negativo"` |
| **Stock** | ≥ 0 | `"El stock del producto no puede ser negativo"` |

#### 🔧 **Métodos Especializados**:

**1. Búsqueda por Precio**:
```java
public Productos getByPrecio(long precio) throws Exception {
    try {
        return repository.readByPrecio(precio);
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage()
            + " in class " + this.getClass().getName()
            + " in method: getByPrecio");
        throw e;
    }
}
```

**2. Búsqueda por Stock**:
```java
public Productos getByStock(int stock) throws Exception {
    try {
        return repository.readByStock(stock);
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage()
            + " in class " + this.getClass().getName()
            + " in method: getByStock");
        throw e;
    }
}
```

**3. Búsqueda por Nombre (Parcial)**:
```java
/**
 * Busca productos que contengan el nombre especificado
 * @param nombre Texto a buscar en el nombre de los productos
 * @return Lista de productos que coinciden con el texto de búsqueda
 * @throws Exception Si ocurre un error durante la búsqueda
 */
public List<Productos> searchByName(String nombre) throws Exception {
    try {
        return repository.searchByName(nombre);
    } catch (Exception e) {
        System.out.println("Error: " + e.getMessage()
            + " in class " + this.getClass().getName()
            + " in method: searchByName");
        throw e;
    }
}
```

---

## 🔄 Flujo de Operaciones

### ➕ **Crear Producto**

```mermaid
graph TD
    A[Vista: Nuevo Producto] --> B[Controller: save(producto)]
    B --> C{Validar producto}
    C -->|Válido| D{ID == 0?}
    C -->|Inválido| E[Lanzar Exception]
    D -->|Sí| F[Repository: create()]
    D -->|No| G[Repository: update()]
    F --> H[Retornar resultado]
    G --> H
    E --> I[Mostrar error en Vista]
    H --> J[Actualizar Vista]
```

### 🔍 **Buscar Productos**

```mermaid
graph TD
    A[Vista: Texto búsqueda] --> B{Texto vacío?}
    B -->|Sí| C[Controller: getAll()]
    B -->|No| D[Controller: searchByName()]
    C --> E[Repository: readAll()]
    D --> F[Repository: searchByName()]
    E --> G[Lista completa]
    F --> H[Lista filtrada]
    G --> I[Actualizar tabla]
    H --> I
```

### ❌ **Eliminar Producto**

```mermaid
graph TD
    A[Vista: Seleccionar ID] --> B[Controller: delete(id)]
    B --> C[Controller: getById(id)]
    C --> D{¿Existe?}
    D -->|Sí| E[Repository: delete(id)]
    D -->|No| F[Retornar false]
    E --> G{¿Eliminado?}
    G -->|Sí| H[Retornar true]
    G -->|No| I[Retornar false]
    H --> J[Actualizar Vista]
    F --> K[Mostrar mensaje]
    I --> L[Mostrar error]
```

---

## 🎯 Patrones Implementados

### 1. **🎨 Template Method Pattern**
- Clase base define estructura (`save`, `delete`, `getAll`)
- Subclases implementan validaciones específicas
- Reutilización de lógica común

### 2. **🔧 Strategy Pattern para Validaciones**
- Cada controlador implementa su propia estrategia de validación
- Método `validate()` abstracto permite diferentes reglas
- Facilita extensión para nuevas entidades

### 3. **🏭 Factory Method Pattern**
- Método `save()` actúa como factory
- Decide automáticamente entre CREATE y UPDATE
- Encapsula lógica de decisión

### 4. **🎯 Dependency Injection**
- Repository inyectado en constructor
- Facilita testing con mocks
- Desacoplamiento entre capas

---

## 📊 Casos de Uso Principales

### 🛍️ **Gestión de Inventario**

#### **Caso 1: Agregar Nuevo Producto**
```java
// En la vista (ProductoModalDLG)
Productos nuevoProducto = new Productos();
nuevoProducto.setNombre("Smartphone");
nuevoProducto.setPrecio(25000L);  // $250.00
nuevoProducto.setStock(10);

try {
    boolean guardado = controller.save(nuevoProducto);
    if(guardado) {
        JOptionPane.showMessageDialog(this, "Producto guardado exitosamente");
    }
} catch(Exception e) {
    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
}
```

#### **Caso 2: Actualizar Stock**
```java
// Buscar producto existente
Productos producto = controller.getById(1L);
if(producto != null) {
    // Reducir stock después de una venta
    producto.setStock(producto.getStock() - 1);
    
    try {
        boolean actualizado = controller.save(producto);
        if(actualizado) {
            eventoBotonBuscar(); // Refrescar tabla
        }
    } catch(Exception e) {
        // Manejar error de validación (ej: stock negativo)
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}
```

#### **Caso 3: Búsqueda Inteligente**
```java
// En la vista (ProductosDLG)
String textoBusqueda = tfBuscar.getText().trim();
List<Productos> resultados;

try {
    if(textoBusqueda.isEmpty()) {
        resultados = controller.getAll();        // Mostrar todos
    } else {
        resultados = controller.searchByName(textoBusqueda); // Filtrar
    }
    actualizarTabla(resultados);
} catch(Exception e) {
    mostrarError("Error al buscar productos: " + e.getMessage());
}
```

---

## ⚡ Optimizaciones Implementadas

### 🔄 **Reutilización de Conexiones**
- Repository mantiene referencia a `MiConexion`
- Singleton evita múltiples conexiones
- Mejora rendimiento en operaciones consecutivas

### 🎯 **Validación Temprana**
- Validaciones en controlador antes de acceso a BD
- Evita operaciones SQL innecesarias
- Feedback inmediato al usuario

### 🧠 **Manejo de Excepciones Centralizado**
- Logging consistente en todos los métodos
- Información contextual (clase, método)
- Re-lanzamiento para manejo en vista

---

## 🚀 Extensibilidad

### ➕ **Agregar Nueva Entidad**

1. **Crear Entidad**:
```java
@Getter @Setter
public class Categorias extends Entity {
    private String nombre;
    private String descripcion;
}
```

2. **Crear Repository**:
```java
public class CategoriasRepository extends Repository<Categorias> {
    // Implementar métodos abstractos
}
```

3. **Crear Controller**:
```java
public class CategoriasController extends Controller<CategoriasRepository, Categorias> {
    @Override
    protected boolean validate(Categorias obj) throws Exception {
        // Implementar validaciones específicas
    }
}
```

### 🔧 **Agregar Validaciones**
```java
@Override
protected boolean validate(Productos obj) throws Exception {
    // Validaciones existentes...
    
    // Nueva validación: nombre único
    Productos existente = repository.readByName(obj.getNombre());
    if(existente != null && existente.getId() != obj.getId()) {
        throw new Exception("Ya existe un producto con ese nombre");
    }
    
    return true;
}
```

---

## 📚 Enlaces Relacionados

- [🏛️ Arquitectura](ARQUITECTURA.md) - Patrones y estructura MVC  
- [🗃️ Modelo de Datos](MODELO_DATOS.md) - Entidades y repositorios
- [🖼️ Interfaz de Usuario](INTERFAZ_USUARIO.md) - Integración con vistas
- [🔧 API y Mejoras](API_MEJORAS.md) - Mejores prácticas y evolución

[← Volver al README principal](../README.md)