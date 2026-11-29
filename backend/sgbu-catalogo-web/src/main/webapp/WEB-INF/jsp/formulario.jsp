<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="co.edu.sena.sgbu.catalogo.model.Libro, co.edu.sena.sgbu.catalogo.model.EstadoLibro, co.edu.sena.sgbu.comun.Html" %>
<%
    Libro libro = (Libro) request.getAttribute("libro");
    EstadoLibro[] estados = (EstadoLibro[]) request.getAttribute("estados");
    boolean esNuevo = libro.getId() == null;
    String tituloPagina = esNuevo ? "Registrar libro" : "Editar libro";
%>
<%@ include file="/WEB-INF/jspf/encabezado.jspf" %>

<h2><%= tituloPagina %></h2>

<% if (request.getAttribute("error") != null) { %>
    <div class="error" role="alert"><%= Html.escapar(request.getAttribute("error")) %></div>
<% } %>

<%-- Formulario de registro/edicion: metodo POST --%>
<form class="campos" action="${pageContext.request.contextPath}/libros" method="post">
    <input type="hidden" name="accion" value="guardar">
    <input type="hidden" name="id" value="<%= esNuevo ? "" : libro.getId() %>">

    <label for="isbn">ISBN (10 o 13 dígitos, sin guiones)</label>
    <input type="text" id="isbn" name="isbn" maxlength="13" pattern="\d{10}|\d{13}" required
           value="<%= Html.escapar(libro.getIsbn()) %>">

    <label for="titulo">Título</label>
    <input type="text" id="titulo" name="titulo" maxlength="200" required
           value="<%= Html.escapar(libro.getTitulo()) %>">

    <label for="autor">Autor</label>
    <input type="text" id="autor" name="autor" maxlength="150" required
           value="<%= Html.escapar(libro.getAutor()) %>">

    <label for="editorial">Editorial</label>
    <input type="text" id="editorial" name="editorial" maxlength="100" required
           value="<%= Html.escapar(libro.getEditorial()) %>">

    <label for="anio">Año de publicación</label>
    <input type="number" id="anio" name="anio" min="1000" max="<%= java.time.Year.now().getValue() %>" required
           value="<%= libro.getAnio() > 0 ? libro.getAnio() : "" %>">

    <label for="materia">Materia</label>
    <input type="text" id="materia" name="materia" maxlength="100"
           value="<%= Html.escapar(libro.getMateria()) %>">

    <label for="estado">Estado</label>
    <select id="estado" name="estado">
        <% for (EstadoLibro estado : estados) { %>
            <option value="<%= estado %>" <%= estado == libro.getEstado() ? "selected" : "" %>><%= estado %></option>
        <% } %>
    </select>

    <p>
        <button type="submit"><%= esNuevo ? "Registrar" : "Guardar cambios" %></button>
        <a href="${pageContext.request.contextPath}/libros">Cancelar</a>
    </p>
</form>

<jsp:include page="/WEB-INF/jsp/pie.jsp" />
