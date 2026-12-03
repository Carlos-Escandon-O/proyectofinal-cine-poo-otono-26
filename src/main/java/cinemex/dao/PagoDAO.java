package cinemex.dao;

import cinemex.modelo.Pago;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class PagoDAO {

    public int insertar(Pago pago) throws SQLException {
        String sql = "INSERT INTO pagos (compra_id, monto, metodo_pago, ultimos4, estatus, fecha_pago) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pago.getCompraId());
            ps.setBigDecimal(2, pago.getMonto());
            ps.setString(3, pago.getMetodoPago().name());
            ps.setString(4, pago.getUltimos4());
            ps.setString(5, pago.getEstatus().name());
            ps.setTimestamp(6, Timestamp.valueOf(pago.getFechaPago()));
            ps.executeUpdate();
            try (var rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
