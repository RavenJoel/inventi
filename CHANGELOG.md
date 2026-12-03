# Bitácora de cambios

Todas las versiones de InvenTI. El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/)
y las versiones siguen el versionamiento semántico.

## [1.0.0] - 2026-12-03 · Fase 4: Resultados
### Agregado
- Documentación completa en la wiki: requerimientos, instalación, configuración, manuales de usuario y de
  administrador, casos de prueba, plan de respaldo y documento de implementación.
- Resumen ejecutivo y tabla de contenidos en el README.
- Guía de contribución (`CONTRIBUTING.md`) y esta bitácora de cambios.
- WAR de la aplicación publicado en la release v1.0.0.
- Script de respaldo de la base de datos (`scripts/respaldo.sh`).
### Cambiado
- Versión del proyecto a 1.0.0.

## [0.1.1-beta] - 2026-11-29
### Agregado
- Integración continua con GitHub Actions (`mvn verify` y 16 pruebas JUnit en cada push y pull request).

## [0.1.0-beta] - 2026-11-29 · Fase 3: Ejecución
### Agregado
- Estructura del proyecto y base de datos MySQL con reglas de integridad.
- Inicio de sesión con contraseñas cifradas (PBKDF2), roles, bloqueo por intentos y bitácora.
- Alta, consulta, modificación, búsqueda y baja de equipos; solución de seguridad por equipo.
- Registro de colaboradores.
- Asignación y devolución de equipos, historial y resguardo para imprimir.
- Importación inicial desde el CSV del tablero de Monday.
- Tablero principal y reportes con exportación a Excel.
- Configuración de Travis CI.
