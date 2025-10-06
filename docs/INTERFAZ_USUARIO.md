# 🖼️ Interfaz de Usuario - Componentes GUI

[← Volver al README principal](../README.md) | [⚙️ Ver Controladores](CONTROLADORES.md)

## 🎨 Tecnologías de Interfaz

### 🪟 **Swing + FlatLaf**
- **Framework base**: Java Swing (nativo)
- **Look & Feel**: FlatLaf 3.3 (tema moderno estilo macOS)
- **Componentes**: SwingX 1.6.1 (extensiones avanzadas)
- **Diseño**: Componentes redondeados y estética moderna

### 🎯 **Configuración Visual**

**Archivo**: [`src/main/java/org/upemor/ed03/ED03.java`](../src/main/java/org/upemor/ed03/ED03.java)

```java
// Configurar el look and feel de FlatLaf
FlatMacLightLaf.setup();
UIManager.put("Button.arc", 999);        // Botones redondeados
UIManager.put("Component.arc", 999);     // Componentes redondeados  
UIManager.put("ProgressBar.arc", 999);   // Barras de progreso redondeadas
UIManager.put("TextComponent.arc", 999); // Campos de texto redondeados
UIManager.setLookAndFeel(new FlatMacLightLaf());
```

---

## 🏗️ Arquitectura de Vistas

### 📊 **Jerarquía de Componentes**

```
PrincipalDlg (JFrame)
├── JMenuBar
│   └── JMenu "Inventario"
│       └── JMenuItem "Gestionar Productos"
└── JPanel (contenido dinámico)
    └── ProductosDLG (extends BaseDLG)
        ├── Botones de acción
        ├── Campo de búsqueda  
        ├── JTable (productos)
        └── ProductoModalDLG (diálogo modal)
```

---

## 🪟 Ventana Principal

### **📄 PrincipalDlg** (Contenedor Principal)

**Archivo**: [`src/main/java/org/upemor/ed03/view/PrincipalDlg.java`](../src/main/java/org/upemor/ed03/view/PrincipalDlg.java)

#### 🎯 **Responsabilidades**:
- **Ventana raíz** de la aplicación
- **Menú de navegación** principal
- **Contenedor dinámico** para diferentes paneles
- **Gestión de vida útil** de la aplicación

#### 🏗️ **Estructura del Menú**:
```java
JMenuBar menuPrincipal = new JMenuBar();
    JMenu menuInventario = new JMenu("Inventario");
        JMenuItem gestionarProductos = new JMenuItem("Gestionar Productos");
        gestionarProductos.addActionListener(cmd -> cambiarContenido(new ProductosDLG()));
    menuInventario.add(gestionarProductos);
menuPrincipal.add(menuInventario);
```

#### 🔄 **Intercambio Dinámico de Contenido**:
```java
private void cambiarContenido(JPanel nuevoPanel) {
    // Evitar recrear el mismo tipo de panel
    if (panelActual != null && panelActual.getClass() == nuevoPanel.getClass()) {
        return;
    }
    
    this.getContentPane().removeAll();
    panelActual = nuevoPanel;
    this.getContentPane().add(panelActual);
    this.revalidate();
    this.repaint();
}
```

#### ⚙️ **Configuración de Ventana**:
```java
this.setTitle("Sistema de Inventario");
this.setSize(900, 600);
this.setLocationRelativeTo(null);  // Centrar en pantalla
this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
```

---

## 📊 Gestión de Productos

### **📄 ProductosDLG** (Panel Principal de Productos)

**Archivo**: [`src/main/java/org/upemor/ed03/view/Administracion/producto/ProductosDLG.java`](../src/main/java/org/upemor/ed03/view/Administracion/producto/ProductosDLG.java)

#### 🏗️ **Herencia y Estructura**:
```java
public class ProductosDLG extends BaseDLG {
    private ProductosController controller;
    
    public ProductosDLG() {
        super(null, false);  // No modal, sin padre específico
        init();
    }
}
```

