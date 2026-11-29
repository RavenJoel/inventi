package com.joel.inventi.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Registra en la bitácora quién hizo cada cambio y cuándo (RF-05).
 */
public class BitacoraDAO {

    private static final Logger LOGGER = Logger.getLogger(BitacoraDAO.class.getName());
    private final ConexionBD conexionBD = new ConexionBD();

    public void registrar(String usuario, String accion, String entidad, int idEntidad, String detalle) {
        String sql = "INSERT INTO bitacora (usuario, accion, entidad, id_entidad, detalle) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, accion);
            ps.setString(3, entidad);
            ps.setInt(4, idEntidad);
            ps.setString(5, detalle == null ? null : detalle.substring(0, Math.min(detalle.length(), 250)));
            ps.executeUpdate();
        } catch (SQLException e) {
            // La bitácora no debe impedir la operación principal, pero el error queda en el log del servidor
            LOGGER.log(Level.WARNING, "No se pudo registrar en la bitácora", e);
        }
    }
}
