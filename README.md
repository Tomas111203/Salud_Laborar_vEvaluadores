# Sistema de Información de Salud Laboral — UAA

> Plataforma web para la captura, evaluación automatizada y reporte de valoraciones de salud laboral en trabajadores vinculados con la Universidad Autónoma de Aguascalientes.

[![Java](https://img.shields.io/badge/Java-Jakarta%20EE-orange)](https://jakarta.ee/)
[![MySQL](https://img.shields.io/badge/MySQL-8.x-blue)](https://www.mysql.com/)
[![Tomcat](https://img.shields.io/badge/Tomcat-10.x-yellow)](https://tomcat.apache.org/)
[![License](https://img.shields.io/badge/License-UAA%20Académico-green)]()

---

## Descripción

El **Sistema de Información de Salud Laboral** es una aplicación web institucional desarrollada en Java (Jakarta EE / Servlets + JSP) que digitaliza y automatiza el proceso de valoración de salud laboral del Departamento de Enfermería de la UAA. Está basado en la **"Guía de Valoración del Trabajador"** (referente teórico de Dorothea Elizabet Orem), diseñada por el Departamento de Enfermería del Centro de Ciencias de la Salud.

El sistema permite a estudiantes de enfermería capturar cuestionarios en campo (desde tablets o computadoras), almacenar los datos en una base de datos centralizada y estandarizada, y generar automáticamente diagnósticos individuales con advertencias de salud y riesgos laborales por trabajador.

Proyecto de investigación asociado: **"Aplicación de ciencia de datos en el entorno de salud laboral para el análisis del estado de salud y de riesgos de trabajo bajo la teoría de Orem"** — Clave **PISP25-1**, aprobado por la Dirección General de Investigación y Posgrado, UAA.

Sistema en producción:
- 🌐 **URL principal:** https://ccslvenfermeria01.uaa.mx/Proyecto_Entrevistas/index.jsp
- 🌐 **Alias institucional:** https://saludlaboral.uaa.mx/

---

## Funcionalidades principales

- **Cuestionario dinámico por secciones** generado desde base de datos, con validación de campos obligatorios en tiempo real
- **Declaración de consentimiento informado** requerida antes de iniciar cada valoración
- **Motor de evaluación automatizado** con 6 tipos de lógica clínica (Nivel, Mitades, Umbral, Binario, Género, Especial)
- **Diagnóstico individual** con advertencias de salud y riesgos laborales por trabajador al concluir la valoración
- **Panel de resultados** con tabla de empleados valorados y exportación a Excel (CSV)
- **Gestión de usuarios** con roles diferenciados (Maestro / Estudiante)
- **Seguridad:** contraseñas hasheadas con BCrypt, datos sensibles cifrados con AES-256 mediante triggers MySQL, sesiones con timeout de 30 minutos
- **Diseño responsivo** optimizado para tablets (Bootstrap 5)
- **Despliegue en servidor institucional** mediante archivo WAR en Apache Tomcat

---

## Stack tecnológico

| Componente | Tecnología |
|---|---|
| Lenguaje backend | Java (Jakarta EE 10) |
| Patrón arquitectónico | MVC — Servlets + JSP |
| Servidor de aplicaciones | Apache Tomcat 10.x |
| Base de datos | MySQL 8.x |
| Frontend | JSP + Bootstrap 5 + JavaScript |
| Seguridad (contraseñas) | BCrypt (jBCrypt 0.4) |
| Seguridad (datos) | AES-256 via triggers MySQL |
| Lógica de negocio DB | Procedimientos almacenados MySQL |
| Conector BD | MySQL Connector/J 8.4.0 |
| Serialización JSON | org.json 20250107 |
| IDE de desarrollo | NetBeans (Apache Ant build) |
| Artefacto de despliegue | `Proyecto_Entrevistas.war` |

---

## Estructura del repositorio

```
Salud-Laboral/
├── Preparacion Base de Datos Final.sql     # Esquema completo: tablas, SP, triggers AES
└── Proyecto_Entrevistas/
    ├── src/java/app/                        # Código fuente Java (Servlets)
    │   ├── AdminUsuarioServlet.java         # CRUD de usuarios (GET/POST/PUT/DELETE)
    │   ├── AuthenticationFilter.java        # Filtro de autenticación global
    │   ├── Cuestionario.java                # Generación dinámica del cuestionario
    │   ├── DatabaseConnection.java          # Conexión a base de datos (configurar credenciales)
    │   ├── HashFixer.java                   # Utilidad de migración de hashes
    │   ├── LoginServlet.java                # Autenticación con BCrypt y gestión de sesión
    │   ├── LogoutServlet.java               # Cierre de sesión seguro
    │   ├── Mostrar_Resultado.java           # Panel de resultados y exportación CSV
    │   ├── ProcesarCuestionario.java        # Procesamiento y almacenamiento de respuestas
    │   └── VerAdvertencias.java             # Motor de evaluación clínica y generación de diagnóstico
    ├── web/                                 # Vistas JSP y assets
    │   ├── index.jsp                        # Pantalla de inicio de sesión
    │   ├── menu.jsp                         # Menú principal (diferenciado por rol)
    │   ├── crearUsuario.jsp                 # Gestión de usuarios (solo rol Maestro)
    │   ├── *.css                            # Hojas de estilo por módulo
    │   ├── *.js                             # Scripts de validación del cuestionario
    │   └── img/                             # Logotipo UAA y favicon
    ├── dist/
    │   └── Proyecto_Entrevistas.war         # Artefacto de despliegue para Tomcat
    └── nbproject/                           # Configuración del proyecto NetBeans
```

---

## Base de datos

El archivo `Preparacion Base de Datos Final.sql` contiene el esquema completo:

**Tablas principales:**

| Tabla | Descripción |
|---|---|
| `CUESTIONARIO` | Preguntas del instrumento de valoración (cargadas dinámicamente) |
| `SECCION` | Secciones temáticas del cuestionario |
| `RESPUESTA` | Opciones de respuesta con valores ponderados por sección |
| `EMPLEADO` | Datos personales y clínicos del trabajador valorado (cifrados con AES) |
| `RESULTADO` | Respuestas capturadas por trabajador (cifradas con AES) |
| `GUIA_DE_EVALUACION` | Parámetros clínicos del motor de evaluación (tipo, umbral, advertencia) |
| `usuarios` | Cuentas de acceso al sistema con hash BCrypt |

**Procedimientos almacenados (12):** gestión de usuarios (obtener, crear, eliminar, actualizar), consulta del cuestionario, obtención de advertencias guardadas por folio, entre otros.

**Triggers de seguridad (2):**
- `trg_encriptar_datos_empleado` — cifra datos personales con AES-256 al insertar/actualizar
- `trg_encriptar_respuesta` — cifra las respuestas del cuestionario al guardar

---

## Motor de evaluación clínica

El módulo `VerAdvertencias.java` implementa el motor de evaluación que genera el diagnóstico individual de cada trabajador. Soporta 6 tipos de lógica de evaluación definidos en la `GUIA_DE_EVALUACION`:

| Tipo | Lógica |
|---|---|
| **NIVEL** | Clasifica por rangos de puntuación (bajo / medio / alto) |
| **MITADES** | Evalúa si el puntaje supera la mitad del máximo posible |
| **UMBRAL** | Compara contra un umbral específico definido en la guía |
| **BINARIO** | Evaluación de sí/no basada en un valor exacto |
| **GENERO** | Aplica parámetros diferenciados según el sexo biológico del trabajador |
| **ESPECIAL** | Casos con lógica personalizada (Sección 1 y Evaluación de Actividad Física) |

Los parámetros de cada tipo están definidos en la base de datos como JSON en el campo `PARAMETROS_ADICIONALES`, permitiendo modificar los criterios clínicos sin recompilar el código.

---

## Instalación y configuración

### Requisitos
- Java JDK 17 o superior
- Apache Tomcat 10.x
- MySQL 8.x
- NetBeans IDE (recomendado) o cualquier IDE compatible con proyectos Ant

### Pasos

1. **Configurar la base de datos**
   ```sql
   mysql -u [usuario] -p < "Preparacion Base de Datos Final.sql"
   ```

2. **Configurar la conexión** en `src/java/app/DatabaseConnection.java`:
   ```java
   private static final String DB_URL = "jdbc:mysql://[HOST]:3306/entrevistas";
   private static final String DB_USER = "[USUARIO]";
   private static final String DB_PASSWORD = "[CONTRASEÑA]";
   ```

3. **Compilar el proyecto** desde NetBeans (Build → Clean and Build) o con Ant:
   ```bash
   ant clean jar
   ```

4. **Desplegar en Tomcat**
   - Copiar `dist/Proyecto_Entrevistas.war` al directorio `webapps/` de Tomcat, o
   - Usar el Tomcat Manager (`/manager/html`) para cargar el WAR

5. **Acceder al sistema** en `http://[servidor]:8080/Proyecto_Entrevistas/`

> ⚠️ **Nota de seguridad:** Nunca incluir credenciales de base de datos en el repositorio. Utilizar variables de entorno o archivos de configuración externos excluidos del control de versiones.

---

## Equipo de desarrollo

| Rol | Participante |
|---|---|
| Coordinador del proyecto y gestor de infraestructura de despliegue | Dr. Carlos Argelio Arévalo Mercado |
| Experta en autocuidado y diseñadora del instrumento de valoración | Dra. Mariely Acosta Álvarez |
| Experta en estadística y evaluadora de consistencia de la codificación | Dra. Lizeth Solano Romo |
| Desarrollador principal | LITC. Tomás Abraham Hernández Rojas |
| Pruebas y diseño de UI | LITC. Noel Alonso De Luna |

**Institución:** Universidad Autónoma de Aguascalientes  
**Departamentos:** Sistemas de Información (CBB) y Enfermería (CCS)  
**Proyecto registrado:** PISP25-1 — Dirección General de Investigación y Posgrado, UAA

---

## Acceso para evaluadores

El sistema cuenta con un usuario de solo lectura para evaluadores externos:

| Campo | Valor |
|---|---|
| Usuario | `evaluadorSNII` |
| Contraseña | `12345678` |
| Rol | Estudiante (acceso a cuestionario y resultados) |

---

*© 2025 — Universidad Autónoma de Aguascalientes. Todos los derechos reservados.*  
*Desarrollado en el marco del proyecto de investigación PISP25-1.*
