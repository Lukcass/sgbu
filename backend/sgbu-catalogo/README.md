# SGBU — Módulo de catálogo (RF-08 / HU-08)

**Evidencia:** GA7-220501096-AA2-EV01 · Jean Lucas Cuasquer Criollo · Ficha 3336214 · SENA.

Módulo de gestión de libros con Java 17, Maven y PostgreSQL mediante JDBC directo. Conserva la arquitectura por capas del proyecto original. La consola es un punto de entrada de prueba del módulo; no constituye todavía la interfaz web React ni la aplicación Android ni una API Spring Boot completa. La lógica de catálogo podrá integrarse posteriormente a la API prevista en AA1-EV01.

## Requisitos
- JDK 17 o superior, Maven 3.9, PostgreSQL y Git.
- El controlador PostgreSQL JDBC se descarga mediante Maven.

## Preparación en Windows (CMD)
1. Instalar/iniciar PostgreSQL. Desde pgAdmin, conectado a `postgres`, ejecutar por separado las dos instrucciones de `sql/crear_base.sql` (si no existen el rol y la base). Asignar una contraseña al rol `sgbu_app` desde pgAdmin o con `\password sgbu_app` en psql.
2. Conectarse a la base `sgbu` como `sgbu_app` y ejecutar `sql/schema.sql`. No ejecutar los scripts en una base con datos de producción.
3. Desde la carpeta `sgbu-catalogo`, configurar una conexión local. Copiar `src\main\resources\db.properties.example` a `src\main\resources\db.properties` y escribir la contraseña asignada. El archivo está excluido de Git. También se admiten las variables `SGBU_DB_URL`, `SGBU_DB_USER`, `SGBU_DB_PASSWORD` (tienen prioridad).
4. Ejecutar `mvn compile exec:java`. Si la conexión falla, revisar el servicio PostgreSQL, puerto, base, rol y contraseña. No compartir credenciales.

## CRUD y trazabilidad
| RF/HU | Operación | Menú | Repositorio / SQL |
|---|---|---|---|
| RF-08 / HU-08 | Crear | 1 | insertar / INSERT |
| RF-08 / HU-08 | Consultar | 2, 3, 4 | listarTodos, buscarPorId, buscarPorTexto / SELECT |
| RF-08 / HU-08 | Actualizar | 5 | actualizar / UPDATE |
| RF-08 / HU-08 | Eliminar | 6 | eliminar / DELETE con confirmación en consola |

Ejemplo de datos ficticios: ISBN `9780134685991`, título `Java efectivo`, autor `Autor de ejemplo`, editorial `Editorial de ejemplo`, año `2024`, materia `Programación`. El ISBN se valida por longitud y dígitos, no por suma de control. La tabla asegura unicidad y estados permitidos. El estado inicial es DISPONIBLE; el módulo no gestiona préstamos reales ni autoriza usuarios todavía.

## Organización y estándares
`co.edu.sena.sgbu`: `comun` (ConexionBD y excepciones), `catalogo.model`, `catalogo.repository`, `catalogo.service`, `catalogo.controller`. Clases PascalCase, métodos y variables camelCase, constantes UPPER_SNAKE_CASE, paquetes minúsculos, sangría de cuatro espacios, UTF-8, consultas parametrizadas, cierre automático de recursos, validación en servicio y restricciones SQL. Tablas en plural y snake_case según AA1-EV01/EV02. Los nombres del dominio permanecen en español.

## Pruebas
- `mvn test-compile exec:java -Dexec.mainClass=co.edu.sena.sgbu.PruebaValidaciones -Dexec.classpathScope=test` ejecuta validaciones con repositorio simulado.
- `mvn test-compile exec:java -Dexec.mainClass=co.edu.sena.sgbu.PruebaCatalogo -Dexec.classpathScope=test` ejecuta la prueba JDBC real sobre una base de pruebas configurada: conexión, inserción, consulta, búsqueda, listado, duplicados, actualización y eliminación. Crea un registro de prueba y lo elimina al finalizar.
- Consultar `../Verificacion.txt` para distinguir resultados ejecutados de pruebas pendientes.

## Versionamiento
Se adjunta un Git bundle con historial local real, sin credenciales. Verificar con `git bundle verify ../sgbu-catalogo.bundle` desde un repositorio Git o clonar con `git clone sgbu-catalogo.bundle sgbu-catalogo-versionado` desde la carpeta de entrega. El enlace previsto es https://github.com/Lukcass/sgbu.git. No se ha publicado desde este entorno. Para integrarlo al monorepositorio existente, seguir `../PUBLICAR_EN_GITHUB.txt`.
