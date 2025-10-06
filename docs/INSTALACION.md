# 🚀 Guía de Instalación y Configuración

[← Volver al README principal](../README.md) | [🖼️ Ver Interfaz de Usuario](INTERFAZ_USUARIO.md)

## ⚡ Inicio Rápido

```bash
# 1. Navegar al directorio del proyecto
cd ED03_SofiaPerez_GerardoRodriguez

# 2. Compilar y ejecutar
mvn clean compile exec:java
```

---

## 📋 Requisitos del Sistema

### ✅ **Requisitos Obligatorios**

| Componente | Versión Mínima | Versión Recomendada | Notas |
|------------|----------------|---------------------|-------|
| **Java JDK** | 21+ | Java 21 LTS | Configurado en `pom.xml` |
| **Maven** | 3.6+ | 3.9+ | Gestión de dependencias |
| **Sistema Operativo** | Windows 10+, macOS 10.14+, Linux | Cualquiera | Soporte universal de Java |
| **Memoria RAM** | 4GB | 8GB+ | Para IDE y aplicación |
| **Espacio en Disco** | 100MB | 500MB | Proyecto + dependencias |

### 🔧 **Dependencias Automáticas**

Las siguientes dependencias se descargan automáticamente con Maven:

```xml
<!-- Base de datos -->
<dependency>
    <groupId>org.xerial</groupId>
    <artifactId>sqlite-jdbc</artifactId>
    <version>3.42.0.0</version>
</dependency>

<!-- Base de datos alternativa -->
<dependency>
    <groupId>org.mariadb.jdbc</groupId>
    <artifactId>mariadb-java-client</artifactId>
    <version>3.1.4</version>
</dependency>

<!-- Interfaz gráfica moderna -->
<dependency>
    <groupId>com.formdev</groupId>
    <artifactId>flatlaf</artifactId>
    <version>3.3</version>
</dependency>

<!-- Componentes GUI extendidos -->
<dependency>
    <groupId>org.swinglabs</groupId>
    <artifactId>swingx</artifactId>
    <version>1.6.1</version>
</dependency>

<!-- Reducción de código boilerplate -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <version>1.18.38</version>
    <scope>provided</scope>
</dependency>
```

---

## 🛠️ Instalación Paso a Paso

### 📦 **Paso 1: Verificar Java**

```bash
# Verificar versión de Java
java -version

# Debería mostrar algo como:
# openjdk version "21.0.x" 2024-xx-xx
# OpenJDK Runtime Environment (build 21.0.x+xx)
# OpenJDK 64-Bit Server VM (build 21.0.x+xx, mixed mode, sharing)
```

