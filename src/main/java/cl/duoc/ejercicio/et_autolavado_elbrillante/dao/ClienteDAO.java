package cl.duoc.ejercicio.et_autolavado_elbrillante.dao;

import cl.duoc.ejercicio.et_autolavado_elbrillante.bbdd.PersistenciaException;
import cl.duoc.ejercicio.et_autolavado_elbrillante.model.Cliente;

import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws PersistenciaException;

    Cliente buscarPorRut(String rut) throws PersistenciaException;

    void guardarOActualizar(Cliente cliente) throws PersistenciaException;

}