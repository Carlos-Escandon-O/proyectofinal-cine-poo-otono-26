package cinemex.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pago {
    private int id;
    private int compraId;
    private BigDecimal monto;
    private MetodoPago metodoPago;
    private String ultimos4;
    private EstatusPago estatus;
    private LocalDateTime fechaPago;

    public Pago() {
    }

    public Pago(int id, int compraId, BigDecimal monto, MetodoPago metodoPago,
                String ultimos4, EstatusPago estatus) {
        this.id = id;
        this.compraId = compraId;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.ultimos4 = ultimos4;
        this.estatus = estatus;
        this.fechaPago = LocalDateTime.now();
    }

    public boolean estaAprobado() {
        return estatus == EstatusPago.APROBADO;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCompraId() { return compraId; }
    public void setCompraId(int compraId) { this.compraId = compraId; }
    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MetodoPago metodoPago) { this.metodoPago = metodoPago; }
    public String getUltimos4() { return ultimos4; }
    public void setUltimos4(String ultimos4) { this.ultimos4 = ultimos4; }
    public EstatusPago getEstatus() { return estatus; }
    public void setEstatus(EstatusPago estatus) { this.estatus = estatus; }
    public LocalDateTime getFechaPago() { return fechaPago; }
    public void setFechaPago(LocalDateTime fechaPago) { this.fechaPago = fechaPago; }
}
