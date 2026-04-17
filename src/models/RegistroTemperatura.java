package models;

import java.time.LocalDate;

/**
 * Registro inmutable que representa una lectura de temperatura.
 * Se usa un record de Java para mantener la inmutabilidad
 * propia del paradigma funcional.
 */
public record RegistroTemperatura(
    String ciudad,
    LocalDate fecha,
    double temperatura
) {

    @Override
    public String toString() {
        return String.format("%-15s | %s | %.1f °C", ciudad, fecha, temperatura);
    }
}
