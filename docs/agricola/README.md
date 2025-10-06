# 🌾 Sistema de Migración de Datos Agrícolas

**Proyecto:** Sistema de migración y replicación de datos agrícolas desde CSV a múltiples bases de datos  
**Autores:** Sofia Perez & Gerardo Rodriguez  
**Fecha:** Octubre 2025

---

## 📋 Descripción del Proyecto

Sistema Java profesional para migrar datos agrícolas desde archivos CSV hacia múltiples bases de datos (MariaDB local, SQLite, MariaDB remoto), implementando patrones de diseño y buenas prácticas de desarrollo.

### 🎯 Objetivos

- Leer y parsear archivos CSV con datos de siembras agrícolas (35,000+ registros)
- Migrar datos a tres bases de datos diferentes
- Implementar replicación entre bases de datos
- Aplicar patrones de diseño profesionales
- Gestionar conexiones JDBC de forma eficiente

---

## 🏗️ Arquitectura del Sistema

### Patrón Layered Architecture (Capas)

```
┌─────────────────────────────────────────┐
│         MainApp (Aplicación)            │
├─────────────────────────────────────────┤
│      AppController (Controlador)        │
├─────────────────────────────────────────┤
│  CSVReader │ MigracionService │         │
│            │ ReplicaService    │         │
│           (Servicios)                   │
├─────────────────────────────────────────┤
│    ZonaAgricolaRepository │ ...         │
│    BaseRepository (Template Method)     │
│          (Repositorios)                 │
├─────────────────────────────────────────┤
│  ConexionBD (Singleton - Conexiones)    │
├─────────────────────────────────────────┤
│  ZonaAgricola │ Cultivo │ Siembra │ ... │
│              (Entidades)                │
└─────────────────────────────────────────┘
```

### 🎨 Patrones de Diseño Implementados

| Patrón | Ubicación | Propósito |
|--------|-----------|-----------|
| **Singleton** | `ConexionBD` | Gestión única de conexiones a BD |
| **Repository** | `BaseRepository` + específicos | Abstracción de acceso a datos |
| **Template Method** | `BaseRepository` | Definir flujo CRUD, delegar detalles |
| **Factory Method** | `MigracionService` | Crear repositorios según tipo de entidad |
| **Strategy** | `ReplicaService` | Seleccionar estrategia de replicación |

### Diagrama de Clases

