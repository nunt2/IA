import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * ESQUELETO de la interfaz de Metrorrey: solo la forma, sin datos ni lógica.
 * Compila y se ejecuta por sí solo (no necesita Metrorrey.java ni el mapa).
 *
 * Estructura:
 *   1. Atributos (los componentes que luego leeréis/rellenaréis)
 *   2. Constructor (monta la ventana y conecta los eventos)
 *   3. Métodos que construyen cada zona (barra superior, panel derecho)
 *   4. Métodos de lógica (vacíos, con TODO)
 *   5. Clases internas de dibujo (mapa redondeado, botón redondeado)
 */
public class MetrorreyEsqueleto extends JFrame {

    // ------------------------------------------------------------
    // 1. COMPONENTES
    // ------------------------------------------------------------
    private final JComboBox<String> comboLinea = new JComboBox<>();
    private final JComboBox<String> comboInicio = new JComboBox<>();
    private final JComboBox<String> comboFinal = new JComboBox<>();
    private final JTextField campoHora = new JTextField();
    private final JCheckBox checkLluvia = new JCheckBox("¿Llueve?");

    private final PanelMapa mapa = new PanelMapa();                 // recuadro grande
    private final DefaultListModel<String> modeloRuta = new DefaultListModel<>();
    private final JLabel etiquetaDuracion = new JLabel("Tiempo de trayecto (Duración):");
    private final JLabel etiquetaLlegada = new JLabel("Hora de llegada:");
    private final BotonRedondeado botonCalcular = new BotonRedondeado("Calcular");

    // ------------------------------------------------------------
    // 2. CONSTRUCTOR
    // ------------------------------------------------------------
    public MetrorreyEsqueleto() {
        super("Metrorrey - Cálculo de trayectos");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel contenido = new JPanel(new BorderLayout(16, 16));
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(new EmptyBorder(18, 18, 18, 18));
        contenido.add(crearBarraSuperior(), BorderLayout.NORTH);
        contenido.add(mapa, BorderLayout.CENTER);
        contenido.add(crearPanelDerecho(), BorderLayout.EAST);
        setContentPane(contenido);

        // TODO: rellenar los desplegables (líneas y estaciones)
        comboLinea.addItem("Línea");
        comboInicio.addItem("Estación Inicio");
        comboFinal.addItem("Estación Final");

        // Eventos
        comboLinea.addActionListener(e -> filtrarEstaciones());
        botonCalcular.addActionListener(e -> calcular());

        setMinimumSize(new Dimension(1000, 620));
        setSize(1200, 760);
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------
    // 3. CONSTRUCCIÓN DE ZONAS
    // ------------------------------------------------------------
    /** Fila de arriba: Línea | Inicio | Final | Hora | ¿Llueve? */
    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new GridBagLayout());
        barra.setOpaque(false);

        for (JComboBox<String> c : java.util.List.of(comboLinea, comboInicio, comboFinal)) {
            c.setBackground(Color.WHITE);
            c.setBorder(new LineBorder(Color.BLACK, 2));
            c.setPreferredSize(new Dimension(200, 36));
        }
        campoHora.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.BLACK, 2), new EmptyBorder(4, 8, 4, 8)));
        campoHora.setPreferredSize(new Dimension(200, 36));
        checkLluvia.setOpaque(false);

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 0, 16);
        c.weightx = 1;
        barra.add(comboLinea, c);
        barra.add(comboInicio, c);
        barra.add(comboFinal, c);
        barra.add(campoHora, c);
        c.weightx = 0;
        c.insets = new Insets(0, 0, 0, 0);
        barra.add(checkLluvia, c);
        return barra;
    }

    /** Columna derecha: Ruta (lista) + Duración/Llegada + botón Calcular */
    private JPanel crearPanelDerecho() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(330, 0));

        // Ruta
        JScrollPane scroll = new JScrollPane(new JList<>(modeloRuta));
        scroll.setBorder(null);
        JPanel zonaRuta = new JPanel(new BorderLayout(0, 6));
        zonaRuta.setOpaque(false);
        zonaRuta.add(new JLabel("Ruta:"), BorderLayout.NORTH);
        zonaRuta.add(scroll, BorderLayout.CENTER);

        // Tiempos
        JPanel tiempos = new JPanel(new GridLayout(0, 1, 0, 4));
        tiempos.setOpaque(false);
        tiempos.add(etiquetaDuracion);
        tiempos.add(etiquetaLlegada);

        // Botón
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pie.setOpaque(false);
        pie.add(botonCalcular);

        JPanel abajo = new JPanel(new BorderLayout(0, 18));
        abajo.setOpaque(false);
        abajo.add(tiempos, BorderLayout.NORTH);
        abajo.add(pie, BorderLayout.SOUTH);

        panel.add(zonaRuta, BorderLayout.CENTER);
        panel.add(abajo, BorderLayout.SOUTH);
        return panel;
    }

    // ------------------------------------------------------------
    // 4. LÓGICA (a rellenar)
    // ------------------------------------------------------------
    /** El desplegable "Línea" filtra las estaciones de inicio y final. */
    private void filtrarEstaciones() {
        // TODO: según comboLinea.getSelectedIndex(), cambiar el modelo de comboInicio y comboFinal
    }

    /** Se ejecuta al pulsar "Calcular". */
    private void calcular() {
        // TODO 1: leer los datos
        //   comboInicio.getSelectedItem(), comboFinal.getSelectedItem(),
        //   campoHora.getText(), checkLluvia.isSelected()
        // TODO 2: validar (campos vacíos, formato de hora, origen != destino)
        // TODO 3: llamar a vuestra clase Metrorrey (A*) -> camino y tiempo total
        // TODO 4: mostrarResultado(...)
    }

    private void mostrarResultado() {
        // TODO: rellenar modeloRuta con las estaciones del camino
        // TODO: poner etiquetaDuracion y etiquetaLlegada
        // TODO: mapa.mostrar(puntosDeLaRuta)
    }

    private void avisar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Metrorrey", JOptionPane.WARNING_MESSAGE);
    }

    // ------------------------------------------------------------
    // 5. CLASES INTERNAS DE DIBUJO
    // ------------------------------------------------------------
    /** Recuadro redondeado. Aquí se dibujará el plano y la ruta encima. */
    private static class PanelMapa extends JPanel {
        PanelMapa() {
            setOpaque(false);
        }

        void mostrar(java.util.List<Point> ruta) {
            // TODO: guardar la ruta y llamar a repaint()
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape marco = new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, 90, 90);
            g2.setColor(new Color(0xEBE7DD));
            g2.fill(marco);
            // TODO: dibujar aquí la imagen del plano y la ruta
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.draw(marco);
            g2.dispose();
        }
    }

    /** Botón con esquinas redondeadas. */
    private static class BotonRedondeado extends JButton {
        BotonRedondeado(String texto) {
            super(texto);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setPreferredSize(new Dimension(150, 50));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? new Color(0xD0D0D0) : Color.WHITE);
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 26, 26);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 26, 26);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MetrorreyEsqueleto().setVisible(true));
    }
}
