package co.edu.sena.sgbu.catalogo.controller;

import co.edu.sena.sgbu.catalogo.model.EstadoLibro;
import co.edu.sena.sgbu.catalogo.model.Libro;
import co.edu.sena.sgbu.catalogo.repository.LibroRepositoryJdbc;
import co.edu.sena.sgbu.catalogo.service.LibroService;
import co.edu.sena.sgbu.comun.DatosException;
import co.edu.sena.sgbu.comun.ValidacionException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Servlet del catalogo de libros (HU-08 / RF-08).
 * <ul>
 *   <li>doGet: consultas y formularios (listar, buscar, nuevo, editar).</li>
 *   <li>doPost: operaciones que modifican datos (guardar, eliminar).</li>
 * </ul>
 */
@WebServlet(name = "LibroServlet", urlPatterns = "/libros")
public class LibroServlet extends HttpServlet {

    private static final String VISTA_LISTADO = "/WEB-INF/jsp/listado.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/jsp/formulario.jsp";
    private static final String ATRIBUTO_MENSAJE = "mensaje";

    private LibroService libroService;

    @Override
    public void init() {
        libroService = new LibroService(new LibroRepositoryJdbc());
    }

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = valorOPredeterminado(solicitud.getParameter("accion"), "listar");
        try {
            switch (accion) {
                case "nuevo" -> mostrarFormulario(solicitud, respuesta, new Libro());
                case "editar" -> mostrarFormulario(solicitud, respuesta,
                        libroService.consultarLibro(leerId(solicitud.getParameter("id"))));
                case "buscar" -> mostrarBusqueda(solicitud, respuesta);
                default -> mostrarListado(solicitud, respuesta, libroService.listarLibros());
            }
        } catch (ValidacionException | DatosException e) {
            solicitud.setAttribute("error", e.getMessage());
            mostrarListado(solicitud, respuesta, Collections.emptyList());
        }
    }

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        solicitud.setCharacterEncoding("UTF-8");
        String accion = valorOPredeterminado(solicitud.getParameter("accion"), "");
        switch (accion) {
            case "guardar" -> guardar(solicitud, respuesta);
            case "eliminar" -> eliminar(solicitud, respuesta);
            default -> respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "Accion no valida");
        }
    }

    private void mostrarBusqueda(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String texto = valorOPredeterminado(solicitud.getParameter("q"), "");
        solicitud.setAttribute("textoBusqueda", texto);
        mostrarListado(solicitud, respuesta, libroService.buscarLibros(texto));
    }

    private void guardar(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        Libro libro = new Libro();
        try {
            libro = construirLibro(solicitud);
            if (libro.getId() == null) {
                libroService.registrarLibro(libro);
                guardarMensaje(solicitud, "Libro registrado correctamente.");
            } else {
                libroService.actualizarLibro(libro);
                guardarMensaje(solicitud, "Libro actualizado correctamente.");
            }
            respuesta.sendRedirect(solicitud.getContextPath() + "/libros");
        } catch (ValidacionException | DatosException e) {
            solicitud.setAttribute("error", e.getMessage());
            mostrarFormulario(solicitud, respuesta, libro);
        }
    }

    private void eliminar(HttpServletRequest solicitud, HttpServletResponse respuesta) throws IOException {
        try {
            libroService.eliminarLibro(leerId(solicitud.getParameter("id")));
            guardarMensaje(solicitud, "Libro eliminado correctamente.");
        } catch (ValidacionException | DatosException e) {
            guardarMensaje(solicitud, "No se pudo eliminar: " + e.getMessage());
        }
        respuesta.sendRedirect(solicitud.getContextPath() + "/libros");
    }

    private Libro construirLibro(HttpServletRequest solicitud) {
        Libro libro = new Libro();
        String id = solicitud.getParameter("id");
        if (id != null && !id.isBlank()) {
            libro.setId(leerId(id));
        }
        libro.setIsbn(valorOPredeterminado(solicitud.getParameter("isbn"), ""));
        libro.setTitulo(valorOPredeterminado(solicitud.getParameter("titulo"), ""));
        libro.setAutor(valorOPredeterminado(solicitud.getParameter("autor"), ""));
        libro.setEditorial(valorOPredeterminado(solicitud.getParameter("editorial"), ""));
        libro.setAnio(leerEntero(solicitud.getParameter("anio")));
        libro.setMateria(valorOPredeterminado(solicitud.getParameter("materia"), ""));
        libro.setEstado(leerEstado(solicitud.getParameter("estado")));
        return libro;
    }

    private void mostrarListado(HttpServletRequest solicitud, HttpServletResponse respuesta, List<Libro> libros)
            throws ServletException, IOException {
        HttpSession sesion = solicitud.getSession();
        Object mensaje = sesion.getAttribute(ATRIBUTO_MENSAJE);
        if (mensaje != null) {
            solicitud.setAttribute(ATRIBUTO_MENSAJE, mensaje);
            sesion.removeAttribute(ATRIBUTO_MENSAJE);
        }
        solicitud.setAttribute("libros", libros);
        solicitud.getRequestDispatcher(VISTA_LISTADO).forward(solicitud, respuesta);
    }

    private void mostrarFormulario(HttpServletRequest solicitud, HttpServletResponse respuesta, Libro libro)
            throws ServletException, IOException {
        solicitud.setAttribute("libro", libro);
        solicitud.setAttribute("estados", EstadoLibro.values());
        solicitud.getRequestDispatcher(VISTA_FORMULARIO).forward(solicitud, respuesta);
    }

    private void guardarMensaje(HttpServletRequest solicitud, String mensaje) {
        solicitud.getSession().setAttribute(ATRIBUTO_MENSAJE, mensaje);
    }

    private long leerId(String valor) {
        try {
            long id = Long.parseLong(valor);
            if (id <= 0) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException | NullPointerException e) {
            throw new ValidacionException("El id del libro no es valido.");
        }
    }

    private int leerEntero(String valor) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return -1;
        }
    }

    private EstadoLibro leerEstado(String valor) {
        try {
            return EstadoLibro.valueOf(valor);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ValidacionException("Estado del libro no valido.");
        }
    }

    private String valorOPredeterminado(String valor, String predeterminado) {
        return (valor == null || valor.isBlank()) ? predeterminado : valor.trim();
    }
}
