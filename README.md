# 🏆 Tracking Sport

**Sistema de Gestión de Torneos Deportivos**  
Proyecto desarrollado para la asignatura de Programación Orientada a Objetos — UTPL  
**Autor:** Bryan Tacuri | **Carrera:** Ingeniería de la Computación

---

## 📖 Descripción General

**Tracking Sport** es una aplicación de consola desarrollada en Java que permite a organizaciones deportivas (como "Eventos Deportivos del Sur") gestionar de forma centralizada toda la información relacionada con sus torneos: equipos, jugadores, partidos, resultados y clasificaciones.

El sistema reemplaza el manejo de archivos dispersos por una base de datos local robusta, garantizando la integridad, consistencia y persistencia de la información entre ejecuciones del programa.

---

## 🎯 Funcionalidades Principales

El sistema ofrece las siguientes capacidades organizadas en un menú interactivo:

### 1. Gestión de Equipos
- Crear nuevos equipos con su identificador, nombre y director técnico.
- Validación automática para evitar equipos duplicados.

### 2. Gestión de Jugadores
- Registrar jugadores vinculados a un equipo específico.
- Cada jugador cuenta con cédula (ID), nombre, número de camiseta y posición.
- Se valida que el equipo al que se vincula exista previamente.

### 3. Programación de Partidos
- Crear encuentros entre dos equipos con fecha, sede y árbitro asignados.
- Validación automática: los equipos deben ser distintos y existir en el sistema.

### 4. Registro de Resultados
- Ingresar el marcador final de un partido una vez disputado.
- El sistema determina automáticamente si hubo ganador o empate.
- Previene la modificación de partidos ya finalizados.

### 5. Consultas Especializadas
- **Listar jugadores** de un equipo específico.
- **Mostrar historial de partidos** de un equipo.
- **Generar tabla de posiciones** con estadísticas completas (PJ, G, E, P, Pts, DG).

### 6. Gestión de Torneos de Eliminación Directa
- Crear torneos con un número configurable de fases (final, semifinal, cuartos, etc.).
- El sistema genera automáticamente los emparejamientos de la primera fase.
- Al finalizar todos los partidos de una fase, avanza automáticamente a la siguiente.
- Declara automáticamente al ganador del torneo al completarse la fase final.

---

## 🏗️ ¿Por qué el proyecto tiene tantas clases?

Una pregunta común al revisar el código es: *¿por qué hay tantas clases si el programa podría hacerse con menos?*

La respuesta está en los **principios de diseño de software** que rigen el proyecto. Cada clase tiene una **responsabilidad única y bien definida**, lo que trae beneficios concretos:

### Principio de Responsabilidad Única (SRP)
Cada clase hace **una sola cosa y la hace bien**:
- `Equipo` solo representa los datos de un equipo.
- `RepositorioSQLiteEquipo` solo se encarga de guardar equipos en la base de datos.
- `ControladorEquipo` solo coordina las operaciones relacionadas con equipos.
- `MenuPrincipal` solo muestra información al usuario y recibe sus entradas.

### Separación en Capas (Arquitectura MVC)
El proyecto está organizado en capas claramente diferenciadas:

│ **VISTA** (MenuPrincipal)       ← Solo interactúa con el usuario

│ **CONTROLADOR** (ControladorEquipo, etc.)  ← Coordina la lógica

│ **SERVICIO** (ServicioTablaPosiciones) ← Contiene reglas de negocio

│ **MODELO** (Equipo, Jugador, Partido) ← Representa los datos

│ **PERSISTENCIA** (Repositorios SQLite) ← Guarda y recupera datos


Esta separación permite, por ejemplo, **cambiar SQLite por MySQL en el futuro sin tocar ni una sola línea del menú o los controladores**.

### Interfaces para Flexibilidad (Principio de Inversión de Dependencias)
Los controladores no dependen de clases concretas, sino de **interfaces** (`RepositorioEquipo`, `RepositorioJugador`, etc.). Esto significa que el sistema está preparado para crecer y adaptarse sin romper lo que ya funciona.

---

## 💾 ¿Por qué usar una base de datos en lugar de archivos de texto?

El proyecto original mencionaba que la organización llevaba "todo en archivos dispersos". Esta situación presenta problemas serios que la base de datos resuelve:

### Problemas de los archivos dispersos
- ❌ **Datos inconsistentes**: si un equipo cambia de nombre, habría que modificar múltiples archivos manualmente.
- ❌ **Sin integridad referencial**: nada impide registrar un jugador en un equipo que no existe.
- ❌ **Consultas complejas**: generar una tabla de posiciones requiere leer y procesar muchos archivos.
- ❌ **Riesgo de corrupción**: un error al escribir un archivo puede perder toda la información.

### Ventajas de SQLite en este proyecto
- ✅ **Integridad garantizada**: las *foreign keys* aseguran que no haya jugadores sin equipo ni partidos con equipos inexistentes.
- ✅ **Consultas eficientes**: la tabla de posiciones se genera con una sola consulta optimizada.
- ✅ **Transacciones**: si algo falla al guardar, todo se revierte automáticamente.
- ✅ **Portabilidad**: la base de datos es un único archivo (`torneos.db`) que funciona igual en Windows, Linux y macOS.
- ✅ **Persistencia real**: al cerrar el programa y volver a abrirlo, toda la información sigue intacta.


---

## ⚙️ Requisitos Técnicos

| Componente | Versión Requerida |
|------------|-------------------|
| **Java (JDK)** | 21 o superior |
| **Maven** | 3.9 o superior |
| **Sistema Operativo** | Windows 10/11, Linux, macOS |
| **IDE recomendado** | NetBeans 23+, VS Code |

---

## 🚀 Instalación y Ejecución

### Opción 1: Desde NetBeans

1. Abrir NetBeans → **Archivo → Abrir Proyecto**.
2. Seleccionar la carpeta raíz del proyecto (donde está `pom.xml`).
3. Esperar a que Maven descargue las dependencias automáticamente.
4. Clic derecho en el proyecto → **Limpiar y Construir**.
5. Clic derecho → **Ejecutar** (o presionar `F6`).


# Ejecutar el programa


El proyecto incluye el driver de SQLite en la carpeta `lib/`. Este archivo (`sqlite-jdbc-3.53.2.0-natives-all.jar`) contiene las bibliotecas nativas para **todos los sistemas operativos** (Windows, Linux, macOS), por lo que funciona en cualquier plataforma sin configuración adicional.

#### En NetBeans:

1. Abrir NetBeans → **Archivo → Abrir Proyecto**.
2. Seleccionar la carpeta raíz del proyecto.
3. En el panel izquierdo, expandir **Bibliotecas** (Libraries).
4. Si el archivo `sqlite-jdbc-3.53.2.0-natives-all.jar` no aparece automáticamente:
   - Clic derecho en **Bibliotecas** → **Agregar JAR/Carpeta**.
   - Navegar hasta `lib/sqlite-jdbc-3.53.2.0-natives-all.jar`.
   - Clic en **Abrir**.
5. Verificar que el JAR aparezca en las categorías **Compilar**, **Ejecutar** y **Empaquetar**.
6. Clic derecho en el proyecto → **Limpiar y Construir**.
7. Clic derecho → **Ejecutar**.

