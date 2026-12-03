package cinemex.dao;

import cinemex.modelo.Asiento;
import cinemex.modelo.Boleto;
import cinemex.modelo.TipoBoleto;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BoletoDAO {

    public List<Integer> listarAsientosOcupados(int funcionId) throws SQLException {
        List<Integer> ids = new ArrayList<>();
        try (var conn = ConexionDB.obtener();
             var ps = conn.prepareStatement("SELECT asiento_id FROM boletos WHERE funcion_id=?")) {
            ps.setInt(1, funcionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        }
        return ids;
    }

    public List<Boleto> listarPorCompra(int compraId) throws SQLException {
        String sql = "SELECT b.id, b.tipo_boleto, b.precio, b.codigo, a.id, a.sala_id, a.fila, a.numero "
                + "FROM boletos b JOIN asientos a ON a.id=b.asiento_id WHERE b.compra_id=? "
                + "ORDER BY a.fila, a.numero";
        List<Boleto> boletos = new ArrayList<>();
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, compraId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Asiento asiento = new Asiento(rs.getInt("a.id"), rs.getInt("a.sala_id"),
                            rs.getString("a.fila").charAt(0), rs.getInt("a.numero"));
                    boletos.add(new Boleto(rs.getInt("b.id"), asiento,
                            TipoBoleto.valueOf(rs.getString("b.tipo_boleto")),
                            rs.getBigDecimal("b.precio"), rs.getString("b.codigo")));
                }
            }
        }
        return boletos;
    }

    /** Reserva atomica de un asiento. El connection debe venir con autoCommit=false. */
    public Boleto reservar(Connection conn, int compraId, int funcionId, Asiento asiento,
                           TipoBoleto tipo, BigDecimal precio, String codigo) throws SQLException {
        try (PreparedStatement bloqueo = conn.prepareStatement("SELECT id FROM funciones WHERE id=? FOR UPDATE")) {
            bloqueo.setInt(1, funcionId);
            try (ResultSet rs = bloqueo.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("La funcion ya no existe.");
                }
            }
        }
        if (existeAsiento(conn, funcionId, asiento.getId())) {
            throw new IllegalStateException("El asiento " + asiento + " ya esta ocupado en esta funcion.");
        }
        String sql = "INSERT INTO boletos (compra_id, funcion_id, asiento_id, tipo_boleto, precio, codigo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        int id;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, compraId);
            ps.setInt(2, funcionId);
            ps.setInt(3, asiento.getId());
            ps.setString(4, tipo.name());
            ps.setBigDecimal(5, precio);
            ps.setString(6, codigo);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                id = rs.next() ? rs.getInt(1) : 0;
            }
        }
        try (PreparedStatement ps = conn.prepareStatement("UPDATE compras SET total = total + ? WHERE id=?")) {
            ps.setBigDecimal(1, precio);
            ps.setInt(2, compraId);
            ps.executeUpdate();
        }
        return new Boleto(id, asiento, tipo, precio, codigo);
    }

    public boolean eliminar(Connection conn, int boletoId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM boletos WHERE id=?")) {
            ps.setInt(1, boletoId);
            return ps.executeUpdate() > 0;
        }
    }

    public void eliminarTodos(Connection conn, int compraId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM boletos WHERE compra_id=?")) {
            ps.setInt(1, compraId);
            ps.executeUpdate();
        }
    }

    private boolean existeAsiento(Connection conn, int funcionId, int asientoId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM boletos WHERE funcion_id=? AND asiento_id=?")) {
            ps.setInt(1, funcionId);
            ps.setInt(2, asientoId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
