package com.joel.inventi.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Crea las conexiones JDBC a MySQL con los datos de db.properties.
 * El archivo real no se sube a GitHub; en el repositorio solo está db.properties.ejemplo.
 */
public class ConexionBD {

    private static final Logger LOGGER = Logger.getLogger(ConexionBD.class.getName());
    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontró db.properties (copia db.properties.ejemplo)");
            }
            CONFIG.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public Connection obtenerConexion() {
        try {
            return DriverManager.getConnection(CONFIG.getProperty("db.url"),
                    CONFIG.getProperty("db.usuario"), CONFIG.getProperty("db.contrasena"));
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "No fue posible conectar con MySQL", e);
            throw new AccesoDatosException("No fue posible conectar con la base de datos.", e);
        }
    }

    /** Prueba rápida de la conexión: clic derecho sobre esta clase → Run File. */
    public static void main(String[] args) throws SQLException {
        try (Connection con = new ConexionBD().obtenerConexion()) {
            System.out.println("Conexión exitosa a " + con.getCatalog());
        }
    }
}
