# Base de datos

MySQL 8 o superior. El esquema está en `src/main/resources/sql/schema.sql` y los
datos iniciales opcionales en `src/main/resources/sql/data.sql`.

## Inicialización

```bash
mysql -u <usuario> -p < src/main/resources/sql/schema.sql
mysql -u <usuario> -p cinemex < src/main/resources/sql/data.sql
```

`schema.sql` ejecuta `CREATE DATABASE IF NOT EXISTS cinemex`, pero crea tablas
sin `IF NOT EXISTS`. Aplícalo una vez sobre una base nueva. No hay migraciones
versionadas. `data.sql` contiene inserts y `INSERT IGNORE`, pero no es seguro
asumir que puede ejecutarse repetidamente sobre datos ya cargados. No borra
datos ni reinicia contadores.

## Tablas

- `usuarios`: nombre, correo único, hash de contraseña, rol `CLIENTE` o
`ADMINISTRADOR`, fecha de registro. Las contraseñas no se guardan en claro.
- `peliculas`: `api_id` único, título, sinopsis, duración, género, director,
clasificación, estatus, `poster_path`, fecha de importación. Estatus permitido:
`EN_CARTELERA`, `PROXIMAMENTE`, `RETIRADA`.
- `generos`: catálogo de géneros con nombre único.
- `cines`: nombre, dirección, ciudad.
- `salas`: sala perteneciente a un cine, número, tipo, filas y columnas. Tipo
permitido: `TRADICIONAL`, `VIP`, `PLATINO`, `MACRO_XE`. Número único por cine.
- `asientos`: fila y número dentro de una sala. Par `fila` y `numero` único por
sala.
- `funciones`: película, sala, fecha y hora, idioma, formato y precio base.
Idioma `DOBLADA` o `SUBTITULADA`; formato `DOS_D` o `TRES_D`.
- `compras`: cliente, función, estatus, fecha, total. Estatus `PENDIENTE`,
`CONFIRMADA`, `CANCELADA`.
- `boletos`: compra, función, asiento, tipo, precio, código único. Tipo
`ADULTO`, `NINO`, `ADULTO_MAYOR`. Un asiento no puede repetirse para la misma
función.
- `pagos`: un pago por compra, monto, método, últimos 4 dígitos, estatus, fecha.
Método `TARJETA_CREDITO` o `TARJETA_DEBITO`; estatus `PENDIENTE`, `APROBADO`,
`RECHAZADO`.

## Integridad

- Las funciones referencian películas y salas.
- Las compras referencian usuarios y funciones.
- Los boletos referencian compras, funciones y asientos.
- Los pagos referencian compras con `ON DELETE CASCADE`.
- Los boletos se eliminan en cascada al eliminar su compra.
- Al eliminar una sala se eliminan sus asientos; al eliminar un cine se eliminan
sus salas.
- `uq_boleto_asiento_funcion` impide reservar dos boletos para el mismo asiento
en la misma función.

## Funciones y horario

Una función guarda duración indirectamente por la película. El fin considerado
para traslape es inicio más duración de la película más 20 minutos de limpieza.
El precio del boleto se calcula desde `precio_base` por el factor del tipo, con
redondeo `HALF_UP` a 2 decimales.

## Datos iniciales

`data.sql` crea géneros, `admin@cinemex.mx`, `cliente@cinemex.mx`, películas de
prueba, dos cines, cuatro salas, asientos generados por sala y funciones. El
administrador inicial es `admin@cinemex.mx` con contraseña `admin123`, según el
comentario del script. El hash insertado usa PBKDF2-HMAC-SHA256 con 120.000
iteraciones. `data.sql` también inserta ejemplos de la API con `INSERT IGNORE`.

## Convenciones

- `db.url` usa `useUnicode=true`, `characterEncoding=utf8` y
`serverTimezone=America/Mexico_City`.
- `schema.sql` no usa `DROP DATABASE`.
- `target/` no forma parte del esquema ni se versiona.
