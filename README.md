# InvenTI · Inventario de equipos de TI

Proyecto integrador del certificado **Productividad basada en herramientas tecnológicas** (Universidad Tecmilenio).
Autor: Joel Antonio Valdez Gómez · Profesor: Jesús Cázares Martínez.

[![CI](https://github.com/RavenJoel/inventi/actions/workflows/ci.yml/badge.svg)](https://github.com/RavenJoel/inventi/actions/workflows/ci.yml)
[![Build Status](https://app.travis-ci.com/RavenJoel/inventi.svg?branch=master)](https://app.travis-ci.com/RavenJoel/inventi)

## Descripción

InvenTI es una aplicación web para controlar el inventario de equipos de cómputo y dispositivos móviles del área de TI
de Element Alliance. Sustituye al tablero de Monday que se usaba como inventario y concentra en un solo lugar:

- los equipos, su número de serie, sistema operativo, garantía y solución de seguridad (antivirus/endpoint);
- los colaboradores y las asignaciones de equipos, con su **historial** completo;
- el **resguardo** de cada entrega, listo para imprimir o guardar como PDF y firmar;
- reportes por estado, sistema operativo, área y solución de seguridad, exportables a Excel;
- la importación inicial desde el CSV exportado del tablero de Monday.

> Este repositorio solo contiene **datos de prueba ficticios**. No incluye datos reales de colaboradores,
> direcciones IP, contraseñas reales ni la configuración de la red de la empresa.

## Requisitos y análisis

Los requerimientos de la Fase 2 (planteamiento) están registrados como **issues**, cada uno con su
descripción, análisis, solución y tiempo estimado. Se agrupan en dos milestones:

| Milestone | Contenido |
|---|---|
| **Beta** | Funcionalidad base: base de datos, inicio de sesión y roles, equipos, colaboradores, asignaciones, resguardos, importación desde Monday, tablero y reportes. |
| **GA (RC)** | Versión final: avisos por correo, separación en microservicios, despliegue en el servidor interno con HTTPS, respaldos automáticos, manual y capacitación. |

Lo que **no** se cubre en la primera versión está etiquetado como `fuera-de-alcance-v1`.

## Arquitectura

![Arquitectura de la solución](docs/arquitectura.png)

| Capa / componente | Tecnología | Responsabilidad |
|---|---|---|
| Cliente | Navegador web, Bootstrap 5.3, JavaScript | Interfaz responsiva y validaciones rápidas en el formulario |
| Seguridad | `FiltroSesion` (Servlet Filter) | Exige sesión; solo el rol Administrador puede modificar |
| Controlador | Servlets de Jakarta EE 11 | Reciben las peticiones, aplican reglas y eligen la vista |
| Modelo | Clases Java (`ReglasNegocio`, `Validador`, `ImportadorCSV`, `SeguridadUtil`) | Reglas del negocio, validaciones, importación y cifrado PBKDF2 |
| Vista | JSP + JSTL | Páginas del tablero, equipos, colaboradores, asignaciones, resguardo y reportes |
| Acceso a datos | DAO con JDBC, MySQL Connector/J 9.4 | Consultas y transacciones (asignar y devolver) |
| Base de datos | MySQL 8 | Tablas `usuario`, `equipo`, `colaborador`, `asignacion` y `bitacora` |
| Servidor de aplicaciones | Eclipse GlassFish 8.0.5, JDK 17 o superior | Ejecuta el WAR |
| Integración continua | Travis CI | Compila y ejecuta las pruebas JUnit en cada push y pull request |
| Administración del proyecto | GitHub (issues, milestones, ramas) + Zube | Seguimiento de tareas en tablero Kanban |

### Reglas importantes en la base de datos

- `numero_serie` y `etiqueta` son únicos (no se duplican equipos).
- Un equipo solo puede tener **una asignación activa**: columna generada `equipo_activo` con índice único.
- La garantía no puede vencer antes de la fecha de compra (`CHECK`).

## Ramas

- `master`: código estable (versión liberada).
- `develop`: integración de las funcionalidades terminadas.
- `feature/*`: una rama por tarea; se integra a `develop` mediante **pull request** que cierra su issue.

## Cómo ejecutarlo

1. Instala MySQL 8 y ejecuta `sql/inventi.sql` (crea la base, el usuario de la aplicación y datos de prueba).
2. Copia `src/main/resources/db.properties.ejemplo` como `db.properties` y ajusta la contraseña.
3. Abre el proyecto en NetBeans (Maven) y ejecútalo en GlassFish 8, o compila con `mvn package`
   y despliega `target/InvenTI.war`.
4. Entra a `http://localhost:8080/InvenTI`.

Usuarios de prueba (solo para el ambiente de desarrollo):

| Usuario | Contraseña | Rol |
|---|---|---|
| `jvaldez` | `Inventi#2026` | Administrador |
| `jefe.ti` | `Consulta#2026` | Consulta |

Para generar el hash de una contraseña nueva: `java -cp target/classes com.joel.inventi.modelo.SeguridadUtil "contraseña"`.

## Pruebas

```bash
mvn test
```

16 pruebas JUnit 5 sobre las reglas del negocio: validación de equipos y colaboradores, regla de asignación,
garantías por vencer, bloqueo por intentos fallidos, cifrado de contraseñas e importación del CSV de Monday.
Travis CI las ejecuta automáticamente (`.travis.yml`).

## Plan de rollback

Cada liberación se etiqueta en Git (por ejemplo `v0.1.0-beta`). Si una versión nueva falla en producción,
se vuelve a desplegar el WAR de la etiqueta anterior y, si hubo cambios en la base de datos, se restaura el
respaldo diario previo a la liberación.
