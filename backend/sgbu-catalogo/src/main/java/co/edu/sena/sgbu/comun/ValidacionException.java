package co.edu.sena.sgbu.comun;

/**
 * Excepcion que se lanza cuando los datos ingresados incumplen una regla de negocio.
 */
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