```mermaid
classDiagram
    class MainApp {
        +main(String[] args)
    }

    class AppController {
        -csvReader: CSVReader
        -migracion: MigracionService
        -replica: ReplicaService
        +ejecutarMigracion(String csvPath)
        +ejecutarReplica()
    }

    class CSVReader {
        -zonasAgricolas: List~ZonaAgricola~
        -cultivos: List~Cultivo~
        -origenes: List~OrigenVolumen~
        -ciclos: List~CicloAgricola~
        -siembras: List~Siembra~
        +leerCSV(String ruta)
        +getZonasAgricolas()
        +getCultivos()
        +getOrigenes()
        +getCiclosAgricolas()
        +getSiembras()
    }

    class MigracionService {
        -conexionBD: ConexionBD
        +migrar(List~T~ entidades, Class~T~ clase, int tipoBD)
        -getRepository(Class~T~ clase)
    }

    class ReplicaService {
        -conexionBD: ConexionBD
        +replicar(ReplicaStrategy estrategia)
    }

    class ConexionBD {
        -instance: ConexionBD
        -conexionLocal: Connection
        -conexionSQLite: Connection
        -conexionRemota: Connection
        +getInstance()
        +obtenerConexion(int tipo)
        +cerrarTodasConexiones()
    }

    class BaseRepository~T~ {
        #conexionBD: ConexionBD
        #nombreTabla: String
        +insertar(T entidad, int tipoBD)
        +consultarPorId(long id, int tipoBD)
        +consultarTodos(int tipoBD)
        +actualizar(T entidad, int tipoBD)
        +eliminar(long id, int tipoBD)
        +contar(int tipoBD)
        +save(T entidad, int tipoBD)
        +findAll(int tipoBD)
        #mapearEntidad(ResultSet rs)*
        #establecerParametrosInsert()*
        #establecerParametrosUpdate()*
    }

    class ZonaAgricola {
        -id: long
        -codigo: String
        -nombre: String
        -estado: String
        -superficieHectareas: double
    }
    
    class Cultivo {
        -id: long
        -codigo: String
        -nombre: String
        -nombreCientifico: String
        -tipo: String
        -diasCiclo: int
    }
    
    class OrigenVolumen {
        -id: long
        -codigo: String
        -descripcion: String
        -tipo: String
    }
    
    class CicloAgricola {
        -id: long
        -codigo: String
        -descripcion: String
        -anio: int
        -tipoCiclo: String
        -fechaInicio: String
        -fechaFin: String
    }
    
    class Siembra {
        -id: long
        -codigo: String
        -zonaAgricolaId: long
        -cultivoId: long
        -cicloAgricolaId: long
        -origenVolumenId: long
        -fechaSiembra: String
        -fechaCosechaEstimada: String
        -superficieSembrada: double
        -volumenEsperado: double
        -volumenReal: Double
        -estado: String
    }

    class ZonaAgricolaRepository {
        +mapearEntidad(ResultSet rs)
        +establecerParametrosInsert()
        +establecerParametrosUpdate()
    }
    
    class CultivoRepository {
        +mapearEntidad(ResultSet rs)
        +establecerParametrosInsert()
        +establecerParametrosUpdate()
    }
    
    class OrigenVolumenRepository {
        +mapearEntidad(ResultSet rs)
        +establecerParametrosInsert()
        +establecerParametrosUpdate()
    }
    
    class CicloAgricolaRepository {
        +mapearEntidad(ResultSet rs)
        +establecerParametrosInsert()
        +establecerParametrosUpdate()
    }
    
    class SiembraRepository {
        +mapearEntidad(ResultSet rs)
        +establecerParametrosInsert()
        +establecerParametrosUpdate()
    }

    MainApp --> AppController
    AppController --> CSVReaderService
    AppController --> MigracionService
    AppController --> ReplicaService

    MigracionService --> ConexionBD
    ReplicaService --> ConexionBD

    MigracionService --> ZonaAgricolaRepository
    MigracionService --> CultivoRepository
    MigracionService --> OrigenVolumenRepository
    MigracionService --> CicloAgricolaRepository
    MigracionService --> SiembraRepository

    ZonaAgricolaRepository --|> BaseRepository
    CultivoRepository --|> BaseRepository
    OrigenVolumenRepository --|> BaseRepository
    CicloAgricolaRepository --|> BaseRepository
    SiembraRepository --|> BaseRepository

    BaseRepository --> ConexionBD

    CSVReaderService --> ZonaAgricola
    CSVReaderService --> Cultivo
    CSVReaderService --> OrigenVolumen
    CSVReaderService --> CicloAgricola
    CSVReaderService --> Siembra

    Siembra --> ZonaAgricola : "referencia"
    Siembra --> Cultivo : "referencia"
    Siembra --> OrigenVolumen : "referencia"
    Siembra --> CicloAgricola : "referencia"
```

---

## 🎨 Patrones de Diseño Implementados

### 1️⃣ Singleton (ConexionBD)
**Propósito:** Garantizar una única instancia del gestor de conexiones.

```java
public class ConexionBD {
    private static ConexionBD instance;
    
    private ConexionBD() { }
    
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
}
```

**Ventajas:**
- ✅ Control centralizado de conexiones
- ✅ Evita múltiples conexiones innecesarias
- ✅ Thread-safe con doble verificación

---

### 2️⃣ Repository Pattern
**Propósito:** Abstraer el acceso a datos y separar lógica de negocio de persistencia.

```java
public abstract class BaseRepository<T> {
    protected abstract T mapearEntidad(ResultSet rs);
    public boolean insertar(T entidad, int tipoBD) { }
    public T consultarPorId(long id, int tipoBD) { }
    // ...
}
```

**Ventajas:**
- ✅ Cada entidad tiene su repositorio dedicado
- ✅ Operaciones CRUD uniformes
- ✅ Fácil cambiar implementación de persistencia

---

### 3️⃣ Template Method Pattern
**Propósito:** Definir el esqueleto de un algoritmo, delegando pasos específicos a subclases.

```java
public abstract class BaseRepository<T> {
    // Template method
    public boolean insertar(T entidad, int tipoBD) {
        String sql = construirSQLInsert();  // Abstracto
        try (PreparedStatement stmt = conexion.prepareStatement(sql)) {
            establecerParametrosInsert(stmt, entidad);  // Abstracto
            return stmt.executeUpdate() > 0;
        }
    }
    
    // Métodos abstractos (subclases implementan)
    protected abstract String construirSQLInsert();
    protected abstract void establecerParametrosInsert(PreparedStatement stmt, T entidad);
}
```

