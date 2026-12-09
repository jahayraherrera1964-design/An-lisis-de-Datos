import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Portal académico: lector y resumidor del temario del curso Análisis de Datos.
 * Ejecutar en la carpeta donde se encuentra temario_curso.csv:
 *   javac AnalisisDatosUTP.java
 *   java AnalisisDatosUTP
 */
public class AnalisisDatosUTP {
    // Parser sencillo de CSV que respeta los campos entre comillas.
    private static String[] parseCsvLine(String linea) {
        java.util.List<String> campos = new java.util.ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char ch = linea.charAt(i);
            if (ch == '"') {
                if (entreComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    campo.append('"');
                    i++;
                } else {
                    entreComillas = !entreComillas;
                }
            } else if (ch == ',' && !entreComillas) {
                campos.add(campo.toString());
                campo.setLength(0);
            } else {
                campo.append(ch);
            }
        }
        campos.add(campo.toString());
        return campos.toArray(new String[0]);
    }

    public static void main(String[] args) {
        Path archivo = Path.of("temario_curso.csv");
        Map<Integer, Integer> sesionesPorUnidad = new LinkedHashMap<>();
        Map<Integer, String> nombres = new LinkedHashMap<>();

        try (BufferedReader br = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            br.readLine(); // Saltar encabezados
            while ((linea = br.readLine()) != null) {
                // Interpretar los campos respetando las comillas del CSV.
                String[] c = parseCsvLine(linea);
                int unidad = Integer.parseInt(c[0]);
                nombres.put(unidad, c[1]);
                sesionesPorUnidad.put(unidad, sesionesPorUnidad.getOrDefault(unidad, 0) + 1);
            }

            System.out.println("UNIVERSIDAD TECNOLÓGICA DEL PERÚ");
            System.out.println("CURSO: ANÁLISIS DE DATOS");
            System.out.println("----------------------------------------");
            int total = 0;
            for (Map.Entry<Integer, Integer> e : sesionesPorUnidad.entrySet()) {
                System.out.printf("Unidad %d: %s%n", e.getKey(), nombres.get(e.getKey()));
                System.out.printf("Sesiones registradas: %d%n%n", e.getValue());
                total += e.getValue();
            }
            System.out.printf("Total de sesiones en el temario: %d%n", total);
            System.out.println("El archivo CSV es la fuente de datos del portal HTML.");
        } catch (IOException | NumberFormatException e) {
            System.err.println("No se pudo leer temario_curso.csv: " + e.getMessage());
        }
    }
}
