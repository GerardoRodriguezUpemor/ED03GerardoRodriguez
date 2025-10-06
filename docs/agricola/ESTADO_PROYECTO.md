# 🌾 Sistema de Migración de Datos Agrícolas

## 📋 Resumen del Proyecto

Sistema completo para migración y replicación de datos agrícolas desde archivos CSV hacia múltiples bases de datos (MariaDB local, SQLite y MariaDB remoto) usando JDBC y patrones de diseño.

---

## ✅ Componentes Implementados

### 1️⃣ **Entidades del Modelo** (5 clases) ✅
Ubicación: `src/main/java/org/upemor/agricola/model/entity/`

- ✅ **ZonaAgricola.java** - Representa regiones geográficas agrícolas
  - Atributos: id, codigo, nombre, estado, superficieHectareas
  
- ✅ **Cultivo.java** - Tipos de cultivos agrícolas
  - Atributos: id, codigo, nombre, nombreCientifico, tipo, diasCiclo
  
- ✅ **OrigenVolumen.java** - Origen de la producción
  - Atributos: id, codigo, descripcion, tipo
  
- ✅ **CicloAgricola.java** - Períodos de siembra y cosecha
  - Atributos: id, codigo, descripcion, anio, tipoCiclo, fechaInicio, fechaFin
  
- ✅ **Siembra.java** - Registro completo de actividad agrícola (entidad principal)
  - Atributos: id, codigo, zonaAgricolaId, cultivoId, cicloAgricolaId, origenVolumenId,
    fechaSiembra, fechaCosechaEstimada, superficieSembrada, volumenEsperado, volumenReal, estado

**Características:**
- ✅ Todas usan Lombok (@Getter, @Setter, @ToString, @AllArgsConstructor, @NoArgsConstructor)
- ✅ JavaDoc completo en cada clase
- ✅ Comentarios descriptivos en cada atributo

---

### 2️⃣ **Capa de Persistencia - Repositories** (7 clases) ✅
Ubicación: `src/main/java/org/upemor/agricola/model/repository/`

- ✅ **ConexionBD.java** - Singleton para gestión de múltiples conexiones
  - Maneja 3 tipos de conexiones: MariaDB Local, SQLite, MariaDB Remoto
  - Reconexión automática si la conexión está cerrada
  - Métodos: `getInstance()`, `getConexionLocal()`, `getConexionSQLite()`, `getConexionRemota()`
  - Métodos de verificación: `isConexionLocalActiva()`, `isConexionSQLiteActiva()`, `isConexionRemotaActiva()`
  - Método de cierre: `cerrarTodasConexiones()`
  - Método de debugging: `getInfoConexiones()`

- ✅ **BaseRepository<T>** - Repositorio genérico abstracto
  - Implementa patrón Repository + Template Method
  - Operaciones CRUD completas con try-with-resources
  - Métodos: `insertar()`, `consultarPorId()`, `consultarTodos()`, `actualizar()`, `eliminar()`, `contar()`
  - Soporta múltiples bases de datos (parámetro `tipoBD`)

- ✅ **ZonaAgricolaRepository.java** - Repositorio para zonas agrícolas
- ✅ **CultivoRepository.java** - Repositorio para cultivos
- ✅ **OrigenVolumenRepository.java** - Repositorio para orígenes de volumen
- ✅ **CicloAgricolaRepository.java** - Repositorio para ciclos agrícolas
- ✅ **SiembraRepository.java** - Repositorio para siembras

**Características:**
- ✅ Todos extienden `BaseRepository<T>`
- ✅ Implementan métodos abstractos: `mapearEntidad()`, `establecerParametrosInsert()`, `establecerParametrosUpdate()`, etc.
- ✅ Sin memory leaks (try-with-resources en todas las operaciones)
- ✅ Manejo de errores con `System.err`
- ✅ Mensajes informativos con emojis

---

