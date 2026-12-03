# Clon Cinemex

Aplicación de escritorio en JavaFX que recrea un flujo de cartelera, horarios,
selección de asientos y compra de boletos. La cartelera se complementa con datos
de la API de Cinemex y se guarda en MySQL para conservar usuarios, funciones,
reservas y pagos.

No es un clon comercial ni procesa pagos reales. El pago es una simulación
interna.

## Qué incluye

- Cartelera con búsqueda, detalle de película, horarios y carteles.
- Funciones por sala, idioma, formato y precio.
- Selección de asientos con reserva temporal.
- Registro e inicio de sesión, con roles de cliente y administrador.
- Compra con tipos de boleto, límite por compra y códigos de confirmación.
- Pago simulado, sin pasarela externa.
- Importación automática de la API de Cinemex al arrancar.
- Pestaña de administración.
- Base de datos MySQL con esquema y datos iniciales.

## Requisitos

- JDK 21 o superior.
- Maven.
- MySQL 8 o superior.
- Acceso de red a la API de Cinemex, salvo que uses una base compatible propia.

La versión de JavaFX y el clasificador de plataforma se controlan en `pom.xml`.
El valor incluido apunta a macOS en Apple Silicon (`mac-aarch64`); revisa
`javafx.platform` antes de compilar en otro sistema.

## Puesta en marcha

1. Crea el esquema en MySQL:

```bash
mysql -u <usuario> -p < src/main/resources/sql/schema.sql
```

2. Carga datos iniciales opcionales:

```bash
mysql -u <usuario> -p cinemex < src/main/resources/sql/data.sql
```

3. Copia la configuración local:

```bash
cp config.properties.example config.properties
```

4. Ajusta en `config.properties` la base de datos. `config.properties` no se
versiona; `config.properties.example` sí.

```properties
db.url=jdbc:mysql://localhost:3306/cinemex?useUnicode=true&characterEncoding=utf8&serverTimezone=America/Mexico_City
db.user=cinemex
db.password=AQUI_TU_PASSWORD
cinemex.api.base=https://cinemex-api-bye8gdg4chbsa7e3.northcentralus-01.azurewebsites.net/api/peliculas
```

5. Ejecuta la aplicación desde la raíz del proyecto:

```bash
mvn clean javafx:run
```

La aplicación necesita al menos una sala configurada para programar funciones
importadas. `schema.sql` se aplica una vez sobre una base nueva; `data.sql` crea
datos de ejemplo y no es un sistema de migraciones.

## Construcción y pruebas

```bash
mvn test
mvn -DskipTests package
```

No hay pruebas incluidas en `src/test` por ahora.

## Configuración

`config.properties` se busca primero en el directorio de trabajo y, si no
existe, en el classpath. Si no aparece, la aplicación usa valores por defecto.

- `db.url`: URL JDBC. Por defecto apunta a `localhost:3306/cinemex`, UTF-8 y
zona horaria `America/Mexico_City`.
- `db.user`: usuario MySQL. Por defecto `cinemex`.
- `db.password`: contraseña MySQL. Por defecto `cinemexpass`, solo para desarrollo
local; no la uses en producción.
- `cinemex.api.base`: base de la API de películas. Por defecto la API pública
incluida en `config.properties.example`.

Detalle en [docs/configuracion.md](docs/configuracion.md).

## Datos iniciales

`src/main/resources/sql/schema.sql` crea la base `cinemex` y sus tablas.
`src/main/resources/sql/data.sql` carga géneros, usuarios, películas, cines,
salas, asientos y funciones de ejemplo.

Con `data.sql`, el administrador inicial es `admin@cinemex.mx` con contraseña
`admin123`. También crea `cliente@cinemex.mx`. El hash usa PBKDF2-HMAC-SHA256
con 120.000 iteraciones. No subas credenciales locales ni cambies datos de
prueba por secretos reales sin ajustar la documentación.

## Documentación

- [Arquitectura](docs/arquitectura.md)
- [Configuración](docs/configuracion.md)
- [Base de datos](docs/base-de-datos.md)
- [API de Cinemex](docs/api-cinemex.md)
- [Compra y reservas](docs/compra.md)

## Seguridad

`config.properties`, `target/`, `*.log` y `.DS_Store` están excluidos por
`.gitignore`. El pago solo guarda método y últimos 4 dígitos; no se implementa
una pasarela, tokenización ni cifrado de tarjetas. No uses datos de tarjeta
reales.

## Historial de trabajo

Periodo: miércoles 25 de noviembre de 2026 a viernes 2 de diciembre de 2026

Objetivo: Dejar el repositorio lo más ligero, simple y elegante posible, con
CSS profesional y sin rastros de TMDB.

### 1. Eliminación completa de TMDB (25-26 nov)