**Ventajas:**
- ✅ Elimina duplicación de código CRUD
- ✅ Cada repositorio solo implementa su lógica específica
- ✅ Consistencia en todas las operaciones

---

### 4️⃣ Factory Method Pattern (en MigracionService)
**Propósito:** Decidir qué estrategia de migración usar según el tipo de BD.

```java
public class MigracionService {
    public boolean migrar(List<T> datos, int tipoBD) {
        // Factory Method: decide estrategia según tipoBD
        switch (tipoBD) {
            case ConexionBD.MARIADB_LOCAL:
                return migrarMariaDB(datos);
            case ConexionBD.SQLITE:
                return migrarSQLite(datos);
            case ConexionBD.MARIADB_REMOTO:
                return migrarRemoto(datos);
        }
    }
}
```

---

### 5️⃣ Strategy Pattern (en ReplicaService)
**Propósito:** Definir diferentes estrategias de replicación según el destino.

```java
public class ReplicaService {
    public boolean replicar(int tipoBDDestino) {
        // Strategy: usa diferentes estrategias según destino
        if (tipoBDDestino == ConexionBD.SQLITE) {
            return replicarASQLite();  // Estrategia SQLite
        } else {
            return replicarARemoto();  // Estrategia MariaDB Remoto
        }
    }
}
```

---

## 📁 Estructura del Proyecto

```
src/main/java/org/upemor/agricola/
├── 📦 model/
│   ├── entity/                    # Entidades del dominio
│   │   ├── ZonaAgricola.java
│   │   ├── Cultivo.java
│   │   ├── OrigenVolumen.java
│   │   ├── CicloAgricola.java
│   │   └── Siembra.java
│   └── repository/                # Capa de persistencia
│       ├── ConexionBD.java        # Singleton
│       ├── BaseRepository.java    # Repository abstracto
│       ├── ZonaAgricolaRepository.java
│       ├── CultivoRepository.java
│       ├── OrigenVolumenRepository.java
│       ├── CicloAgricolaRepository.java
│       └── SiembraRepository.java
├── 🔧 service/                    # Lógica de negocio
│   ├── CSVReaderService.java      # Lectura de CSV
│   ├── MigracionService.java      # Migración de datos
│   └── ReplicaService.java        # Replicación entre BDs
├── 🎮 controller/                 # Orquestación
│   └── AppController.java
└── 🚀 MainApp.java                # Aplicación principal

src/main/resources/agricola/
└── datos_agricolas.csv            # Archivo CSV de ejemplo

docs/agricola/
├── README.md                      # Este archivo
├── ESTADO_PROYECTO.md             # Estado actual del desarrollo
├── GUIA_USO.md                    # Guía de uso
└── SCRIPTS_SQL/                   # Scripts de BD
    ├── crear_bd_mariadb.sql
    └── crear_bd_sqlite.sql
```

---

## 🚀 Flujo de Ejecución

```mermaid
flowchart TD
    A[Inicio - MainApp] --> B[Inicializar AppController]
    B --> C[CSVReaderService.leerCSV]
    C --> D{¿CSV válido?}
    D -->|No| E[Mostrar error y salir]
    D -->|Sí| F[Parsear datos a objetos Java]
    F --> G[MigracionService.migrarDatos]
    G --> H[Conectar a MariaDB Local]
    H --> I[Insertar Zonas Agrícolas]
    I --> J[Insertar Cultivos]
    J --> K[Insertar Orígenes Volumen]
    K --> L[Insertar Ciclos Agrícolas]
    L --> M[Insertar Siembras]
    M --> N{¿Migración exitosa?}
    N -->|No| O[Rollback y error]
    N -->|Sí| P[ReplicaService.replicarASQLite]
    P --> Q[Copiar datos a SQLite]
    Q --> R[ReplicaService.replicarARemoto]
    R --> S[Copiar datos a MariaDB Remoto]
    S --> T[Mostrar resumen de migración]
    T --> U[Cerrar conexiones]
    U --> V[Fin]
```

---

## 📊 Entidades y Relaciones

### Modelo de Datos

