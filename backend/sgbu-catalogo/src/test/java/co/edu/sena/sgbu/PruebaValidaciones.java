package co.edu.sena.sgbu;

import co.edu.sena.sgbu.catalogo.model.Libro;
import co.edu.sena.sgbu.catalogo.repository.LibroRepository;
import co.edu.sena.sgbu.catalogo.service.LibroService;
import co.edu.sena.sgbu.comun.ValidacionException;
import java.lang.reflect.Proxy;
import java.util.Optional;

/** Prueba de validaciones sin acceso a la base de datos. */
public final class PruebaValidaciones {
    private PruebaValidaciones() { }

    public static void main(String[] args) {
        LibroRepository repositorio = (LibroRepository) Proxy.newProxyInstance(
                LibroRepository.class.getClassLoader(), new Class<?>[]{LibroRepository.class},
                (proxy, metodo, argumentos) -> {
                    if (metodo.getName().equals("buscarPorIsbn")) {
                        return Optional.empty();
                    }
                    if (metodo.getName().equals("insertar")) {
                        Libro libro = (Libro) argumentos[0];
                        libro.setId(1L);
                        return libro;
                    }
                    throw new AssertionError("Acceso inesperado: " + metodo.getName());
                });
        LibroService servicio = new LibroService(repositorio);
        rechazar(() -> servicio.registrarLibro(null), "Libro nulo");
        rechazar(() -> servicio.registrarLibro(new Libro("123", "Titulo", "Autor", "Editorial", 2024, "")), "ISBN invalido");
        rechazar(() -> servicio.registrarLibro(new Libro("1234567890", "", "Autor", "Editorial", 2024, "")), "Titulo vacio");
        rechazar(() -> servicio.registrarLibro(new Libro("1234567890", "Titulo", "Autor", "Editorial", 999, "")), "Anio invalido");
        rechazar(() -> servicio.actualizarLibro(new Libro("1234567890", "Titulo", "Autor", "Editorial", 2024, "")), "ID ausente");
        rechazar(() -> servicio.buscarLibros(" "), "Busqueda vacia");
        Libro registrado = servicio.registrarLibro(new Libro("1234567890", "Titulo", "Autor", "Editorial", 2024, ""));
        if (!Long.valueOf(1).equals(registrado.getId())) {
            throw new AssertionError("Registro valido");
        }
        System.out.println("OK: registro valido con repositorio simulado");
    }

    private static void rechazar(Runnable operacion, String caso) {
        try {
            operacion.run();
            throw new AssertionError(caso);
        } catch (ValidacionException esperado) {
            System.out.println("OK: " + caso);
        }
    }
}
