package co.edu.sena.sgbu.catalogo.controller;

import co.edu.sena.sgbu.catalogo.model.Libro;
import co.edu.sena.sgbu.catalogo.service.LibroService;
import co.edu.sena.sgbu.comun.DatosException;
import co.edu.sena.sgbu.comun.ValidacionException;

import java.util.List;
import java.util.Scanner;

/**
 * Menu de consola para gestionar el catalogo de libros (CRUD).
 */
public class LibroConsola {

    private final LibroService libroService;
    private final Scanner teclado = new Scanner(System.in);

    public LibroConsola(LibroService libroService) {
        this.libroService = libroService;
    }

    /** Muestra el menu y atiende las opciones hasta que el usuario elija salir. */
    public void iniciar() {
        int opcion;
        do {
            if (!teclado.hasNextLine()) {
                break;
            }
            mostrarMenu();
            opcion = leerEntero("Opcion: ");
            try {
                ejecutarOpcion(opcion);
            } catch (ValidacionException e) {
                System.out.println("Aviso: " + e.getMessage());
            } catch (DatosException e) {
                System.out.println("Error de datos: " + e.getMessage());
            } catch (java.util.NoSuchElementException e) {
                break;
            }
        } while (opcion != 0);
        System.out.println("Hasta luego.");
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("=== SGBU - Catalogo de libros ===");
        System.out.println("1. Registrar libro");
        System.out.println("2. Listar libros");
        System.out.println("3. Consultar libro por id");
        System.out.println("4. Buscar libros (titulo, autor, ISBN o materia)");
        System.out.println("5. Actualizar libro");
        System.out.println("6. Eliminar libro");
        System.out.println("0. Salir");
    }

    private void ejecutarOpcion(int opcion) {
        switch (opcion) {
            case 1 -> registrar();
            case 2 -> mostrarLista(libroService.listarLibros());
            case 3 -> System.out.println(libroService.consultarLibro(leerLong("Id del libro: ")));
            case 4 -> mostrarLista(libroService.buscarLibros(leerTexto("Texto a buscar: ")));
            case 5 -> actualizar();
            case 6 -> eliminar();
            case 0 -> { }
            default -> System.out.println("Opcion no valida.");
        }
    }

    private void registrar() {
        Libro libro = pedirDatos(new Libro());
        Libro registrado = libroService.registrarLibro(libro);
        System.out.println("Libro registrado con id " + registrado.getId() + ".");
    }

    private void actualizar() {
        Libro libro = libroService.consultarLibro(leerLong("Id del libro a actualizar: "));
        System.out.println("Datos actuales: " + libro);
        pedirDatos(libro);
        libroService.actualizarLibro(libro);
        System.out.println("Libro actualizado.");
    }

    private void eliminar() {
        Libro libro = libroService.consultarLibro(leerLong("Id del libro a eliminar: "));
        System.out.println(libro);
        String confirmacion = leerTexto("Confirma la eliminacion? (s/n): ");
        if (confirmacion.equalsIgnoreCase("s")) {
            libroService.eliminarLibro(libro.getId());
            System.out.println("Libro eliminado.");
        } else {
            System.out.println("Eliminacion cancelada.");
        }
    }

    private Libro pedirDatos(Libro libro) {
        libro.setIsbn(leerTexto("ISBN (10 o 13 digitos): "));
        libro.setTitulo(leerTexto("Titulo: "));
        libro.setAutor(leerTexto("Autor: "));
        libro.setEditorial(leerTexto("Editorial: "));
        libro.setAnio(leerEntero("Anio de publicacion: "));
        libro.setMateria(leerTexto("Materia: "));
        return libro;
    }

    private void mostrarLista(List<Libro> libros) {
        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros.");
            return;
        }
        libros.forEach(System.out::println);
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return teclado.nextLine().trim();
    }

    private int leerEntero(String mensaje) {
        try {
            return Integer.parseInt(leerTexto(mensaje));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private long leerLong(String mensaje) {
        try {
            return Long.parseLong(leerTexto(mensaje));
        } catch (NumberFormatException e) {
            return -1L;
        }
    }
}
