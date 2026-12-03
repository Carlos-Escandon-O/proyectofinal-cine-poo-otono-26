package cinemex.dao;

import cinemex.modelo.Clasificacion;
import cinemex.modelo.EstatusPelicula;
import cinemex.modelo.Pelicula;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PeliculaDAO {
    private static final String COLUMNAS =
            "id, api_id, titulo, sinopsis, duracion, genero, director, clasificacion, estatus, poster_path";

    public List<Pelicula> listarCartelera(int limite, int desplazamiento) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM peliculas WHERE estatus = 'EN_CARTELERA' "
                + "ORDER BY titulo LIMIT ? OFFSET ?";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            ps.setInt(2, desplazamiento);
            return leerLista(ps);
        }
    }

    public List<Pelicula> listarTodas() throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM peliculas ORDER BY titulo";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            return leerLista(ps);
        }
    }

    public List<Pelicula> buscar(String texto) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM peliculas WHERE titulo LIKE ? OR genero LIKE ? "
                + "OR clasificacion LIKE ? ORDER BY titulo LIMIT 20";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String patron = "%" + texto + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron.toUpperCase());
            return leerLista(ps);
        }
    }

    public Pelicula buscarPorId(int id) throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM peliculas WHERE id = ?";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int contarCartelera() throws SQLException {
        try (var conn = ConexionDB.obtener();
             var ps = conn.prepareStatement("SELECT COUNT(*) FROM peliculas WHERE estatus = 'EN_CARTELERA'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean existeIdApi(int idApi) throws SQLException {
        try (var conn = ConexionDB.obtener();
             var ps = conn.prepareStatement("SELECT 1 FROM peliculas WHERE api_id = ?")) {
            ps.setInt(1, idApi);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Ids ya importados, en una sola consulta para no repetir llamadas al detalle. */
    public Set<Integer> idsApi() throws SQLException {
        Set<Integer> ids = new HashSet<>();
        try (var conn = ConexionDB.obtener();
             var ps = conn.prepareStatement("SELECT api_id FROM peliculas");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ids.add(rs.getInt("api_id"));
            }
        }
        return ids;
    }

    public int insertar(Pelicula pelicula) throws SQLException {
        String sql = "INSERT INTO peliculas (api_id, titulo, sinopsis, duracion, genero, director, "
                + "clasificacion, estatus, poster_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pelicula.getIdApi() == null ? 0 : pelicula.getIdApi());
            ps.setString(2, pelicula.getTitulo());
            ps.setString(3, pelicula.getSinopsis());
            ps.setInt(4, pelicula.getDuracion());
            ps.setString(5, pelicula.getGenero());
            ps.setString(6, pelicula.getDirector());
            ps.setString(7, pelicula.getClasificacion().name());
            ps.setString(8, pelicula.getEstatus().name());
            ps.setString(9, pelicula.getPosterPath());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public boolean actualizar(Pelicula pelicula) throws SQLException {
        String sql = "UPDATE peliculas SET titulo=?, sinopsis=?, duracion=?, genero=?, director=?, "
                + "clasificacion=?, estatus=?, poster_path=? WHERE id=?";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pelicula.getTitulo());
            ps.setString(2, pelicula.getSinopsis());
            ps.setInt(3, pelicula.getDuracion());
            ps.setString(4, pelicula.getGenero());
            ps.setString(5, pelicula.getDirector());
            ps.setString(6, pelicula.getClasificacion().name());
            ps.setString(7, pelicula.getEstatus().name());
            ps.setString(8, pelicula.getPosterPath());
            ps.setInt(9, pelicula.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean retirar(int id) throws SQLException {
        try (var conn = ConexionDB.obtener();
             var ps = conn.prepareStatement("UPDATE peliculas SET estatus='RETIRADA' WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Pelicula> leerLista(PreparedStatement ps) throws SQLException {
        List<Pelicula> peliculas = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                peliculas.add(mapear(rs));
            }
        }
        return peliculas;
    }

    private Pelicula mapear(ResultSet rs) throws SQLException {
        int idApi = rs.getInt("api_id");
        return new Pelicula(
                rs.getInt("id"),
                rs.wasNull() ? null : idApi,
                rs.getString("titulo"),
                rs.getString("sinopsis"),
                rs.getInt("duracion"),
                rs.getString("genero"),
                rs.getString("director"),
                Clasificacion.valueOf(rs.getString("clasificacion")),
                EstatusPelicula.valueOf(rs.getString("estatus")),
                rs.getString("poster_path")
        );
    }
}
