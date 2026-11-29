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
                    valor(configuracion, "SGBU_DB_URL", "db.url", "jdbc:postgresql://localhost:5432/sgbu"),
                    valor(configuracion, "SGBU_DB_USER", "db.usuario", "sgbu_app"),
                    valor(configuracion, "SGBU_DB_PASSWORD", "db.clave", ""));
        } catch (SQLException e) {
            throw new DatosException("No fue posible conectar con la base de datos.", e);
        }
    }

    private static String valor(Properties propiedades, String variable, String clave, String defecto) {
        String entorno = System.getenv(variable);
        return entorno != null ? entorno : propiedades.getProperty(clave, defecto);
    }

    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getClassLoader()
                .getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (entrada != null) {
                propiedades.load(entrada);
            }
        } catch (IOException e) {
            throw new DatosException("No fue posible leer " + ARCHIVO_CONFIGURACION, e);
        }
        return propiedades;
    }
}
