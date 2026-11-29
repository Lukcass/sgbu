package co.edu.sena.sgbu.catalogo.repository;

import co.edu.sena.sgbu.catalogo.model.EstadoLibro;
import co.edu.sena.sgbu.catalogo.model.Libro;
import co.edu.sena.sgbu.comun.ConexionBD;
import co.edu.sena.sgbu.comun.DatosException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC del repositorio de libros.
 * Todas las consultas usan PreparedStatement para evitar inyeccion SQL.
 */
public class LibroRepositoryJdbc implements LibroRepository {

    private static final String SQL_INSERTAR =
            "INSERT INTO libros (isbn, titulo, autor, editorial, anio, materia, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_POR_ID = "SELECT * FROM libros WHERE id = ?";
    private static final String SQL_POR_ISBN = "SELECT * FROM libros WHERE isbn = ?";
    private static final String SQL_LISTAR = "SELECT * FROM libros ORDER BY titulo";
    private static final String SQL_BUSCAR =
            "SELECT * FROM libros WHERE LOWER(titulo) LIKE LOWER(?) OR LOWER(autor) LIKE LOWER(?) OR isbn LIKE ? OR LOWER(materia) LIKE LOWER(?) ORDER BY titulo";
    private static final String SQL_ACTUALIZAR =
            "UPDATE libros SET isbn = ?, titulo = ?, autor = ?, editorial = ?, anio = ?, materia = ?, estado = ? WHERE id = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM libros WHERE id = ?";

    @Override
    public Libro insertar(Libro libro) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(sentencia, libro);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    libro.setId(claves.getLong(1));
                }
            }
            if (libro.getId() == null) {
                throw new DatosException("La base de datos no devolvio el identificador.");
            }
            return libro;
        } catch (SQLException e) {
            throw new DatosException("Error al insertar el libro.", e);
        }
    }

    @Override
    public Optional<Libro> buscarPorId(long id) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_POR_ID)) {
            sentencia.setLong(1, id);
            return leerUno(sentencia);
        } catch (SQLException e) {
            throw new DatosException("Error al consultar el libro por id.", e);
        }
    }

    @Override
    public Optional<Libro> buscarPorIsbn(String isbn) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_POR_ISBN)) {
            sentencia.setString(1, isbn);
            return leerUno(sentencia);
        } catch (SQLException e) {
            throw new DatosException("Error al consultar el libro por ISBN.", e);
        }
    }

    @Override
    public List<Libro> listarTodos() {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR)) {
            return leerLista(sentencia);
        } catch (SQLException e) {
            throw new DatosException("Error al listar los libros.", e);
        }
    }

    @Override
    public List<Libro> buscarPorTexto(String texto) {
        String patron = "%" + texto + "%";
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR)) {
            for (int indice = 1; indice <= 4; indice++) {
                sentencia.setString(indice, patron);
            }
            return leerLista(sentencia);
        } catch (SQLException e) {
            throw new DatosException("Error al buscar libros.", e);
        }
    }

    @Override
    public boolean actualizar(Libro libro) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            asignarParametros(sentencia, libro);
            sentencia.setLong(8, libro.getId());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatosException("Error al actualizar el libro.", e);
        }
    }

    @Override
    public boolean eliminar(long id) {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setLong(1, id);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatosException("Error al eliminar el libro.", e);
        }
    }

    private void asignarParametros(PreparedStatement sentencia, Libro libro) throws SQLException {
        sentencia.setString(1, libro.getIsbn());
        sentencia.setString(2, libro.getTitulo());
        sentencia.setString(3, libro.getAutor());
        sentencia.setString(4, libro.getEditorial());
        sentencia.setInt(5, libro.getAnio());
        sentencia.setString(6, libro.getMateria());
        sentencia.setString(7, libro.getEstado().name());
    }

    private Optional<Libro> leerUno(PreparedStatement sentencia) throws SQLException {
        try (ResultSet resultado = sentencia.executeQuery()) {
            return resultado.next() ? Optional.of(convertir(resultado)) : Optional.empty();
        }
    }

    private List<Libro> leerLista(PreparedStatement sentencia) throws SQLException {
        List<Libro> libros = new ArrayList<>();
        try (ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                libros.add(convertir(resultado));
            }
        }
        return libros;
    }

    private Libro convertir(ResultSet resultado) throws SQLException {
        Libro libro = new Libro();
        libro.setId(resultado.getLong("id"));
        libro.setIsbn(resultado.getString("isbn"));
        libro.setTitulo(resultado.getString("titulo"));
        libro.setAutor(resultado.getString("autor"));
        libro.setEditorial(resultado.getString("editorial"));
        libro.setAnio(resultado.getInt("anio"));
        libro.setMateria(resultado.getString("materia"));
        libro.setEstado(EstadoLibro.valueOf(resultado.getString("estado")));
        return libro;
    }
}
