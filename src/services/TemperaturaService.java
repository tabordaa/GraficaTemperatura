package services;

import models.RegistroTemperatura;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Servicio de análisis de temperaturas.
 * Todas las operaciones se realizan con programación funcional:
 *   - Predicate para filtros
 *   - Function / BiFunction para transformaciones
 *   - Collectors y streams para agrupaciones y reducciones
 */
public final class TemperaturaService {

    private TemperaturaService() {
        // Clase utilitaria — no se instancia
    }

    // ──────────────────────────────────────────────
    //  Predicados reutilizables (Predicate)
    // ──────────────────────────────────────────────

    /**
     * Predicate que filtra registros dentro de un rango de fechas (inclusivo).
     */
    public static Predicate<RegistroTemperatura> enRangoDeFechas(LocalDate desde, LocalDate hasta) {
        return r -> !r.fecha().isBefore(desde) && !r.fecha().isAfter(hasta);
    }

    /**
     * Predicate que filtra registros de una fecha específica.
     */
    public static Predicate<RegistroTemperatura> enFecha(LocalDate fecha) {
        return r -> r.fecha().equals(fecha);
    }

    // ──────────────────────────────────────────────
    //  Funciones de análisis (Function, BiFunction)
    // ──────────────────────────────────────────────

    /**
     * Function que recibe una lista de registros y devuelve un Map
     * con el promedio de temperatura por ciudad.
     */
    public static final Function<List<RegistroTemperatura>, Map<String, Double>>
            promedioPorCiudad = registros ->
            registros.stream()
                    .collect(Collectors.groupingBy(
                            RegistroTemperatura::ciudad,
                            Collectors.averagingDouble(RegistroTemperatura::temperatura)
                    ));

    /**
     * BiFunction que filtra registros por rango de fechas y luego
     * calcula el promedio de temperatura por ciudad.
     */
    public static final BiFunction<List<RegistroTemperatura>, Predicate<RegistroTemperatura>, Map<String, Double>>
            promedioFiltrado = (registros, filtro) ->
            registros.stream()
                    .filter(filtro)
                    .collect(Collectors.groupingBy(
                            RegistroTemperatura::ciudad,
                            Collectors.averagingDouble(RegistroTemperatura::temperatura)
                    ));

    // ──────────────────────────────────────────────
    //  Métodos estáticos con streams
    // ──────────────────────────────────────────────

    /**
     * Calcula el promedio de temperatura por ciudad para un rango de fechas.
     */
    public static Map<String, Double> calcularPromedioPorCiudadEnRango(
            List<RegistroTemperatura> registros,
            LocalDate desde,
            LocalDate hasta) {

        return promedioFiltrado.apply(registros, enRangoDeFechas(desde, hasta));
    }

    /**
     * Obtiene la ciudad más calurosa en una fecha dada.
     */
    public static Optional<RegistroTemperatura> ciudadMasCalurosa(
            List<RegistroTemperatura> registros,
            LocalDate fecha) {

        return registros.stream()
                .filter(enFecha(fecha))
                .max(Comparator.comparingDouble(RegistroTemperatura::temperatura));
    }

    /**
     * Obtiene la ciudad menos calurosa en una fecha dada.
     */
    public static Optional<RegistroTemperatura> ciudadMenosCalurosa(
            List<RegistroTemperatura> registros,
            LocalDate fecha) {

        return registros.stream()
                .filter(enFecha(fecha))
                .min(Comparator.comparingDouble(RegistroTemperatura::temperatura));
    }

    /**
     * Obtiene todas las fechas únicas disponibles, ordenadas.
     */
    public static List<LocalDate> fechasDisponibles(List<RegistroTemperatura> registros) {
        return registros.stream()
                .map(RegistroTemperatura::fecha)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * Obtiene todas las ciudades únicas, ordenadas.
     */
    public static List<String> ciudadesDisponibles(List<RegistroTemperatura> registros) {
        return registros.stream()
                .map(RegistroTemperatura::ciudad)
                .distinct()
                .sorted()
                .toList();
    }
}