### 3️⃣ **Servicios de Negocio** (1/3 implementados) 🔄
Ubicación: `src/main/java/org/upemor/agricola/service/`

- ✅ **CSVReaderService.java** - Lectura y parseo de archivos CSV
  - Lee CSV línea por línea
  - Parsea y convierte datos en objetos Java
  - Evita duplicados usando mapas
  - Valida integridad de datos
  - Métodos: `leerCSV(String rutaArchivo)`, getters para cada lista de entidades

- ⏳ **MigracionService.java** - PENDIENTE
  - Migrar datos desde CSV a BD local (MariaDB)
  - Insertar datos en orden correcto (dependencias)
  - Transacciones para garantizar integridad

- ⏳ **ReplicaService.java** - PENDIENTE
  - Replicar datos desde BD local a SQLite
  - Replicar datos desde BD local a MariaDB remoto
  - Sincronización de cambios

---

### 4️⃣ **Controladores** (0/1 implementados) ⏳
Ubicación: `src/main/java/org/upemor/agricola/controller/`

- ⏳ **AppController.java** - PENDIENTE
  - Orquesta el flujo completo de migración
  - Métodos: `ejecutarMigracionCompleta()`, `replicarDatos()`, `verificarEstado()`

---

### 5️⃣ **Aplicación Principal** (0/1 implementados) ⏳
Ubicación: `src/main/java/org/upemor/agricola/`

- ⏳ **MainApp.java** - PENDIENTE
  - Clase con método `main()`
  - Inicia el flujo completo
  - Muestra menú o ejecuta proceso automático

---

## 📁 Estructura de Carpetas Creada

```
src/main/java/org/upemor/agricola/
├── model/
│   ├── entity/
│   │   ├── ZonaAgricola.java         ✅
│   │   ├── Cultivo.java               ✅
│   │   ├── OrigenVolumen.java         ✅
│   │   ├── CicloAgricola.java         ✅
│   │   └── Siembra.java               ✅
│   └── repository/
│       ├── ConexionBD.java            ✅
│       ├── BaseRepository.java        ✅
│       ├── ZonaAgricolaRepository.java ✅
│       ├── CultivoRepository.java     ✅
│       ├── OrigenVolumenRepository.java ✅
│       ├── CicloAgricolaRepository.java ✅
│       └── SiembraRepository.java     ✅
├── service/
│   ├── CSVReaderService.java          ✅
│   ├── MigracionService.java          ⏳
│   └── ReplicaService.java            ⏳
├── controller/
│   └── AppController.java             ⏳
└── MainApp.java                       ⏳

src/main/resources/agricola/
└── datos_agricolas.csv                ⏳ (ejemplo)

docs/agricola/
├── README.md                          ⏳
├── DIAGRAMA_CLASES.md                 ⏳
└── GUIA_USO.md                        ⏳
```

---

## 🎯 Patrones de Diseño Implementados

### ✅ 1. Singleton (ConexionBD)
```java
private static ConexionBD instance;

public static ConexionBD getInstance() {
    if (instance == null) {
        synchronized (ConexionBD.class) {
            if (instance == null) {
                instance = new ConexionBD();
            }
        }
    }
    return instance;
}
```

### ✅ 2. Repository Pattern (BaseRepository + específicos)
- Abstrae el acceso a datos
- Cada entidad tiene su repositorio
- Operaciones CRUD uniformes

### ✅ 3. Template Method (BaseRepository)
```java
public abstract class BaseRepository<T> {
    // Métodos abstractos que subclases deben implementar
    protected abstract T mapearEntidad(ResultSet rs);
    protected abstract void establecerParametrosInsert(PreparedStatement stmt, T entidad);
    // ...
    
    // Métodos template que usan los abstractos
    public boolean insertar(T entidad, int tipoBD) {
        // Usa establecerParametrosInsert()
    }
}
```

### ⏳ 4. Factory Method (MigracionService) - PENDIENTE
- Decide estrategia de migración según tipo de BD

