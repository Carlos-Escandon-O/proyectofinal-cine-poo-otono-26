# Arquitectura

El proyecto es una aplicación JavaFX de escritorio. Su objetivo es mantener
separados la interfaz, las reglas de negocio, la persistencia y la integración
con la API externa. No hay servidor web propio ni backend remoto.

## Capas

```mermaid
flowchart LR
    subgraph Interfaz
        Vistas[Vistas JavaFX]
        Controladores[Controladores]
    end

    subgraph Servicios
        Servicios[Servicios de aplicacion]
        Importacion[Importacion de cartelera]
    end

    subgraph Datos
        DAO[DAO JDBC]
        MySQL[(MySQL)]
    end

    subgraph Externo
        API[API de Cinemex]
        Posters[Archivos de carteles]
    end

    Vistas --> Controladores
    Controladores --> Servicios
    Servicios --> DAO
    Servicios --> Importacion
    Importacion --> API
    Importacion --> Posters
    DAO --> MySQL
```

- `cinemex.vistas`: pantallas JavaFX y estilos. Recibe eventos del usuario y
muestra resultados; no accede directamente a la base de datos.
- `cinemex.controladores`: conecta eventos de la vista con servicios y actualiza
la interfaz.
- `cinemex.servicios`: reglas de negocio, autenticación, compra, importación y
resultados operables por la interfaz.
- `cinemex.dao`: acceso JDBC a MySQL, conexión y persistencia.
- `cinemex.api`: cliente HTTP y objetos de transferencia para la API de
Cinemex. La aplicación no expone JSON a las vistas.
- `cinemex.modelo`: entidades y enums del dominio.
- `cinemex.util`: configuración, hashing y almacenamiento de carteles.
- `src/main/resources`: CSS, SQL y recursos de la aplicación.

## Modelo de dominio

Las películas se representan como `Pelicula`. Una `Funcion` une una película
con una `Sala`, fecha y hora, idioma, formato y precio base. Una sala pertenece
a un `Cine` y contiene `Asiento`s. Una `Compra` pertenece a un `Cliente`, se
realiza sobre una función y contiene `Boleto`s. Un `Pago` corresponde a una
compra. `Usuario` es la base para `Cliente` y `Administrador`.

Valores importantes:

- `Clasificacion`: `AA`, `A`, `B`, `B15`, `C`, `D`.
- `EstatusPelicula`: `EN_CARTELERA`, `PROXIMAMENTE`, `RETIRADA`.
- `IdiomaFuncion`: `DOBLADA`, `SUBTITULADA`.
- `FormatoFuncion`: `DOS_D`, `TRES_D`.
- `TipoSala`: `TRADICIONAL`, `VIP`, `PLATINO`, `MACRO_XE`.
- `TipoBoleto`: `ADULTO`, `NINO`, `ADULTO_MAYOR`.
- `EstatusCompra`: `PENDIENTE`, `CONFIRMADA`, `CANCELADA`.
- `EstatusPago`: `PENDIENTE`, `APROBADO`, `RECHAZADO`.
- `MetodoPago`: `TARJETA_CREDITO`, `TARJETA_DEBITO`.

## Integración con la API

`CinemexApiClient` usa `java.net.http.HttpClient` y Jackson. Devuelve modelo
propio y oculta el JSON a las vistas. La importación corre en un hilo de fondo
al iniciar la aplicación. Guarda películas nuevas, programa funciones faltantes
y descarga carteles a `~/.cinemex/posters`. Los detalles están en
[api-cinemex.md](api-cinemex.md).

## Persistencia

La persistencia usa JDBC directo, sin ORM. `ConexionDB` abre conexiones MySQL.
Las operaciones que reservan asientos o cancelan compras usan transacciones.
Las restricciones de la base, como unicidad de asiento por función, sostienen
reglas que no dependen solo de la interfaz. Ver
[base-de-datos.md](base-de-datos.md).

## Compra

Una compra pendiente reserva asientos temporalmente. La confirmación depende de
un pago aprobado, de que no haya expirado la retención y de tener al menos un
boleto. No hay integración con una pasarela de pagos. Ver
[compra.md](compra.md).