```
ZonaAgricola (1) ----< (N) Siembra
Cultivo (1) ----< (N) Siembra
OrigenVolumen (1) ----< (N) Siembra
CicloAgricola (1) ----< (N) Siembra
```

### Ejemplo de Registro Completo

**CSV:**
```csv
ZN-001,Zona Norte,Jalisco,5000.5,MAIZ-001,Maíz,Zea mays,CEREAL,120,ORI-001,Producción Local,LOCAL,PV-2024,Primavera-Verano 2024,2024,PRIMAVERA_VERANO,2024-05-01,2024-10-31,SIE-2024-001,2024-05-15,2024-09-15,1500.75,3000.0,SEMBRADA
```

**Objetos Java generados:**
```java
ZonaAgricola zona = new ZonaAgricola(0, "ZN-001", "Zona Norte", "Jalisco", 5000.5);
Cultivo cultivo = new Cultivo(0, "MAIZ-001", "Maíz", "Zea mays", "CEREAL", 120);
OrigenVolumen origen = new OrigenVolumen(0, "ORI-001", "Producción Local", "LOCAL");
CicloAgricola ciclo = new CicloAgricola(0, "PV-2024", "Primavera-Verano 2024", 2024, "PRIMAVERA_VERANO", "2024-05-01", "2024-10-31");
Siembra siembra = new Siembra(0, "SIE-2024-001", zonaId, cultivoId, cicloId, origenId, "2024-05-15", "2024-09-15", 1500.75, 3000.0, null, "SEMBRADA");
```

---

## � Modelo de Datos

### Diagrama de Entidades

```mermaid
erDiagram
    ZONA_AGRICOLA ||--o{ SIEMBRA : contiene
    CULTIVO ||--o{ SIEMBRA : "se siembra"
    CICLO_AGRICOLA ||--o{ SIEMBRA : "define periodo"
    ORIGEN_VOLUMEN ||--o{ SIEMBRA : "provee agua"
    
    ZONA_AGRICOLA {
        bigint id PK
        string codigo UK
        string nombre
        string estado
        double superficie_hectareas
    }
    
    CULTIVO {
        bigint id PK
        string codigo UK
        string nombre
        string nombre_cientifico
        string tipo
        int dias_ciclo
    }
    
    CICLO_AGRICOLA {
        bigint id PK
        string codigo UK
        string descripcion
        int anio
        string tipo_ciclo
        string fecha_inicio
        string fecha_fin
    }
    
    ORIGEN_VOLUMEN {
        bigint id PK
        string codigo UK
        string descripcion
        string tipo
    }
    
    SIEMBRA {
        bigint id PK
        string codigo UK
        bigint zona_agricola_id FK
        bigint cultivo_id FK
        bigint ciclo_agricola_id FK
        bigint origen_volumen_id FK
        string fecha_siembra
        string fecha_cosecha_estimada
        double superficie_sembrada
        double volumen_esperado
        double volumen_real
        string estado
    }
```

---

## 📚 Formato del CSV

El archivo **datosSiembra01.csv** contiene **35,001 líneas** (1 encabezado + 35,000 registros).

### Estructura del CSV

```csv
fechaDeSiembra,zonaAgricolaNombre,cultivoNombre,cicloAgricolaNombre,Superficie sembrada,Superficie cosechada,producción,valorProduccion,volumenAplicado,origenVolumen
```

### Ejemplo de Registro

```csv
01/05/2024,Valle de Guadalajara,Maíz,Primavera-Verano 2024,1500.75,1480.50,4500.0,180000.0,800.5,Presa El Zapotillo
```

### Mapeo CSV → Entidades

| Campo CSV | Entidad | Atributo |
|-----------|---------|----------|
| `fechaDeSiembra` | Siembra | `fechaSiembra` |
| `zonaAgricolaNombre` | ZonaAgricola | `nombre` |
| `cultivoNombre` | Cultivo | `nombre` |
| `cicloAgricolaNombre` | CicloAgricola | `descripcion` |
| `Superficie sembrada` | Siembra | `superficieSembrada` |
| `Superficie cosechada` | Siembra | (calculado) |
| `producción` | Siembra | `volumenReal` |
| `valorProduccion` | Siembra | (no usado) |
| `volumenAplicado` | Siembra | `volumenEsperado` |
| `origenVolumen` | OrigenVolumen | `descripcion` |

### Procesamiento de Datos