**Si no tienes Java 21+**:
- **Windows**: Descargar de [Adoptium](https://adoptium.net/)
- **macOS**: `brew install openjdk@21`
- **Linux**: `sudo apt install openjdk-21-jdk` (Ubuntu/Debian)

### 📦 **Paso 2: Verificar Maven**

```bash
# Verificar instalación de Maven
mvn -version

# Debería mostrar:
# Apache Maven 3.x.x
# Maven home: /path/to/maven
# Java version: 21.0.x
```

**Si no tienes Maven**:
- **Windows**: Descargar de [maven.apache.org](https://maven.apache.org/download.cgi)
- **macOS**: `brew install maven`
- **Linux**: `sudo apt install maven`

### 📁 **Paso 3: Obtener el Proyecto**

```bash
# Opción A: Si tienes Git
git clone <repository-url>
cd ED03_SofiaPerez_GerardoRodriguez

# Opción B: Descarga directa
# Descomprimir el archivo ZIP del proyecto
# Navegar al directorio descomprimido
```

### 🔧 **Paso 4: Configurar Base de Datos**

#### **SQLite** (Configuración predeterminada - Recomendada)

```bash
# La base de datos SQLite se crea automáticamente
# Archivo: upework.db (se genera al primer uso)

# Opcional: Crear base de datos con datos de ejemplo
sqlite3 upework.db < crear_bd.sql
```

#### **MariaDB** (Configuración alternativa)

**1. Instalar MariaDB**:
```bash
# Windows: Descargar de mariadb.org
# macOS: brew install mariadb
# Linux: sudo apt install mariadb-server
```

**2. Configurar base de datos**:
```sql
-- Conectar como root
mysql -u root -p

-- Crear base de datos
CREATE DATABASE upeworkdb;

-- Crear tabla
USE upeworkdb;
SOURCE docs/SqLite_BaseDeDatos.sql;
SOURCE crear_bd.sql;
```

**3. Modificar configuración en código**:
En [`MiConexion.java`](../src/main/java/org/upemor/ed03/model/repository/MiConexion.java):
```java
// Cambiar línea 13 de:
instancia = new MiConexion(SQLITE);
// A:
instancia = new MiConexion(MARIADB);
```

### ▶️ **Paso 5: Compilar y Ejecutar**

```bash
# Limpiar proyecto (opcional)
mvn clean

# Compilar el proyecto
mvn compile

# Ejecutar la aplicación
mvn exec:java

# O todo en un comando:
mvn clean compile exec:java
```

---

## 🏗️ Configuración de IDEs

### 📝 **Visual Studio Code**

**1. Extensiones requeridas**:
```json
{
    "recommendations": [
        "vscjava.vscode-java-pack",
        "redhat.java",
        "vscjava.vscode-maven"
    ]
}
```

**2. Configuración del workspace** (`.vscode/settings.json`):
```json
{
    "java.configuration.runtimes": [
        {
            "name": "JavaSE-21",
            "path": "/path/to/java-21",
            "default": true
        }
    ],
    "java.compile.nullAnalysis.mode": "automatic",
    "maven.executable.path": "/path/to/maven/bin/mvn"
}
```

**3. Configuración de ejecución** (`.vscode/launch.json`):
```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "type": "java",
            "name": "ED03",
            "request": "launch",
            "mainClass": "org.upemor.ed03.ED03",
            "projectName": "ED03",
            "args": []
        }
    ]
}
```

### 💡 **IntelliJ IDEA**

**1. Importar proyecto**:
- `File` → `Open` → Seleccionar carpeta del proyecto
- IntelliJ detectará automáticamente que es un proyecto Maven

**2. Configurar JDK**:
- `File` → `Project Structure` → `Project`
- Seleccionar `Project SDK`: Java 21
- `Project language level`: 21

**3. Habilitar Lombok**:
- `File` → `Settings` → `Plugins`
- Instalar plugin "Lombok"
- `Settings` → `Build` → `Compiler` → `Annotation Processors`
- Habilitar "Enable annotation processing"

### ☕ **Eclipse**

**1. Importar proyecto Maven**:
- `File` → `Import` → `Maven` → `Existing Maven Projects`
- Seleccionar carpeta del proyecto

**2. Configurar JDK**:
- `Project` → `Properties` → `Java Build Path`
- `Libraries` → `Modulepath` → `JRE System Library`
- Cambiar a Java 21

**3. Instalar Lombok**:
- Descargar `lombok.jar`
- Ejecutar: `java -jar lombok.jar`
- Seleccionar Eclipse y seguir instrucciones

---

## 🗃️ Estructura de Archivos Importantes

### 📁 **Archivos de Configuración**

```
📁 ED03_SofiaPerez_GerardoRodriguez/
├── 📄 pom.xml                          # Configuración Maven
├── 📄 crear_bd.sql                     # Script de datos de ejemplo
├── 📄 upework.db                       # Base de datos SQLite
├── 📁 .vscode/                         # Configuración VS Code
│   ├── 📄 settings.json
│   └── 📄 launch.json
└── 📁 docs/
    └── 📄 SqLite_BaseDeDatos.sql      # Esquema de base de datos
```

### 🎯 **Punto de Entrada**

**Clase principal**: [`ED03.java`](../src/main/java/org/upemor/ed03/ED03.java)
```java
public static void main(String[] args) {
    System.out.println("Iniciando aplicación de Inventario de Productos...");
    
    try {
        // Inicializar conexión a BD
        MiConexion.getInstancia();
        
        // Configurar look and feel
        FlatMacLightLaf.setup();
        // ...
        
        // Crear ventana principal
        principalDlg = new PrincipalDlg();
    } catch (Exception e) {
        System.err.println("Error al iniciar la aplicación: " + e.getMessage());
        e.printStackTrace();
    }
}
```

---

## 🐛 Solución de Problemas Comunes

### ❌ **Error: "Java version not supported"**

**Problema**: Versión de Java incorrecta
```bash
# Error típico:
[ERROR] Source option 21 is no longer supported. Use 22 or later.
```

**Solución**:
```bash
# 1. Verificar versión de Java
java -version
javac -version

# 2. Verificar JAVA_HOME
echo $JAVA_HOME  # Linux/macOS
echo %JAVA_HOME% # Windows

# 3. Configurar correctamente
export JAVA_HOME=/path/to/java-21  # Linux/macOS
set JAVA_HOME=C:\path\to\java-21   # Windows
```

### ❌ **Error: "Could not find or load main class"**

**Problema**: Clase principal no encontrada

**Solución**:
```bash
# 1. Limpiar y recompilar
mvn clean compile

# 2. Verificar que la clase existe
find . -name "ED03.class"  # Linux/macOS
dir /s ED03.class          # Windows

# 3. Ejecutar con Maven (recomendado)
mvn exec:java
```

### ❌ **Error de conexión a base de datos**

**Problema**: No se puede crear/conectar a SQLite

**Síntomas**:
```
Error: java.sql.SQLException: unable to open database file
```

**Solución**:
```bash
# 1. Verificar permisos del directorio
ls -la upework.db  # Linux/macOS
dir upework.db     # Windows

# 2. Crear base de datos manualmente
sqlite3 upework.db < crear_bd.sql

# 3. Verificar ruta en MiConexion.java
# Debe ser relativa al directorio del proyecto
```

### ❌ **Error: "Maven dependencies not resolved"**

**Problema**: Dependencias no descargadas

**Solución**:
```bash
# 1. Forzar descarga de dependencias
mvn dependency:resolve

# 2. Limpiar cache de Maven
mvn dependency:purge-local-repository

# 3. Reinstalar dependencias
mvn clean install
```

### ❌ **Error de Look and Feel en Linux**

**Problema**: Interfaz gráfica no se ve correctamente

**Solución**:
```bash
# 1. Instalar fuentes adicionales
sudo apt install fonts-dejavu-core fonts-dejavu-extra

# 2. Configurar variable de entorno
export _JAVA_OPTIONS='-Dawt.useSystemAAFontSettings=on -Dswing.aatext=true'

# 3. Ejecutar con configuración específica
mvn exec:java -Dexec.args="-Dswing.defaultlaf=com.formdev.flatlaf.FlatLightLaf"
```

---

## 🔧 Configuración Avanzada

### 📊 **Configuración de Logging**

**Agregar al `pom.xml`** (opcional):
```xml
<dependency>
    <groupId>ch.qos.logback</groupId>
    <artifactId>logback-classic</artifactId>
    <version>1.4.14</version>
</dependency>
```

**Crear `src/main/resources/logback.xml`**:
```xml
<configuration>
    <appender name="STDOUT" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <root level="INFO">
        <appender-ref ref="STDOUT" />
    </root>
</configuration>
```

### 🎯 **Configuración de Base de Datos Personalizada**

**Modificar [`MiConexion.java`](../src/main/java/org/upemor/ed03/model/repository/MiConexion.java)**:

```java
// Para usar una base de datos en ubicación específica
private void cargarConfiguracionSqlite() {
    driverClass = "org.sqlite.JDBC";
    servidor = "";
    puerto = 0;
    baseDeDatos = System.getProperty("user.home") + "/upework.db"; // Carpeta del usuario
    usuario = "";
    contrasenia = "";
    url = "jdbc:sqlite:" + baseDeDatos;
}
```

### ⚙️ **Variables de Entorno**

**Configurar variables opcionales**:
```bash
# Linux/macOS (.bashrc o .zshrc)
export ED03_DB_PATH=/custom/path/to/database.db
export ED03_LOG_LEVEL=DEBUG

# Windows (Sistema)
set ED03_DB_PATH=C:\custom\path\to\database.db
set ED03_LOG_LEVEL=DEBUG
```

---

## 🚀 Distribución y Empaquetado

### 📦 **Crear JAR Ejecutable**

**Agregar plugin al `pom.xml`**:
```xml
<build>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-shade-plugin</artifactId>
            <version>3.4.1</version>
            <executions>
                <execution>
                    <phase>package</phase>
                    <goals>
                        <goal>shade</goal>
                    </goals>
                    <configuration>
                        <mainClass>org.upemor.ed03.ED03</mainClass>
                    </configuration>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

**Generar JAR**:
```bash
# Crear JAR con todas las dependencias
mvn clean package

# Ejecutar JAR
java -jar target/ED03-1-shaded.jar
```

### 🖼️ **Crear Instalador Nativo**

**Usando jpackage (Java 14+)**:
```bash
# Crear aplicación nativa
jpackage --input target/ \
         --name "Sistema-Inventario" \
         --main-jar ED03-1-shaded.jar \
         --main-class org.upemor.ed03.ED03 \
         --type app-image

# Crear instalador (.msi en Windows, .dmg en macOS, .deb/.rpm en Linux)
jpackage --input target/ \
         --name "Sistema-Inventario" \
         --main-jar ED03-1-shaded.jar \
         --main-class org.upemor.ed03.ED03 \
         --type msi
```

---

## 📚 Enlaces Relacionados

- [🏛️ Arquitectura](ARQUITECTURA.md) - Entender la estructura del proyecto
- [🗃️ Modelo de Datos](MODELO_DATOS.md) - Configuración de base de datos
- [🖼️ Interfaz de Usuario](INTERFAZ_USUARIO.md) - Componentes GUI
- [🔧 API y Mejoras](API_MEJORAS.md) - Optimizaciones y extensiones

[← Volver al README principal](../README.md)