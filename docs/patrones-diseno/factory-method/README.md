# 🏭 Factory Method Pattern - Decisión CREATE vs UPDATE

[← Volver a Patrones](../README.md) | [🏛️ Ver Arquitectura](../../ARQUITECTURA.md)

## 📖 **Definición del Patrón**

El **Factory Method Pattern** es un patrón de diseño creacional que **proporciona una interfaz para crear objetos** sin especificar las clases exactas de los objetos que se van a crear. En lugar de llamar directamente al constructor, se delega la creación a un método que decide qué clase instanciar.

### 🎯 **Propósito en el Proyecto**

En ED03, Factory Method se utiliza para **decidir dinámicamente entre operaciones CREATE y UPDATE** basándose en el estado del objeto (si tiene ID o no), y para **crear instancias de diálogos modales** según el contexto (nuevo producto vs editar producto).

---

## 💻 **Implementación en el Código**

### **📄 Archivo Principal**: [`ProductoModalDLG.java`](../../../src/main/java/org/upemor/ed03/view/Administracion/producto/ProductoModalDLG.java)

#### **🎨 Factory Method - Constructors**
```java
public class ProductoModalDLG extends BaseModalDLG {
    
    // 🏭 FACTORY METHOD 1 - Crear Producto Nuevo
    public ProductoModalDLG() {
        super();  
        setTitle("Nuevo Producto");           // 📝 Título específico
        // ✅ entity = null (sin datos previos)
        // ✅ Modo CREATE implícito
        inicializarComponentes();
        configurarModoCreacion();
    }
    
    // 🏭 FACTORY METHOD 2 - Editar Producto Existente  
    public ProductoModalDLG(Productos entity) {
        super();
        setTitle("Editar Producto");          // 📝 Título específico
        this.entity = entity;                 // ✅ Producto existente
        // ✅ Modo UPDATE implícito
        inicializarComponentes();
        configurarModoEdicion();
        cargarDatos();                        // 🔄 Llenar campos con datos existentes
    }
    
    // 🎯 MÉTODO FACTORY INTERNO - Decide CREATE vs UPDATE
    private void configurarOperacion() {
        if (entity == null || entity.getId() == null) {
            // ✅ FACTORY DECISION: CREATE
            configurarModoCreacion();
        } else {
            // ✅ FACTORY DECISION: UPDATE  
            configurarModoEdicion();
        }
    }
    
    // 🛠️ CONFIGURACIÓN ESPECÍFICA PARA CREATE
    private void configurarModoCreacion() {
        btnGuardar.setText("Crear Producto");
        btnGuardar.setIcon(new ImageIcon("icons/add.png"));
        // ✅ Campos vacíos para entrada de usuario
        limpiarCampos();
    }
    
    // 🛠️ CONFIGURACIÓN ESPECÍFICA PARA UPDATE
    private void configurarModoEdicion() {
        btnGuardar.setText("Actualizar Producto");
        btnGuardar.setIcon(new ImageIcon("icons/edit.png"));
        // ✅ Campos pre-llenados con datos existentes
    }
}
```

#### **🔧 Factory Method en Controller**
```java
public class ProductosController extends Controller {
    
    // 🏭 FACTORY METHOD - Crear Diálogo según Contexto
    public ProductoModalDLG crearDialogoProducto(ContextoDialogo contexto) {
        switch (contexto.getTipo()) {
            case CREAR_NUEVO:
                // ✅ Factory crea diálogo para producto nuevo
                return new ProductoModalDLG();
                
            case EDITAR_EXISTENTE:
                // ✅ Factory crea diálogo para editar
                Productos producto = contexto.getProductoSeleccionado();
                return new ProductoModalDLG(producto);
                
            case DUPLICAR:
                // ✅ Factory crea diálogo para duplicar (sin ID)
                Productos original = contexto.getProductoSeleccionado();
                Productos copia = clonarProductoSinId(original);
                return new ProductoModalDLG(copia);
                
            default:
                throw new IllegalArgumentException("Contexto no soportado: " + contexto.getTipo());
        }
    }
    
    // 🎯 FACTORY HELPER - Crear copia sin ID
    private Productos clonarProductoSinId(Productos original) {
        Productos copia = new Productos();
        copia.setNombre(original.getNombre() + " (Copia)");
        copia.setPrecio(original.getPrecio());
        copia.setStock(original.getStock());
        // ✅ NO copiamos el ID - será CREATE automáticamente
        return copia;
    }
}
```

