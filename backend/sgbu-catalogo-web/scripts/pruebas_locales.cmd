@echo off
cd /d "%~dp0\.."
if not exist target\pruebas mkdir target\pruebas
(for /r src\main\java %%f in (*.java) do @if /i not "%%~nxf"=="LibroServlet.java" echo "%%f") > target\fuentes.txt
javac --release 17 -encoding UTF-8 -d target\pruebas @target\fuentes.txt src\test\java\co\edu\sena\sgbu\catalogo\PruebaCatalogo.java
if errorlevel 1 exit /b 1
java -cp target\pruebas co.edu.sena.sgbu.catalogo.PruebaCatalogo
