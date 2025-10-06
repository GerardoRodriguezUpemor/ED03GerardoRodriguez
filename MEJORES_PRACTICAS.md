# 📖 Guía de Mejores Prácticas - Proyecto ED03

Esta guía documenta las mejores prácticas implementadas en el proyecto ED03 después de la refactorización completa. Sigue estas prácticas para mantener la calidad del código.

---

## 🔐 1. Gestión de Recursos JDBC

### ✅ CORRECTO: Usar try-with-resources
```java
public E read(long id) throws Exception {
    String query = "SELECT * FROM " + nombreTabla + " WHERE id = ?";
    try (PreparedStatement statement = myConnection.conectar().prepareStatement(query)) {
        statement.setLong(1, id);
        try (ResultSet rs = statement.executeQuery()) {
            E obj = null;
            while(rs.next()) {
                obj = mappingObject(rs);
            }
            return obj;
        }
    } catch (Exception e) {
        System.err.println("❌ Error en " + this.getClass().getSimpleName() + ".read(): " + e.getMessage());
        throw e;
    }
}
```

### ❌ INCORRECTO: No cerrar recursos
```java
// ⚠️ NUNCA HAGAS ESTO - MEMORY LEAK
public E read(long id) throws Exception {
    PreparedStatement statement = myConnection.conectar().prepareStatement(query);
    ResultSet rs = statement.executeQuery();
    // ❌ statement y rs nunca se cierran
    return obj;
}
```

**Por qué:**
- PreparedStatement y ResultSet consumen memoria del sistema
- Sin cerrarlos, causas memory leaks que degradan el rendimiento
- try-with-resources garantiza cierre automático incluso si hay excepciones

---

## 🎯 2. Validaciones de Negocio

### ✅ CORRECTO: Validaciones descriptivas
```java
@Override
protected boolean validate(Productos obj) throws Exception {
    if (obj == null) {
        throw new Exception("❌ El producto no puede ser nulo");
    }
    if (obj.getNombre() == null || obj.getNombre().trim().isEmpty()) {
        throw new Exception("❌ El nombre del producto no puede estar vacío");
    }
    if (obj.getPrecio() < 0) {
        throw new Exception("❌ El precio del producto no puede ser negativo (valor: " + obj.getPrecio() + ")");
    }
    if (obj.getStock() < 0) {
        throw new Exception("❌ El stock del producto no puede ser negativo (valor: " + obj.getStock() + ")");
    }
    return true;
}
```

### ❌ INCORRECTO: Validaciones genéricas
```java
// ⚠️ NO HAGAS ESTO - Mensaje poco útil
@Override
protected boolean validate(Productos obj) throws Exception {
    if (obj.getPrecio() < 0) {
        throw new Exception("Precio inválido");  // ❌ ¿Qué valor era inválido?
    }
    return true;
}
```

**Por qué:**
- Los mensajes descriptivos facilitan el debugging
- Incluir el valor inválido ayuda a identificar el problema rápidamente
- Los emojis mejoran la legibilidad en logs

---

## 🚨 3. Manejo de Errores

### ✅ CORRECTO: System.err con contexto
```java
public List<E> getAll() throws Exception {
    try {
        return repository.readAll();
    } catch (Exception e) {
        System.err.println("❌ Error en " + this.getClass().getSimpleName() 
            + ".getAll(): " + e.getMessage());
        throw e;
    }
}
```

### ❌ INCORRECTO: System.out o printStackTrace
```java
// ⚠️ NO HAGAS ESTO
public List<E> getAll() throws Exception {
    try {
        return repository.readAll();
    } catch (Exception e) {
        System.out.println("Error");  // ❌ No da contexto, usa out en lugar de err
        e.printStackTrace();          // ❌ Imprime stack trace completo innecesariamente
        throw e;
    }
}
```

**Por qué:**
- `System.err` es el stream estándar para errores (rojo en consola)
- `System.out` es para mensajes informativos normales
- Incluir clase y método facilita localizar el error
- printStackTrace() es verboso y no es profesional en producción

---

## 💾 4. Gestión de Conexiones

### ✅ CORRECTO: Verificar estado antes de usar
```java
public Connection conectar() throws SQLException {
    if (myConnection == null || myConnection.isClosed()) {
        System.out.println("🔌 Reconectando a la base de datos...");
        myConnection = DriverManager.getConnection(stringConnection);
        System.out.println("✅ Conexión establecida exitosamente");
    }
    return myConnection;
}

public boolean isConectado() {
    try {
        return myConnection != null && !myConnection.isClosed();
    } catch (Exception e) {
        System.err.println("⚠️ Error al verificar conexión: " + e.getMessage());
        return false;
    }
}
```

### ❌ INCORRECTO: Asumir que la conexión está activa
```java
// ⚠️ NO HAGAS ESTO
public Connection conectar() throws SQLException {
    if (myConnection == null) {
        myConnection = DriverManager.getConnection(stringConnection);
    }
    // ❌ No verifica si la conexión se cerró (isClosed)
    return myConnection;
}
```

