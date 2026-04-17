import models.RegistroTemperatura;
import services.CsvLoaderService;
import services.TemperaturaService;
import views.GraficaBarrasPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Aplicación principal — Análisis de Temperaturas.
 * Usa programación funcional para todo el procesamiento de datos.
 */
public class App {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final String RUTA_CSV = "Data/Temperaturas.csv";

    public static void main(String[] args) {
        // ── Cargar datos usando el servicio funcional ──
        List<RegistroTemperatura> registros = CsvLoaderService.cargarDatos(RUTA_CSV);

        // Obtener fechas y ciudades disponibles usando streams
        List<LocalDate> fechas = TemperaturaService.fechasDisponibles(registros);
        List<String> ciudades = TemperaturaService.ciudadesDisponibles(registros);

        System.out.println("Datos cargados: " + registros.size() + " registros");
        System.out.println("Ciudades: " + ciudades);
        System.out.println("Fechas: " + fechas.stream()
                .map(FORMATO_FECHA::format)
                .toList());

        // ── Construir la interfaz gráfica ──
        SwingUtilities.invokeLater(() -> crearInterfaz(registros, fechas));
    }

    private static void crearInterfaz(List<RegistroTemperatura> registros,
                                       List<LocalDate> fechas) {
        // Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        JFrame frame = new JFrame("Análisis de Temperaturas - Colombia");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(950, 700);
        frame.setMinimumSize(new Dimension(800, 600));
        frame.setLocationRelativeTo(null);

        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(new EmptyBorder(15, 15, 15, 15));
        panelPrincipal.setBackground(new Color(245, 245, 250));

        // ── PANEL SUPERIOR: Controles ──
        JPanel panelControles = new JPanel(new GridLayout(1, 2, 15, 0));
        panelControles.setOpaque(false);

        // --- Sección 1: Gráfica por rango de fechas ---
        JPanel panelRango = crearPanelConBorde("Gráfica por Rango de Fechas");
        panelRango.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        panelRango.add(new JLabel("Desde:"));
        JComboBox<String> comboDesde = new JComboBox<>(
                fechas.stream().map(FORMATO_FECHA::format).toArray(String[]::new));
        panelRango.add(comboDesde);

        panelRango.add(new JLabel("Hasta:"));
        JComboBox<String> comboHasta = new JComboBox<>(
                fechas.stream().map(FORMATO_FECHA::format).toArray(String[]::new));
        comboHasta.setSelectedIndex(fechas.size() - 1);
        panelRango.add(comboHasta);

        JButton btnGraficar = new JButton("Generar Gráfica");
        btnGraficar.setBackground(new Color(52, 152, 219));
        btnGraficar.setForeground(Color.WHITE);
        btnGraficar.setFocusPainted(false);
        btnGraficar.setContentAreaFilled(false);
        btnGraficar.setOpaque(true);
        btnGraficar.setBorderPainted(false);
        btnGraficar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnGraficar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panelRango.add(btnGraficar);

        panelControles.add(panelRango);

        // --- Sección 2: Ciudad más/menos calurosa ---
        JPanel panelFecha = crearPanelConBorde("Ciudad más y menos calurosa");
        panelFecha.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));

        panelFecha.add(new JLabel("Fecha (dd/MM/yyyy):"));
        JTextField txtFecha = new JTextField(10);
        txtFecha.setText(FORMATO_FECHA.format(fechas.get(0)));
        panelFecha.add(txtFecha);

        JButton btnConsultar = new JButton("Consultar");
        btnConsultar.setBackground(new Color(46, 204, 113));
        btnConsultar.setForeground(Color.WHITE);
        btnConsultar.setFocusPainted(false);
        btnConsultar.setContentAreaFilled(false);
        btnConsultar.setOpaque(true);
        btnConsultar.setBorderPainted(false);
        btnConsultar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnConsultar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panelFecha.add(btnConsultar);

        panelControles.add(panelFecha);

        panelPrincipal.add(panelControles, BorderLayout.NORTH);

        // ── PANEL CENTRAL: Gráfica de barras ──
        GraficaBarrasPanel graficaPanel = new GraficaBarrasPanel();
        graficaPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 210), 1));
        panelPrincipal.add(graficaPanel, BorderLayout.CENTER);

        // ── PANEL INFERIOR: Resultados de consulta ──
        JTextArea txtResultado = new JTextArea(4, 50);
        txtResultado.setEditable(false);
        txtResultado.setFont(new Font("Consolas", Font.PLAIN, 14));
        txtResultado.setBackground(new Color(250, 250, 255));
        txtResultado.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane scrollResultado = new JScrollPane(txtResultado);
        scrollResultado.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 210)),
                "Resultado de consulta",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(44, 62, 80)));
        panelPrincipal.add(scrollResultado, BorderLayout.SOUTH);

        // ── EVENTOS (usando lambdas — programación funcional) ──

        // Evento: Generar gráfica de barras
        btnGraficar.addActionListener(e -> {
            LocalDate desde = LocalDate.parse(
                    (String) comboDesde.getSelectedItem(), FORMATO_FECHA);
            LocalDate hasta = LocalDate.parse(
                    (String) comboHasta.getSelectedItem(), FORMATO_FECHA);

            if (desde.isAfter(hasta)) {
                JOptionPane.showMessageDialog(frame,
                        "La fecha 'Desde' debe ser anterior o igual a 'Hasta'.",
                        "Rango inválido", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // ── Procesamiento funcional ──
            Map<String, Double> promedios =
                    TemperaturaService.calcularPromedioPorCiudadEnRango(registros, desde, hasta);

            String titulo = String.format(
                    "Promedio de temperatura por ciudad (%s — %s)",
                    FORMATO_FECHA.format(desde), FORMATO_FECHA.format(hasta));

            graficaPanel.actualizarDatos(promedios, titulo);

            // Mostrar resumen en texto
            StringBuilder sb = new StringBuilder();
            sb.append("Promedio de temperatura por ciudad:\n");
            promedios.entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .forEach(entry -> sb.append(String.format(
                            "  %-15s → %.2f °C%n", entry.getKey(), entry.getValue())));
            txtResultado.setText(sb.toString());
        });

        // Evento: Consultar ciudad más/menos calurosa
        btnConsultar.addActionListener(e -> {
            String textoFecha = txtFecha.getText().trim();
            LocalDate fecha;
            try {
                fecha = LocalDate.parse(textoFecha, FORMATO_FECHA);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Formato de fecha inválido. Use dd/MM/yyyy",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // ── Procesamiento funcional con Optional ──
            Optional<RegistroTemperatura> masCalurosa =
                    TemperaturaService.ciudadMasCalurosa(registros, fecha);
            Optional<RegistroTemperatura> menosCalurosa =
                    TemperaturaService.ciudadMenosCalurosa(registros, fecha);

            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Consulta para la fecha: %s%n%n", textoFecha));

            // Uso de ifPresentOrElse — funcional
            masCalurosa.ifPresentOrElse(
                    r -> sb.append(String.format(
                            "🔥 Ciudad MÁS calurosa:   %-15s → %.1f °C%n",
                            r.ciudad(), r.temperatura())),
                    () -> sb.append("No se encontraron datos para esa fecha.\n")
            );

            menosCalurosa.ifPresent(
                    r -> sb.append(String.format(
                            "❄️ Ciudad MENOS calurosa:  %-15s → %.1f °C%n",
                            r.ciudad(), r.temperatura()))
            );

            txtResultado.setText(sb.toString());
        });

        // Mostrar ventana
        frame.setContentPane(panelPrincipal);
        frame.setVisible(true);

        // Generar gráfica inicial con todos los datos
        btnGraficar.doClick();
    }

    /**
     * Crea un JPanel con borde titulado estilizado.
     */
    private static JPanel crearPanelConBorde(String titulo) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 210)),
                titulo,
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12),
                new Color(44, 62, 80)));
        return panel;
    }
}
