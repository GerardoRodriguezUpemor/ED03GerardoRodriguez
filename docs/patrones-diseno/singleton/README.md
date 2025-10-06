# 🔄 Singleton Pattern - Gestión Única de Conexiones

[← Volver a Patrones](../README.md) | [🏛️ Ver Arquitectura](../../ARQUITECTURA.md)

## 📖 **Definición del Patrón**

El **Singleton Pattern** es un patrón de diseño creacional que **garantiza que una clase tenga una sola instancia** y proporciona un **punto de acceso global** a esa instancia.

### 🎯 **Propósito en el Proyecto**

En ED03, el Singleton se utiliza para **gestionar la conexión única a la base de datos**, evitando múltiples conexiones innecesarias y garantizando un uso eficiente de recursos.

---

## 💻 **Implementación en el Código**

### **📄 Archivo Principal**: [`MiConexion.java`](../../../src/main/java/org/upemor/ed03/model/repository/MiConexion.java)

```java
public class MiConexion {
    
    // 🔒 ELEMENTO 1: Variable estática privada (única instancia)
    private static MiConexion instancia;
    
    // 🔒 ELEMENTO 2: Constructor privado (previene instanciación externa)
    private MiConexion(int tipoManejador) throws Exception {
        switch(tipoManejador){
            case 1 -> cargarConfiguracionSqlite();
            case 2 -> cargarConfiguracionMariaDB();
            default -> throw new Exception("El manejador seleccionado no esta configurado");
        }
    }
    
    // 🌐 ELEMENTO 3: Método público estático (punto de acceso global)
    public static MiConexion getInstancia() throws Exception {
        if(instancia == null)                    // 🔍 Lazy initialization
            instancia = new MiConexion(SQLITE);  // 🆕 Crear solo si no existe
        return instancia;                        // 📤 Retornar instancia única
    }
    
    // 🔌 Otros métodos de la clase
    private Connection conexion;
    public Connection conectar() throws Exception { ... }
    public boolean desconectar() throws Exception { ... }
}
```

---

## 🧩 **Elementos del Patrón Singleton**

### **1. 🔒 Variable de Instancia Estática**
```java
private static MiConexion instancia;
```
- **Privada**: No accesible desde fuera de la clase
- **Estática**: Pertenece a la clase, no a instancias específicas
- **Única**: Solo puede haber una en toda la aplicación

### **2. 🚫 Constructor Privado**
```java
private MiConexion(int tipoManejador) throws Exception { ... }
```
- **Previene** la creación de instancias con `new MiConexion()`
- **Controla** el proceso de inicialización
- **Permite** configuración específica durante la creación

### **3. 🌐 Método de Acceso Público**
```java
public static MiConexion getInstancia() throws Exception { ... }
```
- **Único punto de acceso** a la instancia
- **Lazy initialization**: Crea la instancia solo cuando se necesita
- **Thread-unsafe**: Versión simple para aplicación single-threaded

---

## 🔄 **Flujo de Ejecución Detallado**

### **Primera Llamada**
```mermaid
sequenceDiagram
    participant Client as ProductosRepository
    participant Singleton as MiConexion
    participant DB as Database

    Note over Client,DB: 🆕 PRIMERA LLAMADA - Creación de Instancia
    
    Client->>Singleton: MiConexion.getInstancia()
    
    Note over Singleton: instancia == null? ✅ SÍ
    
    Singleton->>Singleton: new MiConexion(SQLITE)
    Singleton->>Singleton: cargarConfiguracionSqlite()
    
    Note over Singleton: ✅ instancia creada y configurada
    
    Singleton-->>Client: return instancia
    
    Client->>Singleton: instancia.conectar()
    Singleton->>DB: DriverManager.getConnection(url)
    DB-->>Singleton: Connection established
    Singleton-->>Client: Connection
```

### **Llamadas Subsecuentes**
```mermaid
sequenceDiagram
    participant Client as ProductosRepository
    participant Singleton as MiConexion

    Note over Client,Singleton: ♻️ LLAMADAS SIGUIENTES - Reutilización
    
    Client->>Singleton: MiConexion.getInstancia()
    
    Note over Singleton: instancia == null? ❌ NO
    Note over Singleton: ♻️ Reutilizar instancia existente
    
    Singleton-->>Client: return instancia (misma de antes)
    
    Client->>Singleton: instancia.conectar()
    
    Note over Singleton: ♻️ Reutilizar Connection existente
    
    Singleton-->>Client: Same Connection
```

---

## 💡 **Ventajas de la Implementación**

### **✅ Gestión Eficiente de Recursos**
```java
// ✅ Una sola instancia para toda la aplicación
MiConexion conn1 = MiConexion.getInstancia();
MiConexion conn2 = MiConexion.getInstancia();
// conn1 == conn2 (misma instancia)
```

### **✅ Punto de Acceso Global**
```java
// ✅ Accesible desde cualquier Repository
public class ProductosRepository extends Repository<Productos> {
    public ProductosRepository() throws Exception {
        super("productos", 4);
        // Internamente usa MiConexion.getInstancia()
    }
}
```

### **✅ Lazy Initialization (Inicialización Perezosa)**
```java
// ✅ No se crea hasta que se necesita
// Si nunca se usa BD, nunca se instancia MiConexion
```

