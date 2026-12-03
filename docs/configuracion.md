# Configuración

La aplicación lee propiedades simples `clave=valor`. No hay perfiles ni
variables de entorno propias. `config.properties` no se versiona.

## Resolución de `config.properties`

1. Se intenta `config.properties` en el directorio de trabajo.
2. Si no existe, se intenta `config.properties` en el classpath.
3. Si no aparece, se usan valores por defecto.

Si el archivo existe pero no puede leerse, se imprime un error en `stderr` y se
continúa con valores por defecto. Una propiedad vacía se trata como ausente.

Copia `config.properties.example` a `config.properties` y ajusta solo valores
locales.

## Propiedades

- `cinemex.api.base`: base HTTP de la API de películas, sin barra final. Por
defecto:
`https://cinemex-api-bye8gdg4chbsa7e3.northcentralus-01.azurewebsites.net/api/peliculas`.
- `db.url`: URL JDBC MySQL. Por defecto:
`jdbc:mysql://localhost:3306/cinemex?useUnicode=true&characterEncoding=utf8&serverTimezone=America/Mexico_City`.
- `db.user`: usuario MySQL. Por defecto `cinemex`.
- `db.password`: contraseña MySQL. Por defecto `cinemexpass`. Es un valor de
desarrollo; no lo uses en producción.

## MySQL

Se requiere MySQL 8 o superior. La base debe llamarse `cinemex`, salvo que
cambies `db.url`. El esquema usa UTF-8 (`utf8mb4`) y ordenamiento
`utf8mb4_unicode_ci`. La URL JDBC incluida usa `America/Mexico_City`; revisa la
zona horaria del servidor MySQL para que `funciones.fecha_hora` sea coherente.

El usuario necesita permisos para crear la base si ejecutas `schema.sql`, y
permisos de lectura y escritura sobre las tablas para ejecutar la aplicación.
La aplicación no crea ni migra tablas al arrancar; solo usa `schema.sql` como
script inicial.

## JavaFX y Maven

El proyecto compila con `maven.compiler.release=21`, usa JavaFX 25 y
`javafx-maven-plugin`. La propiedad `javafx.platform` en `pom.xml` define el
clasificador de artefactos JavaFX. El valor incluido es `mac-aarch64`. Cambia
solo esa propiedad para apuntar a otro sistema operativo o arquitectura; no
cambies versiones de dependencias para resolver un problema de plataforma sin
revisar compatibilidad.

## API de Cinemex

`cinemex.api.base` no requiere token. La aplicación necesita acceso de red para
la importación inicial y para carteles. Si la API no responde, la importación
devuelve un error y la aplicación sigue con datos ya presentes en MySQL.

## Carteles

Los carteles se guardan en `~/.cinemex/posters` y se referencian como
`posters/<id-api>.jpg`. Si un cartel no se puede descargar, la película puede
guardarse sin `poster_path`. Ese directorio es local y no se versiona.

## Seguridad

No pongas contraseñas, tokens ni secretos en `config.properties.example`, en
commits ni en documentación. `config.properties` está ignorado por Git. El pago
simulado solo guarda `metodo_pago` y `ultimos4`; no se implementa una pasarela.