**CSVReader.java** realiza:
1. **Deduplicación automática** con `HashMap` para evitar entidades repetidas
2. **Extracción de año** desde fechas con formato `dd/MM/yyyy`
3. **Generación automática de códigos** únicos para cada entidad
4. **Asignación de IDs** secuenciales comenzando desde 1
5. **Validación de números** con `parseDouble()` seguro

---

## 🚀 Instalación y Configuración

### Prerrequisitos

- **Java**: 21+
- **Maven**: 3.8+
- **MariaDB**: 10.6+ (local y remoto)
- **SQLite**: 3.x
- **Lombok**: Incluido en Maven

### 1. Clonar el Proyecto

```bash
cd c:\Users\gera_\Desktop\ED03_SofiaPerez_GerardoRodriguez
```

### 2. Configurar Bases de Datos

#### MariaDB Local
```bash
mysql -u root -p < docs/agricola/scripts/mariadb_local.sql
```

#### SQLite
```bash
sqlite3 agricola_local.db < docs/agricola/scripts/sqlite.sql
```

#### MariaDB Remoto
```bash
mysql -h <host_remoto> -u <usuario> -p < docs/agricola/scripts/mariadb_remoto.sql
```

### 3. Configurar Conexiones

Editar `ConexionBD.java` con las credenciales correctas:

```java
// MariaDB Local
private static final String URL_LOCAL = "jdbc:mariadb://localhost:3306/agricola_local";
private static final String USER_LOCAL = "root";
private static final String PASS_LOCAL = "tu_password";

// SQLite
private static final String URL_SQLITE = "jdbc:sqlite:agricola_local.db";

// MariaDB Remoto
private static final String URL_REMOTO = "jdbc:mariadb://host_remoto:3306/agricola_remoto";
private static final String USER_REMOTO = "usuario";
private static final String PASS_REMOTO = "password";
```

### 4. Compilar el Proyecto

```bash
mvn clean compile
```

### 5. Ejecutar el Proyecto

```bash
mvn exec:java -Dexec.mainClass="org.upemor.agricola.MainApp"
```

---

## 📖 Uso del Sistema

### Flujo Completo de Migración

```java
public class MainApp {
    public static void main(String[] args) {
        AppController controller = new AppController();
        
        // 1. Migrar desde CSV a BD local
        String csvPath = "datosSiembra01.csv";
        controller.ejecutarMigracion(csvPath);
        
        // 2. Replicar a BD remota
        controller.ejecutarReplica();
        
        System.out.println("✅ Proceso completado");
    }
}
```

### Leer CSV Directamente

```java
CSVReader reader = new CSVReader();
reader.leerCSV("datosSiembra01.csv");

List<ZonaAgricola> zonas = reader.getZonasAgricolas();
List<Cultivo> cultivos = reader.getCultivos();
List<Siembra> siembras = reader.getSiembras();

System.out.println("Total zonas: " + zonas.size());
System.out.println("Total cultivos: " + cultivos.size());
System.out.println("Total siembras: " + siembras.size());
```

### Operaciones CRUD en Repositorios

```java
// Insertar zona agrícola
ZonaAgricolaRepository zonaRepo = new ZonaAgricolaRepository();
ZonaAgricola zona = new ZonaAgricola();
zona.setCodigo("Z999");
zona.setNombre("Nueva Zona");
zona.setEstado("Activo");
zona.setSuperficieHectareas(1500.0);

zonaRepo.insertar(zona, ConexionBD.MARIADB_LOCAL);

// Consultar todas las zonas
List<ZonaAgricola> todasLasZonas = zonaRepo.consultarTodos(ConexionBD.MARIADB_LOCAL);

// Actualizar zona
zona.setSuperficieHectareas(1600.0);
zonaRepo.actualizar(zona, ConexionBD.MARIADB_LOCAL);

// Eliminar zona
zonaRepo.eliminar(zona.getId(), ConexionBD.MARIADB_LOCAL);
```

---

## 🔧 Solución de Problemas

### Error: "No suitable driver found"

**Solución:** Agregar dependencias JDBC en `pom.xml`:

```xml
<dependency>
    <groupId>org.mariadb.jdbc</groupId>
    <artifactId>mariadb-java-client</artifactId>
    <version>3.1.4</version>
</dependency>
<dependency>
    <groupId>org.xerial</groupId>
    <artifactId>sqlite-jdbc</artifactId>
    <version>3.42.0.0</version>
</dependency>
```

### Error: "Access denied for user"

