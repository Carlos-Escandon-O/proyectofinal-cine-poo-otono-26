package cinemex.servicios;

import cinemex.dao.BoletoDAO;
import cinemex.dao.CompraDAO;
import cinemex.dao.PagoDAO;
import cinemex.modelo.Asiento;
import cinemex.modelo.Boleto;
import cinemex.modelo.Cliente;
import cinemex.modelo.Compra;
import cinemex.modelo.EstatusCompra;
import cinemex.modelo.EstatusPago;
import cinemex.modelo.Funcion;
import cinemex.modelo.MetodoPago;
import cinemex.modelo.Pago;
import cinemex.modelo.TipoBoleto;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class ServicioCompra {
    private final CompraDAO comprasDAO = new CompraDAO();
    private final BoletoDAO boletosDAO = new BoletoDAO();
    private final PagoDAO pagosDAO = new PagoDAO();
    private final ServicioAutenticacion autenticacion;

    public ServicioCompra(ServicioAutenticacion autenticacion) {
        this.autenticacion = autenticacion;
    }

    public Resultado iniciarCompra(Funcion funcion) {
        Cliente cliente = autenticacion.getClienteActual();
        if (cliente == null) return Resultado.error("Inicia sesion como cliente para comprar boletos.");
        if (funcion == null) return Resultado.error("Selecciona una funcion.");
        if (!funcion.getPelicula().estaEnCartelera()) return Resultado.error("La pelicula ya no esta en cartelera.");
        if (!funcion.getFechaHora().isAfter(LocalDateTime.now())) return Resultado.error("Esa funcion ya paso.");
        try {
            Compra compra = new Compra(0, cliente, funcion);
            compra.setId(comprasDAO.insertar(compra));
            return Resultado.exito("Asientos retenidos por 10 minutos.", compra);
        } catch (SQLException e) {
            return Resultado.error("No se pudo iniciar la compra.");
        }
    }

    public Resultado agregarBoleto(Compra compra, Asiento asiento, TipoBoleto tipo) {
        Resultado verificacion = verificarPendiente(compra);
        if (!verificacion.isOk()) return verificacion;
        Compra fresca = verificacion.getDato();
        if (fresca.getBoletos().size() >= Compra.MAX_BOLETOS) {
            return Resultado.error("El maximo es " + Compra.MAX_BOLETOS + " boletos por compra.");
        }
        BigDecimal precio = fresca.getFuncion().calcularPrecio(tipo);
        String codigo = "CIN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        try (Connection conn = cinemex.dao.ConexionDB.obtener()) {
            conn.setAutoCommit(false);
            Boleto boleto = boletosDAO.reservar(conn, fresca.getId(), fresca.getFuncion().getId(),
                    asiento, tipo, precio, codigo);
            conn.commit();
            fresca.agregarBoleto(boleto);
            return Resultado.exito("Asiento " + asiento + " reservado.", boleto);
        } catch (IllegalStateException e) {
            return Resultado.error(e.getMessage());
        } catch (SQLException e) {
            return Resultado.error("No se pudo reservar el asiento.");
        }
    }

    public Resultado quitarBoleto(Compra compra, Boleto boleto) {
        Resultado verificacion = verificarPendiente(compra);
        if (!verificacion.isOk()) return verificacion;
        Compra fresca = verificacion.getDato();
        try (Connection conn = cinemex.dao.ConexionDB.obtener()) {
            conn.setAutoCommit(false);
            boletosDAO.eliminar(conn, boleto.getId());
            try (PreparedStatement ps = conn.prepareStatement("UPDATE compras SET total = total - ? WHERE id=?")) {
                ps.setBigDecimal(1, boleto.getPrecio());
                ps.setInt(2, fresca.getId());
                ps.executeUpdate();
            }
            conn.commit();
            fresca.quitarBoleto(boleto);
            return Resultado.exito("Asiento liberado.");
        } catch (SQLException e) {
            return Resultado.error("No se pudo liberar el asiento.");
        }
    }

    public Resultado cambiarTipoBoleto(Compra compra, Boleto boleto, TipoBoleto tipo) {
        Resultado verificacion = verificarPendiente(compra);
        if (!verificacion.isOk()) return verificacion;
        Compra fresca = verificacion.getDato();
        BigDecimal nuevoPrecio = fresca.getFuncion().calcularPrecio(tipo);
        BigDecimal diferencia = nuevoPrecio.subtract(boleto.getPrecio());
        try (Connection conn = cinemex.dao.ConexionDB.obtener()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE boletos SET tipo_boleto=?, precio=? WHERE id=?")) {
                ps.setString(1, tipo.name());
                ps.setBigDecimal(2, nuevoPrecio);
                ps.setInt(3, boleto.getId());
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("UPDATE compras SET total = total + ? WHERE id=?")) {
                ps.setBigDecimal(1, diferencia);
                ps.setInt(2, fresca.getId());
                ps.executeUpdate();
            }
            conn.commit();
            boleto.setTipoBoleto(tipo);
            boleto.setPrecio(nuevoPrecio);
            fresca.setTotal(fresca.getTotal().add(diferencia));
            return Resultado.exito("Tipo de boleto actualizado.");
        } catch (SQLException e) {
            return Resultado.error("No se pudo cambiar el tipo de boleto.");
        }
    }

    public Resultado pagar(Compra compra, MetodoPago metodo, String ultimos4, boolean aprobar) {
        Resultado verificacion = verificarPendiente(compra);
        if (!verificacion.isOk()) return verificacion;
        Compra fresca = verificacion.getDato();
        if (fresca.getBoletos().size() < Compra.MIN_BOLETOS) {
            return Resultado.error("Selecciona al menos un asiento.");
        }
        if (ultimos4 == null || !ultimos4.matches("\\d{4}")) {
            return Resultado.error("Escribe los ultimos 4 digitos de la tarjeta.");
        }
        Pago pago = new Pago(0, fresca.getId(), fresca.calcularTotal(), metodo, ultimos4,
                aprobar ? EstatusPago.APROBADO : EstatusPago.RECHAZADO);
        if (!fresca.confirmar(pago)) {
            cancelarEnBD(fresca);
            return Resultado.error("Pago rechazado. Los asientos fueron liberados.");
        }
        try {
            pago.setId(pagosDAO.insertar(pago));
            comprasDAO.actualizar(fresca.getId(), EstatusCompra.CONFIRMADA, fresca.calcularTotal());
            StringBuilder codes = new StringBuilder();
            for (Boleto boleto : fresca.getBoletos()) {
                if (codes.length() > 0) codes.append(", ");
                codes.append(boleto.getCodigo());
            }
            return Resultado.exito("Compra confirmada. Codigos: " + codes, fresca);
        } catch (SQLException e) {
            return Resultado.error("La compra se confirmo pero no se pudo guardar el pago.");
        }
    }

    public Resultado cancelarCompra(Compra compra) {
        Resultado verificacion = verificarPendiente(compra);
        if (!verificacion.isOk()) return verificacion;
        return cancelarEnBD(verificacion.getDato());
    }

    public Resultado historial() {
        Cliente cliente = autenticacion.getClienteActual();
        if (cliente == null) return Resultado.error("Inicia sesion para ver tu historial.");
        try {
            return Resultado.exito("Historial", comprasDAO.listarPorCliente(cliente.getId()));
        } catch (SQLException e) {
            return Resultado.error("No se pudo consultar tu historial.");
        }
    }

    public List<Integer> asientosOcupados(int funcionId) {
        try {
            return boletosDAO.listarAsientosOcupados(funcionId);
        } catch (SQLException e) {
            return List.of();
        }
    }

    public void expirarPendientes() {
        try {
            for (Compra compra : comprasDAO.listarPendientesExpiradas()) {
                cancelarEnBD(compra);
            }
        } catch (SQLException e) {
            System.err.println("No se pudieron expirar compras pendientes: " + e.getMessage());
        }
    }

    private Resultado verificarPendiente(Compra compra) {
        if (compra == null) return Resultado.error("No hay una compra activa.");
        Cliente cliente = autenticacion.getClienteActual();
        if (cliente == null || compra.getCliente() == null || compra.getCliente().getId() != cliente.getId()) {
            return Resultado.error("La compra no pertenece a tu cuenta.");
        }
        try {
            Compra fresca = comprasDAO.buscarPorId(compra.getId());
            if (fresca == null) return Resultado.error("La compra ya no existe.");
            if (fresca.getEstatus() != EstatusCompra.PENDIENTE) return Resultado.error("La compra ya no esta pendiente.");
            if (fresca.haExpirado()) {
                cancelarEnBD(compra);
                return Resultado.error("La retencion de 10 minutos expiro. Los asientos fueron liberados.");
            }
            // Se copia el estado fresco al objeto del controlador para que la
            // vista vea los boletos y el total actualizados despues de cada operacion.
            sincronizar(compra, fresca);
            return Resultado.exito("Compra vigente", compra);
        } catch (SQLException e) {
            return Resultado.error("No se pudo consultar la compra.");
        }
    }

    private void sincronizar(Compra destino, Compra fresca) {
        destino.setEstatus(fresca.getEstatus());
        destino.setFechaCreacion(fresca.getFechaCreacion());
        destino.setTotal(fresca.getTotal());
        destino.setBoletos(new java.util.ArrayList<>(fresca.getBoletos()));
        if (fresca.getCliente() != null) {
            destino.setCliente(fresca.getCliente());
        }
        if (fresca.getFuncion() != null) {
            destino.setFuncion(fresca.getFuncion());
        }
    }

    private Resultado cancelarEnBD(Compra compra) {
        try (Connection conn = cinemex.dao.ConexionDB.obtener()) {
            conn.setAutoCommit(false);
            boletosDAO.eliminarTodos(conn, compra.getId());
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE compras SET estatus='CANCELADA', total=0 WHERE id=?")) {
                ps.setInt(1, compra.getId());
                ps.executeUpdate();
            }
            conn.commit();
            compra.cancelar();
            compra.setBoletos(List.of());
            return Resultado.exito("Compra cancelada y asientos liberados.");
        } catch (SQLException e) {
            return Resultado.error("No se pudo cancelar la compra.");
        }
    }
}
