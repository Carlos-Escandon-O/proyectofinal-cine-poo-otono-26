package cinemex.dao;

import cinemex.modelo.FormatoFuncion;
import cinemex.modelo.Funcion;
import cinemex.modelo.IdiomaFuncion;
import cinemex.modelo.Pelicula;
import cinemex.modelo.Sala;
import cinemex.modelo.TipoSala;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FuncionDAO {
    private static final String SELECT_BASE =
            "SELECT f.id, f.pelicula_id, f.fecha_hora, f.idioma, f.formato, f.precio_base, "
                    + "s.id AS sala_id, s.cine_id, s.numero AS sala_numero, s.tipo, s.filas, s.columnas, "
                    + "c.nombre AS cine_nombre "
                    + "FROM funciones f JOIN salas s ON s.id = f.sala_id "
                    + "JOIN cines c ON c.id = s.cine_id ";

    /** Todas las funciones programadas desde hoy (hora Mexico) hasta N dias adelante. */
    public List<Funcion> listarProximas(int dias) throws SQLException {
        String sql = SELECT_BASE
                + "WHERE f.fecha_hora >= NOW() "
                + "AND f.fecha_hora < DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')), INTERVAL ? DAY) "
                + "ORDER BY f.fecha_hora, c.nombre, s.numero";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dias);
            return leerLista(ps, null);
        }
    }

    /** Funciones de una pelicula desde hoy (hora Mexico) hasta N dias adelante. */
    public List<Funcion> listarProximasPorPelicula(int peliculaId, int dias) throws SQLException {
        String sql = SELECT_BASE
                + "WHERE f.pelicula_id=? "
                + "AND f.fecha_hora >= NOW() "
                + "AND f.fecha_hora < DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')), INTERVAL ? DAY) "
                + "ORDER BY f.fecha_hora, c.nombre, s.numero";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, peliculaId);
            ps.setInt(2, dias);
            return leerLista(ps, null);
        }
    }

    /** Numero de funciones futuras por pelicula, en una sola consulta. */
    public Map<Integer, Integer> contarProximasPorPelicula(int dias) throws SQLException {
        String sql = "SELECT pelicula_id, COUNT(*) AS total FROM funciones "
                + "WHERE fecha_hora >= NOW() "
                + "AND fecha_hora < DATE_ADD(DATE(CONVERT_TZ(UTC_TIMESTAMP(), '+00:00', '-06:00')), INTERVAL ? DAY) "
                + "GROUP BY pelicula_id";
        Map<Integer, Integer> conteos = new HashMap<>();
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, dias);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    conteos.put(rs.getInt("pelicula_id"), rs.getInt("total"));
                }
            }
        }
        return conteos;
    }

    public List<Funcion> buscar(int peliculaId, int cineId, LocalDate fecha) throws SQLException {
        String sql = SELECT_BASE + "WHERE f.pelicula_id=? AND s.cine_id=? AND DATE(f.fecha_hora)=? "
                + "AND f.fecha_hora >= NOW() ORDER BY f.fecha_hora";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, peliculaId);
            ps.setInt(2, cineId);
            ps.setDate(3, Date.valueOf(fecha));
            Pelicula pelicula = new PeliculaDAO().buscarPorId(peliculaId);
            return leerLista(ps, pelicula);
        }
    }

    public Funcion buscarPorId(int id) throws SQLException {
        try (var conn = ConexionDB.obtener();
             var ps = conn.prepareStatement(SELECT_BASE + "WHERE f.id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Pelicula pelicula = new PeliculaDAO().buscarPorId(rs.getInt("pelicula_id"));
                return mapear(rs, pelicula);
            }
        }
    }

    public int insertar(Funcion funcion) throws SQLException {
        String sql = "INSERT INTO funciones (pelicula_id, sala_id, fecha_hora, idioma, formato, precio_base) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, funcion.getPelicula().getId());
            ps.setInt(2, funcion.getSala().getId());
            ps.setTimestamp(3, java.sql.Timestamp.valueOf(funcion.getFechaHora()));
            ps.setString(4, funcion.getIdioma().name());
            ps.setString(5, funcion.getFormato().name());
            ps.setBigDecimal(6, funcion.getPrecioBase());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public boolean hayTraslape(int salaId, LocalDateTime inicio, int duracionMinutos) throws SQLException {
        String sql = SELECT_BASE + "WHERE f.sala_id=?";
        try (var conn = ConexionDB.obtener();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, salaId);
            List<Funcion> funciones = leerLista(ps, null);
            return funciones.stream().anyMatch(f -> f.seTraslapaCon(inicio, duracionMinutos));
        }
    }

    private List<Funcion> leerLista(PreparedStatement ps, Pelicula pelicula) throws SQLException {
        List<Funcion> funciones = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Pelicula p = pelicula != null ? pelicula : new PeliculaDAO().buscarPorId(rs.getInt("pelicula_id"));
                funciones.add(mapear(rs, p));
            }
        }
        return funciones;
    }

    private Funcion mapear(ResultSet rs, Pelicula pelicula) throws SQLException {
        Sala sala = new Sala(rs.getInt("sala_id"), rs.getInt("cine_id"), rs.getInt("sala_numero"),
                TipoSala.valueOf(rs.getString("tipo")), rs.getInt("filas"), rs.getInt("columnas"));
        Funcion funcion = new Funcion(
                rs.getInt("id"),
                pelicula,
                sala,
                rs.getTimestamp("fecha_hora").toLocalDateTime(),
                IdiomaFuncion.valueOf(rs.getString("idioma")),
                FormatoFuncion.valueOf(rs.getString("formato")),
                rs.getBigDecimal("precio_base")
        );
        funcion.setCineNombre(rs.getString("cine_nombre"));
        return funcion;
    }
}
