package cinemex.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GeneroDAO {

    public List<String> listarNombres() throws SQLException {
        List<String> generos = new ArrayList<>();
        try (var conn = ConexionDB.obtener();
             var ps = conn.prepareStatement("SELECT nombre FROM generos ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                generos.add(rs.getString("nombre"));
            }
        }
        return generos;
    }
}