**Solución:** Verificar credenciales en `ConexionBD.java` y permisos en MariaDB:

```sql
GRANT ALL PRIVILEGES ON agricola_local.* TO 'usuario'@'localhost';
FLUSH PRIVILEGES;
```

### CSV no se lee correctamente

**Solución:** Verificar encoding y separadores:
- Encoding debe ser UTF-8
- Separador debe ser coma (`,`)
- Sin espacios extra en encabezados

---

## 🧪 Testing

### Verificar Lectura de CSV

```powershell
# Ver primeras líneas del CSV
Get-Content datosSiembra01.csv -First 10

# Contar registros
(Get-Content datosSiembra01.csv).Count
```

### Verificar Datos en BD

```sql
-- MariaDB Local
USE agricola_local;
SELECT COUNT(*) FROM zona_agricola;
SELECT COUNT(*) FROM cultivo;
SELECT COUNT(*) FROM siembra;

-- Consulta con JOIN
SELECT 
    s.codigo,
    z.nombre AS zona,
    c.nombre AS cultivo,
    s.superficie_sembrada
FROM siembra s
JOIN zona_agricola z ON s.zona_agricola_id = z.id
JOIN cultivo c ON s.cultivo_id = c.id
LIMIT 10;
```

---

## 📁 Estructura del Proyecto

```
org.upemor.agricola/
├── MainApp.java                    # Punto de entrada
├── controller/
│   └── AppController.java          # Orquestación
├── service/
│   ├── CSVReader.java              # Lectura de CSV
│   ├── MigracionService.java       # Migración (Factory)
│   └── ReplicaService.java         # Replicación (Strategy)
├── model/
│   ├── entity/
│   │   ├── ZonaAgricola.java       # Entidad
│   │   ├── Cultivo.java
│   │   ├── OrigenVolumen.java
│   │   ├── CicloAgricola.java
│   │   └── Siembra.java
│   └── repository/
│       ├── ConexionBD.java         # Singleton
│       ├── BaseRepository.java     # Template Method
│       ├── ZonaAgricolaRepository.java
│       ├── CultivoRepository.java
│       ├── OrigenVolumenRepository.java
│       ├── CicloAgricolaRepository.java
│       └── SiembraRepository.java
└── docs/agricola/
    ├── README.md                   # Este archivo
    ├── ESTADO_PROYECTO.md
    └── scripts/
        ├── mariadb_local.sql
        ├── sqlite.sql
        └── mariadb_remoto.sql
```

---

## 📈 Rendimiento y Optimización

### Índices Creados

- `idx_siembra_zona`: Consultas por zona
- `idx_siembra_cultivo`: Consultas por cultivo
- `idx_siembra_fecha`: Consultas por fecha
- `idx_ciclo_anio`: Consultas por año

### Recomendaciones

1. **Batch Insert**: Para 35,000+ registros, usar batch inserts
2. **Connection Pooling**: Implementar pool de conexiones para producción
3. **Transacciones**: Usar transacciones para garantizar integridad
4. **Caché**: Implementar caché para consultas frecuentes

---

## 🔧 Configuración Detallada

### Requisitos Previos

1. **Java 21 o superior**
2. **Maven** para gestión de dependencias
3. **MariaDB/MySQL** instalado localmente
4. **Bases de datos creadas:** Se crean automáticamente con los scripts SQL

### Dependencias (pom.xml)

```xml
<dependencies>
    <!-- MariaDB JDBC Driver -->
    <dependency>
        <groupId>org.mariadb.jdbc</groupId>
        <artifactId>mariadb-java-client</artifactId>
        <version>3.1.4</version>
    </dependency>
    
    <!-- SQLite JDBC Driver -->
    <dependency>
        <groupId>org.xerial</groupId>
        <artifactId>sqlite-jdbc</artifactId>
        <version>3.42.0.0</version>
    </dependency>
    
    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <version>1.18.30</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

### Configurar Conexiones

Editar `ConexionBD.java` con tus credenciales:

```java
// MariaDB Local
private static final String MARIADB_LOCAL_URL = "jdbc:mariadb://localhost:3306/agricola_db";
private static final String MARIADB_LOCAL_USER = "root";
private static final String MARIADB_LOCAL_PASSWORD = "tu_password";