### ⏳ 5. Strategy (Replicación) - PENDIENTE
- Diferentes estrategias para SQLite vs MariaDB remoto

---

## 📊 Estado del Proyecto

| Componente | Estado | Progreso |
|------------|--------|----------|
| Entidades (5) | ✅ Completado | 100% |
| Repositories (7) | ✅ Completado | 100% |
| CSVReaderService | ✅ Completado | 100% |
| MigracionService | ⏳ Pendiente | 0% |
| ReplicaService | ⏳ Pendiente | 0% |
| AppController | ⏳ Pendiente | 0% |
| MainApp | ⏳ Pendiente | 0% |
| Bases de Datos | ⏳ Pendiente | 0% |
| Documentación | ⏳ Pendiente | 0% |

**Progreso Total: ~55%**

---

## 🔄 Próximos Pasos

### 1. Completar MigracionService.java
```java
public class MigracionService {
    // Migrar desde CSV a BD local
    public boolean migrarDesdeCSV(String rutaCSV);
    
    // Migrar datos ya cargados
    public boolean migrarZonas(List<ZonaAgricola> zonas);
    public boolean migrarCultivos(List<Cultivo> cultivos);
    // ...
}
```

### 2. Completar ReplicaService.java
```java
public class ReplicaService {
    // Replicar desde BD local a SQLite
    public boolean replicarASQLite();
    
    // Replicar desde BD local a MariaDB remoto
    public boolean replicarARemoto();
    
    // Sincronizar cambios
    public boolean sincronizar();
}
```

### 3. Crear AppController.java
```java
public class AppController {
    private CSVReaderService csvReader;
    private MigracionService migracion;
    private ReplicaService replica;
    
    public void ejecutarMigracionCompleta(String rutaCSV);
    public void verificarEstadoConexiones();
    public void mostrarEstadisticas();
}
```

### 4. Crear MainApp.java
```java
public class MainApp {
    public static void main(String[] args) {
        // Inicializar controlador
        // Ejecutar migración
        // Mostrar resultados
    }
}
```

### 5. Crear Scripts SQL
- `crear_bd_mariadb.sql` - Schema para MariaDB
- `crear_bd_sqlite.sql` - Schema para SQLite
- `datos_ejemplo.csv` - Archivo CSV de prueba

### 6. Crear Documentación
- `README.md` - Guía completa del proyecto
- `DIAGRAMA_CLASES.md` - Diagrama Mermaid
- `GUIA_USO.md` - Instrucciones de uso

---

## 💡 Mejores Prácticas Aplicadas

✅ **Try-with-resources** en todas las operaciones JDBC  
✅ **Singleton thread-safe** con doble verificación  
✅ **Manejo de errores** con System.err y mensajes descriptivos  
✅ **JavaDoc completo** en todas las clases y métodos  
✅ **Lombok** para reducir boilerplate  
✅ **Mensajes informativos** con emojis para mejor UX  
✅ **Reconexión automática** en ConexionBD  
✅ **Sin memory leaks** - Recursos JDBC se cierran correctamente  

---

## 📝 Notas Importantes

1. **Dependencias necesarias en pom.xml:**
   - MariaDB JDBC Driver
   - SQLite JDBC Driver
   - Lombok

2. **Configuración de conexiones:**
   - Ajustar URLs, usuarios y passwords en ConexionBD.java
   - Crear bases de datos antes de ejecutar

3. **Formato del CSV:**
   - 24 columnas separadas por comas
   - Orden específico: zona, cultivo, origen, ciclo, siembra

---

## 👥 Autores
- **Sofia Perez**
- **Gerardo Rodriguez**

**Fecha:** Octubre 2024  
**Versión:** 1.0 (en desarrollo)

---

**Estado actual: Fundamentos sólidos implementados (55%), listos para completar servicios y aplicación principal** 🚀