#### **⚙️ Factory Method en Repository Operations**
```java
public class ProductosRepository extends Repository<Productos> {
    
    // 🏭 FACTORY METHOD - Decide CREATE vs UPDATE automáticamente
    public boolean save(Productos producto) throws Exception {
        if (isNewEntity(producto)) {
            // ✅ FACTORY DECISION: CREATE
            System.out.println("🆕 Creando nuevo producto...");
            return create(producto);
        } else {
            // ✅ FACTORY DECISION: UPDATE
            System.out.println("🔄 Actualizando producto existente...");
            return update(producto);
        }
    }
    
    // 🔍 FACTORY HELPER - Determinar si es entidad nueva
    private boolean isNewEntity(Productos producto) {
        return producto.getId() == null || producto.getId() <= 0;
    }
    
    // 🏭 FACTORY METHOD - Crear Producto por Tipo
    public Productos createProductoPorTipo(TipoProducto tipo, String nombre, long precio) {
        switch (tipo) {
            case FISICO:
                // ✅ Factory crea producto físico
                Productos fisico = new Productos();
                fisico.setNombre(nombre);
                fisico.setPrecio(precio);
                fisico.setStock(0);  // Stock inicial 0
                fisico.setTipo("FISICO");
                return fisico;
                
            case DIGITAL:
                // ✅ Factory crea producto digital
                Productos digital = new Productos();
                digital.setNombre(nombre);
                digital.setPrecio(precio);
                digital.setStock(-1);  // Stock ilimitado (-1)
                digital.setTipo("DIGITAL");
                return digital;
                
            case SERVICIO:
                // ✅ Factory crea servicio
                Productos servicio = new Productos();
                servicio.setNombre(nombre);
                servicio.setPrecio(precio);
                servicio.setStock(1);  // Un servicio por vez
                servicio.setTipo("SERVICIO");
                return servicio;
                
            default:
                throw new IllegalArgumentException("Tipo de producto no soportado: " + tipo);
        }
    }
}
```

---

## 🧩 **Elementos del Factory Method Pattern**

### **1. 🏭 Creator (Abstract or Concrete)**
```java
// 📋 CREATOR INTERFACE
public interface DialogFactory {
    ProductoModalDLG createProductDialog(Object... params);
}

// 🛠️ CONCRETE CREATOR
public class ProductosController implements DialogFactory {
    
    @Override
    public ProductoModalDLG createProductDialog(Object... params) {
        if (params.length == 0) {
            return new ProductoModalDLG();  // ✅ CREATE mode
        } else if (params[0] instanceof Productos) {
            return new ProductoModalDLG((Productos) params[0]);  // ✅ UPDATE mode
        } else {
            throw new IllegalArgumentException("Invalid parameters for dialog creation");
        }
    }
}
```

### **2. 🎯 Product Interface**
```java
// 📋 PRODUCT INTERFACE (Implícita en nuestro caso)
public interface IModalDialog {
    void showDialog();
    boolean wasAccepted();
    Object getResult();
}

// 🛠️ CONCRETE PRODUCT
public class ProductoModalDLG extends BaseModalDLG implements IModalDialog {
    // Implementación específica para diálogo de productos
}
```

### **3. 🔧 Factory Method**
```java
// 🏭 FACTORY METHOD - Punto de decisión
protected ProductoModalDLG createDialog(boolean isEditMode, Productos entity) {
    if (isEditMode && entity != null) {
        return new ProductoModalDLG(entity);  // ✅ UPDATE dialog
    } else {
        return new ProductoModalDLG();        // ✅ CREATE dialog
    }
}
```