### **✅ Control de Configuración**
```java
// ✅ Configuración centralizada en el constructor
private MiConexion(int tipoManejador) throws Exception {
    // Una sola vez se ejecuta la configuración
    switch(tipoManejador) {
        case 1 -> cargarConfiguracionSqlite();    // ✅ SQLite setup
        case 2 -> cargarConfiguracionMariaDB();   // ✅ MariaDB setup
    }
}
```

---

## ⚠️ **Limitaciones de la Implementación Actual**

### **❌ No Thread-Safe**
```java
// ❌ PROBLEMÁTICO en aplicaciones multi-thread
public static MiConexion getInstancia() throws Exception {
    if(instancia == null)                    // ⚠️ Race condition posible
        instancia = new MiConexion(SQLITE);  // ⚠️ Múltiples threads pueden crear instancias
    return instancia;
}
```

### **❌ No se puede cambiar configuración después de creación**
```java
// ❌ LIMITACIÓN - Siempre usa SQLITE
public static MiConexion getInstancia() throws Exception {
    if(instancia == null)
        instancia = new MiConexion(SQLITE);  // ❌ Hardcoded
    return instancia;
}
```

### **❌ Difícil de testear**
```java
// ❌ PROBLEMÁTICO para unit tests
// No se puede mockear fácilmente el Singleton
```

---

## 🔧 **Mejoras Sugeridas**

### **1. Thread-Safe Implementation**
```java
public class MiConexion {
    // ✅ Eager initialization (thread-safe por defecto)
    private static final MiConexion instancia = new MiConexion(SQLITE);
    
    public static MiConexion getInstancia() {
        return instancia;  // ✅ No lazy, pero thread-safe
    }
}

// O con Double-Checked Locking:
public static MiConexion getInstancia() throws Exception {
    if (instancia == null) {
        synchronized (MiConexion.class) {
            if (instancia == null) {
                instancia = new MiConexion(SQLITE);
            }
        }
    }
    return instancia;
}
```

### **2. Configuración Externa**
```java
public static MiConexion getInstancia(int tipoManejador) throws Exception {
    if(instancia == null)
        instancia = new MiConexion(tipoManejador);  // ✅ Configurable
    return instancia;
}

// Método sobrecargado para compatibilidad
public static MiConexion getInstancia() throws Exception {
    return getInstancia(SQLITE);  // ✅ Default
}
```

### **3. Testeable con Dependency Injection**
```java
public class MiConexion {
    private static MiConexion instancia;
    
    // ✅ Para testing - permite inyectar mock
    protected static void setInstanciaForTesting(MiConexion mockInstancia) {
        instancia = mockInstancia;
    }
    
    // ✅ Para testing - permite resetear
    protected static void resetInstancia() {
        instancia = null;
    }
}
```

---

## 📊 **Uso en el Proyecto**

### **Puntos de Uso del Singleton:**

| Clase | Método | Línea | Propósito |
|-------|--------|-------|-----------|
| [`Repository.java`](../../../src/main/java/org/upemor/ed03/model/repository/Repository.java) | `constructor` | 28 | Obtener conexión en inicialización |
| [`ProductosRepository.java`](../../../src/main/java/org/upemor/ed03/model/repository/ProductosRepository.java) | `readByPrecio` | 43 | Conexión para query específica |
| [`ProductosRepository.java`](../../../src/main/java/org/upemor/ed03/model/repository/ProductosRepository.java) | `readByStock` | 65 | Conexión para query específica |
| [`ProductosRepository.java`](../../../src/main/java/org/upemor/ed03/model/repository/ProductosRepository.java) | `searchByName` | 87 | Conexión para query específica |

### **Cadena de Dependencias:**
```
ProductosController
    ↓
ProductosRepository
    ↓  
Repository<T> constructor
    ↓
MiConexion.getInstancia() ← 🎯 SINGLETON PATTERN
    ↓
instancia única reutilizada
```

---

## 🧪 **Ejemplo de Testing**

### **Test para verificar Singleton:**
```java
@Test
public void testSingletonBehavior() throws Exception {
    // Given
    MiConexion instancia1 = MiConexion.getInstancia();
    MiConexion instancia2 = MiConexion.getInstancia();
    
    // Then
    assertSame(instancia1, instancia2);  // ✅ Misma instancia
    assertNotNull(instancia1);           // ✅ No nula
    
    // Verificar que solo hay una conexión
    Connection conn1 = instancia1.conectar();
    Connection conn2 = instancia2.conectar();
    assertSame(conn1, conn2);  // ✅ Misma conexión
}
```

---

## 📚 **Enlaces Relacionados**

- [📝 Template Method Pattern](../template-method/) - Usado en Repository con Singleton
- [🔧 Strategy Pattern](../strategy/) - Configuración del Singleton
- [📚 Repository Pattern](../repository/) - Cliente principal del Singleton
- [🗃️ Modelo de Datos](../../MODELO_DATOS.md) - Contexto de MiConexion

### **📖 Recursos Adicionales:**
- [Gang of Four - Singleton Pattern](https://en.wikipedia.org/wiki/Singleton_pattern)
- [Effective Java - Item 3: Enforce the singleton property](https://www.oreilly.com/library/view/effective-java-3rd/9780134686097/)

[← Volver a Patrones](../README.md)