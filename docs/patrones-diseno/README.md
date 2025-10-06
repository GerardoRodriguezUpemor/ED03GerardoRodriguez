# 🎨 Patrones de Diseño Implementados - ED03

[← Volver al README principal](../../README.md) | [🏛️ Ver Arquitectura](../ARQUITECTURA.md)

## 📋 Índice de Patrones Implementados

El proyecto ED03 implementa **5 patrones de diseño fundamentales** que trabajan en conjunto para crear una arquitectura sólida, mantenible y extensible.

### 🎯 **Patrones por Categoría**

#### **Patrones Creacionales** (Creación de Objetos)
1. **[🔄 Singleton Pattern](singleton/)** - Gestión única de conexiones a BD
2. **[🏭 Factory Method Pattern](factory-method/)** - Decisión CREATE vs UPDATE automática

#### **Patrones Estructurales** (Composición de Clases)
3. **[📚 Generic Repository Pattern](repository/)** - Acceso uniforme a datos

#### **Patrones Comportamentales** (Interacción entre Objetos)
4. **[📝 Template Method Pattern](template-method/)** - Estructura común con especialización
5. **[🔧 Strategy Pattern](strategy/)** - Selección dinámica de base de datos

---

## 🎯 **Resumen Ejecutivo**

### **Patrones Identificados en el Código**

| Patrón | Archivo Principal | Propósito | Beneficio |
|--------|-------------------|-----------|-----------|
| **Singleton** | [`MiConexion.java`](../../src/main/java/org/upemor/ed03/model/repository/MiConexion.java) | Una sola instancia de conexión | Gestión eficiente de recursos |
| **Template Method** | [`Repository.java`](../../src/main/java/org/upemor/ed03/model/repository/Repository.java) | Estructura CRUD común | Reutilización de código |
| **Strategy** | [`MiConexion.java`](../../src/main/java/org/upemor/ed03/model/repository/MiConexion.java) | Selección SQLite/MariaDB | Flexibilidad de BD |
| **Repository** | [`Repository<T>`](../../src/main/java/org/upemor/ed03/model/repository/Repository.java) | Acceso uniforme a datos | Abstracción de persistencia |
| **Factory Method** | [`Controller.java`](../../src/main/java/org/upemor/ed03/controller/Controller.java) | Crear vs Actualizar | Lógica de persistencia automática |

### **Interacción entre Patrones**

```mermaid
graph TD
    A[Factory Method] --> B[Template Method]
    B --> C[Repository Pattern]
    C --> D[Singleton]
    D --> E[Strategy]
    
    F[Controller.save()] --> A
    A --> G[Repository.create/update]
    G --> B
    B --> H[ProductosRepository]
    H --> C
    C --> I[MiConexion.getInstancia()]
    I --> D
    D --> J[SQLite/MariaDB Selection]
    J --> E
    
    style A fill:#e1f5fe
    style B fill:#e8f5e8
    style C fill:#fff3e0
    style D fill:#fce4ec
    style E fill:#f3e5f5
```

---

## 📊 **Análisis por Patrón**

### 1. **🔄 Singleton Pattern**
**Implementación**: [`MiConexion.java`](../../src/main/java/org/upemor/ed03/model/repository/MiConexion.java) líneas 17-21

```java
private static MiConexion instancia;
public static MiConexion getInstancia() throws Exception {
    if(instancia == null)
        instancia = new MiConexion(SQLITE);
    return instancia;
}
```

**[📖 Ver documentación completa →](singleton/)**

### 2. **📝 Template Method Pattern**  
**Implementación**: [`Repository.java`](../../src/main/java/org/upemor/ed03/model/repository/Repository.java) líneas 24-25

```java
protected abstract T mappingObject(ResultSet rs) throws Exception;
protected abstract void setStatementParameters(PreparedStatement statement, T obj, boolean objNew) throws Exception;
```

**[📖 Ver documentación completa →](template-method/)**

### 3. **🔧 Strategy Pattern**
**Implementación**: [`MiConexion.java`](../../src/main/java/org/upemor/ed03/model/repository/MiConexion.java) líneas 26-32

```java
private MiConexion(int tipoManejador) throws Exception {
    switch(tipoManejador){
        case 1 -> cargarConfiguracionSqlite();
        case 2 -> cargarConfiguracionMariaDB();
        default -> throw new Exception("El manejador seleccionado no esta configurado");
    }
}
```

**[📖 Ver documentación completa →](strategy/)**

### 4. **📚 Generic Repository Pattern**
**Implementación**: [`Repository<T>`](../../src/main/java/org/upemor/ed03/model/repository/Repository.java) línea 10

