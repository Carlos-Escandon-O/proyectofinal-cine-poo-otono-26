package cinemex.dao;

import cinemex.modelo.Asiento;
import cinemex.modelo.Cine;
import cinemex.modelo.Sala;
import cinemex.modelo.TipoSala;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CineDAO {

    public List<Cine> listarTodos() throws SQLException {
        List<Cine> cines = new ArrayList<>();
        String sql = "SELECT id, nombre, direccion, ciudad FROM cines ORDER BY nombre";
        try (var conn = ConexionDB.obtener();
             var ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cine cine = new Cine(rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("direccion"), rs.getString("ciudad"));
                cine.setSalas(listarSalas(conn, cine.getId()));
                cines.add(cine);
            }
        }
        return cines;
    }

    public List<Sala> listarSalas(int cineId) throws SQLException {
        try (var conn = ConexionDB.obtener()) {
            return listarSalas(conn, cineId);
        }
    }

    public List<Asiento> listarAsientos(int salaId) throws SQLException {
        try (var conn = ConexionDB.obtener()) {
            return listarAsientos(conn, salaId);
        }
    }

    private List<Sala> listarSalas(java.sql.Connection conn, int cineId) throws SQLException {
        List<Sala> salas = new ArrayList<>();
        String sql = "SELECT id, numero, tipo, filas, columnas FROM salas WHERE cine_id=? ORDER BY numero";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cineId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Sala sala = new Sala(rs.getInt("id"), cineId, rs.getInt("numero"),
                            TipoSala.valueOf(rs.getString("tipo")), rs.getInt("filas"), rs.getInt("columnas"));
                    sala.setAsientos(listarAsientos(conn, sala.getId()));
                    salas.add(sala);
                }
            }
        }
        return salas;
    }

    private List<Asiento> listarAsientos(java.sql.Connection conn, int salaId) throws SQLException {
        List<Asiento> asientos = new ArrayList<>();
        String sql = "SELECT id, fila, numero FROM asientos WHERE sala_id=? ORDER BY fila, numero";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, salaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    asientos.add(new Asiento(rs.getInt("id"), salaId,
                            rs.getString("fila").charAt(0), rs.getInt("numero")));
                }
            }
        }
        return asientos;
    }
}