#### 📋 **Configuración de Tabla**:
```java
// Configurar columnas de la tabla
modeloTabla.addColumn("ID");
modeloTabla.addColumn("Nombre");  
modeloTabla.addColumn("Precio");
modeloTabla.addColumn("Stock");
```

#### 🔍 **Funcionalidad de Búsqueda**:
```java
@Override
protected void eventoBotonBuscar() {
    try {
        // Limpiar tabla existente
        while (modeloTabla.getRowCount() > 0) {
            modeloTabla.removeRow(0);
        }

        String textoBusqueda = tfBuscar.getText().trim();
        List<Productos> productos;
        
        // Búsqueda condicional
        if (!textoBusqueda.isEmpty()) {
            productos = controller.searchByName(textoBusqueda);  // Filtrado
        } else {
            productos = controller.getAll();                    // Todos
        }

        // Poblar tabla con resultados
        for (Productos producto : productos) {
            Object[] datos = {
                producto.getId(),
                producto.getNombre(), 
                producto.getPrecio(),
                producto.getStock()
            };
            modeloTabla.addRow(datos);
        }
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, 
            "Error al buscar productos: " + ex.getMessage(), 
            "Error", JOptionPane.ERROR_MESSAGE);
    }
}
```

#### 🗑️ **Eliminación Segura**:
```java
@Override
protected void eventoBotonEliminar() {
    try {
        long ID = seleccionarID();
        if (ID <= 0) {
            JOptionPane.showMessageDialog(this, 
                "Debe seleccionar un producto para eliminar", 
                "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Confirmación del usuario
        int confirmacion = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro de eliminar el producto seleccionado?", 
            "Confirmar Eliminación", 
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirmacion == JOptionPane.YES_OPTION) {
            boolean eliminado = controller.delete(ID);
            if (eliminado) {
                JOptionPane.showMessageDialog(this, 
                    "Producto eliminado correctamente", 
                    "Información", JOptionPane.INFORMATION_MESSAGE);
                eventoBotonBuscar(); // Refrescar tabla
            }
        }
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, 
            "Error al eliminar producto: " + ex.getMessage(), 
            "Error", JOptionPane.ERROR_MESSAGE);
    }
}
```

#### ✏️ **Edición de Productos**:
```java
@Override
protected void eventoBotonEditar() {
    try {
        long ID = seleccionarID();
        if (ID <= 0) {
            JOptionPane.showMessageDialog(this, 
                "Debe seleccionar un producto para editar");
            return;
        }

        // Abrir diálogo modal para edición
        new ProductoModalDLG(
            ED03.getPrincipalDlg(),  // Padre
            true,                    // Modal
            ID                       // ID a editar
        );

        // Refrescar tabla después del diálogo
        eventoBotonBuscar();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, 
            "Error al editar producto: " + ex.getMessage());
    }
}
```

#### ➕ **Creación de Productos**:
```java
@Override
protected void eventoBotonAgregar() {
    try {
        // Abrir diálogo modal para nuevo producto
        new ProductoModalDLG(
            ED03.getPrincipalDlg(),  // Padre
            true                     // Modal, sin ID (nuevo)
        );

        // Refrescar tabla después del diálogo
        eventoBotonBuscar();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, 
            "Error al agregar producto: " + ex.getMessage());
    }
}
```

---

## 💬 Diálogos Modales

### **📄 ProductoModalDLG** (Crear/Editar Producto)

**Archivo**: [`src/main/java/org/upemor/ed03/view/Administracion/producto/ProductoModalDLG.java`](../src/main/java/org/upemor/ed03/view/Administracion/producto/ProductoModalDLG.java)

> **Nota**: Aunque el archivo no está visible en la estructura actual, se referencia en el código de `ProductosDLG.java`

#### 🎯 **Modos de Operación**:

**1. Modo Creación**:
```java
// Constructor para nuevo producto
new ProductoModalDLG(parentFrame, true);
```

**2. Modo Edición**:
```java
// Constructor para editar producto existente
new ProductoModalDLG(parentFrame, true, productId);
```

#### 🔧 **Características Esperadas**:
- **Campos de entrada** para nombre, precio y stock
- **Validaciones en tiempo real** 
- **Botones** Guardar/Cancelar
- **Carga automática** de datos en modo edición
- **Cierre automático** después de guardar

---

## 🛠️ Componentes Base Reutilizables

### **📄 BaseDLG** (Panel Base)

**Archivo**: [`src/main/java/org/upemor/ed03/view/Tools/BaseDLG.java`](../src/main/java/org/upemor/ed03/view/Tools/BaseDLG.java)

#### 🎨 **Patrón Template Method para Vistas**:

```java
public abstract class BaseDLG extends JPanel {
    // Componentes comunes
    protected JTextField tfBuscar;
    protected JButton btnBuscar;
    protected JButton btnAgregar;
    protected JButton btnEditar;
    protected JButton btnEliminar;
    protected JTable tabla;
    protected DefaultTableModel modeloTabla;
    protected JLabel lbBuscar;
    
    // Métodos abstractos que deben implementar las subclases
    protected abstract void eventoBotonBuscar();
    protected abstract void eventoBotonAgregar();
    protected abstract void eventoBotonEditar();
    protected abstract void eventoBotonEliminar();
    
    // Método común para obtener ID seleccionado
    protected long seleccionarID() {
        int filaSeleccionada = tabla.getSelectedRow();
        if (filaSeleccionada >= 0) {
            return (Long) modeloTabla.getValueAt(filaSeleccionada, 0);
        }
        return -1;
    }
}
```

### **📄 BaseModalDLG** (Diálogo Base)

**Archivo**: [`src/main/java/org/upemor/ed03/view/Tools/BaseModalDLG.java`](../src/main/java/org/upemor/ed03/view/Tools/BaseModalDLG.java)

#### 🎯 **Funcionalidad Base para Modales**:
- **Configuración común** de diálogos modales
- **Botones estándar** (Aceptar/Cancelar)
- **Gestión de eventos** base
- **Validación y cierre** automático

---

## 🎨 Flujo de Interacción del Usuario

### 📊 **Navegación Principal**

```mermaid
graph TD
    A[Usuario inicia app] --> B[PrincipalDlg]
    B --> C[Menú: Inventario]
    C --> D[Gestionar Productos]
    D --> E[ProductosDLG]
    E --> F[Tabla de productos]
```

### 🔍 **Flujo de Búsqueda**

```mermaid
graph TD
    A[Usuario en ProductosDLG] --> B{¿Escribe en búsqueda?}
    B -->|Sí| C[Filtrar por nombre]
    B -->|No| D[Mostrar todos]
    C --> E[controller.searchByName()]
    D --> F[controller.getAll()]
    E --> G[Actualizar tabla]
    F --> G
    G --> H[Mostrar resultados]
```

### ✏️ **Flujo de Edición**

```mermaid
graph TD
    A[Usuario selecciona fila] --> B[Clic en Editar]
    B --> C[Validar selección]
    C -->|Válida| D[Abrir ProductoModalDLG]
    C -->|Inválida| E[Mostrar advertencia]
    D --> F[Cargar datos existentes]
    F --> G[Usuario modifica]
    G --> H[Clic Guardar]
    H --> I[Validar datos]
    I -->|Válidos| J[controller.save()]
    I -->|Inválidos| K[Mostrar error]
    J --> L[Cerrar diálogo]
    L --> M[Refrescar tabla]
```

### ➕ **Flujo de Creación**