// MariaDB Remoto
private static final String MARIADB_REMOTO_URL = "jdbc:mariadb://servidor-remoto.com:3306/agricola_db";
private static final String MARIADB_REMOTO_USER = "usuario_remoto";
private static final String MARIADB_REMOTO_PASSWORD = "password_remoto";
```

---

## 📝 Uso

### 1. Compilar el Proyecto

```bash
mvn clean compile
```

### 2. Ejecutar la Migración

```bash
mvn exec:java -Dexec.mainClass="org.upemor.agricola.MainApp"
```

### 3. Resultado Esperado

```
🔧 Inicializando gestor de conexiones a bases de datos...
✅ Gestor de conexiones creado exitosamente
📖 Leyendo archivo CSV: src/main/resources/agricola/datos_agricolas.csv
✅ Lectura completada:
   📍 Zonas Agrícolas: 5
   🌾 Cultivos: 10
   📦 Orígenes: 3
   📅 Ciclos: 2
   🌱 Siembras: 25

🔌 Conectando a MariaDB Local...
✅ Conexión a MariaDB Local establecida
✅ 5 zonas agrícolas migradas
✅ 10 cultivos migrados
✅ 3 orígenes de volumen migrados
✅ 2 ciclos agrícolas migrados
✅ 25 siembras migradas

🔌 Conectando a SQLite...
✅ Datos replicados a SQLite

🔌 Conectando a MariaDB Remoto...
✅ Datos replicados a MariaDB Remoto

📊 Resumen Final:
   ✅ Migración completa exitosa
   ✅ 3 bases de datos sincronizadas
   ✅ Total de registros: 45

🔌 Cerrando todas las conexiones...
✅ Todas las conexiones cerradas
```

---

## � Referencias y Recursos

- **Patrones de Diseño**: Gang of Four (GoF)
- **JDBC**: [Oracle JDBC Tutorial](https://docs.oracle.com/javase/tutorial/jdbc/)
- **MariaDB**: [MariaDB Knowledge Base](https://mariadb.com/kb/en/)
- **SQLite**: [SQLite Documentation](https://www.sqlite.org/docs.html)
- **Lombok**: [Project Lombok](https://projectlombok.org/)
- **Maven**: [Apache Maven](https://maven.apache.org/)

---

## 👥 Equipo de Desarrollo

- **Sofia Perez** - Desarrollo Backend & Base de Datos
- **Gerardo Rodriguez** - Arquitectura & Patrones de Diseño

**Universidad:** UPEMOR (Universidad Politécnica del Estado de Morelos)  
**Curso:** Estructuras de Datos 03  
**Proyecto:** ED03 - Sistema de Migración de Datos Agrícolas  
**Fecha:** Octubre 2025

---

## 📄 Licencia

Proyecto académico - Universidad Politécnica del Estado de Morelos (UPEMOR)

---

## 🎓 Notas Académicas

Este proyecto demuestra:

✅ **Implementación de patrones de diseño** (Singleton, Repository, Template Method, Factory, Strategy)  
✅ **Manejo profesional de JDBC** y múltiples bases de datos  
✅ **Procesamiento eficiente** de grandes volúmenes de datos (35,000+ registros CSV)  
✅ **Arquitectura en capas** bien estructurada  
✅ **Documentación técnica completa** con diagramas Mermaid  
✅ **Uso de Lombok** para reducir boilerplate  
✅ **Buenas prácticas** de programación Java  
✅ **Gestión de recursos** con try-with-resources  
✅ **Separación de responsabilidades** (Separation of Concerns)  
✅ **Código limpio** y mantenible

### Conceptos Clave Aplicados

| Concepto | Aplicación en el Proyecto |
|----------|--------------------------|
| **Singleton** | ConexionBD - Una sola instancia gestiona todas las conexiones |
| **Repository** | Abstracción de acceso a datos con BaseRepository genérico |
| **Template Method** | BaseRepository define flujo CRUD, subclases implementan detalles |
| **Factory Method** | MigracionService crea repositorios según tipo de entidad |
| **Strategy** | ReplicaService selecciona estrategia de replicación dinámicamente |
| **Dependency Injection** | Repositorios reciben ConexionBD via constructor |
| **Generic Programming** | BaseRepository<T> funciona con cualquier entidad |
| **Exception Handling** | Try-catch en todas las operaciones JDBC |
| **Resource Management** | Try-with-resources para cerrar conexiones automáticamente |

---

**¡Proyecto completado exitosamente! 🎉**

---

*Última actualización: Octubre 2025*
