package cl.duoc.ejercicio.et_autolavado_elbrillante.dao;

import cl.duoc.ejercicio.et_autolavado_elbrillante.bbdd.ConexionBD;
import cl.duoc.ejercicio.et_autolavado_elbrillante.bbdd.PersistenciaException;
import cl.duoc.ejercicio.et_autolavado_elbrillante.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicioLavadoDAOImpl implements ServicioLavadoDAO {

    private static final int TIPO_BASICO = 1;
    private static final int TIPO_COMPLETO = 2;
    private static final int TIPO_FULL = 3;

    @Override
    public List<ServicioLavado> obtenerTodos() throws PersistenciaException {
        List<ServicioLavado> servicios = new ArrayList<>();
        String sql = "SELECT s.codigo_orden, s.id_tipo, s.tipo_vehiculo, s.nivel_suciedad, s.estado, " +
                "s.tipo_secado, s.cantidad_aromatizantes, s.tipo_aspirado, s.cantidad_asientos, " +
                "s.tipo_encerado, s.capas_cera, " +
                "c.rut, c.nombre_completo, c.telefono " +
                "FROM servicio_lavado s " +
                "INNER JOIN cliente c ON s.rut_cliente = c.rut " +
                "ORDER BY s.codigo_orden";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                );

                ServicioLavado servicio;
                if (rs.getInt("id_tipo") == TIPO_BASICO) {
                    servicio = new LavadoBasico(
                            rs.getString("codigo_orden"),
                            rs.getString("tipo_vehiculo"),
                            rs.getString("nivel_suciedad"),
                            rs.getString("estado"),
                            cliente,
                            rs.getString("tipo_secado"),
                            rs.getInt("cantidad_aromatizantes")
                    );
                } else if (rs.getInt("id_tipo") == TIPO_COMPLETO) {
                    servicio = new LavadoCompleto(
                            rs.getString("codigo_orden"),
                            rs.getString("tipo_vehiculo"),
                            rs.getString("nivel_suciedad"),
                            rs.getString("estado"),
                            cliente,
                            rs.getString("tipo_aspirado"),
                            rs.getInt("cantidad_asientos")
                    );
                } else {
                    servicio = new LavadoFull(
                            rs.getString("codigo_orden"),
                            rs.getString("tipo_vehiculo"),
                            rs.getString("nivel_suciedad"),
                            rs.getString("estado"),
                            cliente,
                            rs.getString("tipo_encerado"),
                            rs.getInt("capas_cera")
                    );
                }
                servicios.add(servicio);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible listar los servicios de lavado desde la base de datos.", e);
        }
        return servicios;
    }

    @Override
    public boolean existeCodigo(String codigoOrden) throws PersistenciaException {
        String sql = "SELECT 1 FROM servicio_lavado WHERE codigo_orden = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigoOrden.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible verificar el código de orden.", e);
        }
    }

    @Override
    public void insertar(ServicioLavado servicio) throws PersistenciaException {
        String sql = "INSERT INTO servicio_lavado " +
                "(codigo_orden, id_tipo, rut_cliente, tipo_vehiculo, nivel_suciedad, estado, " +
                "tipo_secado, cantidad_aromatizantes, tipo_aspirado, cantidad_asientos, tipo_encerado, capas_cera) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, servicio.getCodigoOrden());
            ps.setInt(2, obtenerIdTipo(servicio));
            ps.setString(3, servicio.getCliente().getRut());
            ps.setString(4, servicio.getTipoVehiculo());
            ps.setString(5, servicio.getNivelSuciedad());
            ps.setString(6, servicio.getEstado());

            if (servicio instanceof LavadoBasico basico) {
                ps.setString(7, basico.getTipoSecado());
                ps.setInt(8, basico.getCantidadAromatizantes());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setNull(11, Types.VARCHAR);
                ps.setNull(12, Types.INTEGER);
            } else if (servicio instanceof LavadoCompleto completo) {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setString(9, completo.getTipoAspirado());
                ps.setInt(10, completo.getCantidadAsientos());
                ps.setNull(11, Types.VARCHAR);
                ps.setNull(12, Types.INTEGER);
            } else if (servicio instanceof LavadoFull full) {
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.INTEGER);
                ps.setString(11, full.getTipoEncerado());
                ps.setInt(12, full.getCapasCera());
            }

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el servicio de lavado (verifique que el código no esté duplicado).", e);
        }
    }

    @Override
    public void actualizar(ServicioLavado servicio) throws PersistenciaException {
        String sql = "UPDATE servicio_lavado SET " +
                "id_tipo = ?, rut_cliente = ?, tipo_vehiculo = ?, nivel_suciedad = ?, estado = ?, " +
                "tipo_secado = ?, cantidad_aromatizantes = ?, tipo_aspirado = ?, cantidad_asientos = ?, " +
                "tipo_encerado = ?, capas_cera = ? " +
                "WHERE codigo_orden = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, obtenerIdTipo(servicio));
            ps.setString(2, servicio.getCliente().getRut());
            ps.setString(3, servicio.getTipoVehiculo());
            ps.setString(4, servicio.getNivelSuciedad());
            ps.setString(5, servicio.getEstado());

            if (servicio instanceof LavadoBasico basico) {
                ps.setString(6, basico.getTipoSecado());
                ps.setInt(7, basico.getCantidadAromatizantes());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.INTEGER);
            } else if (servicio instanceof LavadoCompleto completo) {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.INTEGER);
                ps.setString(8, completo.getTipoAspirado());
                ps.setInt(9, completo.getCantidadAsientos());
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.INTEGER);
            } else if (servicio instanceof LavadoFull full) {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
                ps.setString(10, full.getTipoEncerado());
                ps.setInt(11, full.getCapasCera());
            }

            ps.setString(12, servicio.getCodigoOrden());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar el servicio de lavado en la base de datos.", e);
        }
    }

    @Override
    public void eliminar(String codigoOrden) throws PersistenciaException {
        String sql = "DELETE FROM servicio_lavado WHERE codigo_orden = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, codigoOrden);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el servicio de lavado de la base de datos.", e);
        }
    }

    private int obtenerIdTipo(ServicioLavado servicio) {
        if (servicio instanceof LavadoBasico) {
            return TIPO_BASICO;
        }
        if (servicio instanceof LavadoCompleto) {
            return TIPO_COMPLETO;
        }
        return TIPO_FULL;
    }

}
