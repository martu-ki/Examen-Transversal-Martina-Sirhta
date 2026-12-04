package cl.duoc.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    public static Connection obtenerConexion() throws SQLException {
        String url = System.getenv("DB_URL");
        String usuario = System.getenv("DB_USUARIO");
        String password = System.getenv("DB_PASSWORD");

        if (url == null || usuario == null || password == null) {
            throw new SQLException(
                "Debes configurar DB_URL, DB_USUARIO y DB_PASSWORD."
            );
        }

        return DriverManager.getConnection(url, usuario, password);
    }
}
