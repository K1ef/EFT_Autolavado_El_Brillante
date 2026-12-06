package cl.duoc.ejercicio.et_autolavado_elbrillante.dao;

import cl.duoc.ejercicio.et_autolavado_elbrillante.bbdd.ConexionBD;
import cl.duoc.ejercicio.et_autolavado_elbrillante.bbdd.PersistenciaException;
import cl.duoc.ejercicio.et_autolavado_elbrillante.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente ORDER BY nombre_completo";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );
                clientes.add(cliente);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible listar los clientes desde la base de datos.", e);
        }
        return clientes;
    }

    @Override
    public Cliente buscarPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre_completo, telefono FROM cliente WHERE rut = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, rut.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono")
                    );
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible consultar el cliente en la base de datos.", e);
        }
        return null;
    }

    @Override
    public void guardarOActualizar(Cliente cliente) throws PersistenciaException {
        Cliente existente = buscarPorRut(cliente.getRut());

        if (existente != null) {
            String sql = "UPDATE cliente SET nombre_completo = ?, telefono = ? WHERE rut = ?";
            try (Connection conexion = ConexionBD.obtenerConexion();
                 PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, cliente.getNombreCompleto());
                ps.setString(2, cliente.getTelefono());
                ps.setString(3, cliente.getRut());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new PersistenciaException("No fue posible actualizar los datos del cliente.", e);
            }
        } else {
            String sql = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
            try (Connection conexion = ConexionBD.obtenerConexion();
                 PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, cliente.getRut());
                ps.setString(2, cliente.getNombreCompleto());
                ps.setString(3, cliente.getTelefono());
                ps.executeUpdate();
            } catch (SQLException e) {
                throw new PersistenciaException("No fue posible registrar el cliente en la base de datos.", e);
            }
        }
    }

}
