package cl.duoc.dao;

import cl.duoc.model.Mascota;

import java.util.List;

public interface MascotaDao {


    List<Mascota> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda una mascota nueva con todos sus datos, incluidos los propios de su tipo.
     * El identificador lo genera la base de datos.
     */
    void insertar(Mascota mascota) throws PersistenciaException;

    /**
     * Modifica todos los datos de la mascota que tiene el mismo identificador,
     * incluidos los propios de su tipo.
     */
    void actualizar(Mascota mascota) throws PersistenciaException;

    /**
     * Elimina la mascota con el identificador indicado.
     */
    void eliminar(int id) throws PersistenciaException;
}
