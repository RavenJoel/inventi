package com.joel.inventi.dao;

import com.joel.inventi.modelo.Asignacion;
import com.joel.inventi.modelo.EstadoEquipo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Acceso a datos de las asignaciones (RF-10, RF-11, RD-03).
 * Asignar y devolver cambian dos tablas, así que se hacen dentro de una transacción.
 */
public class AsignacionDAO {

    private static final String SELECT = "SELECT a.*, e.etiqueta, e.tipo, e.marca, e.modelo, e.numero_serie, "
            + "e.sistema_operativo, c.nombre, c.area, c.puesto FROM asignacion a "
            + "JOIN equipo e ON e.id_equipo = a.id_equipo JOIN colaborador c ON c.id_colaborador = a.id_colaborador ";

    private final ConexionBD conexionBD = new ConexionBD();

    /**
     * Registra la entrega y marca el equipo como asignado.
     * Regresa false si el equipo ya tiene una asignación activa (índice único en la base de datos).
     */
    public boolean asignar(Asignacion a) {
        String insertar = "INSERT INTO asignacion (id_equipo, id_colaborador, estado_entrega, entregado_por) "
                + "VALUES (?, ?, ?, ?)";
        String marcar = "UPDATE equipo SET estado = 'ASIGNADO' WHERE id_equipo = ? AND estado = 'DISPONIBLE'";
        try (Connection con = conexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(marcar)) {
                ps.setInt(1, a.getIdEquipo());
                if (ps.executeUpdate() == 0) {
                    con.rollback();
                    return false; // el equipo no estaba disponible
                }
            }
            try (PreparedStatement ps = con.prepareStatement(insertar, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, a.getIdEquipo());
                ps.setInt(2, a.getIdColaborador());
                ps.setString(3, a.getEstadoEntrega());
                ps.setString(4, a.getEntregadoPor());
                ps.executeUpdate();
                try (ResultSet llaves = ps.getGeneratedKeys()) {
                    if (llaves.next()) {
                        a.setIdAsignacion(llaves.getInt(1));
                    }
                }
                con.commit();
                return true;
            } catch (SQLIntegrityConstraintViolationException e) {
                con.rollback();
                return false;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo registrar la asignación.", e);
        }
    }

    /** Registra la devolución y deja el equipo disponible o en reparación. */
    public boolean devolver(int idAsignacion, String estadoDevolucion, EstadoEquipo nuevoEstado) {
        String cerrar = "UPDATE asignacion SET fecha_devolucion = NOW(), estado_devolucion = ? "
                + "WHERE id_asignacion = ? AND fecha_devolucion IS NULL";
        String liberar = "UPDATE equipo SET estado = ? WHERE id_equipo = "
                + "(SELECT id_equipo FROM asignacion WHERE id_asignacion = ?)";
        try (Connection con = conexionBD.obtenerConexion()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps1 = con.prepareStatement(cerrar);
                 PreparedStatement ps2 = con.prepareStatement(liberar)) {
                ps1.setString(1, estadoDevolucion);
                ps1.setInt(2, idAsignacion);
                if (ps1.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }
                ps2.setString(1, nuevoEstado.name());
                ps2.setInt(2, idAsignacion);
                ps2.executeUpdate();
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo registrar la devolución.", e);
        }
    }

    public Asignacion buscarPorId(int id) {
        List<Asignacion> lista = consultar(SELECT + "WHERE a.id_asignacion = ?", id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    public Asignacion activaDeEquipo(int idEquipo) {
        List<Asignacion> lista = consultar(SELECT + "WHERE a.id_equipo = ? AND a.fecha_devolucion IS NULL", idEquipo);
        return lista.isEmpty() ? null : lista.get(0);
    }

    public List<Asignacion> historialDeEquipo(int idEquipo) {
        return consultar(SELECT + "WHERE a.id_equipo = ? ORDER BY a.fecha_entrega DESC", idEquipo);
    }

    public List<Asignacion> historialDeColaborador(int idColaborador) {
        return consultar(SELECT + "WHERE a.id_colaborador = ? ORDER BY a.fecha_entrega DESC", idColaborador);
    }

    public List<Asignacion> recientes(int limite) {
        return consultar(SELECT + "ORDER BY a.id_asignacion DESC LIMIT ?", limite);
    }

    /** Equipos asignados hoy por área (para reportes, RF-13). */
    public Map<String, Integer> contarActivasPorArea() {
        String sql = "SELECT c.area AS clave, COUNT(*) AS total FROM asignacion a JOIN colaborador c "
                + "ON c.id_colaborador = a.id_colaborador WHERE a.fecha_devolucion IS NULL GROUP BY c.area ORDER BY total DESC";
        Map<String, Integer> conteo = new LinkedHashMap<>();
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                conteo.put(rs.getString("clave"), rs.getInt("total"));
            }
            return conteo;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo generar el conteo por área.", e);
        }
    }

    private List<Asignacion> consultar(String sql, int parametro) {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                List<Asignacion> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(leer(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo consultar el historial.", e);
        }
    }

    private Asignacion leer(ResultSet rs) throws SQLException {
        Asignacion a = new Asignacion();
        a.setIdAsignacion(rs.getInt("id_asignacion"));
        a.setIdEquipo(rs.getInt("id_equipo"));
        a.setIdColaborador(rs.getInt("id_colaborador"));
        a.setFechaEntrega(JdbcUtil.fechaHora(rs, "fecha_entrega"));
        a.setFechaDevolucion(JdbcUtil.fechaHora(rs, "fecha_devolucion"));
        a.setEstadoEntrega(rs.getString("estado_entrega"));
        a.setEstadoDevolucion(rs.getString("estado_devolucion"));
        a.setEntregadoPor(rs.getString("entregado_por"));
        a.setEquipoEtiqueta(rs.getString("etiqueta"));
        a.setEquipoDescripcion(String.join(" ", nn(rs.getString("tipo")), nn(rs.getString("marca")),
                nn(rs.getString("modelo"))).trim());
        a.setEquipoSerie(rs.getString("numero_serie"));
        a.setEquipoSistema(rs.getString("sistema_operativo"));
        a.setColaboradorNombre(rs.getString("nombre"));
        a.setColaboradorArea(rs.getString("area"));
        a.setColaboradorPuesto(rs.getString("puesto"));
        return a;
    }

    private static String nn(String s) {
        return s == null ? "" : s;
    }
}
