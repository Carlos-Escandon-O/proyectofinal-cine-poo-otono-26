package cinemex.modelo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Compra {
    public static final int MIN_BOLETOS = 1;
    public static final int MAX_BOLETOS = 10;
    public static final int MINUTOS_RETENCION = 10;

    private int id;
    private Cliente cliente;
    private Funcion funcion;
    private EstatusCompra estatus;
    private LocalDateTime fechaCreacion;
    private java.math.BigDecimal total;
    private final List<Boleto> boletos = new ArrayList<>();

    public Compra() {
    }

    public Compra(int id, Cliente cliente, Funcion funcion) {
        this.id = id;
        this.cliente = cliente;
        this.funcion = funcion;
        this.estatus = EstatusCompra.PENDIENTE;
        this.fechaCreacion = LocalDateTime.now();
        this.total = java.math.BigDecimal.ZERO;
    }

    public boolean haExpirado() {
        return estatus == EstatusCompra.PENDIENTE
                && Duration.between(fechaCreacion, LocalDateTime.now()).toMinutes() >= MINUTOS_RETENCION;
    }

    public java.math.BigDecimal calcularTotal() {
        return boletos.stream().map(Boleto::getPrecio)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }

    public boolean confirmar(Pago pago) {
        if (pago == null || !pago.estaAprobado()) {
            cancelar();
            return false;
        }
        if (haExpirado() || boletos.size() < MIN_BOLETOS) {
            cancelar();
            return false;
        }
        this.estatus = EstatusCompra.CONFIRMADA;
        this.total = calcularTotal();
        return true;
    }

    public void cancelar() {
        this.estatus = EstatusCompra.CANCELADA;
    }

    public void agregarBoleto(Boleto boleto) {
        if (estatus != EstatusCompra.PENDIENTE) {
            throw new IllegalStateException("La compra ya no esta pendiente.");
        }
        if (boletos.size() >= MAX_BOLETOS) {
            throw new IllegalStateException("El maximo es " + MAX_BOLETOS + " boletos por compra.");
        }
        boletos.add(boleto);
        this.total = calcularTotal();
    }

    public void quitarBoleto(Boleto boleto) {
        boletos.remove(boleto);
        this.total = calcularTotal();
    }

    public List<Boleto> getBoletos() {
        return Collections.unmodifiableList(boletos);
    }

    public void setBoletos(List<Boleto> boletos) {
        this.boletos.clear();
        if (boletos != null) {
            this.boletos.addAll(boletos);
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Funcion getFuncion() { return funcion; }
    public void setFuncion(Funcion funcion) { this.funcion = funcion; }
    public EstatusCompra getEstatus() { return estatus; }
    public void setEstatus(EstatusCompra estatus) { this.estatus = estatus; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
    public java.math.BigDecimal getTotal() { return total; }
    public void setTotal(java.math.BigDecimal total) { this.total = total; }
}
