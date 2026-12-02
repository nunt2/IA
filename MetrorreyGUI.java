
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.metal.MetalLookAndFeel;

/**
 * Interfaz gráfica para Metrorrey. El cálculo de la ruta lo hace
 * Metrorrey.A_estrella().
 */
public class MetrorreyGUI extends JFrame {

    /**
     * Estación que se puede elegir. x, y = posición en el plano (referido a un
     * ancho de 2400 px).
     */
    private record Estacion(String nombre, int id, int x, int y, int... lineas) {

        boolean esDeLinea(int linea) {
            for (int l : lineas) {
                if (l == linea) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

    /**
     * Fila de la lista de la ruta. color == null indica un transbordo.
     */
    private record Paso(String texto, Color color) {

    }

    private record Resultado(List<Integer> camino, double minutos) {

    }

    private static final Color[] COLOR_LINEA = {
        Color.GRAY, new Color(0xF9B233), new Color(0x66B65C), new Color(0xE8521B)};

    private static final Estacion[] ESTACIONES = {
        // Línea 1
        new Estacion("Talleres", Metrorrey.TALLERES, 714, 468, 1),
        new Estacion("San Bernabé", Metrorrey.SAN_BERNABE, 785, 527, 1),
        new Estacion("Unidad Modelo", Metrorrey.UNIDAD_MODELO, 854, 577, 1),
        new Estacion("Aztlán", Metrorrey.AZTLAN, 917, 628, 1),
        new Estacion("Penitenciaría", Metrorrey.PENITENCIARIA, 1040, 708, 1),
        new Estacion("Alfonso Reyes", Metrorrey.ALFONSO_REYES, 1040, 781, 1),
        new Estacion("Mitras", Metrorrey.MITRAS, 1040, 856, 1),
        new Estacion("Simón Bolívar", Metrorrey.SIMON_BOLIVAR, 1040, 946, 1),
        new Estacion("Hospital", Metrorrey.HOSPITAL, 1040, 1037, 1),
        new Estacion("Edison", Metrorrey.EDISON, 1120, 1041, 1),
        new Estacion("Central", Metrorrey.CENTRAL, 1209, 1045, 1),
        new Estacion("Cuauhtémoc", Metrorrey.CUAUHTEMOC, 1297, 1056, 1, 2),
        new Estacion("Del Golfo", Metrorrey.DEL_GOLFO, 1409, 1084, 1),
        new Estacion("Félix U. Gómez", Metrorrey.FELIX_U_GOMEZ, 1523, 1108, 1, 3),
        new Estacion("Parque Fundidora", Metrorrey.PARQUE_FUNDIDORA, 1632, 1156, 1),
        new Estacion("Y Griega", Metrorrey.Y_GRIEGA, 1739, 1192, 1),
        new Estacion("Eloy Cavazos", Metrorrey.ELOY_CAVAZOS, 1853, 1202, 1),
        new Estacion("Lerdo de Tejada", Metrorrey.LERDO_DE_TEJEDA, 1950, 1214, 1),
        new Estacion("Exposición", Metrorrey.EXPOSICION, 2043, 1214, 1),
        // Línea 2
        new Estacion("Sendero", Metrorrey.SENDERO, 1517, 298, 2),
        new Estacion("Santiago Tapia", Metrorrey.SANTIAGO_TAPIA, 1508, 375, 2),
        new Estacion("San Nicolás", Metrorrey.SAN_NICOLAS, 1477, 462, 2),
        new Estacion("Anáhuac", Metrorrey.ANAHUAC, 1437, 582, 2),
        new Estacion("Universidad", Metrorrey.UNIVERSIDAD, 1400, 667, 2),
        new Estacion("Niños Héroes", Metrorrey.NINOS_HEROES, 1368, 768, 2),
        new Estacion("Regina", Metrorrey.REGINA, 1338, 860, 2),
        new Estacion("General Anaya", Metrorrey.GRAL_ANAYA, 1314, 953, 2),
        new Estacion("Alameda", Metrorrey.ALAMEDA, 1292, 1151, 2),
        new Estacion("Fundadores", Metrorrey.FUNDADORES, 1277, 1236, 2),
        new Estacion("Padre Mier", Metrorrey.PADRE_MIER, 1308, 1303, 2),
        new Estacion("General I. Zaragoza", Metrorrey.GRAL_I_ZARAGOZA, 1380, 1304, 2, 3),
        // Línea 3
        new Estacion("Santa Lucía", Metrorrey.SANTA_LUCIA, 1459, 1263, 3),
        new Estacion("Col. Obrera", Metrorrey.COL_OBRERA, 1488, 1194, 3),
        new Estacion("Metalúrgicos", Metrorrey.METALURGICOS, 1538, 1016, 3),
        new Estacion("Col. Moderna", Metrorrey.COL_MODERNA, 1564, 938, 3),
        new Estacion("Ruiz Cortines", Metrorrey.RUIZ_CORTINES, 1645, 874, 3),
        new Estacion("Los Ángeles", Metrorrey.LOS_ANGELES, 1714, 822, 3),
        new Estacion("Hospital Metropolitano", Metrorrey.HOSPITAL_METROPOLITANO, 1778, 772, 3)
    };

    private final JComboBox<String> comboLinea
            = new JComboBox<>(new String[]{"Todas las líneas", "Línea 1", "Línea 2", "Línea 3"});
    private final JComboBox<Estacion> comboInicio = new JComboBox<>();
    private final JComboBox<Estacion> comboFinal = new JComboBox<>();
    private final CampoConPista campoHora = new CampoConPista("Hora de salida (HH:mm)");
    private final JCheckBox checkLluvia = new JCheckBox("¿Llueve?");
    private final PanelMapa mapa = new PanelMapa();
    private final DefaultListModel<Paso> modeloRuta = new DefaultListModel<>();
    private final JLabel etiquetaDuracion = new JLabel();
    private final JLabel etiquetaLlegada = new JLabel();
    private final BotonRedondeado botonCalcular = new BotonRedondeado("Calcular");

    /**
     * Cambia cada vez que se modifica un dato, para descartar cálculos
     * antiguos.
     */
    private int version = 0;

    public MetrorreyGUI() {
        super("Metrorrey - Cálculo de trayectos");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel contenido = new JPanel(new BorderLayout(16, 16));
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(new EmptyBorder(18, 18, 18, 18));
        contenido.add(crearBarraSuperior(), BorderLayout.NORTH);
        contenido.add(mapa, BorderLayout.CENTER);
        contenido.add(crearPanelDerecho(), BorderLayout.EAST);
        setContentPane(contenido);
        getRootPane().setDefaultButton(botonCalcular);

        filtrarEstaciones();
        comboLinea.setSelectedIndex(-1);
        comboInicio.setSelectedIndex(-1);
        comboFinal.setSelectedIndex(-1);

        comboLinea.addActionListener(e -> {
            filtrarEstaciones();
            limpiarResultado();
        });
        comboInicio.addActionListener(e -> limpiarResultado());
        comboFinal.addActionListener(e -> limpiarResultado());
        checkLluvia.addActionListener(e -> limpiarResultado());
        campoHora.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                limpiarResultado();
            }

            public void removeUpdate(DocumentEvent e) {
                limpiarResultado();
            }

            public void changedUpdate(DocumentEvent e) {
                limpiarResultado();
            }
        });
        botonCalcular.addActionListener(e -> calcular());