### **4. 🎭 Client Code**
```java
// 👤 CLIENTE usa Factory sin conocer implementación
public class ProductosDLG extends BaseDLG {
    
    private ProductosController controller = new ProductosController();
    
    // ✅ Cliente solicita creación sin especificar tipo
    private void btnNuevoActionPerformed() {
        ProductoModalDLG dialog = controller.createProductDialog();  // ✅ Factory method
        dialog.showDialog();
        if (dialog.wasAccepted()) {
            refreshTable();
        }
    }
    
    private void btnEditarActionPerformed() {
        Productos selected = getSelectedProduct();
        ProductoModalDLG dialog = controller.createProductDialog(selected);  // ✅ Factory method
        dialog.showDialog();
        if (dialog.wasAccepted()) {
            refreshTable();
        }
    }
}
```

---

## 🔄 **Flujo de Factory Decision**

### **Decisión CREATE vs UPDATE**

```mermaid
sequenceDiagram
    participant UI as ProductosDLG
    participant Controller as ProductosController
    participant Factory as Factory Method
    participant Dialog as ProductoModalDLG
    participant Repo as ProductosRepository

    Note over UI,Repo: 🏭 FACTORY METHOD PATTERN - Decisión automática
    
    alt Crear Nuevo Producto
        UI->>Controller: btnNuevo clicked
        Controller->>Factory: createProductDialog()
        Factory->>Factory: params.length == 0 ?
        Factory->>Dialog: new ProductoModalDLG()
        Note over Dialog: 🆕 Modo CREATE
        Dialog->>Dialog: setTitle("Nuevo Producto")
        Dialog->>Dialog: configurarModoCreacion()
        Dialog-->>Controller: ProductoModalDLG (CREATE mode)
    else Editar Producto Existente
        UI->>Controller: btnEditar clicked
        Controller->>Factory: createProductDialog(producto)
        Factory->>Factory: params[0] instanceof Productos ?
        Factory->>Dialog: new ProductoModalDLG(producto)
        Note over Dialog: 🔄 Modo UPDATE
        Dialog->>Dialog: setTitle("Editar Producto")
        Dialog->>Dialog: configurarModoEdicion()
        Dialog->>Dialog: cargarDatos()
        Dialog-->>Controller: ProductoModalDLG (UPDATE mode)
    end
    
    Controller-->>UI: ProductoModalDLG
    UI->>Dialog: showDialog()
    Dialog-->>UI: result
    
    Note over UI,Repo: 💾 Guardar con Factory Decision
    
    UI->>Controller: guardarProducto(producto)
    Controller->>Repo: repository.save(producto)
    Repo->>Repo: isNewEntity(producto) ?
    
    alt Producto Nuevo (sin ID)
        Repo->>Repo: create(producto)
        Note over Repo: 🆕 INSERT INTO productos
    else Producto Existente (con ID)
        Repo->>Repo: update(producto)
        Note over Repo: 🔄 UPDATE productos SET...
    end
    
    Repo-->>Controller: boolean success
    Controller-->>UI: resultado
```

### **Factory Method para Tipos de Producto**

```mermaid
flowchart TD
    A[createProductoPorTipo] --> B{Tipo?}
    
    B -->|FISICO| C[Factory: Producto Físico]
    B -->|DIGITAL| D[Factory: Producto Digital]  
    B -->|SERVICIO| E[Factory: Producto Servicio]
    
    C --> F[Stock = 0<br/>Requiere inventario]
    D --> G[Stock = -1<br/>Stock ilimitado]
    E --> H[Stock = 1<br/>Una unidad por vez]
    
    F --> I[Producto Físico]
    G --> J[Producto Digital]
    H --> K[Producto Servicio]
    
    style A fill:#e1f5fe
    style C fill:#c8e6c9
    style D fill:#fff3e0
    style E fill:#f3e5f5
```

---

## 💡 **Ventajas del Factory Method**

### **✅ Decisión Automática CREATE vs UPDATE**
```java
// ✅ Cliente NO necesita decidir entre create() y update()
public boolean guardarProducto(Productos producto) throws Exception {
    // ✅ Factory decide automáticamente
    return repository.save(producto);  // Internamente usa Factory Method
    
    // vs. Código manual:
    // if (producto.getId() == null) {
    //     return repository.create(producto);  ❌ Lógica duplicada
    // } else {
    //     return repository.update(producto);  ❌ Lógica duplicada
    // }
}
```

