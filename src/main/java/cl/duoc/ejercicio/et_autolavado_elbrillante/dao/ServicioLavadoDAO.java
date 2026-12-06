package cl.duoc.ejercicio.et_autolavado_elbrillante.dao;

import cl.duoc.ejercicio.et_autolavado_elbrillante.bbdd.PersistenciaException;
import cl.duoc.ejercicio.et_autolavado_elbrillante.model.ServicioLavado;

import java.util.List;

public interface ServicioLavadoDAO {

    List<ServicioLavado> obtenerTodos() throws PersistenciaException;

    boolean existeCodigo(String codigoOrden) throws PersistenciaException;

    void insertar(ServicioLavado servicio) throws PersistenciaException;

    void actualizar(ServicioLavado servicio) throws PersistenciaException;

    void eliminar(String codigoOrden) throws PersistenciaException;

}