**Por qué:**
- Las conexiones pueden cerrarse por timeout, problemas de red, etc.
- Verificar `isClosed()` previene SQLExceptions
- Reconectar automáticamente mejora la robustez

---

## 🏭 5. Factory Method Pattern

### ✅ CORRECTO: Método save() inteligente
```java
public boolean save(E obj) throws Exception {
    if (obj.getId() == 0) {
        return create(obj);  // Nuevo registro
    } else {
        return update(obj);  // Registro existente
    }
}
```

**Uso en UI:**
```java
// ✅ Simple y claro
Productos producto = new Productos();
producto.setNombre("Laptop");
producto.setPrecio(15000);
producto.setStock(10);
controller.save(producto);  // Decide automáticamente CREATE

// Edición
Productos producto = controller.getById(1);
producto.setPrecio(14000);
controller.save(producto);  // Decide automáticamente UPDATE
```

### ❌ INCORRECTO: Decisión manual en UI
```java
// ⚠️ NO HAGAS ESTO
if (ID > 0) {
    controller.update(producto);
} else {
    controller.create(producto);
}
// ❌ Lógica de negocio en la UI
```

**Por qué:**
- La UI no debería tomar decisiones de lógica de negocio
- save() encapsula la decisión CREATE vs UPDATE
- Reduce duplicación de código
- Más fácil de mantener

---

## 📝 6. Documentación JavaDoc

### ✅ CORRECTO: JavaDoc completo
```java
/**
 * Busca productos cuyo nombre contenga el texto especificado (búsqueda parcial con LIKE).
 * Permite buscar productos de forma flexible sin necesidad de coincidir exactamente.
 * 
 * @param nombre Texto a buscar en el nombre (puede ser parcial, ej: "Lap" encuentra "Laptop")
 * @return Lista de productos que contienen el texto en su nombre, vacía si no hay coincidencias
 * @throws Exception Si ocurre un error durante la consulta
 */
public List<Productos> searchByName(String nombre) throws Exception {
    // ...
}
```

### ❌ INCORRECTO: Sin documentación
```java
// ⚠️ NO HAGAS ESTO
public List<Productos> searchByName(String nombre) throws Exception {
    // ❌ Sin JavaDoc, no se sabe qué hace ni cómo usarlo
}
```

**Por qué:**
- JavaDoc se muestra en el IDE al usar el método
- Documenta parámetros, retornos y excepciones
- Facilita el mantenimiento por otros desarrolladores
- Es el estándar profesional en Java

---

## 🎨 7. Mensajes de Usuario en UI

### ✅ CORRECTO: Mensajes contextuales con emojis
```java
if (tfNombre.getText().trim().isEmpty()) {
    JOptionPane.showMessageDialog(this, 
        "⚠️ El nombre del producto es obligatorio", 
        "Validación - Campo Requerido", 
        JOptionPane.WARNING_MESSAGE);
    tfNombre.requestFocus();  // ✅ Enfoca el campo con error
    return;
}

// Mensaje de éxito detallado
JOptionPane.showMessageDialog(this, 
    "✅ Producto actualizado correctamente\n\n" +
    "Nombre: " + producto.getNombre() + "\n" +
    "Precio: $" + producto.getPrecio() + "\n" +
    "Stock: " + producto.getStock(), 
    "Operación Exitosa", 
    JOptionPane.INFORMATION_MESSAGE);
```

### ❌ INCORRECTO: Mensajes genéricos
```java
// ⚠️ NO HAGAS ESTO
JOptionPane.showMessageDialog(this, "Error", "Error", JOptionPane.ERROR_MESSAGE);
// ❌ No dice qué error ni cómo resolverlo
```

**Por qué:**
- Los usuarios necesitan saber qué está mal y cómo arreglarlo
- Los emojis mejoran la experiencia visual
- Detallar el resultado da confianza al usuario
- Enfocar el campo con error guía al usuario

---

## 🔄 8. Template Method Pattern

### ✅ CORRECTO: Métodos abstractos en clase base
```java
public abstract class Repository<E extends Entity> {
    
    // ✅ Template Method: define el algoritmo
    public boolean create(E obj) throws Exception {
        String query = "INSERT INTO " + nombreTabla + " VALUES (...)";
        try (PreparedStatement statement = myConnection.conectar().prepareStatement(query)) {
            setStatementParameters(statement, obj, true);  // Delega a subclase
            int result = statement.executeUpdate();
            return result > 0;
        }
    }
    
    // ✅ Método abstracto: debe ser implementado por subclases
    protected abstract void setStatementParameters(PreparedStatement statement, E obj, boolean objNew) throws Exception;
}
```

