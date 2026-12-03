# API de Cinemex

La aplicación usa una API HTTP de películas para enriquecer la cartelera. No
expone una API propia. No requiere token. La base se configura con
`cinemex.api.base`; ver [configuracion.md](configuracion.md).

## Endpoints consumidos

Todos son `GET`, piden `Accept: application/json`, timeout de conexión de 10
segundos y timeout por solicitud de 20 segundos. La respuesta debe ser HTTP 200
con JSON.

- `GET {base}/populares?page=<n>`: lista paginada de películas populares.
- `GET {base}/cartelera?page=<n>`: lista paginada de películas en cartelera.
- `GET {base}/proximos-estrenos?page=<n>`: lista paginada de próximos estrenos.
- `GET {base}/<id>`: detalle de una película.

`page` empieza en 1. Las páginas de listado devuelven resultados, página actual
y total de páginas; el cliente interpreta esos campos. Se asume tamaño de página
20 en la paginación propia. Si `FAIL_ON_UNKNOWN_PROPERTIES` está desactivado,
campos nuevos en JSON se ignoran. Una respuesta no 200 o JSON no interpretable
produce error.

La API no expone búsqueda. `buscar` descarga páginas de cartelera y próximos
estrenos, filtra por título en el cliente, elimina duplicados por `id` y
pagina el resultado. La búsqueda no requiere acentos exactos solo si el título
contiene la cadena; la comparación es `lowercase` con `Locale.ROOT`.

La API no expone catálogo de géneros. `generos` toma una muestra de cartelera,
consulta hasta 8 detalles y construye géneros únicos. Un fallo en un detalle se
trata como `null` y no tumba toda la operación.

## Importación al arrancar

Al abrir la aplicación se importa el catálogo en segundo plano.

1. Se leen todas las salas; si no hay salas, no se programa nada.
2. Se recupera `cartelera` y `proximos-estrenos`, hasta 100 páginas por lista,
sin repetir películas por `id`, ignorando entradas sin id válido o título.
3. No se importa `populares` automáticamente.
4. Solo se piden detalles de películas nuevas, en lotes de 12. Si falla el
detalle, se usa la película base.
5. Las películas nuevas se insertan. Las ya importadas no se actualizan en este
paso.
6. Se completan hasta 4 funciones futuras por película durante 15 días, si no
hay suficientes. Horarios: 12:00, 15:00, 18:00, 21:00. Se rota entre salas.
Formato `DOS_D`, idioma `SUBTITULADA`, precio `95`. No se comprueba traslape
al crear estas funciones.
7. Los carteles se descargan a `~/.cinemex/posters`; si fallan, `poster_path`
puede quedar vacío.

## Campos JSON usados

- `id`
- `titulo`
- `sinopsis`
- `duracion`
- `clasificacion`
- `cartel`: ruta o URL del cartel.
- `fechaEstreno`
- `generos`: arreglo de géneros; se aceptan cadenas o objetos con `nombre`.
- `credits.crew`: lista de créditos; el director sale de una entrada con `job`
`Director` y `name`.

El nombre de género principal se deriva del primer elemento de `generos`, o
`General` si no hay géneros. `adulto` se deriva de `clasificacion`: `R`,
`NC-17` o `D`. El director se deriva de `credits.crew`. La clasificación de
adulto no es un campo JSON separado.

Si `duracion` no es positiva, se usa 90 minutos. `titulo`, el género principal
y `director` se truncan a los límites de MySQL. `sinopsis` no se trunca en este
paso.

## Clasificación

`Clasificacion` local es `AA`, `A`, `B`, `B15`, `C`, `D`. Si la API no trae
clasificación, se usa `C` si `adulto` es verdadero, si no `B`. Si la API trae
un valor propio, se traduce:

- `PG` a `A`.
- `PG-13`, `PG13`, `TV-14` a `B15`.
- `R` a `C`.
- `NC-17`, `D`, `ADULT` a `D`.
- `AA`, `TV-Y7` a `AA`.
- Cualquier otro valor a `B`.

## Estatus de película

Una película con `fechaEstreno` cuyos primeros 10 caracteres son una fecha
futura queda `PROXIMAMENTE`. Fechas no reconocibles o fechas pasadas quedan
`EN_CARTELERA`. El esquema también admite `RETIRADA`.