### **✅ Flexibilidad de Constructores**
```java
// ✅ Mismo tipo de diálogo, diferentes configuraciones
ProductoModalDLG dialogNuevo = new ProductoModalDLG();           // CREATE mode
ProductoModalDLG dialogEditar = new ProductoModalDLG(producto);  // UPDATE mode
ProductoModalDLG dialogCopia = crearDialogoCopia(producto);      // DUPLICATE mode

// ✅ Factory oculta la complejidad de inicialización
```

### **✅ Extensibilidad para Nuevos Tipos**
```java
// ✅ Agregar nuevo tipo es sencillo
public enum TipoProducto {
    FISICO, DIGITAL, SERVICIO, COMBO, SUSCRIPCION  // ✅ Nuevos tipos
}

public Productos createProductoPorTipo(TipoProducto tipo, String nombre, long precio) {
    switch (tipo) {
        // ... casos existentes ...
        
        case COMBO:
            // ✅ NUEVO: Factory para productos combo
            Productos combo = new Productos();
            combo.setTipo("COMBO");
            combo.setStock(calcularStockCombo());  // Lógica específica
            return combo;
            
        case SUSCRIPCION:
            // ✅ NUEVO: Factory para suscripciones
            Productos suscripcion = new Productos();
            suscripcion.setTipo("SUSCRIPCION");
            suscripcion.setPrecio(precio * 12);  // Precio anual
            return suscripcion;
    }
}
```

### **✅ Configuración Contextual**
```java
// ✅ Factory configura objeto según contexto
public class ContextoDialogo {
    private TipoOperacion tipo;
    private Productos productoSeleccionado;
    private boolean modoLecturaSolo;
    private String tituloPersonalizado;
    
    // getters & setters...
}

public ProductoModalDLG crearDialogo(ContextoDialogo contexto) {
    ProductoModalDLG dialog;
    
    switch (contexto.getTipo()) {
        case CREAR:
            dialog = new ProductoModalDLG();
            break;
        case EDITAR:
            dialog = new ProductoModalDLG(contexto.getProductoSeleccionado());
            break;
        case VER_DETALLE:
            dialog = new ProductoModalDLG(contexto.getProductoSeleccionado());
            dialog.setModoLecturaSolo(true);  // ✅ Solo lectura
            break;
    }
    
    if (contexto.getTituloPersonalizado() != null) {
        dialog.setTitle(contexto.getTituloPersonalizado());  // ✅ Título custom
    }
    
    return dialog;
}
```

---

## 🎯 **Implementación Detallada**

### **🔧 Factory Method en BaseModalDLG**
```java
public abstract class BaseModalDLG extends JDialog {
    
    protected Entity entity;  // Producto, Categoria, Usuario, etc.
    
    // 🏭 FACTORY METHOD TEMPLATE
    protected abstract void configurarModoOperacion();
    protected abstract void cargarDatos();
    protected abstract Entity crearEntidadDesdeFormulario();
    
    // 🎯 TEMPLATE METHOD que usa Factory
    public final boolean showDialog() {
        configurarModoOperacion();  // ✅ Factory decide configuración
        
        if (entity != null) {
            cargarDatos();  // ✅ Solo si hay datos existentes
        }
        
        setVisible(true);
        return wasAccepted();
    }
    
    // 🛠️ FACTORY HELPER - Decidir modo según entidad
    protected boolean isEditMode() {
        return entity != null && entity.getId() != null && entity.getId() > 0;
    }
    
    protected boolean isCreateMode() {
        return !isEditMode();
    }
}
```

