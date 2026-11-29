package co.edu.sena.sgbu.catalogo;

import co.edu.sena.sgbu.catalogo.model.Libro;
import co.edu.sena.sgbu.catalogo.repository.LibroRepository;
import co.edu.sena.sgbu.catalogo.service.LibroService;
import co.edu.sena.sgbu.comun.Html;
import co.edu.sena.sgbu.comun.ValidacionException;
import java.util.*;

/** Pruebas autónomas de servicio, sin base de datos ni dependencias externas. */
public final class PruebaCatalogo {
    private static int total;
    public static void main(String[] args) {
        LibroService servicio = new LibroService(new Memoria());
        Libro libro = new Libro("9781234567890", "Java", "Autor", "Editorial", 2020, "Software");
        servicio.registrarLibro(libro);
        verificar("Registro", libro.getId() != null);
        verificar("Consulta", servicio.consultarLibro(libro.getId()).getTitulo().equals("Java"));
        verificar("Listado", servicio.listarLibros().size() == 1);
        verificar("Busqueda", servicio.buscarLibros("Java").size() == 1);
        rechazar("ISBN duplicado", () -> servicio.registrarLibro(libro));
        libro.setTitulo("Java avanzado");
        servicio.actualizarLibro(libro);
        verificar("Actualizacion", servicio.consultarLibro(libro.getId()).getTitulo().equals("Java avanzado"));
        rechazar("ISBN invalido", () -> servicio.registrarLibro(new Libro("123", "T", "A", "E", 2020, "M")));
        rechazar("Anio invalido", () -> servicio.registrarLibro(new Libro("1234567890", "T", "A", "E", 900, "M")));
        rechazar("Campo obligatorio", () -> servicio.registrarLibro(new Libro("1234567890", "", "A", "E", 2020, "M")));
        rechazar("Longitud excesiva", () -> servicio.registrarLibro(new Libro("1234567890", "X".repeat(201), "A", "E", 2020, "M")));
        servicio.eliminarLibro(libro.getId());
        verificar("Eliminacion", servicio.listarLibros().isEmpty());
        rechazar("ID inexistente", () -> servicio.consultarLibro(libro.getId()));
        verificar("Escape HTML", Html.escapar("<script>\"&'").equals("&lt;script&gt;&quot;&amp;&#39;"));
        System.out.println("TOTAL: " + total + " pruebas correctas.");
    }
    private static void verificar(String nombre, boolean condicion) {
        if (!condicion) throw new AssertionError(nombre);
        total++;
        System.out.println("OK - " + nombre);
    }
    private static void rechazar(String nombre, Runnable accion) {
        try { accion.run(); } catch (ValidacionException e) { verificar(nombre, true); return; }
        throw new AssertionError(nombre);
    }
    private static final class Memoria implements LibroRepository {
        private final Map<Long, Libro> datos = new HashMap<>();
        private long secuencia;
        public Libro insertar(Libro libro) { libro.setId(++secuencia); datos.put(libro.getId(), libro); return libro; }
        public Optional<Libro> buscarPorId(long id) { return Optional.ofNullable(datos.get(id)); }
        public Optional<Libro> buscarPorIsbn(String isbn) { return datos.values().stream().filter(l -> l.getIsbn().equals(isbn)).findFirst(); }
        public List<Libro> listarTodos() { return new ArrayList<>(datos.values()); }
        public List<Libro> buscarPorTexto(String texto) { return datos.values().stream().filter(l -> l.getTitulo().contains(texto)).toList(); }
        public boolean actualizar(Libro libro) { return datos.replace(libro.getId(), libro) != null; }
        public boolean eliminar(long id) { return datos.remove(id) != null; }
    }
}
