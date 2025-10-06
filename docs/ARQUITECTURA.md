# 🏛️ Arquitectura y Patrones de Diseño

[← Volver al README principal](../README.md)

## 📐 Arquitectura MVC

El proyecto implementa una **arquitectura Model-View-Controller (MVC)** que separa claramente las responsabilidades:

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│      VIEW       │    │   CONTROLLER    │    │      MODEL      │
│   (Interfaz)    │◄──►│ (Lógica Negocio)│◄──►│     (Datos)     │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### 📱 **View Layer (Vista)**

**Ubicación**: [`src/main/java/org/upemor/ed03/view/`](../src/main/java/org/upemor/ed03/view/)

#### Componentes Principales:

| Clase | Archivo | Responsabilidad |
|-------|---------|-----------------|
| **PrincipalDlg** | [`PrincipalDlg.java`](../src/main/java/org/upemor/ed03/view/PrincipalDlg.java) | Ventana principal con menú de navegación |
| **ProductosDLG** | [`ProductosDLG.java`](../src/main/java/org/upemor/ed03/view/Administracion/producto/ProductosDLG.java) | Panel de gestión con tabla de productos |
| **ProductoModalDLG** | [`ProductoModalDLG.java`](../src/main/java/org/upemor/ed03/view/Administracion/producto/ProductoModalDLG.java) | Diálogo modal para crear/editar productos |
| **BaseDLG** | [`BaseDLG.java`](../src/main/java/org/upemor/ed03/view/Tools/BaseDLG.java) | Clase base para paneles con funcionalidad común |
| **BaseModalDLG** | [`BaseModalDLG.java`](../src/main/java/org/upemor/ed03/view/Tools/BaseModalDLG.java) | Clase base para diálogos modales |

### ⚙️ **Controller Layer (Controlador)**

**Ubicación**: [`src/main/java/org/upemor/ed03/controller/`](../src/main/java/org/upemor/ed03/controller/)

#### Componentes Principales:

| Clase | Archivo | Responsabilidad |
|-------|---------|-----------------|
| **Controller\<R,E\>** | [`Controller.java`](../src/main/java/org/upemor/ed03/controller/Controller.java) | Controlador genérico con operaciones CRUD base |
| **ProductosController** | [`ProductosController.java`](../src/main/java/org/upemor/ed03/controller/ProductosController.java) | Lógica específica para gestión de productos |

### 🗃️ **Model Layer (Modelo)**

**Ubicación**: [`src/main/java/org/upemor/ed03/model/`](../src/main/java/org/upemor/ed03/model/)

#### Entidades:
| Clase | Archivo | Responsabilidad |
|-------|---------|-----------------|
| **Entity** | [`Entity.java`](../src/main/java/org/upemor/ed03/model/entity/Entity.java) | Clase base abstracta con ID |
| **Productos** | [`Productos.java`](../src/main/java/org/upemor/ed03/model/entity/Productos.java) | Entidad que representa un producto |

#### Repositorios:
| Clase | Archivo | Responsabilidad |
|-------|---------|-----------------|
| **MiConexion** | [`MiConexion.java`](../src/main/java/org/upemor/ed03/model/repository/MiConexion.java) | Gestión de conexiones a base de datos |
| **Repository\<T\>** | [`Repository.java`](../src/main/java/org/upemor/ed03/model/repository/Repository.java) | Repositorio genérico con operaciones CRUD |
| **ProductosRepository** | [`ProductosRepository.java`](../src/main/java/org/upemor/ed03/model/repository/ProductosRepository.java) | Repositorio específico para productos |

---

## 🎨 Patrones de Diseño Implementados

### 1. **🔄 Singleton Pattern**

**Implementado en**: [`MiConexion.java`](../src/main/java/org/upemor/ed03/model/repository/MiConexion.java)

```java
private static MiConexion instancia;

public static MiConexion getInstancia() throws Exception {
    if(instancia == null)
        instancia = new MiConexion(SQLITE);
    return instancia;
}
```

**Propósito**: Garantizar una única instancia de conexión a la base de datos en toda la aplicación.

### 2. **📝 Template Method Pattern**

**Implementado en**: [`Repository.java`](../src/main/java/org/upemor/ed03/model/repository/Repository.java)

```java
public abstract class Repository<T extends Entity> {
    protected abstract T mappingObject(ResultSet rs) throws Exception;
    protected abstract void setStatementParameters(PreparedStatement statement, T obj, boolean objNew) throws Exception;
    
    // Métodos template que usan los métodos abstractos
    public boolean create(T obj) throws Exception { ... }
    public T read(long id) throws Exception { ... }
}
```

