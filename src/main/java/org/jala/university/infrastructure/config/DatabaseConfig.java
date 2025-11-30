package org.jala.university.infrastructure.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Configuración de conexión a la base de datos MySQL en Docker.
 *
 * Configuración Docker oficial del proyecto:
 * - Contenedor: mysql-db
 * - Base de datos: bank_system
 * - Puerto: 3307 (host) -> 3306 (contenedor)
 * - Usuario: root
 * - Password: PASSWORD
 */
public class DatabaseConfig {

    private static final Logger LOGGER = Logger.getLogger(org.jala.university.infrastructure.config.DatabaseConfig.class.getName());

    // ⬇️ CAMBIOS AQUÍ
    private static final String DB_URL = "jdbc:mysql://localhost:3307/bank_system";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "PASSWORD";
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            // Cargar el driver de MySQL
            Class.forName(DB_DRIVER);
            LOGGER.log(Level.INFO, "Driver MySQL cargado correctamente");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Error al cargar el driver MySQL", e);
            throw new RuntimeException("No se pudo cargar el driver de MySQL", e);
        }
    }

    /**
     * Obtiene una nueva conexión a la base de datos MySQL en Docker.
     *
     * @return Conexión activa a la base de datos
     * @throws SQLException Si no se puede establecer la conexión
     */
    public static Connection getConnection() throws SQLException {
        try {
            Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            LOGGER.log(Level.FINE, "Conexión a base de datos Docker establecida");
            return connection;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al conectar con MySQL Docker en puerto 3307", e);
            throw e;
        }
    }

    /**
     * Cierra una conexión de forma segura.
     *
     * @param connection Conexión a cerrar
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    LOGGER.log(Level.FINE, "Conexión cerrada correctamente");
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error al cerrar la conexión", e);
            }
        }
    }
}