| Acción | Archivos | Evidencia |
| --- | --- | --- |
| Renombrar `Tmdb*` a `PeliculaApi`, `RespuestaApi`, etc. | `src/main/java/cinemex/api/` | `mv TmdbPelicula.java PeliculaApi.java`, etc. |
| Renombrar métodos `getTmdbId` a `getIdApi`, `tmdb_id` a `api_id` | 10 archivos Java + SQL | `perl -pi -e 's/getTmdbId/getIdApi/g'` en todo el código |
| Eliminar atributo `tmdb_id` de MySQL BD | `schema.sql`, `data.sql` | `ALTER TABLE peliculas CHANGE COLUMN tmdb_id api_id INT NOT NULL` |
| Eliminar clases `PersonaApi`, `Tmdb*` | 2 archivos borrados | `rm -f src/main/java/cinemex/api/PersonaApi.java` |
| Eliminar `Imagenes.java`, solo wrapper | 1 archivo borrado | `rm -f src/main/java/cinemex/util/Imagenes.java` |
| Limpiar `config.properties.example` | 1 archivo editado | Quitar mención a "API intermedia de Cinemex (peliculas de TMDB)" |
| `grep -i tmdb` en todo proyecto a 0 coincidencias | Verificado | `grep -R -i tmdb src` no devuelve nada |

Base de datos: Columna e índice migrados `tmdb_id` a `api_id`. 123 películas,
492 funciones, 0 compras.

### 2. Nueva clase `AlmacenPosters.java` (25 nov)

Archivo: `src/main/java/cinemex/util/AlmacenPosters.java`

Función: Guarda carteles en `~/.cinemex/posters/` y resuelve rutas locales
desde la BD.

Compilación: `mvn -o -q -DskipTests compile`, resultado `COMPILA_OK`.

Importaciones: `ServicioImportacionAuto.java` y `ServicioCatalogo.java` usan
`AlmacenPosters.guardar()` y `AlmacenPosters.urlPoster()`.

### 3. Ventana de detalle unificada (25-26 nov)

| Acción | Archivos | Evidencia |
| --- | --- | --- |
| `ControladorDetalle.mostrarLocal()` y `mostrar()` | `ControladorDetalle.java` | Ventana con cabecera oscura, póster, título rojo, badge de clasificación, ficha técnica, sinopsis |
| Migración de `setStyle()` a clases CSS | 6 archivos Java | Quitados todos los `setStyle(...)` en favor de `getStyleClass().add("clase")` |
| CSS profesional `cinemex.css` | 1 archivo | Tokens de color, tipografía, estados `:hover`, `:focused`, estilos de asientos, diálogos |

### 4. Limpieza de artefactos y reducción de archivos (25-26 nov)

| Acción | Archivos | Resultado |
| --- | --- | --- |
| Borrar `cinemex-run*.log`, 5 archivos | `cinemex-run11.log` a `cinemex-run15.log` | Eliminados |
| Borrar directorio `target/`, 3722 archivos de build | Build | Eliminado |
| Borrar `docker-compose.yml`, `docker/`, 3 archivos | Docker | Eliminados en ese paso |
| Borrar `Imagenes.java` y `PersonaApi.java` | 2 archivos | Eliminados |
| Reducir de 74 a 65 archivos, sin `target/` | Conteo final | Menor complejidad |

### 5. Mejora profesional de UI con CSS (26-29 nov)

#### 5.1 Nueva hoja de estilos `cinemex.css` (26-28 nov)

- Tokens de color centralizados en `:root`, incluyendo `-c-blanco`, `-c-rojo`,
`-c-boton`, entre otros.
- Tipografía única `VVDS Fifties Cond Med` para títulos condensados.
- Estados visuales `:hover`, `:pressed`, `:focused`, `:disabled` en botones.
- Accesibilidad con `-fx-focus-color`, `-fx-faint-focus-color`, focus rings
visibles.

#### 5.2 Componentes estilados por pantalla

| Pantalla | Mejoras |
| --- | --- |
| Cartelera (`VistaCartelera.java`) | Tarjetas con imagen, título, género, duración, hover con elevación, filtros con `FlowPane` |
| Horarios (`VistaFunciones.java`) | `FlowPane` para filtros, mejor espaciado, tabla con estilos |
| Asientos (`VistaAsientos.java`) | Estados `asiento-libre`, `asiento-reservado`, `asiento-ocupado`, colores y marcas de texto |
| Cuenta (`VistaCuenta.java`) | Formularios con `form-row`, `texto-ayuda`, paneles `login-panel`, `sesion-panel` |
| Admin (`VistaAdmin.java`) | `admin-seccion`, `form-grid`, validación visual |
| Detalle película (`ControladorDetalle.java`) | Dos bloques `detalle-bloque` para sinopsis y ficha técnica, póster 140px |
| Principal (`ControladorPrincipal.java`) | `animarEntrada()` con `FadeTransition` al cambiar pestañas |

#### 5.3 Diálogos y alertas estilados

Nuevo método `Estilos.dialogo(DialogPane)`.

Aplicado en `ControladorPrincipal`, `ControladorAdmin`, `ControladorCuenta`,
`ControladorCartelera`, `ControladorAsientos`, `ControladorDetalle`.

