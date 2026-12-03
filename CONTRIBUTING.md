# Guía de contribución

¡Gracias por contribuir a InvenTI! El proyecto usa un flujo con dos ramas principales y una rama por cada cambio:

| Rama | Uso |
|---|---|
| `master` | Versión estable liberada. Solo recibe cambios desde `develop`. |
| `develop` | Integración de las funcionalidades terminadas. |
| `feature/<nombre>` | Una rama por issue o funcionalidad. |
| `fix/<nombre>` | Corrección de un error. |

Ningún cambio entra a `develop` o a `master` sin **pull request** y sin que pasen las pruebas de la integración continua.

## Requisitos previos

- Git y una cuenta de GitHub.
- JDK 17 o superior y Maven 3.9 (o NetBeans, que incluye Maven).
- MySQL 8 y GlassFish 8 para probar la aplicación (ver [Instalación](https://github.com/RavenJoel/inventi/wiki/Instalacion)).

## Pasos para contribuir

### 1. Elige o crea un issue
Revisa los [issues abiertos](https://github.com/RavenJoel/inventi/issues). Si tu cambio no tiene uno, créalo con
**Descripción**, **Análisis**, **Solución** y **Tiempo estimado**, y asígnale etiquetas de tipo y prioridad.

### 2. Clona el repositorio
```bash
git clone https://github.com/RavenJoel/inventi.git
cd inventi
```
Si no eres colaborador, primero haz un **fork** desde GitHub y clona tu copia.

### 3. Crea una rama a partir de `develop`
```bash
git checkout develop
git pull origin develop
git checkout -b feature/aviso-garantias-correo
```

### 4. Haz tus cambios y pruébalos
```bash
mvn verify          # compila y ejecuta las pruebas JUnit
```
- Agrega pruebas JUnit para las reglas nuevas (en `src/test/java`).
- No subas datos reales ni contraseñas: `src/main/resources/db.properties` está en `.gitignore`.

### 5. Haz commit con un mensaje claro
```bash
git add -A
git commit -m "Aviso por correo de garantías por vencer" -m "Closes #20"
```
`Closes #<número>` cierra el issue automáticamente cuando el pull request se integra.

### 6. Sube la rama y abre el pull request
```bash
git push -u origin feature/aviso-garantias-correo
```
En GitHub, abre un **pull request** de tu rama hacia **`develop`**. Describe qué cambia, cómo lo probaste
y qué issue cierra. (Con GitHub CLI: `gh pr create --base develop`).

### 7. Espera la revisión y el merge
- La integración continua (GitHub Actions) compila y ejecuta las pruebas; el pull request debe quedar en verde.
- El responsable del proyecto revisa el código. Atiende los comentarios con nuevos commits en la misma rama.
- Cuando se aprueba, se integra con **Merge pull request** (merge commit) y la rama se conserva como historial.

### 8. Liberación
Cuando `develop` reúne las funcionalidades de un milestone, se abre un pull request de `develop` a `master`,
se etiqueta la versión (`git tag -a v1.1.0`) y se publica la release con el WAR.

## Estilo del código

- Java 17, paquetes `com.joel.inventi.{modelo,dao,controlador}` según la capa (MVC).
- Las reglas del negocio van en el modelo (para poder probarlas sin base de datos).
- Nombres y mensajes en español; consultas SQL siempre con `PreparedStatement`.
