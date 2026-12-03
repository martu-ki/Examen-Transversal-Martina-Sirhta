package cl.duoc.conexion;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // =====================================================================
    // EP3: completa los datos de conexión de tu laboratorio.
    //
    //   Formato de URL según el motor:
    //     MySQL  -> jdbc:mysql://<servidor>:<puerto>/<base_de_datos>
    //     Oracle -> jdbc:oracle:thin:@<servidor>:<puerto>/<servicio>
    // =====================================================================
    private static final String URL = "jdbc:oracle:thin:@127.0.0.1:1521/XEPDB1";
    private static final String USUARIO = "MARTINA";
    private static final String CLAVE = "Informatica.26";

    private ConexionBD() {
    }
        public static Connection getConnection () throws SQLException {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        }
    }

