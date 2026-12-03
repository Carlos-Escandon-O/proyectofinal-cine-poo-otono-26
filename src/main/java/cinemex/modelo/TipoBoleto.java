package cinemex.modelo;

import java.math.BigDecimal;

public enum TipoBoleto {
    ADULTO(new BigDecimal("1.00")),
    NINO(new BigDecimal("0.60")),
    ADULTO_MAYOR(new BigDecimal("0.50"));

    private final BigDecimal factor;

    TipoBoleto(BigDecimal factor) {
        this.factor = factor;
    }

    public BigDecimal getFactor() {
        return factor;
    }
}
