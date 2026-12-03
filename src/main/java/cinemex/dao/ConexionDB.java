package cinemex.dao;

import cinemex.util.Config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionDB {
    private static final String URL = Config.get("db.url",
            "jdbc:mysql://localhost:3306/cinemex?useUnicode=true&characterEncoding=utf8&serverTimezone=America/Mexico_City");
    private static final String USUARIO = Config.get("db.user", "cinemex");
    private static final String PASSWORD = Config.get("db.password", "cinemexpass");

    private ConexionDB() {
    }

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }
}