### **🎭 Concrete Factory Implementation**
```java
public class ProductoModalDLG extends BaseModalDLG {
    
    @Override
    protected void configurarModoOperacion() {
        if (isCreateMode()) {
            // ✅ CONFIGURACIÓN CREATE
            setTitle("🆕 Nuevo Producto");
            btnGuardar.setText("Crear");
            btnGuardar.setIcon(IconFactory.create("add"));
            habilitarCamposCreacion();
        } else {
            // ✅ CONFIGURACIÓN UPDATE
            setTitle("🔄 Editar Producto: " + entity.getNombre());
            btnGuardar.setText("Actualizar");
            btnGuardar.setIcon(IconFactory.edit("edit"));
            habilitarCamposEdicion();
        }
    }
    
    @Override
    protected void cargarDatos() {
        if (entity instanceof Productos) {
            Productos producto = (Productos) entity;
            txtNombre.setText(producto.getNombre());
            spnPrecio.setValue(producto.getPrecio());
            spnStock.setValue(producto.getStock());
        }
    }
    
    @Override
    protected Entity crearEntidadDesdeFormulario() {
        Productos producto = new Productos();
        
        // ✅ Factory preserva ID si existe (UPDATE mode)
        if (isEditMode()) {
            producto.setId(entity.getId());
        }
        // ✅ ID será null para CREATE mode (auto-increment)
        
        producto.setNombre(txtNombre.getText());
        producto.setPrecio((Long) spnPrecio.getValue());
        producto.setStock((Integer) spnStock.getValue());
        
        return producto;
    }
}
```

### **⚙️ Factory para Validaciones**
```java
public class ValidacionFactory {
    
    // 🏭 FACTORY METHOD - Crear validador según modo
    public static IValidator createValidator(ModoOperacion modo, TipoEntidad tipo) {
        switch (modo) {
            case CREATE:
                switch (tipo) {
                    case PRODUCTO:
                        return new ProductoCreateValidator();
                    case CATEGORIA:
                        return new CategoriaCreateValidator();
                }
                break;
                
            case UPDATE:
                switch (tipo) {
                    case PRODUCTO:
                        return new ProductoUpdateValidator();
                    case CATEGORIA:
                        return new CategoriaUpdateValidator();
                }
                break;
        }
        
        throw new IllegalArgumentException("Combinación modo/tipo no soportada");
    }
}

// Uso:
IValidator validator = ValidacionFactory.createValidator(ModoOperacion.CREATE, TipoEntidad.PRODUCTO);
ValidationResult result = validator.validate(producto);
```

---

## ⚠️ **Limitaciones de la Implementación Actual**

### **❌ Factory Method Implícito**
```java
// ❌ No hay una interfaz Factory formal
// La decisión está hardcoded en cada lugar

// ✅ MEJOR DISEÑO:
public interface IEntityDialogFactory<T extends Entity> {
    BaseModalDLG createDialog();
    BaseModalDLG createDialog(T entity);
    BaseModalDLG createDialog(OperationContext context);
}
```

### **❌ Lógica de Decisión Duplicada**
```java
// ❌ La decisión CREATE vs UPDATE se repite en varios lugares
public boolean save(Productos producto) {
    if (producto.getId() == null) {  // ❌ Duplicado
        return create(producto);
    }
    return update(producto);
}

public void configurarDialogo(Productos producto) {
    if (producto.getId() == null) {  // ❌ Duplicado
        setModoCrear();
    } else {
        setModoEditar();
    }
}
```

### **❌ No hay Registry de Factories**
```java
// ❌ Cada Controller maneja sus propios factories
// No hay centralización ni reutilización
```

### **❌ Falta Validación de Parámetros**
```java
// ❌ Los constructors no validan parámetros
public ProductoModalDLG(Productos entity) {
    this.entity = entity;  // ❌ Qué pasa si entity es null?
    // ❌ No valida estado del objeto
}
```

---

## 🚀 **Mejoras Sugeridas**

### **1. Abstract Factory for Dialogs**
```java
public abstract class EntityDialogFactory<T extends Entity> {
    
    // 🏭 FACTORY METHOD TEMPLATE
    public abstract BaseModalDLG createDialog(OperationContext<T> context);
    
    // 🎯 FACTORY METHODS ESPECÍFICOS
    public final BaseModalDLG createForNew() {
        return createDialog(OperationContext.forCreate());
    }
    
    public final BaseModalDLG createForEdit(T entity) {
        return createDialog(OperationContext.forEdit(entity));
    }
    
    public final BaseModalDLG createForView(T entity) {
        return createDialog(OperationContext.forView(entity));
    }
}

public class ProductoDialogFactory extends EntityDialogFactory<Productos> {
    
    @Override
    public BaseModalDLG createDialog(OperationContext<Productos> context) {
        ProductoModalDLG dialog;
        
        switch (context.getOperation()) {
            case CREATE:
                dialog = new ProductoModalDLG();
                break;
            case EDIT:
                dialog = new ProductoModalDLG(context.getEntity());
                break;
            case VIEW:
                dialog = new ProductoModalDLG(context.getEntity());
                dialog.setReadOnlyMode(true);
                break;
            default:
                throw new UnsupportedOperationException("Operation not supported: " + context.getOperation());
        }
        
        return dialog;
    }
}
```

