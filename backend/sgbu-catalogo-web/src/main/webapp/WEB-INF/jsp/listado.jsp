<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, co.edu.sena.sgbu.catalogo.model.Libro, co.edu.sena.sgbu.comun.Html" %>
<%!
    /* Declaracion JSP: variable y metodo disponibles en toda la pagina */
    private static final String ESTILO_VACIO = "Sin resultados";

    private String resumen(int cantidad) {
        return cantidad == 1 ? "1 libro encontrado" : cantidad + " libros encontrados";
    }
%>
<%
    /* Scriptlet: preparar los datos enviados por el servlet */
    String tituloPagina = "Catálogo";
    @SuppressWarnings("unchecked")
    List<Libro> libros = (List<Libro>) request.getAttribute("libros");
    String textoBusqueda = (String) request.getAttribute("textoBusqueda");
%>
<%@ include file="/WEB-INF/jspf/encabezado.jspf" %>

<h2>Catálogo de libros</h2>

<% if (request.getAttribute("mensaje") != null) { %>
    <div class="mensaje" role="status"><%= Html.escapar(request.getAttribute("mensaje")) %></div>
<% } %>
<% if (request.getAttribute("error") != null) { %>
    <div class="error" role="alert"><%= Html.escapar(request.getAttribute("error")) %></div>
<% } %>

<%-- Formulario de busqueda: metodo GET --%>
<form class="linea" action="${pageContext.request.contextPath}/libros" method="get">
    <input type="hidden" name="accion" value="buscar">
    <input type="text" name="q" aria-label="Buscar por titulo, autor, ISBN o materia" placeholder="Título, autor, ISBN o materia"
           value="<%= Html.escapar(textoBusqueda) %>" required>
    <button type="submit">Buscar</button>
    <a href="${pageContext.request.contextPath}/libros">Ver todos</a>
</form>

<p><%= resumen(libros.size()) %></p>

<div class="tabla" role="region" aria-label="Listado de libros" tabindex="0">
<table>
    <thead>
    <tr>
        <th>ID</th><th>ISBN</th><th>Título</th><th>Autor</th><th>Editorial</th>
        <th>Año</th><th>Materia</th><th>Estado</th><th>Acciones</th>
    </tr>
    </thead>
    <tbody>
    <% if (libros.isEmpty()) { %>
        <tr><td colspan="9"><%= ESTILO_VACIO %></td></tr>
    <% } else {
           for (Libro libro : libros) { %>
        <tr>
            <td><%= libro.getId() %></td>
            <td><%= Html.escapar(libro.getIsbn()) %></td>
            <td><%= Html.escapar(libro.getTitulo()) %></td>
            <td><%= Html.escapar(libro.getAutor()) %></td>
            <td><%= Html.escapar(libro.getEditorial()) %></td>
            <td><%= libro.getAnio() %></td>
            <td><%= Html.escapar(libro.getMateria()) %></td>
            <td><%= libro.getEstado() %></td>
            <td class="acciones">
                <%-- Editar: peticion GET --%>
                <a href="${pageContext.request.contextPath}/libros?accion=editar&id=<%= libro.getId() %>">Editar</a>
                <%-- Eliminar: formulario POST con confirmacion --%>
                <form action="${pageContext.request.contextPath}/libros" method="post"
                      onsubmit="return confirm('¿Eliminar este libro?');">
                    <input type="hidden" name="accion" value="eliminar">
                    <input type="hidden" name="id" value="<%= libro.getId() %>">
                    <button type="submit">Eliminar</button>
                </form>
            </td>
        </tr>
    <%     }
       } %>
    </tbody>
</table>
</div>

<p><a href="${pageContext.request.contextPath}/libros?accion=nuevo">Registrar un libro nuevo</a></p>

<jsp:include page="/WEB-INF/jsp/pie.jsp" />
