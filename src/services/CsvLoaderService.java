package services;

import models.RegistroTemperatura;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Servicio encargado de cargar los datos del CSV
 * utilizando programación funcional (streams, lambdas, Function).
 */
public final class CsvLoaderService {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Function<String, RegistroTemperatura> — transforma una línea CSV en un registro
    private static final Function<String, RegistroTemperatura> LINEA_A_REGISTRO = linea -> {
        String[] partes = linea.split(",");
        String ciudad = partes[0].trim();
        LocalDate fecha = LocalDate.parse(partes[1].trim(), FORMATO_FECHA);
        double temperatura = Double.parseDouble(partes[2].trim());
        return new RegistroTemperatura(ciudad, fecha, temperatura);
    };

    private CsvLoaderService() {
        // Clase utilitaria — no se instancia
    }

    /**
     * Carga todos los registros del archivo CSV indicado.
     *
     * @param rutaArchivo ruta al archivo CSV
     * @return lista inmutable de registros
     */
    public static List<RegistroTemperatura> cargarDatos(String rutaArchivo) {
        try (Stream<String> lineas = Files.lines(Path.of(rutaArchivo))) {
            return lineas
                    .skip(1)                       // saltar encabezado
                    .filter(l -> !l.isBlank())      // ignorar líneas vacías
                    .map(LINEA_A_REGISTRO)          // transformar con la función
                    .toList();                      // lista inmutable
        } catch (IOException e) {
            throw new RuntimeException("Error al leer el archivo CSV: " + rutaArchivo, e);
        }
    }
}
