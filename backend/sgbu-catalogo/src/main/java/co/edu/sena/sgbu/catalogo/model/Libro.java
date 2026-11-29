package co.edu.sena.sgbu.catalogo.model;

/**
 * Representa un libro del catalogo de la biblioteca (tabla libros).
 */
public class Libro {

    private Long id;
    private String isbn;
    private String titulo;
    private String autor;
    private String editorial;
    private int anio;
    private String materia;
    private EstadoLibro estado = EstadoLibro.DISPONIBLE;

    public Libro() {
    }

    public Libro(String isbn, String titulo, String autor, String editorial, int anio, String materia) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.editorial = editorial;
        this.anio = anio;
        this.materia = materia;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        this.anio = anio;
    }

    public String getMateria() {
        return materia;
    }

    public void setMateria(String materia) {
        this.materia = materia;
    }

    public EstadoLibro getEstado() {
        return estado;
    }

    public void setEstado(EstadoLibro estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s | %s | %s | %s | %d | %s | %s",
                id, isbn, titulo, autor, editorial, anio, materia, estado);
    }
}
