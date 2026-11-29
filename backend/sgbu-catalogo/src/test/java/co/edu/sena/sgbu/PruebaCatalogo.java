package co.edu.sena.sgbu;

import co.edu.sena.sgbu.catalogo.model.Libro;
import co.edu.sena.sgbu.catalogo.repository.LibroRepositoryJdbc;
import co.edu.sena.sgbu.catalogo.service.LibroService;
import co.edu.sena.sgbu.comun.ConexionBD;
import co.edu.sena.sgbu.comun.ValidacionException;
import java.sql.Connection;
import java.util.Locale;
import java.util.UUID;

/** Prueba de integración JDBC sobre una base de datos de pruebas. */
public final class PruebaCatalogo {
    private PruebaCatalogo() { }

    public static void main(String[] args) throws Exception {
        LibroService servicio = new LibroService(new LibroRepositoryJdbc());
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            verificar(conexion.isValid(5), "Conexion JDBC");
        }
        String isbn = String.format(Locale.ROOT, "%013d",
                Math.floorMod(UUID.randomUUID().getMostSignificantBits(), 10_000_000_000_000L));
        Libro libro = new Libro(isbn, "Prueba JDBC " + isbn, "Autor", "Editorial", 2024, "Software");
        Long id = null;
        try {
            id = servicio.registrarLibro(libro).getId();
            verificar(id != null && id > 0, "INSERT e identificador");
            verificar(servicio.consultarLibro(id).getIsbn().equals(isbn), "SELECT por id");
            verificar(servicio.buscarLibros(isbn).size() == 1, "Busqueda por ISBN");
            verificar(servicio.listarLibros().stream().anyMatch(l -> isbn.equals(l.getIsbn())), "Listado");
            try {
                servicio.registrarLibro(new Libro(isbn, "Duplicado", "Autor", "Editorial", 2024, ""));
                throw new AssertionError("ISBN duplicado aceptado");
            } catch (ValidacionException esperado) {
                System.out.println("OK: ISBN duplicado rechazado");
            }
            libro.setTitulo("Titulo actualizado " + isbn);
            servicio.actualizarLibro(libro);
            verificar(servicio.consultarLibro(id).getTitulo().equals(libro.getTitulo()), "UPDATE");
            servicio.eliminarLibro(id);
            id = null;
            verificar(servicio.buscarLibros(isbn).isEmpty(), "DELETE");
        } finally {
            if (id != null) {
                servicio.eliminarLibro(id);
            }
        }
    }

    private static void verificar(boolean condicion, String caso) {
        if (!condicion) {
            throw new AssertionError(caso);
        }
        System.out.println("OK: " + caso);
    }
}
