# InvenTI · Inventario de equipos de TI

[![CI](https://github.com/RavenJoel/inventi/actions/workflows/ci.yml/badge.svg)](https://github.com/RavenJoel/inventi/actions/workflows/ci.yml)
[![Build Status](https://app.travis-ci.com/RavenJoel/inventi.svg?branch=master)](https://app.travis-ci.com/RavenJoel/inventi)
![Versión](https://img.shields.io/badge/versión-1.0.0-1f4e79)
![Java](https://img.shields.io/badge/Java-17%2B-orange)

Proyecto integrador del certificado **Productividad basada en herramientas tecnológicas** (Universidad Tecmilenio).
Autor: **Joel Antonio Valdez Gómez** · Profesor: **Jesús Cázares Martínez** · Organización: **Element Alliance** (área de TI).

---

## Resumen ejecutivo

### Descripción
InvenTI es una aplicación web para controlar el inventario de equipos de cómputo y dispositivos móviles del área de TI
de Element Alliance: equipos, colaboradores, asignaciones con su historial, resguardos de entrega, garantías,
solución de seguridad (antivirus/endpoint) de cada equipo y reportes exportables a Excel.

### Problema identificado
El área de TI tiene una sola persona de soporte técnico para alrededor de 200 equipos con Windows, macOS, iOS y Android.
El inventario se llevaba en un tablero de Monday que, tal como estaba configurado:

- dependía de la actualización manual y no tenía reglas que evitaran errores (series repetidas, un equipo asignado a dos personas);
- no permitía consultar fácilmente el historial de asignaciones ni generaba resguardos de entrega;
- tenía la información en columnas sueltas, sin relacionar equipo, colaborador, garantía y antivirus, justo cuando la empresa
  evalúa reemplazar su solución endpoint (Kaspersky);
- no avisaba de las garantías por vencer.

### Solución
Una aplicación web propia, con código abierto y sin costo de licencias, que:

- concentra equipos, colaboradores, garantías y solución de seguridad en una base de datos con reglas que no se pueden romper
  (serie única, una sola asignación activa por equipo, garantía posterior a la compra);
- registra cada entrega y devolución, conserva el historial y genera el **resguardo** listo para firmar;
- importa una sola vez el tablero de Monday (CSV) y desde ahí se vuelve la fuente oficial del inventario;
- muestra un tablero con totales, garantías por vencer y reportes por sistema operativo, área y antivirus;
- protege los datos personales con inicio de sesión, contraseñas cifradas (PBKDF2), roles y bitácora de cambios.

### Arquitectura
Aplicación web Jakarta EE organizada por capas (MVC) sobre GlassFish 8 y MySQL 8, con integración continua en GitHub Actions.

![Arquitectura](docs/arquitectura.png)

| Capa | Tecnología | Responsabilidad |
|---|---|---|
| Vista | JSP + JSTL, Bootstrap 5.3 | Pantallas y validaciones en el navegador |
| Seguridad | `FiltroSesion` | Sesión obligatoria; solo el rol Administrador modifica |
| Controlador | Servlets (Jakarta EE 11) | Peticiones, reglas y navegación |
| Modelo | `ReglasNegocio`, `Validador`, `ImportadorCSV`, `SeguridadUtil` | Reglas del negocio, validación, importación y cifrado |
| Acceso a datos | DAO + JDBC (MySQL Connector/J 9.4) | Consultas y transacciones |
| Base de datos | MySQL 8 | `usuario`, `equipo`, `colaborador`, `asignacion`, `bitacora` |

---

## Tabla de contenidos

La documentación completa está en la **[wiki del repositorio](https://github.com/RavenJoel/inventi/wiki)**:

| # | Sección | Contenido |
|---|---|---|
| 1 | [Resumen ejecutivo](#resumen-ejecutivo) | Descripción, problema, solución y arquitectura (esta página) |
| 2 | [Requerimientos](https://github.com/RavenJoel/inventi/wiki/Requerimientos) | Servidor de aplicaciones, base de datos, paquetes adicionales y versión de Java |
| 3 | [Instalación](https://github.com/RavenJoel/inventi/wiki/Instalacion) | Ambiente de desarrollo, pruebas manuales e implementación en producción |
| 4 | [Configuración](https://github.com/RavenJoel/inventi/wiki/Configuracion) | Archivos de configuración del producto y de los requerimientos |
| 5 | [Manual de usuario](https://github.com/RavenJoel/inventi/wiki/Manual-de-usuario) | Referencia para el usuario final |
| 6 | [Manual de administrador](https://github.com/RavenJoel/inventi/wiki/Manual-de-administrador) | Referencia para el usuario administrador |
| 7 | [Contribución](CONTRIBUTING.md) | Clonar, crear rama, pull request y merge |
| 8 | [Roadmap](https://github.com/RavenJoel/inventi/wiki/Roadmap) | Requerimientos que se implementarán en el futuro |
| 9 | [Casos de prueba](https://github.com/RavenJoel/inventi/wiki/Casos-de-prueba) | Pruebas unitarias, funcionales y de seguridad con sus resultados |
| 10 | [Plan de respaldo y recuperación](https://github.com/RavenJoel/inventi/wiki/Plan-de-respaldo-y-recuperacion) | Respaldos, restauración y rollback |
| 11 | [Documento de implementación](https://github.com/RavenJoel/inventi/wiki/Documento-de-implementacion) | Qué se instaló, dónde, cuándo, quién y qué versión |
| 12 | [Bitácora de cambios](CHANGELOG.md) | Versiones y cambios |

---

## Inicio rápido

```bash
# 1. Base de datos (crea la base, el usuario de la aplicación y datos de prueba)
mysql -u root -p < sql/inventi.sql

# 2. Configuración de la conexión
cp src/main/resources/db.properties.ejemplo src/main/resources/db.properties

# 3. Compilar, probar y empaquetar
mvn verify            # genera target/InvenTI.war y ejecuta las 16 pruebas JUnit

# 4. Desplegar en GlassFish 8
asadmin deploy target/InvenTI.war
```

Abre `http://localhost:8080/InvenTI`. El **WAR listo para desplegar** está en la versión
[v1.0.0](https://github.com/RavenJoel/inventi/releases/tag/v1.0.0).

### Usuarios de prueba

| Usuario | Contraseña | Rol | Puede |
|---|---|---|---|
| `jvaldez` | `Inventi#2026` | Administrador | Todo: altas, cambios, asignaciones, importación |
| `jefe.ti` | `Consulta#2026` | Consulta | Ver información y reportes |

> El repositorio solo contiene **datos de prueba ficticios**. No incluye datos reales de colaboradores,
> direcciones IP, contraseñas reales ni la configuración de la red de la empresa.

## Video de demostración

[![Demostración de InvenTI en YouTube](https://img.youtube.com/vi/0tsbr6qIDh0/hqdefault.jpg)](https://youtu.be/0tsbr6qIDh0)

▶️ **[Ver la demostración de InvenTI en YouTube](https://youtu.be/0tsbr6qIDh0)**

## Administración del proyecto

- **Issues** con descripción, análisis, solución y tiempo estimado: [issues](https://github.com/RavenJoel/inventi/issues?q=is%3Aissue)
- **Milestones**: Beta y GA (RC) · **Ramas**: `master`, `develop`, `feature/*` · **Pull requests** por funcionalidad
- **Tablero Kanban** en Zube sincronizado con los issues
- **Versiones**: [releases](https://github.com/RavenJoel/inventi/releases)