**Propósito**: Define la estructura de operaciones CRUD mientras permite que las subclases especifiquen los detalles específicos.

### 3. **🎯 Generic Repository Pattern**

**Implementado en**: [`Repository.java`](../src/main/java/org/upemor/ed03/model/repository/Repository.java) y [`Controller.java`](../src/main/java/org/upemor/ed03/controller/Controller.java)

```java
public abstract class Repository<T extends Entity> { ... }
public abstract class Controller<R extends Repository<E>, E extends Entity> { ... }
```

**Propósito**: Proporcionar operaciones CRUD genéricas reutilizables para cualquier entidad.

### 4. **🔧 Strategy Pattern**

**Implementado en**: [`MiConexion.java`](../src/main/java/org/upemor/ed03/model/repository/MiConexion.java)

```java
private MiConexion(int tipoManejador) throws Exception {
    switch(tipoManejador) {
        case 1 -> cargarConfiguracionSqlite();
        case 2 -> cargarConfiguracionMariaDB();
        default -> throw new Exception("El manejador seleccionado no esta configurado");
    }
}
```

**Propósito**: Permite cambiar dinámicamente entre diferentes proveedores de base de datos.

### 5. **🏭 Factory Method Pattern**

**Implementado implícitamente en**: [`Controller.java`](../src/main/java/org/upemor/ed03/controller/Controller.java)

```java
public boolean save(E obj) throws Exception {
    if(validate(obj)) {
        if(obj.getId() == 0) {
            return repository.create(obj);  // Factory para crear
        }
        return repository.update(obj);      // Factory para actualizar
    }
}
```

**Propósito**: Decide qué operación ejecutar (crear vs actualizar) basándose en el estado del objeto.

---

## 🔗 Flujo de Datos

```mermaid
graph TD
    A[PrincipalDlg] --> B[ProductosDLG]
    B --> C[ProductosController]
    C --> D[ProductosRepository]
    D --> E[MiConexion]
    E --> F[(SQLite DB)]
    
    G[ProductoModalDLG] --> C
    
    style A fill:#e1f5fe
    style B fill:#e8f5e8
    style C fill:#fff3e0
    style D fill:#fce4ec
    style E fill:#f3e5f5
    style F fill:#e0f2f1
```

### 📋 Descripción del Flujo:

1. **Usuario interactúa** con [`PrincipalDlg`](../src/main/java/org/upemor/ed03/view/PrincipalDlg.java)
2. **Navega** a [`ProductosDLG`](../src/main/java/org/upemor/ed03/view/Administracion/producto/ProductosDLG.java) o [`ProductoModalDLG`](../src/main/java/org/upemor/ed03/view/Administracion/producto/ProductoModalDLG.java)
3. **Vista llama** a [`ProductosController`](../src/main/java/org/upemor/ed03/controller/ProductosController.java)
4. **Controlador valida** y delega a [`ProductosRepository`](../src/main/java/org/upemor/ed03/model/repository/ProductosRepository.java)
5. **Repositorio utiliza** [`MiConexion`](../src/main/java/org/upemor/ed03/model/repository/MiConexion.java)
6. **Conexión accede** a la base de datos SQLite

---

## 🎯 Ventajas de esta Arquitectura

### ✅ **Separación de Responsabilidades**
- Cada capa tiene una función específica y bien definida
- Cambios en una capa no afectan directamente a las otras

### ✅ **Reutilización de Código**
- Clases genéricas (`Repository<T>`, `Controller<R,E>`)
- Herencia para funcionalidad común (`Entity`, `BaseDLG`)

### ✅ **Mantenibilidad**
- Código organizado y fácil de localizar
- Patrones conocidos que facilitan el entendimiento

### ✅ **Extensibilidad**
- Fácil agregar nuevas entidades siguiendo los mismos patrones
- Soporte para múltiples bases de datos

### ✅ **Testabilidad**
- Separación clara permite hacer mocking de dependencias
- Cada componente se puede probar independientemente

---

## 📚 Enlaces Relacionados

- [🗃️ Modelo de Datos](MODELO_DATOS.md) - Detalles sobre entidades y base de datos
- [⚙️ Controladores](CONTROLADORES.md) - Lógica de negocio y validaciones
- [🖼️ Interfaz de Usuario](INTERFAZ_USUARIO.md) - Componentes GUI y vistas
- [🚀 Instalación](INSTALACION.md) - Guía de configuración y ejecución

[← Volver al README principal](../README.md)