### En la subclase:
```java
public class ProductosRepository extends Repository<Productos> {
    
    @Override
    protected void setStatementParameters(PreparedStatement statement, Productos obj, boolean objNew) throws Exception {
        if (!objNew) {
            statement.setLong(1, obj.getId());
            statement.setString(2, obj.getNombre());
            statement.setLong(3, obj.getPrecio());
            statement.setInt(4, obj.getStock());
        } else {
            statement.setString(1, obj.getNombre());
            statement.setLong(2, obj.getPrecio());
            statement.setInt(3, obj.getStock());
        }
    }
}
```

**Por qué:**
- Elimina duplicación de código CRUD
- Cada entidad solo implementa su lógica específica
- Facilita agregar nuevas entidades
- Mantiene consistencia en toda la aplicación

---

## 🧪 9. Validaciones Tempranas

### ✅ CORRECTO: Validar en controller antes de repository
```java
public boolean save(E obj) throws Exception {
    if (validate(obj)) {  // ✅ Valida primero
        if (obj.getId() == 0) {
            return repository.create(obj);
        }
        return repository.update(obj);
    }
    return false;
}
```

### ❌ INCORRECTO: Validar solo en UI o en repository
```java
// ⚠️ NO HAGAS ESTO
public boolean save(E obj) throws Exception {
    // ❌ Sin validación en controller
    return repository.create(obj);
}
```

**Por qué:**
- Las validaciones deben estar en el controller (capa de negocio)
- No confiar en validaciones solo de UI (pueden bypasearse)
- No sobrecargar el repository con lógica de negocio
- Permite reutilizar validaciones desde diferentes UIs

---

## 📊 10. Patrones de Nomenclatura

### ✅ CORRECTO: Nombres descriptivos
```java
// Clases
public class ProductosController extends Controller<ProductosRepository, Productos>
public class ProductosRepository extends Repository<Productos>
public class ProductoModalDLG extends BaseModelDLG
public class ProductosDLG extends BaseDLG

// Métodos
public List<Productos> searchByName(String nombre)  // ✅ Claro qué hace
public boolean isConectado()                        // ✅ Verbo + estado
public E mappingObject(ResultSet rs)                // ✅ Indica transformación

// Variables
String textoBusqueda = tfBuscar.getText().trim();   // ✅ Descriptivo
List<Productos> productos = new LinkedList<>();     // ✅ Plural para listas
```

### ❌ INCORRECTO: Nombres abreviados o confusos
```java
// ⚠️ NO HAGAS ESTO
public class ProdCtrl                               // ❌ Abreviado
public List<Productos> buscar(String n)             // ❌ Parámetro no descriptivo
String txt = tf.getText();                          // ❌ Abreviado
```

**Por qué:**
- Los nombres largos son más claros que los cortos
- El autocompletado del IDE hace que escribir sea rápido
- El código se lee más veces de las que se escribe
- Facilita el mantenimiento

---

## 🎓 Resumen de Principios SOLID Aplicados

1. **Single Responsibility Principle (SRP)**
   - Repository: solo acceso a datos
   - Controller: solo lógica de negocio
   - UI: solo presentación

2. **Open/Closed Principle (OCP)**
   - Repository<E> abierto a extensión (nuevas entidades)
   - Cerrado a modificación (CRUD no cambia)

3. **Liskov Substitution Principle (LSP)**
   - Cualquier Repository<E> puede usarse donde se espere la clase base
   - Cualquier Entity puede usarse en Repository<Entity>

4. **Interface Segregation Principle (ISP)**
   - Métodos abstractos pequeños y específicos
   - No obligar a implementar métodos innecesarios

5. **Dependency Inversion Principle (DIP)**
   - Controller depende de abstracciones (Repository<E>)
   - No depende de implementaciones concretas

---

## 📚 Referencias

- [Oracle Java Documentation](https://docs.oracle.com/en/java/)
- [Effective Java (Joshua Bloch)](https://www.oreilly.com/library/view/effective-java/9780134686097/)
- [Design Patterns (Gang of Four)](https://en.wikipedia.org/wiki/Design_Patterns)
- [Clean Code (Robert C. Martin)](https://www.oreilly.com/library/view/clean-code-a/9780136083238/)

---

## ✅ Checklist de Revisión de Código

Antes de hacer commit, verifica:

- [ ] ¿Usé try-with-resources para todos los recursos JDBC?
- [ ] ¿Mis mensajes de error usan System.err y tienen contexto?
- [ ] ¿Agregué JavaDoc a métodos públicos y clases?
- [ ] ¿Mis validaciones tienen mensajes descriptivos?
- [ ] ¿Los mensajes de UI son claros y amigables?
- [ ] ¿Seguí los patrones de nomenclatura del proyecto?
- [ ] ¿El código compila sin warnings?
- [ ] ¿Probé el código manualmente?
- [ ] ¿Documenté decisiones importantes en comentarios?
- [ ] ¿Revisé que no hay código comentado innecesario?

---

**¡Sigue estas prácticas y tu código será profesional y mantenible! 🚀**
