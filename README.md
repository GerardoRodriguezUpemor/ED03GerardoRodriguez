# 🏪 Sistema de Inventario de Productos - ED03

> **Proyecto de Estructuras de Datos 03**  
> Desarrollado por: **Sofía Pérez** y **Gerardo Rodríguez**

## 📋 Descripción General

Sistema de inventario desarrollado en **Java 21** que permite gestionar productos con operaciones CRUD completas. Implementa una arquitectura **MVC** robusta utilizando **Swing** con **FlatLaf** para la interfaz gráfica y **SQLite** como base de datos principal.

## 🏗️ Arquitectura del Proyecto

```
📁 ED03_SofiaPerez_GerardoRodriguez/
├── 📁 src/main/java/org/upemor/ed03/
│   ├── 📄 ED03.java                          # Punto de entrada de la aplicación
│   ├── 📁 controller/                        # Capa de control (lógica de negocio)
│   │   ├── 📄 Controller.java
│   │   └── 📄 ProductosController.java
│   ├── 📁 model/                            # Capa de modelo (datos)
│   │   ├── 📁 entity/
│   │   │   ├── 📄 Entity.java
│   │   │   └── 📄 Productos.java
│   │   └── 📁 repository/
│   │       ├── 📄 MiConexion.java
│   │       ├── 📄 Repository.java
│   │       └── 📄 ProductosRepository.java
│   └── 📁 view/                             # Capa de vista (interfaz gráfica)
│       ├── 📄 PrincipalDlg.java
│       ├── 📁 Administracion/producto/
│       │   ├── 📄 ProductosDLG.java
│       │   └── 📄 ProductoModalDLG.java
│       └── 📁 Tools/
│           ├── 📄 BaseDLG.java
│           └── 📄 BaseModalDLG.java
├── 📄 pom.xml                               # Configuración Maven
├── 📄 crear_bd.sql                          # Script de creación de BD con datos
├── 📄 upework.db                            # Base de datos SQLite
└── 📁 docs/
    └── 📄 SqLite_BaseDeDatos.sql           # Esquema de base de datos
```

## 🎯 Funcionalidades Principales

### ✅ **Gestión de Productos**
- **Crear** nuevos productos con validaciones
- **Leer** productos individuales o listados completos
- **Actualizar** información de productos existentes
- **Eliminar** productos del inventario
- **Buscar** productos por nombre (coincidencias parciales)
- **Filtrar** por precio y stock

### 🖥️ **Interfaz de Usuario**
- Ventana principal con menú de navegación
- Panel de gestión con tabla interactiva
- Diálogos modales para creación/edición
- Tema moderno con FlatLaf
- Componentes redondeados y estilo macOS

## 🛠️ Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| **Java** | 21 | Lenguaje de programación |
| **Maven** | - | Gestión de dependencias y construcción |
| **SQLite** | 3.42.0.0 | Base de datos principal |
| **MariaDB** | 3.1.4 | Base de datos alternativa |
| **Swing** | - | Framework GUI |
| **SwingX** | 1.6.1 | Componentes GUI extendidos |
| **FlatLaf** | 3.3 | Look & Feel moderno |
| **Lombok** | 1.18.38 | Reducción de código boilerplate |

## 📖 Documentación Detallada

### 🏛️ **Arquitectura y Patrones**
- [📄 Arquitectura MVC y Patrones de Diseño](docs/ARQUITECTURA.md)

### 🗃️ **Modelo de Datos**
- [📄 Entidades y Base de Datos](docs/MODELO_DATOS.md)

### ⚙️ **Controladores**
- [📄 Lógica de Negocio y Validaciones](docs/CONTROLADORES.md)

### 🖼️ **Interfaz de Usuario**
- [📄 Vistas y Componentes GUI](docs/INTERFAZ_USUARIO.md)

### 🚀 **Instalación y Uso**
- [📄 Guía de Instalación y Configuración](docs/INSTALACION.md)

### 🔧 **API y Mejoras**
- [📄 Referencia de API y Sugerencias](docs/API_MEJORAS.md)

## ⚡ Inicio Rápido

```bash
# Clonar el proyecto
git clone <repository-url>
cd ED03_SofiaPerez_GerardoRodriguez

# Compilar y ejecutar
mvn clean compile exec:java
```

## 👨‍💻 Autores

- **Sofía Pérez**
- **Gerardo Rodríguez** (@gera_)

## 📄 Licencia

Este proyecto es desarrollado con fines académicos para el curso de Programación orientada a objetos.

---

> 📚 **Nota**: Esta documentación incluye enlaces internos a las diferentes secciones del proyecto. Navega por los archivos .md para explorar cada componente en detalle.