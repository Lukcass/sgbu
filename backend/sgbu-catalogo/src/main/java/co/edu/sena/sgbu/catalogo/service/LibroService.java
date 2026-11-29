package co.edu.sena.sgbu.catalogo.service;

import co.edu.sena.sgbu.catalogo.model.Libro;
import co.edu.sena.sgbu.catalogo.repository.LibroRepository;
import co.edu.sena.sgbu.comun.ValidacionException;

import java.time.Year;
import java.util.List;

/**
 * Reglas de negocio de la gestion de libros del catalogo (HU-08 / RF-08).
 */
public class LibroService {

    private static final int ANIO_MINIMO = 1000;
    private static final String PATRON_ISBN = "\\d{10}|\\d{13}";

    private final LibroRepository libroRepository;

    public LibroService(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    /**
     * Registra un libro nuevo en el catalogo.
     *
     * @param libro datos del libro
     * @return libro registrado con su id
     * @throws ValidacionException si faltan datos obligatorios o el ISBN ya existe
     */
    public Libro registrarLibro(Libro libro) {
        validarDatos(libro);
        if (libroRepository.buscarPorIsbn(libro.getIsbn()).isPresent()) {
            throw new ValidacionException("Ya existe un libro con el ISBN " + libro.getIsbn() + ".");
        }
        return libroRepository.insertar(libro);
    }

    /**
     * Consulta un libro por su id.
     *
     * @throws ValidacionException si el libro no existe
     */
    public Libro consultarLibro(long id) {
        return libroRepository.buscarPorId(id)
                .orElseThrow(() -> new ValidacionException("No existe un libro con id " + id + "."));
    }

    public List<Libro> listarLibros() {
        return libroRepository.listarTodos();
    }

    /**
     * Busca libros por titulo, autor, ISBN o materia.
     */
    public List<Libro> buscarLibros(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new ValidacionException("Ingrese un texto de busqueda.");
        }
        return libroRepository.buscarPorTexto(texto.trim());
    }

    /**
     * Actualiza los datos de un libro existente.
     *
     * @throws ValidacionException si el libro no existe, los datos son invalidos o el ISBN pertenece a otro libro
     */
    public void actualizarLibro(Libro libro) {
        validarDatos(libro);
        if (libro.getId() == null || libro.getId() <= 0) {
            throw new ValidacionException("Identificador invalido.");
        }
        libroRepository.buscarPorIsbn(libro.getIsbn()).ifPresent(existente -> {
            if (!existente.getId().equals(libro.getId())) {
                throw new ValidacionException("El ISBN " + libro.getIsbn() + " pertenece a otro libro.");
            }
        });
        if (!libroRepository.actualizar(libro)) {
            throw new ValidacionException("No existe un libro con id " + libro.getId() + ".");
        }
    }

    /**
     * Elimina un libro del catalogo.
     *
     * @throws ValidacionException si el libro no existe
     */
    public void eliminarLibro(long id) {
        if (!libroRepository.eliminar(id)) {
            throw new ValidacionException("No existe un libro con id " + id + ".");
        }
    }

    private void validarDatos(Libro libro) {
        if (libro == null || esVacio(libro.getIsbn()) || esVacio(libro.getTitulo()) || esVacio(libro.getAutor())
                || esVacio(libro.getEditorial())) {
            throw new ValidacionException("ISBN, titulo, autor y editorial son obligatorios.");
        }
        if (!libro.getIsbn().matches(PATRON_ISBN)) {
            throw new ValidacionException("El ISBN debe tener 10 o 13 digitos, sin guiones.");
        }
        if (libro.getTitulo().length() > 200 || libro.getAutor().length() > 150
                || libro.getEditorial().length() > 100
                || (libro.getMateria() != null && libro.getMateria().length() > 100)
                || libro.getEstado() == null) {
            throw new ValidacionException("Longitud de campos o estado invalido.");
        }
        int anioActual = Year.now().getValue();
        if (libro.getAnio() < ANIO_MINIMO || libro.getAnio() > anioActual) {
            throw new ValidacionException("El anio debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
    }

    private boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }
}
