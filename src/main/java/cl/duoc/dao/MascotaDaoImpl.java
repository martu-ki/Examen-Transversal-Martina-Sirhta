package cl.duoc.dao;

import cl.duoc.model.Gato;
import cl.duoc.model.Mascota;
import cl.duoc.model.Perro;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MascotaDaoImpl implements MascotaDao {
    @Override
    public List<Mascota> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT m.id, m.codigo, m.nombre, t.nombre AS tipo, m.peso
                FROM mascota m
                LEFT JOIN tipo_mascota t ON t.id = m.id_tipo_mascota
                ORDER BY m.id
                """;

        try (Connection conexion = abrirConexion();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet filas = consulta.executeQuery()) {
            List<Mascota> mascotas = new ArrayList<>();
            while (filas.next()) {
                mascotas.add(leerMascota(filas));
            }
            return mascotas;
        } catch (SQLException e) {
            throw errorSql("consultar las mascotas", e);
        }
    }

    @Override
    public void insertar(Mascota mascota) throws PersistenciaException {
        String sql = """
                INSERT INTO mascota (codigo, nombre, id_tipo_mascota, peso)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conexion = abrirConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            asignarDatos(conexion, sentencia, mascota);
            sentencia.executeUpdate();
        } catch (SQLException e) {
            throw errorSql("insertar la mascota", e);
        }
    }

    @Override
    public void actualizar(Mascota mascota) throws PersistenciaException {
        String sql = """
                UPDATE mascota
                SET codigo = ?, nombre = ?, id_tipo_mascota = ?, peso = ?
                WHERE id = ?
                """;

        try (Connection conexion = abrirConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            asignarDatos(conexion, sentencia, mascota);
            sentencia.setLong(5, mascota.getId());
            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No existe la mascota con ID " + mascota.getId() + ".");
            }
        } catch (SQLException e) {
            throw errorSql("actualizar la mascota", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM mascota WHERE id = ?";

        try (Connection conexion = abrirConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No existe la mascota con ID " + id + ".");
            }
        } catch (SQLException e) {
            throw errorSql("eliminar la mascota", e);
        }
    }

    private Connection abrirConexion() throws SQLException {
        String url = System.getenv("ORACLE_JDBC_URL");
        String usuario = System.getenv("ORACLE_USER");
        String clave = System.getenv("ORACLE_PASSWORD");

        if (url == null || url.isBlank() || usuario == null || usuario.isBlank()
                || clave == null || clave.isEmpty()) {
            throw new PersistenciaException(
                    "Configura ORACLE_JDBC_URL, ORACLE_USER y ORACLE_PASSWORD para conectarte a Oracle.");
        }

        return DriverManager.getConnection(url, usuario, clave);
    }

    private Mascota leerMascota(ResultSet fila) throws SQLException {
        long id = fila.getLong("id");
        String codigo = fila.getString("codigo");
        String nombre = fila.getString("nombre");
        String tipo = fila.getString("tipo");
        BigDecimal peso = fila.getBigDecimal("peso");

        if (peso == null) {
            throw new PersistenciaException("La mascota con ID " + id + " no tiene peso registrado.");
        }

        if (tipo != null && Perro.TIPO.equalsIgnoreCase(tipo.strip())) {
            return new Perro(id, codigo, nombre, peso.doubleValue());
        }
        if (tipo != null && Gato.TIPO.equalsIgnoreCase(tipo.strip())) {
            return new Gato(id, codigo, nombre, peso.doubleValue());
        }
        throw new PersistenciaException("La mascota con ID " + id + " tiene un tipo ausente o no admitido.");
    }

    private void asignarDatos(Connection conexion, PreparedStatement sentencia, Mascota mascota)
            throws SQLException {
        double peso = switch (mascota) {
            case Perro perro -> perro.getPeso();
            case Gato gato -> gato.getPeso();
            default -> throw new PersistenciaException("El tipo de mascota no está admitido.");
        };
        if (!Double.isFinite(peso)) {
            throw new PersistenciaException("El peso debe ser un número finito.");
        }

        sentencia.setString(1, mascota.getCodigo());
        sentencia.setString(2, mascota.getNombre());
        sentencia.setBigDecimal(3, buscarIdTipo(conexion, mascota.getTipo()));
        sentencia.setBigDecimal(4, BigDecimal.valueOf(peso));
    }

    private BigDecimal buscarIdTipo(Connection conexion, String tipo) throws SQLException {
        String sql = "SELECT id FROM tipo_mascota WHERE UPPER(TRIM(nombre)) = UPPER(?)";

        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            consulta.setString(1, tipo);
            try (ResultSet filas = consulta.executeQuery()) {
                if (!filas.next()) {
                    throw new PersistenciaException("El tipo " + tipo + " no está registrado en tipo_mascota.");
                }
                BigDecimal id = filas.getBigDecimal("id");
                if (filas.next()) {
                    throw new PersistenciaException("El tipo " + tipo + " está duplicado en tipo_mascota.");
                }
                return id;
            }
        }
    }

    private PersistenciaException errorSql(String operacion, SQLException causa) {
        PersistenciaException error = new PersistenciaException(
                "No se pudo " + operacion + " en Oracle (código " + causa.getErrorCode() + ").");
        error.initCause(causa);
        return error;
    }
}