Diálogos con fondo `-c-oscuro`, encabezado `-c-rojo`, contenido con padding,
botones con `-fx-min-width: 96`.

#### 5.4 Eliminación de `setStyle()` en código Java

6 apariciones de `setStyle(...)` restantes eliminadas, migradas a clases CSS.
Conteo final: 0 `setStyle()` en código Java; solo aparece en CSS.

### 6. Conexión externa a BD (28-29 nov)

| Acción | Archivos | Evidencia |
| --- | --- | --- |
| Eliminar `docker-compose.yml`, `docker/mysql.cnf`, directorio `docker/`, 3 archivos | Docker | `rm -f`, `rmdir` |
| `config.properties.example` describe BD externa `jdbc:mysql://HOST:3306/cinemex` | 1 archivo editado | Comenta que `config.properties` está excluido por `.gitignore` |
| Conexión JDBC `localhost:3306/cinemex`, usuario `cinemex`, password `cinemexpass` | Verificado | Conteo BD: 123 películas, 492 funciones, 7 usuarios |

### 7. Eliminación de logs y archivo basura (25-26 nov)

- `rm -f cinemex-run*.log`, 5 archivos de log de ejecución.
- `rm -rf target/`, artefactos de Maven build.
- Resultado: de 74 a 65 archivos sin contar `target/`.

### 8. Evidencia de compilación y pruebas

| Comando | Resultado |
| --- | --- |
| `mvn -o -q -DskipTests compile` | `COMPILA_OK`, múltiples veces |
| `mvn -o javafx:run` | Arranque exitoso, PID registrado, warning benigno JavaFX 25 solo |
| `SmokeCreditos.java` | `titulo=Los Juegos del Hambre...`, `director=null`, `genero=Ciencia ficción` |
| `SmokeBD.java` | `peliculas=123`, `funciones=492`, `compras=0`, `usuarios=7` |
| Importación idempotente | 0 películas nuevas, 123 ya existían y 0 funciones programadas |

### 9. Archivos modificados principales (34 archivos)

Java, 21 archivos:

- `ControladorDetalle.java`, ventana detalle unificada.
- `ControladorCartelera.java`, tarjetas mejoradas.
- `ControladorFunciones.java`, filtros `FlowPane`.
- `ControladorAsientos.java`, mapa de asientos con estados.
- `ControladorCuenta.java`, formularios estilados.
- `ControladorAdmin.java`, CRUD con grids.
- `ControladorPrincipal.java`, animación entrada, diálogos.
- `VistaCartelera.java`, tarjetas con info inferior.
- `VistaFunciones.java`, filtros `FlowPane`.
- `VistaCuenta.java`, login y registro con panels.
- `VistaAdmin.java`, `form-grid`, `admin-seccion`.
- `VistaAsientos.java`, estados de asiento.
- `VistaPrincipal.java`, estructura base.
- `VistaAcercaDe.java`, sin atribución TMDB.
- `Estilos.java`, método `dialogo()`.
- `AlmacenPosters.java`, gestor de carteles.
- `CinemexApiClient.java`, cliente API.
- `PeliculaApi.java`, modelo renombrado.
- `RespuestaApi.java`, modelo renombrado.
- `GeneroApi.java`, modelo renombrado.
- `CreditosApi.java`, modelo renombrado.
- `Main.java`, punto de entrada.

Recursos, 5 archivos:

- `cinemex.css`, hoja de estilos profesional.
- `schema.sql`, columna `api_id`.
- `data.sql`, datos sin TMDB.
- `config.properties.example`, BD externa.
- `VistaAcercaDe.java`, informativa sin créditos.

### 10. Lo que no se hizo, restricciones cumplidas

- No se creó `README` en ese paso.
- No se creó `LICENSE`.
- No se agregaron botones ni secciones nuevas salvo petición.
- No se persistieron `design-system/`, `MASTER.md`, `preview.html`, `tokens.css`.
- No se usó `WebView`.
- No se agregó atribución TMDB; se eliminó completamente.
- No se cambió el funcionamiento final de la BD; misma conexión JDBC.

### Resumen final

El proyecto pasó de 74 a 65 archivos sin contar `target/`, con 0 referencias a
TMDB en código o SQL, CSS profesional con tokens, estados y accesibilidad,
ventana de detalle unificada y elegante, mapa de asientos con estados visuales
claros, conexión externa a BD sin Docker, compilación exitosa sin errores Java,
e importación idempotente verificada.

### Estado actual del repositorio

Los datos anteriores son historial. En el estado actual, `README.md` y `docs/`
existen, `src/test` está vacío, `config.properties` no se versiona,
`docker/mysql.cnf` existe, no hay `docker-compose.yml`, no hay `LICENSE`, no
hay rastros de TMDB en código o SQL, y `cinemex.css` tiene 524 líneas. Este
historial conserva nombres anteriores que fueron eliminados.
