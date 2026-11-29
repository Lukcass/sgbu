# SGBU | Catálogo web con Servlets y JSP

Evidencia GA7-220501096-AA2-EV02. Jean Lucas Cuasquer Criollo, ficha 3336214, SENA.

## Alcance y diseño
Versión web del módulo HU-08 / RF-08 (gestionar catálogo), con búsqueda HU-03 como apoyo. Continúa el CRUD JDBC de AA2-EV01 y los estándares de AA1-EV02. Por exigencia de esta evidencia se usa Jakarta Servlet y JSP en lugar de React/Spring Boot para esta interfaz formativa; PostgreSQL y Java 17 se conservan. No es el sistema completo: autenticación, autorización por roles y circulación quedan fuera de este módulo demostrativo. Ejecutar exclusivamente en entorno local de pruebas; no publicar el servidor en Internet.

Flujo: navegador → LibroServlet → LibroService → LibroRepositoryJdbc → PostgreSQL. El servlet entrega atributos a JSP con forward y redirige tras cambios correctos (POST/Redirect/GET).

| Criterio | Archivo y funcionamiento |
|---|---|
| Formularios HTML | index.html: búsqueda; listado.jsp: búsqueda y eliminación; formulario.jsp: registro y edición |
| GET | LibroServlet.doGet: listar, buscar (q), nuevo, editar (id) |
| POST | LibroServlet.doPost: guardar (id opcional y campos) y eliminar (id) |
| JSP | Directivas page/include, declaración, expresiones, scriptlets, comentarios, EL y jsp:include |
| Git | Historial reproducible en bundle adjunto; enlace remoto en archivo exterior |

Convenciones: paquetes en minúsculas, clases PascalCase, variables y métodos camelCase, constantes UPPER_SNAKE_CASE, SQL snake_case y tablas en plural. Se emplean PreparedStatement, try-with-resources y escape HTML. El ISBN se valida por longitud y dígitos, no por checksum. Las credenciales se suministran por entorno.

## Instalación y ejecución (Windows CMD)
Requisitos: JDK 17, Maven 3.9, PostgreSQL, Tomcat 10.1 (Jakarta Servlet 6 / JSP 3.1), Python 3 opcional para pruebas. Verificar `java -version`, `mvn -version` y `psql --version`.

1. Si no existe la base de AA2-EV01, ejecutar como administrador PostgreSQL:
   ```cmd
   psql -U postgres -d postgres -f sql\crear_base.sql
   psql -U postgres -d postgres
   ```
   Dentro de psql ejecutar `\password sgbu_app` y luego `\q`. Si ya existe la base y el usuario, omitir este paso.
2. Crear la tabla con `psql -U sgbu_app -d sgbu -h localhost -f sql\schema.sql`.
3. Empaquetar con `mvn clean package`. Copiar `target\sgbu-catalogo-web.war` a `webapps` de Tomcat 10.1.
4. En el CMD desde el cual se iniciará Tomcat, configurar:
   ```cmd
   set "SGBU_DB_URL=jdbc:postgresql://localhost:5432/sgbu"
   set "SGBU_DB_USER=sgbu_app"
   set "SGBU_DB_PASSWORD=TU_CLAVE_LOCAL"
   ```
   Iniciar Tomcat con `bin\catalina.bat run` desde su carpeta. No compartir la clave ni capturas que la muestren.
5. Abrir http://localhost:8080/sgbu-catalogo-web/.

## Pruebas
- `scripts\pruebas_locales.cmd` verifica servicio y escape HTML con un repositorio en memoria, sin servidor.
- `python scripts\pruebas_web.py` verifica formularios, GET, POST y CRUD real sobre una base de pruebas con Tomcat iniciado. Crea y elimina un registro temporal.
- Revisar `Verificacion.txt` en la carpeta de entrega. La compilación completa Maven y ejecución JSP/HTTP/PostgreSQL requieren el entorno instalado; no se declaran superadas sin ejecutarlas.

## Versionamiento
El módulo se integra bajo `backend/sgbu-catalogo-web` del repositorio SGBU. Consultar PUBLICAR_EN_GITHUB.txt. No sustituir el módulo de consola anterior.