        limpiarResultado();
        setMinimumSize(new Dimension(1000, 620));
        setSize(1200, 760);
        setLocationRelativeTo(null);
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new GridBagLayout());
        barra.setOpaque(false);

        prepararCombo(comboLinea, "Línea");
        prepararCombo(comboInicio, "Estación Inicio");
        prepararCombo(comboFinal, "Estación Final");
        campoHora.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(Color.BLACK, 2), new EmptyBorder(4, 8, 4, 8)));
        campoHora.setPreferredSize(new Dimension(200, 36));
        checkLluvia.setOpaque(false);
        checkLluvia.setHorizontalTextPosition(SwingConstants.LEFT);

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 0, 16);
        c.weightx = 1;
        for (JComponent campo : new JComponent[]{comboLinea, comboInicio, comboFinal, campoHora}) {
            barra.add(campo, c);
        }
        c.weightx = 0;
        c.insets = new Insets(0, 0, 0, 0);
        barra.add(checkLluvia, c);
        return barra;
    }

    private void prepararCombo(JComboBox<?> combo, String pista) {
        combo.setBackground(Color.WHITE);
        combo.setBorder(new LineBorder(Color.BLACK, 2));
        combo.setPreferredSize(new Dimension(200, 36));
        combo.setMaximumRowCount(15);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                    boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor == null ? pista : valor,
                        indice, seleccionado, foco);
                if (valor == null) {
                    setForeground(Color.GRAY);
                }
                return this;
            }
        });
    }

    private JPanel crearPanelDerecho() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(330, 0));

        JList<Paso> lista = new JList<>(modeloRuta);
        lista.setSelectionModel(new DefaultListSelectionModel() {
            @Override
            public void setSelectionInterval(int a, int b) {
                /* la lista es solo de lectura */ }
        });
        lista.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object valor, int indice,
                    boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(l, valor, indice, false, false);
                Paso paso = (Paso) valor;
                setText(paso.texto());
                setIcon(new Punto(paso.color()));
                setIconTextGap(8);
                setBorder(new EmptyBorder(2, 2, 2, 2));
                setFont(getFont().deriveFont(paso.color() == null ? Font.ITALIC : Font.PLAIN));
                if (paso.color() == null) {
                    setForeground(Color.DARK_GRAY);
                }
                return this;
            }
        });
        JScrollPane scroll = new JScrollPane(lista);
        scroll.setBorder(null);

        JPanel zonaRuta = new JPanel(new BorderLayout(0, 6));
        zonaRuta.setOpaque(false);
        zonaRuta.add(new JLabel("Ruta:"), BorderLayout.NORTH);
        zonaRuta.add(scroll, BorderLayout.CENTER);

        JPanel tiempos = new JPanel(new GridLayout(0, 1, 0, 4));
        tiempos.setOpaque(false);
        tiempos.add(etiquetaDuracion);
        tiempos.add(etiquetaLlegada);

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

    /**
     * El desplegable "Línea" filtra las listas de inicio y final, sin borrar lo
     * ya elegido.
     */
    private void filtrarEstaciones() {
        int linea = comboLinea.getSelectedIndex();
        filtrar(comboInicio, linea);
        filtrar(comboFinal, linea);
    }

    private void filtrar(JComboBox<Estacion> combo, int linea) {
        Estacion elegida = (Estacion) combo.getSelectedItem();
        DefaultComboBoxModel<Estacion> modelo = new DefaultComboBoxModel<>();
        for (Estacion e : ESTACIONES) {
            if (linea <= 0 || e.esDeLinea(linea) || e == elegida) {
                modelo.addElement(e);
            }
        }
        modelo.setSelectedItem(elegida);
        combo.setModel(modelo);
    }

    private void limpiarResultado() {
        version++;
        modeloRuta.clear();
        etiquetaDuracion.setText("Tiempo de trayecto (Duración):");
        etiquetaLlegada.setText("Hora de llegada:");
        mapa.mostrar(List.of());
        botonCalcular.setEnabled(true);
    }

    private void calcular() {
        Estacion inicio = (Estacion) comboInicio.getSelectedItem();
        Estacion fin = (Estacion) comboFinal.getSelectedItem();
        if (inicio == null || fin == null) {
            avisar("Elige la estación de inicio y la estación final.");
            return;
        }
        if (inicio.id() == fin.id()) {
            avisar("El origen y el destino son los mismos.");
            return;
        }
        LocalTime hora;
        try {
            hora = LocalTime.parse(campoHora.getText().trim(), DateTimeFormatter.ofPattern("H:mm"));
        } catch (DateTimeParseException ex) {
            avisar("Escribe la hora de salida con el formato HH:mm (por ejemplo, 08:30).");
            campoHora.requestFocusInWindow();
            return;
        }
        if (hora.isAfter(LocalTime.MIDNIGHT) && hora.isBefore(LocalTime.of(5, 0))) {
            avisar("El metro está cerrado a esa hora (servicio de 05:00 a 00:00).");
            return;
        }

        boolean lluvia = checkLluvia.isSelected();
        int versionPedida = version;
        botonCalcular.setEnabled(false);

        // En segundo plano para que la ventana no se bloquee mientras se ejecuta A*
        new SwingWorker<Resultado, Void>() {
            @Override
            protected Resultado doInBackground() throws Exception {
                Metrorrey metro = new Metrorrey(inicio.id(), fin.id(), hora, lluvia);
                List<Integer> camino = metro.A_estrella();
                return new Resultado(camino, metro.tiempoTotal);
            }

            @Override
            protected void done() {
                if (versionPedida != version) {
                    return; // los datos han cambiado

                                }botonCalcular.setEnabled(true);
                try {
                    Resultado r = get();
                    if (r.camino() == null) {
                        avisar("El origen y el destino son los mismos.");
                    } else {
                        mostrarResultado(r, hora);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    avisar("No se ha podido calcular la ruta: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void mostrarResultado(Resultado r, LocalTime salida) {
        modeloRuta.clear();
        Estacion anterior = null;
        int lineaAnterior = 0;
        List<Point> puntos = new ArrayList<>();
        for (int id : r.camino()) {
            Estacion e = buscar(id);
            int linea = lineaDe(id);
            if (lineaAnterior != 0 && linea != lineaAnterior) {
                modeloRuta.addElement(new Paso(
                        "Transbordo: Línea " + lineaAnterior + " → Línea " + linea, null));
            }
            modeloRuta.addElement(paso(e, linea));
            if (e != anterior) {
                puntos.add(new Point(e.x(), e.y()));
            }
            anterior = e;
            lineaAnterior = linea;
        }

        long segundos = Math.round(r.minutos() * 60);
        String duracion = (segundos / 60) + " min" + (segundos % 60 == 0 ? "" : " " + (segundos % 60) + " s");
        etiquetaDuracion.setText("Tiempo de trayecto (Duración): " + duracion);
        etiquetaLlegada.setText("Hora de llegada: "
                + salida.plusSeconds(segundos).format(DateTimeFormatter.ofPattern("HH:mm")));
        mapa.mostrar(puntos);
    }

    private static Paso paso(Estacion e, int linea) {
        return new Paso(e.nombre() + "  (L" + linea + ")", COLOR_LINEA[linea]);
    }

    /**
     * Traduce los andenes internos (11/38, 13/40, 30/39) a la estación que ve
     * el usuario.
     */
    private static Estacion buscar(int id) {
        int visible = switch (id) {
            case Metrorrey.CUAUHTEMOC_1, Metrorrey.CUAUHTEMOC_2 ->
                Metrorrey.CUAUHTEMOC;
            case Metrorrey.FELIX_U_GOMEZ_1, Metrorrey.FELIX_U_GOMEZ_3 ->
                Metrorrey.FELIX_U_GOMEZ;
            case Metrorrey.GRAL_I_ZARAGOZA_2, Metrorrey.GRAL_I_ZARAGOZA_3 ->
                Metrorrey.GRAL_I_ZARAGOZA;
            default ->
                id;
        };
        for (Estacion e : ESTACIONES) {
            if (e.id() == visible) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estación desconocida: " + id);
    }

    private static int lineaDe(int id) {
        return switch (id) {
            case Metrorrey.CUAUHTEMOC_1, Metrorrey.FELIX_U_GOMEZ_1 ->
                1;
            case Metrorrey.CUAUHTEMOC_2, Metrorrey.GRAL_I_ZARAGOZA_2 ->
                2;
            case Metrorrey.FELIX_U_GOMEZ_3, Metrorrey.GRAL_I_ZARAGOZA_3 ->
                3;
            default ->
                buscar(id).lineas()[0];
        };
    }

    private void avisar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Metrorrey", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Recuadro redondeado con el plano y la ruta dibujada encima.
     */
    private static class PanelMapa extends JPanel {

        // Zona del plano que se muestra (referida a un ancho de 2400 px)
        private static final Rectangle ZONA = new Rectangle(645, 250, 1465, 1220);
        private static final Color FONDO = new Color(0xEBE7DD);
        private BufferedImage plano;
        private List<Point> ruta = List.of();

        PanelMapa() {
            setOpaque(false);
            File archivo = new File("MapaMetroMonterrey.png");
            try {
                BufferedImage original = ImageIO.read(archivo);
                if (original != null) {
                    double k = original.getWidth() / 2400.0;
                    plano = original.getSubimage((int) (ZONA.x * k), (int) (ZONA.y * k),
                            (int) (ZONA.width * k), (int) (ZONA.height * k));
                    // Tapa los trozos del logotipo y de la flecha del norte que entran en el recorte
                    Graphics2D g = plano.createGraphics();
                    g.scale(k, k);
                    g.translate(-ZONA.x, -ZONA.y);
                    g.setColor(FONDO);
                    g.fillRect(1960, 250, 150, 200);
                    g.fillRect(645, 1240, 55, 180);
                    g.dispose();
                }
            } catch (IOException ex) {
                System.err.println("No se encuentra el plano: " + archivo.getAbsolutePath());
            }
        }

        void mostrar(List<Point> nuevaRuta) {
            ruta = nuevaRuta;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            Shape marco = new RoundRectangle2D.Double(1, 1, getWidth() - 3, getHeight() - 3, 90, 90);
            g2.setColor(FONDO);
            g2.fill(marco);

            double escala = Math.min((getWidth() - 20.0) / ZONA.width, (getHeight() - 20.0) / ZONA.height);
            double dx = (getWidth() - ZONA.width * escala) / 2;
            double dy = (getHeight() - ZONA.height * escala) / 2;

            Graphics2D m = (Graphics2D) g2.create();
            m.clip(marco);
            m.translate(dx, dy);
            m.scale(escala, escala);
            if (plano != null) {
                m.drawImage(plano, 0, 0, ZONA.width, ZONA.height, null);
            } else {
                m.setColor(Color.DARK_GRAY);
                m.setFont(m.getFont().deriveFont(36f));
                m.drawString("Falta el archivo MapaMetroMonterrey.png", 350, 80);
            }
            m.translate(-ZONA.x, -ZONA.y);
            dibujarRuta(m);
            m.dispose();

            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.draw(marco);
            g2.dispose();
        }

        private void dibujarRuta(Graphics2D g) {
            if (ruta.isEmpty()) {
                return;
            }
            Path2D trazo = new Path2D.Double();
            trazo.moveTo(ruta.get(0).x, ruta.get(0).y);
            for (Point p : ruta) {
                trazo.lineTo(p.x, p.y);
            }

            g.setStroke(new BasicStroke(26, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Color.WHITE);
            g.draw(trazo);
            g.setStroke(new BasicStroke(16, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(0x1F4FD8));
            g.draw(trazo);

            for (int i = 0; i < ruta.size(); i++) {
                Point p = ruta.get(i);
                boolean extremo = i == 0 || i == ruta.size() - 1;
                int radio = extremo ? 27 : 13;
                g.setColor(i == 0 ? new Color(0x0A8F3C)
                        : i == ruta.size() - 1 ? new Color(0xD0021B) : new Color(0x1F4FD8));
                g.fillOval(p.x - radio, p.y - radio, 2 * radio, 2 * radio);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(6));
                g.drawOval(p.x - radio, p.y - radio, 2 * radio, 2 * radio);
                if (extremo) {
                    String letra = i == 0 ? "A" : "B";
                    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 32));
                    FontMetrics fm = g.getFontMetrics();
                    g.drawString(letra, p.x - fm.stringWidth(letra) / 2, p.y + 12);
                }
            }
        }
    }

    /**
     * Campo de texto que muestra una pista mientras está vacío.
     */
    private static class CampoConPista extends JTextField {

        private final String pista;

        CampoConPista(String pista) {
            this.pista = pista;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Color.GRAY);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(pista, getInsets().left,
                        (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }

    private static class BotonRedondeado extends JButton {

        BotonRedondeado(String texto) {
            super(texto);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setPreferredSize(new Dimension(150, 50));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? new Color(0xD0D0D0)
                    : getModel().isRollover() ? new Color(0xEEEEEE) : Color.WHITE);
            g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 26, 26);
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 26, 26);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Círculo del color de la línea; sin color dibuja un hueco (transbordo).
     */
    private record Punto(Color color) implements Icon {

        public void paintIcon(Component c, Graphics g, int x, int y) {
            if (color == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, 12, 12);
            g2.dispose();
        }

        public int getIconWidth() {
            return 12;
        }

        public int getIconHeight() {
            return 12;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.put("swing.boldMetal", false);
                UIManager.setLookAndFeel(new MetalLookAndFeel());
            } catch (UnsupportedLookAndFeelException ignored) {
                // se usa el aspecto por defecto
            }
            MetrorreyGUI ventana = new MetrorreyGUI();
            ventana.setVisible(true);
            ventana.botonCalcular.requestFocusInWindow();
        });
    }
}