### **2. Factory Registry**
```java
public class DialogFactoryRegistry {
    
    private static final Map<Class<? extends Entity>, EntityDialogFactory<?>> factories = new HashMap<>();
    
    // 🏭 REGISTRO DE FACTORIES
    static {
        register(Productos.class, new ProductoDialogFactory());
        register(Categoria.class, new CategoriaDialogFactory());
        register(Usuario.class, new UsuarioDialogFactory());
    }
    
    public static <T extends Entity> void register(Class<T> entityClass, EntityDialogFactory<T> factory) {
        factories.put(entityClass, factory);
    }
    
    @SuppressWarnings("unchecked")
    public static <T extends Entity> EntityDialogFactory<T> getFactory(Class<T> entityClass) {
        EntityDialogFactory<T> factory = (EntityDialogFactory<T>) factories.get(entityClass);
        if (factory == null) {
            throw new IllegalArgumentException("No factory registered for: " + entityClass.getSimpleName());
        }
        return factory;
    }
    
    // 🎯 FACTORY GENÉRICO
    public static <T extends Entity> BaseModalDLG createDialog(Class<T> entityClass, OperationContext<T> context) {
        return getFactory(entityClass).createDialog(context);
    }
}

// Uso simplificado:
BaseModalDLG dialog = DialogFactoryRegistry.createDialog(Productos.class, OperationContext.forEdit(producto));
```

### **3. Operation Context**
```java
public class OperationContext<T extends Entity> {
    
    private final OperationType operation;
    private final T entity;
    private final Map<String, Object> properties;
    
    private OperationContext(OperationType operation, T entity) {
        this.operation = operation;
        this.entity = entity;
        this.properties = new HashMap<>();
    }
    
    // 🏭 FACTORY METHODS para crear contextos
    public static <T extends Entity> OperationContext<T> forCreate() {
        return new OperationContext<>(OperationType.CREATE, null);
    }
    
    public static <T extends Entity> OperationContext<T> forEdit(T entity) {
        Objects.requireNonNull(entity, "Entity cannot be null for edit operation");
        return new OperationContext<>(OperationType.EDIT, entity);
    }
    
    public static <T extends Entity> OperationContext<T> forView(T entity) {
        Objects.requireNonNull(entity, "Entity cannot be null for view operation");
        return new OperationContext<>(OperationType.VIEW, entity);
    }
    
    // 🎯 BUILDER PATTERN para configuración avanzada
    public OperationContext<T> withTitle(String title) {
        properties.put("title", title);
        return this;
    }
    
    public OperationContext<T> withParent(Component parent) {
        properties.put("parent", parent);
        return this;
    }
    
    public OperationContext<T> withReadOnly(boolean readOnly) {
        properties.put("readOnly", readOnly);
        return this;
    }
    
    // getters...
}

// Uso avanzado:
OperationContext<Productos> context = OperationContext
    .forEdit(producto)
    .withTitle("Editar: " + producto.getNombre())
    .withParent(this)
    .withReadOnly(false);

BaseModalDLG dialog = DialogFactoryRegistry.createDialog(Productos.class, context);
```

### **4. Smart Entity Decision**
```java
public class EntityOperationDecider {
    
    // 🏭 FACTORY METHOD - Decisión inteligente
    public static <T extends Entity> OperationType decideOperation(T entity) {
        if (entity == null) {
            return OperationType.CREATE;
        }
        
        if (entity.getId() == null || entity.getId() <= 0) {
            return OperationType.CREATE;
        }
        
        // ✅ Verificar si existe en BD
        try {
            Repository<T> repo = RepositoryFactory.getRepository(entity.getClass());
            T existing = repo.read(entity.getId());
            return (existing != null) ? OperationType.UPDATE : OperationType.CREATE;
        } catch (Exception e) {
            // ✅ Si hay error, asumir CREATE por seguridad
            return OperationType.CREATE;
        }
    }
    
    // 🎯 FACTORY METHOD con validación automática
    public static <T extends Entity> OperationContext<T> createContextFor(T entity) {
        OperationType operation = decideOperation(entity);
        
        switch (operation) {
            case CREATE:
                return OperationContext.forCreate();
            case UPDATE:
                return OperationContext.forEdit(entity);
            default:
                throw new IllegalStateException("Unexpected operation: " + operation);
        }
    }
}

// Uso:
OperationContext<Productos> context = EntityOperationDecider.createContextFor(producto);
BaseModalDLG dialog = DialogFactoryRegistry.createDialog(Productos.class, context);
```

