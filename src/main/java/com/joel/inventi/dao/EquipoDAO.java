package com.joel.inventi.dao;

import com.joel.inventi.modelo.Equipo;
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
 * Acceso a datos de la tabla equipo (RF-06, RF-07, RD-02).
 */
public class EquipoDAO {

    private static final String SELECT = "SELECT e.*, c.nombre AS colaborador_actual FROM equipo e "
            + "LEFT JOIN asignacion a ON a.id_equipo = e.id_equipo AND a.fecha_devolucion IS NULL "
            + "LEFT JOIN colaborador c ON c.id_colaborador = a.id_colaborador ";

    private final ConexionBD conexionBD = new ConexionBD();

    /** Lista los equipos; el texto busca en etiqueta, serie, marca, modelo y colaborador (RF-02). */
    public List<Equipo> listar(String texto, EstadoEquipo estado) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1 = 1 ");
        List<String> parametros = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            sql.append("AND (e.etiqueta LIKE ? OR e.numero_serie LIKE ? OR e.marca LIKE ? OR e.modelo LIKE ? "
                    + "OR c.nombre LIKE ?) ");
            String patron = "%" + texto.trim() + "%";
            for (int i = 0; i < 5; i++) {
                parametros.add(patron);
            }
        }
        if (estado != null) {
            sql.append("AND e.estado = ? ");
            parametros.add(estado.name());
        }
        sql.append("ORDER BY e.etiqueta");
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setString(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Equipo> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(leer(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron consultar los equipos.", e);
        }
    }

    public Equipo buscarPorId(int idEquipo) {
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE e.id_equipo = ?")) {
            ps.setInt(1, idEquipo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo consultar el equipo.", e);
        }
    }

    /** Inserta el equipo. Regresa false si la etiqueta o el número de serie ya existen. */
    public boolean insertar(Equipo e) {
        String sql = "INSERT INTO equipo (etiqueta, tipo, marca, modelo, numero_serie, sistema_operativo, "
                + "fecha_compra, fin_garantia, estado, solucion_seguridad, version_seguridad, notas) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            llenar(ps, e);
            ps.executeUpdate();
            try (ResultSet llaves = ps.getGeneratedKeys()) {
                if (llaves.next()) {
                    e.setIdEquipo(llaves.getInt(1));
                }
            }
            return true;
        } catch (SQLIntegrityConstraintViolationException ex) {
            return false;
        } catch (SQLException ex) {
            throw new AccesoDatosException("No se pudo guardar el equipo.", ex);
        }
    }

    /** Actualiza el equipo. Regresa false si la etiqueta o el número de serie chocan con otro equipo. */
    public boolean actualizar(Equipo e) {
        String sql = "UPDATE equipo SET etiqueta = ?, tipo = ?, marca = ?, modelo = ?, numero_serie = ?, "
                + "sistema_operativo = ?, fecha_compra = ?, fin_garantia = ?, estado = ?, solucion_seguridad = ?, "
                + "version_seguridad = ?, notas = ? WHERE id_equipo = ?";
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            llenar(ps, e);
            ps.setInt(13, e.getIdEquipo());
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException ex) {
            return false;
        } catch (SQLException ex) {
            throw new AccesoDatosException("No se pudo actualizar el equipo.", ex);
        }
    }

    public Map<String, Integer> contarPorEstado() {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        for (EstadoEquipo e : EstadoEquipo.values()) {
            conteo.put(e.getEtiqueta(), 0);
        }
        Map<String, Integer> bd = contar("SELECT estado AS clave, COUNT(*) AS total FROM equipo GROUP BY estado");
        bd.forEach((clave, total) -> conteo.put(EstadoEquipo.valueOf(clave).getEtiqueta(), total));
        return conteo;
    }

    public Map<String, Integer> contarPorSistema() {
        return contar("SELECT sistema_operativo AS clave, COUNT(*) AS total FROM equipo "
                + "WHERE estado <> 'BAJA' GROUP BY sistema_operativo ORDER BY total DESC");
    }

    public Map<String, Integer> contarPorSeguridad() {
        return contar("SELECT COALESCE(solucion_seguridad, 'Sin registrar') AS clave, COUNT(*) AS total "
                + "FROM equipo WHERE estado <> 'BAJA' GROUP BY clave ORDER BY total DESC");
    }

    /** Equipos cuya garantía vence en los próximos días (RF-14). */
    public List<Equipo> garantiasPorVencer(int dias) {
        String sql = SELECT + "WHERE e.estado <> 'BAJA' AND e.fin_garantia BETWEEN CURDATE() "
                + "AND DATE_ADD(CURDATE(), INTERVAL ? DAY) ORDER BY e.fin_garantia";
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dias);
            try (ResultSet rs = ps.executeQuery()) {
                List<Equipo> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(leer(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudieron consultar las garantías.", e);
        }
    }

    private Map<String, Integer> contar(String sql) {
        Map<String, Integer> conteo = new LinkedHashMap<>();
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                conteo.put(rs.getString("clave"), rs.getInt("total"));
            }
            return conteo;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo generar el conteo.", e);
        }
    }

    private void llenar(PreparedStatement ps, Equipo e) throws SQLException {
        ps.setString(1, e.getEtiqueta());
        ps.setString(2, e.getTipo());
        ps.setString(3, e.getMarca());
        ps.setString(4, e.getModelo());
        ps.setString(5, e.getNumeroSerie());
        ps.setString(6, e.getSistemaOperativo());
        JdbcUtil.fecha(ps, 7, e.getFechaCompra());
        JdbcUtil.fecha(ps, 8, e.getFinGarantia());
        ps.setString(9, e.getEstado().name());
        ps.setString(10, e.getSolucionSeguridad());
        ps.setString(11, e.getVersionSeguridad());
        ps.setString(12, e.getNotas());
    }

    private Equipo leer(ResultSet rs) throws SQLException {
        Equipo e = new Equipo();
        e.setIdEquipo(rs.getInt("id_equipo"));
        e.setEtiqueta(rs.getString("etiqueta"));
        e.setTipo(rs.getString("tipo"));
        e.setMarca(rs.getString("marca"));
        e.setModelo(rs.getString("modelo"));
        e.setNumeroSerie(rs.getString("numero_serie"));
        e.setSistemaOperativo(rs.getString("sistema_operativo"));
        e.setFechaCompra(JdbcUtil.fecha(rs, "fecha_compra"));
        e.setFinGarantia(JdbcUtil.fecha(rs, "fin_garantia"));
        e.setEstado(EstadoEquipo.valueOf(rs.getString("estado")));
        e.setSolucionSeguridad(rs.getString("solucion_seguridad"));
        e.setVersionSeguridad(rs.getString("version_seguridad"));
        e.setNotas(rs.getString("notas"));
        e.setColaboradorActual(rs.getString("colaborador_actual"));
        return e;
    }
}