```java
public abstract class Repository <T extends Entity> {
    // Operaciones CRUD genéricas para cualquier entidad
}
```

**[📖 Ver documentación completa →](repository/)**

### 5. **🏭 Factory Method Pattern** 
**Implementación**: [`Controller.java`](../../src/main/java/org/upemor/ed03/controller/Controller.java) método `save()`

```java
public boolean save(E obj) throws Exception {
    if(validate(obj)){
        if(obj.getId() == 0){
            return repository.create(obj);  // Factory para crear
        }
        return repository.update(obj);      // Factory para actualizar
    }
}
```

**[📖 Ver documentación completa →](factory-method/)**

---

## 🎯 **Beneficios de la Implementación**

### **✅ Mantenibilidad**
- **Código reutilizable** con Template Method y Repository genérico
- **Separación de responsabilidades** clara entre patrones
- **Facilidad de testing** con abstracciones bien definidas

### **✅ Extensibilidad**
- **Nuevas entidades** fáciles de agregar con Repository<T>
- **Nuevos proveedores de BD** mediante Strategy Pattern
- **Nuevas validaciones** a través de Template Method

### **✅ Performance**
- **Singleton** evita múltiples conexiones innecesarias
- **Template Method** reutiliza queries generadas
- **Factory Method** optimiza operaciones CREATE/UPDATE

### **✅ Robustez**
- **Strategy Pattern** permite cambio de BD sin recompilación
- **Repository Pattern** abstrae complejidad SQL
- **Template Method** garantiza implementación consistente

---

## 🔍 **Detección de Patrones en el Código**

### **Cómo Identificar cada Patrón:**

#### **🔄 Singleton - Indicadores:**
- ✅ Constructor privado
- ✅ Variable estática de instancia
- ✅ Método `getInstance()` público
- ✅ Control de creación única

#### **📝 Template Method - Indicadores:**
- ✅ Clase abstracta con métodos concretos
- ✅ Métodos abstractos para especializar
- ✅ Algoritmo general definido
- ✅ Puntos de extensión específicos

#### **🔧 Strategy - Indicadores:**
- ✅ Múltiples algoritmos para el mismo propósito
- ✅ Selección dinámica en runtime
- ✅ Encapsulación de variantes
- ✅ Configuración externa

#### **📚 Repository - Indicadores:**
- ✅ Interfaz uniforme para persistencia
- ✅ Abstracción de tecnología de BD
- ✅ Operaciones CRUD genéricas
- ✅ Mapeo objeto-relacional

#### **🏭 Factory Method - Indicadores:**
- ✅ Creación de objetos sin especificar clase concreta
- ✅ Decisión de tipo basada en estado/condición
- ✅ Encapsulación de lógica de creación
- ✅ Delegación a métodos especializados

---

## 🚀 **Próximos Pasos y Mejoras**

### **Patrones Adicionales Sugeridos:**

1. **Observer Pattern** - Para notificaciones de cambios en BD
2. **Command Pattern** - Para operaciones deshacer/rehacer
3. **Decorator Pattern** - Para logging y auditoría
4. **Builder Pattern** - Para construcción compleja de entidades
5. **Proxy Pattern** - Para lazy loading y cache

### **Mejoras a Patrones Existentes:**

1. **Singleton Thread-Safe** - Para aplicaciones concurrentes
2. **Template Method con Hooks** - Para mayor flexibilidad
3. **Strategy con registro dinámico** - Para extensibilidad runtime
4. **Repository con Unit of Work** - Para transacciones
5. **Factory con Abstract Factory** - Para familias de objetos

---

## 📚 Enlaces Relacionados

- [🏛️ Arquitectura General](../ARQUITECTURA.md) - Contexto arquitectónico
- [🗃️ Modelo de Datos](../MODELO_DATOS.md) - Implementación de Repository
- [⚙️ Controladores](../CONTROLADORES.md) - Factory Method en acción
- [🚀 Instalación](../INSTALACION.md) - Configuración de Strategy

### **📖 Documentación Detallada por Patrón:**

- [🔄 Singleton Pattern](singleton/) - Gestión única de conexiones
- [📝 Template Method Pattern](template-method/) - Estructura CRUD común  
- [🔧 Strategy Pattern](strategy/) - Selección de base de datos
- [📚 Repository Pattern](repository/) - Acceso uniforme a datos
- [🏭 Factory Method Pattern](factory-method/) - Creación inteligente de operaciones

[← Volver al README principal](../../README.md)