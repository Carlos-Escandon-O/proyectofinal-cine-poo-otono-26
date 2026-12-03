# Compra y reservas

Solo un cliente con sesión iniciada puede comprar. Un administrador no es un
`Cliente` para este flujo. La función debe estar en una película `EN_CARTELERA`
y su fecha y hora debe ser futura.

## Flujo

1. Se crea una compra `PENDIENTE` para una función.
2. Se agregan boletos con asiento y tipo. Se puede quitar un boleto, cambiar su
tipo o cancelar la compra mientras siga pendiente.
3. Se pide pago con método `TARJETA_CREDITO` o `TARJETA_DEBITO`, últimos 4
dígitos numéricos y una decisión de aprobación interna.
4. Si el pago está aprobado, no expiró la retención y hay al menos un boleto,
la compra queda `CONFIRMADA`, se guarda un pago `APROBADO` y se actualiza el
total.
5. Si el pago no está aprobado, la compra se cancela y los asientos se
liberan; en este flujo no se inserta un pago rechazado en la base.
6. Si la retención expira, la compra pendiente se cancela y se liberan los
asientos. Al iniciar la aplicación se cancelan compras pendientes expiradas.

## Retención

- Una compra pendiente reserva asientos por 10 minutos.
- Mientras está pendiente y no expiró, otro cliente no puede tomar el mismo
asiento para la misma función.
- La retención no es un bloqueo de fila persistente indefinido; el estado vive
en `compras` y `boletos`. La unicidad `funcion_id` + `asiento_id` evita dos
boletos para el mismo asiento.
- Al cancelar o expirar, se eliminan los boletos de la compra y el total queda
en 0.
- Las compras `CONFIRMADA` no liberan asientos; los boletos confirmados
mantienen ocupado el asiento.

## Boletos

- Mínimo por compra confirmada: 1.
- Máximo por compra: 10.
- Tipos: `ADULTO`, `NINO`, `ADULTO_MAYOR`.
- Factor sobre `precio_base`: `ADULTO` 1.00, `NINO` 0.60, `ADULTO_MAYOR` 0.50.
- Precio por boleto: `precio_base * factor`, escala 2, `RoundingMode.HALF_UP`.
- Total: suma de precios de boletos.
- Cada boleto recibe un código único `CIN-XXXXXXXX`, con 8 caracteres
alfanuméricos en mayúsculas derivados de un UUID.

## Pago

No hay pasarela externa. `pagar` recibe `aprobar` como booleano. No se
valida contra un banco, no se guarda número completo de tarjeta, no se guarda
CVV y no se tokeniza. Solo se persiste `metodo_pago`, `ultimos4`, `monto`,
`estatus` y `fecha_pago`. Los últimos 4 dígitos deben ser exactamente 4
números. No uses tarjetas reales.

Estados de pago: `PENDIENTE`, `APROBADO`, `RECHAZADO`. `PagoDAO` puede guardar
cualquiera de ellos, pero `ServicioCompra` solo inserta un pago aprobado al
confirmar la compra; un pago no aprobado cancela la compra sin insertar
`RECHAZADO`.

## Historial

Un cliente puede ver sus compras. La compra pendiente conserva cliente,
función, estatus, fecha, total y boletos; la vista se sincroniza con el estado
fresco de la base antes de operar. Una compra solo puede ser modificada por el
cliente dueño.
