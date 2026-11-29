package co.edu.sena.sgbu.comun;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Administra la conexion JDBC con la base de datos del SGBU.
 * Los datos de conexion se leen del archivo db.properties (no se escriben en el codigo).
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "db.properties";
    

    private ConexionBD() {
    }

    /**
     * Abre una nueva conexion con la base de datos.
     *
     * @return conexion abierta; quien la use debe cerrarla (try-with-resources)
     * @throws DatosException si no es posible conectarse
     */
    public static Connection obtenerConexion() {
        try {
            Properties configuracion = cargarConfiguracion();
            return DriverManager.getConnection(
                    configuracion.getProperty("db.url"),
                    configuracion.getProperty("db.usuario"),
                    configuracion.getProperty("db.clave", ""));
        } catch (SQLException e) {
            throw new DatosException("No fue posible conectar con la base de datos.", e);
        }
    }

    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getClassLoader()
                .getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (entrada != null) {
                propiedades.load(entrada);
            }
            propiedades.setProperty("db.url", System.getenv().getOrDefault("SGBU_DB_URL",
                    propiedades.getProperty("db.url", "jdbc:postgresql://localhost:5432/sgbu")));
            propiedades.setProperty("db.usuario", System.getenv().getOrDefault("SGBU_DB_USER",
                    propiedades.getProperty("db.usuario", "postgres")));
            propiedades.setProperty("db.clave", System.getenv().getOrDefault("SGBU_DB_PASSWORD",
                    propiedades.getProperty("db.clave", "")));
            cargarDriver("org.postgresql.Driver");
        } catch (IOException e) {
            throw new DatosException("No fue posible leer " + ARCHIVO_CONFIGURACION, e);
        }
        return propiedades;
    }

    /** En un servidor web el driver se carga de forma explicita para evitar problemas del classloader. */
    private static void cargarDriver(String nombreDriver) {
        if (nombreDriver == null || nombreDriver.isBlank()) {
            return;
        }
        try {
            Class.forName(nombreDriver);
        } catch (ClassNotFoundException e) {
            throw new DatosException("No se encontro el driver JDBC " + nombreDriver, e);
        }
    }
}
