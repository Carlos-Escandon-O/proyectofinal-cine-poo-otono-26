package cinemex.dao;

import cinemex.modelo.Administrador;
import cinemex.modelo.Cliente;
import cinemex.modelo.Usuario;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UsuarioDAO {

    public Usuario buscarPorCorreo(String correo) throws SQLException {
        String sql = "SELECT id, nombre, correo, password_hash, rol FROM usuarios WHERE correo = ?";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, correo, password_hash, rol FROM usuarios WHERE id = ?";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int insertarCliente(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO usuarios (nombre, correo, password_hash, rol) VALUES (?, ?, ?, 'CLIENTE')";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getPasswordHash());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nombre = rs.getString("nombre");
        String correo = rs.getString("correo");
        String hash = rs.getString("password_hash");
        if ("ADMINISTRADOR".equals(rs.getString("rol"))) {
            return new Administrador(id, nombre, correo, hash);
        }
        return new Cliente(id, nombre, correo, hash);
    }
}
