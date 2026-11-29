package com.joel.inventi.dao;

import com.joel.inventi.modelo.Colaborador;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla colaborador (RF-09).
 */
public class ColaboradorDAO {

    private static final String SELECT = "SELECT c.*, (SELECT COUNT(*) FROM asignacion a WHERE "
            + "a.id_colaborador = c.id_colaborador AND a.fecha_devolucion IS NULL) AS equipos FROM colaborador c ";

    private final ConexionBD conexionBD = new ConexionBD();

    public List<Colaborador> listar(boolean soloActivos) {
        String sql = SELECT + (soloActivos ? "WHERE c.activo = TRUE " : "") + "ORDER BY c.nombre";
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Colaborador> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(leer(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron consultar los colaboradores.", e);
        }
    }

    public Colaborador buscarPorId(int id) {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE c.id_colaborador = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo consultar al colaborador.", e);
        }
    }

    /** Inserta o actualiza. Regresa false si el correo ya pertenece a otro colaborador. */
    public boolean guardar(Colaborador c) {
        boolean nuevo = c.getIdColaborador() == 0;
        String sql = nuevo
                ? "INSERT INTO colaborador (nombre, area, puesto, correo, activo) VALUES (?, ?, ?, ?, ?)"
                : "UPDATE colaborador SET nombre = ?, area = ?, puesto = ?, correo = ?, activo = ? WHERE id_colaborador = ?";
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNombre().trim());
            ps.setString(2, c.getArea().trim());
            ps.setString(3, c.getPuesto());
            ps.setString(4, c.getCorreo().trim().toLowerCase());
            ps.setBoolean(5, c.isActivo());
            if (!nuevo) {
                ps.setInt(6, c.getIdColaborador());
            }
            ps.executeUpdate();
            if (nuevo) {
                try (ResultSet llaves = ps.getGeneratedKeys()) {
                    if (llaves.next()) {
                        c.setIdColaborador(llaves.getInt(1));
                    }
                }
            }
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo guardar al colaborador.", e);
        }
    }

    private Colaborador leer(ResultSet rs) throws SQLException {
        Colaborador c = new Colaborador();
        c.setIdColaborador(rs.getInt("id_colaborador"));
        c.setNombre(rs.getString("nombre"));
        c.setArea(rs.getString("area"));
        c.setPuesto(rs.getString("puesto"));
        c.setCorreo(rs.getString("correo"));
        c.setActivo(rs.getBoolean("activo"));
        c.setEquiposAsignados(rs.getInt("equipos"));
        return c;
    }
}
