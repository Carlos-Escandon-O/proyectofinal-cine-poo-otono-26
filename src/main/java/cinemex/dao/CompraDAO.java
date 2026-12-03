package cinemex.dao;

import cinemex.modelo.Cliente;
import cinemex.modelo.Compra;
import cinemex.modelo.EstatusCompra;
import cinemex.modelo.Funcion;
import cinemex.modelo.Usuario;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CompraDAO {

    public int insertar(Compra compra) throws SQLException {
        String sql = "INSERT INTO compras (cliente_id, funcion_id, estatus, fecha_creacion, total) "
                + "VALUES (?, ?, 'PENDIENTE', ?, 0)";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, compra.getCliente().getId());
            ps.setInt(2, compra.getFuncion().getId());
            ps.setTimestamp(3, Timestamp.valueOf(compra.getFechaCreacion()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<Compra> listarPorCliente(int clienteId) throws SQLException {
        String sql = "SELECT id, cliente_id, funcion_id, estatus, fecha_creacion, total "
                + "FROM compras WHERE cliente_id=? ORDER BY fecha_creacion DESC";
        List<Compra> compras = new ArrayList<>();
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    compras.add(mapear(rs));
                }
            }
        }
        return compras;
    }

    public Compra buscarPorId(int id) throws SQLException {
        try (var conn = ConexionDB.obtener();
             var ps = conn.prepareStatement("SELECT id, cliente_id, funcion_id, estatus, fecha_creacion, total "
                     + "FROM compras WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Compra> listarPendientesExpiradas() throws SQLException {
        String sql = "SELECT id FROM compras WHERE estatus='PENDIENTE' "
                + "AND TIMESTAMPDIFF(MINUTE, fecha_creacion, NOW()) >= 10";
        List<Compra> compras = new ArrayList<>();
        try (var conn = ConexionDB.obtener();
             var ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                compras.add(buscarPorId(rs.getInt(1)));
            }
        }
        return compras;
    }

    public void actualizar(int id, EstatusCompra estatus, BigDecimal total) throws SQLException {
        try (var conn = ConexionDB.obtener();
             var ps = conn.prepareStatement("UPDATE compras SET estatus=?, total=? WHERE id=?")) {
            ps.setString(1, estatus.name());
            ps.setBigDecimal(2, total);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    private Compra mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new UsuarioDAO().buscarPorId(rs.getInt("cliente_id"));
        Cliente cliente = usuario instanceof Cliente c ? c
                : new Cliente(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getPasswordHash());
        Funcion funcion = new FuncionDAO().buscarPorId(rs.getInt("funcion_id"));
        Compra compra = new Compra(rs.getInt("id"), cliente, funcion);
        compra.setEstatus(EstatusCompra.valueOf(rs.getString("estatus")));
        compra.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        compra.setTotal(rs.getBigDecimal("total"));
        compra.setBoletos(new BoletoDAO().listarPorCompra(compra.getId()));
        return compra;
    }
}
