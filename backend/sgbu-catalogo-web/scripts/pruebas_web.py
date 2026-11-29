"""Prueba HTTP real contra Tomcat y PostgreSQL. Ejecutar en una BD de pruebas."""
import re
import sys
import time
import urllib.parse
import urllib.request
import http.cookiejar

base = (sys.argv[1] if len(sys.argv) > 1 else 'http://localhost:8080/sgbu-catalogo-web').rstrip('/')
cliente = urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))
isbn = str(time.time_ns())[-13:]
def get(ruta):
    with cliente.open(base + ruta, timeout=15) as r:
        return r.read().decode('utf-8')
def post(datos):
    with cliente.open(base + '/libros', urllib.parse.urlencode(datos).encode(), timeout=15) as r:
        return r.read().decode('utf-8')
def verificar(condicion, nombre):
    if not condicion:
        raise AssertionError(nombre)
    print('OK - ' + nombre)
verificar('method="get"' in get('/'), 'Formulario HTML GET')
verificar('method="post"' in get('/libros?accion=nuevo'), 'Formulario JSP POST')
datos = dict(accion='guardar', isbn=isbn, titulo='Prueba EV02', autor='Autor prueba', editorial='Editorial', anio='2020', materia='Software', estado='DISPONIBLE')
identificador = None
try:
    verificar('Libro registrado correctamente.' in post(datos), 'Insercion POST')
    listado = get('/libros?accion=buscar&q=' + isbn)
    fila = next((f for f in re.findall(r'<tr>.*?</tr>', listado, re.S) if isbn in f), '')
    identificador = re.search(r'accion=editar&id=(\d+)', fila).group(1)
    verificar('Prueba EV02' in fila, 'Consulta GET')
    verificar(isbn in get('/libros?accion=editar&id=' + identificador), 'Edicion GET')
    verificar('Ya existe un libro' in post(datos), 'ISBN duplicado')
    datos.update(id=identificador, titulo='Prueba EV02 actualizada')
    verificar('Libro actualizado correctamente.' in post(datos), 'Actualizacion POST')
    verificar('Prueba EV02 actualizada' in get('/libros?accion=buscar&q=' + isbn), 'Persistencia actualizacion')
    verificar('Libro eliminado correctamente.' in post(dict(accion='eliminar', id=identificador)), 'Eliminacion POST')
    identificador = None
    verificar('Sin resultados' in get('/libros?accion=buscar&q=' + isbn), 'Consulta tras eliminar')
finally:
    if identificador:
        post(dict(accion='eliminar', id=identificador))
