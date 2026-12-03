package cinemex.modelo;

import java.math.BigDecimal;

public class Boleto {
    private int id;
    private Asiento asiento;
    private TipoBoleto tipoBoleto;
    private BigDecimal precio;
    private String codigo;

    public Boleto() {
    }

    public Boleto(int id, Asiento asiento, TipoBoleto tipoBoleto, BigDecimal precio, String codigo) {
        this.id = id;
        this.asiento = asiento;
        this.tipoBoleto = tipoBoleto;
        this.precio = precio;
        this.codigo = codigo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Asiento getAsiento() { return asiento; }
    public void setAsiento(Asiento asiento) { this.asiento = asiento; }
    public TipoBoleto getTipoBoleto() { return tipoBoleto; }
    public void setTipoBoleto(TipoBoleto tipoBoleto) { this.tipoBoleto = tipoBoleto; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    @Override
    public String toString() {
        return asiento + " | " + tipoBoleto + " | $" + precio;
    }
}