---

## 📊 **Comparación con Otros Patterns**

| Aspecto | Factory Method | Abstract Factory | Builder | Singleton |
|---------|----------------|------------------|---------|-----------|
| **Propósito** | Creación condicional | Familia de objetos | Construcción compleja | Una instancia |
| **Complejidad** | Baja | Alta | Media | Baja |
| **Flexibilidad** | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐ |
| **En ED03** | ✅ Usado | ❌ No usado | 🔄 Parcial | ✅ Usado |

---

## 🎯 **Casos de Uso Específicos**

### **📝 Formularios Dinámicos**
```java
public class FormularioFactory {
    
    // 🏭 FACTORY METHOD - Crear formulario según tipo de entidad
    public static JPanel createFormFor(Class<? extends Entity> entityClass) {
        switch (entityClass.getSimpleName()) {
            case "Productos":
                return new ProductoFormPanel();
            case "Categoria":
                return new CategoriaFormPanel();
            case "Usuario":
                return new UsuarioFormPanel();
            default:
                return new GenericFormPanel(entityClass);  // ✅ Fallback genérico
        }
    }
}
```

### **🔍 Filtros de Búsqueda**
```java
public class FilterFactory {
    
    // 🏭 FACTORY METHOD - Crear filtros según criterio
    public static Predicate<Productos> createFilter(FiltroTipo tipo, Object valor) {
        switch (tipo) {
            case POR_NOMBRE:
                return p -> p.getNombre().toLowerCase().contains(valor.toString().toLowerCase());
                
            case POR_PRECIO_MIN:
                return p -> p.getPrecio() >= (Long) valor;
                
            case POR_STOCK_BAJO:
                return p -> p.getStock() <= (Integer) valor;
                
            case SIN_STOCK:
                return p -> p.getStock() == 0;
                
            default:
                return p -> true;  // ✅ No filtrar
        }
    }
}

// Uso:
List<Productos> filtered = productos.stream()
    .filter(FilterFactory.createFilter(FiltroTipo.POR_PRECIO_MIN, 1000L))
    .filter(FilterFactory.createFilter(FiltroTipo.SIN_STOCK, null))
    .collect(toList());
```

### **📊 Reportes**
```java
public class ReporteFactory {
    
    // 🏭 FACTORY METHOD - Crear reporte según formato
    public static IReporter createReporter(FormatoReporte formato) {
        switch (formato) {
            case PDF:
                return new PDFReporter();
            case EXCEL:
                return new ExcelReporter();
            case CSV:
                return new CSVReporter();
            case HTML:
                return new HTMLReporter();
            default:
                throw new IllegalArgumentException("Formato no soportado: " + formato);
        }
    }
}
```

---

## 📚 **Enlaces Relacionados**

- [📝 Template Method Pattern](../template-method/) - Factory Method complementa Template Method
- [🔄 Singleton Pattern](../singleton/) - Factory puede usar Singleton internamente
- [🎯 Strategy Pattern](../strategy/) - Factory puede crear diferentes strategies
- [📚 Repository Pattern](../repository/) - Repository usa Factory para decisiones CREATE/UPDATE
- [🏛️ Arquitectura MVC](../../ARQUITECTURA.md) - Factory Methods en Controllers

### **📖 Recursos Adicionales:**
- [Gang of Four - Factory Method Pattern](https://en.wikipedia.org/wiki/Factory_method_pattern)
- [Refactoring Guru - Factory Method](https://refactoring.guru/design-patterns/factory-method)

[← Volver a Patrones](../README.md)