package co.edu.sena.sgbu.catalogo.repository;

import co.edu.sena.sgbu.catalogo.model.Libro;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones de acceso a datos (CRUD) para los libros del catalogo.
 */
public interface LibroRepository {

    /** Inserta un libro y devuelve el mismo libro con su id generado. */
    Libro insertar(Libro libro);

    /** Consulta un libro por su identificador. */
    Optional<Libro> buscarPorId(long id);

    /** Consulta un libro por su ISBN. */
    Optional<Libro> buscarPorIsbn(String isbn);

    /** Lista todos los libros ordenados por titulo. */
    List<Libro> listarTodos();

    /** Busca libros cuyo titulo, autor, ISBN o materia contengan el texto indicado. */
    List<Libro> buscarPorTexto(String texto);

    /** Actualiza los datos de un libro existente; devuelve false si no existe. */
    boolean actualizar(Libro libro);

    /** Elimina un libro por su id; devuelve false si no existe. */
    boolean eliminar(long id);
}
