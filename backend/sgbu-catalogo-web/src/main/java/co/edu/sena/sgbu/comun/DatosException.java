package co.edu.sena.sgbu.comun;

/**
 * Excepcion que se lanza cuando ocurre un error al acceder a la base de datos.
 */
public class DatosException extends RuntimeException {

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public DatosException(String mensaje) {
        super(mensaje);
    }
}
