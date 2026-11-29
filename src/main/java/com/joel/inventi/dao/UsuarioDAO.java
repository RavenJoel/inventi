package com.joel.inventi.dao;

import com.joel.inventi.modelo.Rol;
import com.joel.inventi.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Acceso a datos de la tabla usuario.
 */
public class UsuarioDAO {

    private final ConexionBD conexionBD = new ConexionBD();

    public Usuario buscarPorNombreUsuario(String nombreUsuario) {
        String sql = "SELECT id_usuario, nombre_usuario, nombre, contrasena_hash, rol, intentos_fallidos, "
                + "bloqueado_hasta FROM usuario WHERE nombre_usuario = ?";
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("id_usuario"));
                u.setNombreUsuario(rs.getString("nombre_usuario"));
                u.setNombre(rs.getString("nombre"));
                u.setContrasenaHash(rs.getString("contrasena_hash"));
                u.setRol(Rol.valueOf(rs.getString("rol")));
                u.setIntentosFallidos(rs.getInt("intentos_fallidos"));
                u.setBloqueadoHasta(JdbcUtil.fechaHora(rs, "bloqueado_hasta"));
                return u;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo consultar al usuario.", e);
        }
    }

    public void registrarIntentos(int idUsuario, int intentos, LocalDateTime bloqueadoHasta) {
        String sql = "UPDATE usuario SET intentos_fallidos = ?, bloqueado_hasta = ? WHERE id_usuario = ?";
        try (Connection con = conexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, intentos);
            ps.setTimestamp(2, bloqueadoHasta == null ? null : Timestamp.valueOf(bloqueadoHasta));
            ps.setInt(3, idUsuario);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar el control de intentos.", e);
        }
    }
}
