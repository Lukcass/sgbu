package co.edu.sena.sgbu;

import co.edu.sena.sgbu.catalogo.controller.LibroConsola;
import co.edu.sena.sgbu.catalogo.repository.LibroRepositoryJdbc;
import co.edu.sena.sgbu.catalogo.service.LibroService;

/**
 * Punto de entrada del modulo de catalogo del SGBU.
 */
public class SgbuApplication {

    public static void main(String[] args) {
        LibroRepositoryJdbc repositorio = new LibroRepositoryJdbc();
        LibroService servicio = new LibroService(repositorio);
        new LibroConsola(servicio).iniciar();
    }
}
