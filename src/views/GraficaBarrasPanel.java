package views;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Panel personalizado que dibuja una gráfica de barras.
 * Recibe los datos como Map<String, Double> (ciudad → promedio).
 * Es un componente puro de presentación (sin estado mutable externo).
 */
public class GraficaBarrasPanel extends JPanel {

    private Map<String, Double> datos;
    private String titulo;

    // Paleta de colores para las barras
    private static final Color[] COLORES = {
            new Color(52, 152, 219),   // Azul
            new Color(231, 76, 60),    // Rojo
            new Color(46, 204, 113),   // Verde
            new Color(241, 196, 15),   // Amarillo
            new Color(155, 89, 182),   // Morado
            new Color(230, 126, 34),   // Naranja
            new Color(26, 188, 156),   // Turquesa
            new Color(52, 73, 94),     // Gris oscuro
    };

    public GraficaBarrasPanel() {
        this.datos = Map.of();
        this.titulo = "";
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(600, 400));
    }

    /**
     * Actualiza los datos de la gráfica y repinta.
     */
    public void actualizarDatos(Map<String, Double> nuevosDatos, String nuevoTitulo) {
        this.datos = nuevosDatos;
        this.titulo = nuevoTitulo;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (datos == null || datos.isEmpty()) {
            g.setFont(new Font("SansSerif", Font.ITALIC, 16));
            g.setColor(Color.GRAY);
            g.drawString("Seleccione un rango de fechas para ver la gráfica",
                    getWidth() / 2 - 200, getHeight() / 2);
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int ancho = getWidth();
        int alto = getHeight();
        int margenIzq = 80;
        int margenDer = 40;
        int margenSup = 60;
        int margenInf = 100;

        int anchoGrafica = ancho - margenIzq - margenDer;
        int altoGrafica = alto - margenSup - margenInf;

        // Título
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.setColor(new Color(44, 62, 80));
        FontMetrics fmTitulo = g2.getFontMetrics();
        int anchoTitulo = fmTitulo.stringWidth(titulo);
        g2.drawString(titulo, (ancho - anchoTitulo) / 2, 35);

        // Encontrar valor máximo para escala
        double maxTemp = datos.values().stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(1.0);
        // Redondear hacia arriba para eje Y
        maxTemp = Math.ceil(maxTemp / 5.0) * 5.0 + 5.0;

        List<String> ciudades = new ArrayList<>(datos.keySet());
        ciudades.sort(String::compareTo);
        int numBarras = ciudades.size();
        int espacioEntreBarras = 20;
        int anchoBarra = Math.min(80, (anchoGrafica - (numBarras + 1) * espacioEntreBarras) / numBarras);

        // Dibujar ejes
        g2.setColor(new Color(44, 62, 80));
        g2.setStroke(new BasicStroke(2));
        // Eje Y
        g2.drawLine(margenIzq, margenSup, margenIzq, margenSup + altoGrafica);
        // Eje X
        g2.drawLine(margenIzq, margenSup + altoGrafica,
                margenIzq + anchoGrafica, margenSup + altoGrafica);

        // Líneas de guía y etiquetas eje Y
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(Color.GRAY);
        int numLineas = 5;
        for (int i = 0; i <= numLineas; i++) {
            double valor = (maxTemp / numLineas) * i;
            int y = margenSup + altoGrafica - (int) ((valor / maxTemp) * altoGrafica);

            // Línea de guía punteada
            g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                    0, new float[]{4, 4}, 0));
            g2.setColor(new Color(220, 220, 220));
            g2.drawLine(margenIzq + 1, y, margenIzq + anchoGrafica, y);

            // Etiqueta
            g2.setColor(new Color(100, 100, 100));
            String etiqueta = String.format("%.1f", valor);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(etiqueta, margenIzq - fm.stringWidth(etiqueta) - 8, y + 4);
        }

        // Etiqueta eje Y
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.setColor(new Color(44, 62, 80));
        Graphics2D g2Copy = (Graphics2D) g2.create();
        g2Copy.rotate(-Math.PI / 2);
        g2Copy.drawString("Temperatura (°C)", -(margenSup + altoGrafica / 2 + 50), 20);
        g2Copy.dispose();

        // Dibujar barras
        int xInicio = margenIzq + (anchoGrafica - (numBarras * (anchoBarra + espacioEntreBarras))) / 2;

        for (int i = 0; i < numBarras; i++) {
            String ciudad = ciudades.get(i);
            double valor = datos.get(ciudad);

            int x = xInicio + i * (anchoBarra + espacioEntreBarras);
            int alturaBarra = (int) ((valor / maxTemp) * altoGrafica);
            int y = margenSup + altoGrafica - alturaBarra;

            Color colorBarra = COLORES[i % COLORES.length];

            // Sombra
            g2.setColor(new Color(0, 0, 0, 30));
            g2.fillRoundRect(x + 3, y + 3, anchoBarra, alturaBarra, 8, 8);

            // Barra con gradiente
            GradientPaint gradiente = new GradientPaint(
                    x, y, colorBarra.brighter(),
                    x, y + alturaBarra, colorBarra.darker());
            g2.setPaint(gradiente);
            g2.fillRoundRect(x, y, anchoBarra, alturaBarra, 8, 8);

            // Borde de la barra
            g2.setColor(colorBarra.darker().darker());
            g2.setStroke(new BasicStroke(1));
            g2.drawRoundRect(x, y, anchoBarra, alturaBarra, 8, 8);

            // Valor encima de la barra
            g2.setColor(new Color(44, 62, 80));
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            String valorStr = String.format("%.1f°", valor);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(valorStr,
                    x + (anchoBarra - fm.stringWidth(valorStr)) / 2,
                    y - 8);

            // Nombre de la ciudad debajo (horizontal, centrado bajo la barra)
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            fm = g2.getFontMetrics();
            g2.setColor(new Color(44, 62, 80));
            int anchoTexto = fm.stringWidth(ciudad);
            int xTexto = x + (anchoBarra - anchoTexto) / 2;
            g2.drawString(ciudad, xTexto, margenSup + altoGrafica + 20);

        }
    }
}