```mermaid
graph TD
    A[Usuario en ProductosDLG] --> B[Clic en Agregar]
    B --> C[Abrir ProductoModalDLG]
    C --> D[Campos vacíos]
    D --> E[Usuario llena datos]
    E --> F[Clic Guardar]
    F --> G[Validar datos]
    G -->|Válidos| H[controller.save()]
    G -->|Inválidos| I[Mostrar errores]
    H --> J[Cerrar diálogo]
    J --> K[Refrescar tabla]
```

---

## 🎯 Características de UX/UI

### ✅ **Usabilidad**

#### **1. Feedback Visual Inmediato**:
- **Mensajes de confirmación** para operaciones exitosas
- **Alertas de error** con descripción clara
- **Confirmación de eliminación** para evitar accidentes

#### **2. Navegación Intuitiva**:
- **Menú organizado** por funcionalidad
- **Botones claramente etiquetados**
- **Tabla interactiva** con selección visual

#### **3. Gestión de Estados**:
- **Validación de selección** antes de operaciones
- **Carga automática de datos** en modo edición
- **Actualización automática** después de cambios

### ✅ **Accesibilidad**

#### **1. Manejo de Errores Robusto**:
```java
try {
    // Operación que puede fallar
} catch (Exception ex) {
    JOptionPane.showMessageDialog(this, 
        "Error específico: " + ex.getMessage(), 
        "Título Claro", 
        JOptionPane.ERROR_MESSAGE);
}
```

#### **2. Validación Preventiva**:
- **Verificación de selecciones** antes de operaciones
- **Campos obligatorios** claramente marcados
- **Mensajes descriptivos** para errores de validación

#### **3. Confirmaciones de Seguridad**:
- **Diálogo de confirmación** para eliminaciones
- **Feedback visual** para operaciones exitosas
- **Opciones de cancelación** en todas las operaciones

---

## 🎨 Personalización Visual

### 🎯 **Tema FlatLaf**

#### **Ventajas del Look & Feel Moderno**:
- **Apariencia consistente** con sistemas operativos modernos
- **Componentes redondeados** para estética suave
- **Colores y tipografía** optimizados para legibilidad
- **Escalado automático** para diferentes resoluciones

#### **Configuración de Componentes**:
```java
UIManager.put("Button.arc", 999);        // Botones completamente redondeados
UIManager.put("Component.arc", 999);     // Esquinas redondeadas en general
UIManager.put("TextComponent.arc", 999); // Campos de texto redondeados
```

### 📊 **Responsividad**

#### **Diseño Adaptable**:
- **Ventana redimensionable** (900x600 inicial)
- **Tabla con scroll** automático
- **Componentes que se ajustan** al tamaño de ventana
- **Centrado automático** en la pantalla

---

## 🔧 Extensibilidad de la Interfaz

### ➕ **Agregar Nuevos Paneles**

**1. Crear nueva clase que extienda BaseDLG**:
```java
public class CategoriasBlg extends BaseDLG {
    @Override
    protected void eventoBotonBuscar() { /* implementar */ }
    // ... otros métodos
}
```

**2. Agregar al menú principal**:
```java
JMenuItem gestionarCategorias = new JMenuItem("Gestionar Categorías");
gestionarCategorias.addActionListener(cmd -> cambiarContenido(new CategoriasDLG()));
menuInventario.add(gestionarCategorias);
```

### 🔧 **Personalizar Componentes**

**Modificar BaseDLG para nuevas funcionalidades**:
```java
// Agregar nuevo botón común
protected JButton btnExportar;

// Agregar nuevo evento abstracto
protected abstract void eventoBotonExportar();
```

---

## 📚 Enlaces Relacionados

- [🏛️ Arquitectura](ARQUITECTURA.md) - Patrón MVC y organización
- [⚙️ Controladores](CONTROLADORES.md) - Integración con lógica de negocio
- [🗃️ Modelo de Datos](MODELO_DATOS.md) - Entidades mostradas en vistas
- [🚀 Instalación](INSTALACION.md) - Configuración del entorno GUI

[← Volver al README principal](../README.md)