package co.edu.sena.sgbu.comun;

/**
 * Utilidad para escapar texto antes de mostrarlo en una pagina HTML (evita ataques XSS).
 */
public final class Html {

    private Html() {
    }

    /**
     * Reemplaza los caracteres especiales de HTML por sus entidades.
     *
     * @param texto texto original (puede ser null)
     * @return texto seguro para insertar en HTML; cadena vacia si es null
     */
    public static String escapar(Object texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder resultado = new StringBuilder();
        for (char caracter : texto.toString().toCharArray()) {
            switch (caracter) {
                case '&' -> resultado.append("&amp;");
                case '<' -> resultado.append("&lt;");
                case '>' -> resultado.append("&gt;");
                case '"' -> resultado.append("&quot;");
                case '\'' -> resultado.append("&#39;");
                default -> resultado.append(caracter);
            }
        }
        return resultado.toString();
    }
}
