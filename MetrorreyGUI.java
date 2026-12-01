import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Interfaz gráfica (Swing) para Metrorrey.java. Usa la clase Metrorrey sin modificarla. */
public class MetrorreyGUI extends JFrame {

    // Metrorrey.java solo tiene constantes con los ids; los nombres se indexan por id.
    static final String[] NOMBRES = {
        "Talleres", "San Bernabé", "Unidad Modelo", "Aztlán", "Penitenciaría", "Alfonso Reyes",
        "Mitras", "Simón Bolívar", "Hospital", "Edison", "Central", "Cuauhtémoc", "Del Golfo",
        "Félix U. Gómez", "Parque Fundidora", "Y Griega", "Eloy Cavazos", "Lerdo de Tejada",
        "Exposición", "Sendero", "Santiago Tapia", "San Nicolás", "Anáhuac", "Universidad",
        "Niños Héroes", "Regina", "Gral. Anaya", "Alameda", "Fundadores", "Padre Mier",
        "Gral. I. Zaragoza", "Santa Lucía", "Col. Obrera", "Metalúrgicos", "Col. Moderna",
        "Ruiz Cortines", "Los Ángeles", "Hospital Metropolitano", "Cuauhtémoc",
        "Gral. I. Zaragoza", "Félix U. Gómez"};

    static final Color[] COLOR_LINEA = {
        Color.GRAY, new Color(46, 155, 74), new Color(217, 154, 0), new Color(232, 100, 27)};
    static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");

    record Estacion(int id, String nombre, int linea) {
        @Override public String toString() { return nombre + "  (L" + linea + ")"; }
    }

    record Resultado(Metrorrey m, ArrayList<Integer> camino, double minutos) {}

    final Metrorrey base = new Metrorrey(0, 1, LocalTime.of(12, 0), false); // solo para leer datos
    final JComboBox<Estacion> cbIni = new JComboBox<>();
    final JComboBox<Estacion> cbFin = new JComboBox<>();
    final JSpinner spHora = new JSpinner(new SpinnerDateModel());
    final JCheckBox chkLluvia = new JCheckBox("¿Llueve?");
    final JButton btnCalcular = new JButton("Calcular");
    final JTextArea txtRuta = new JTextArea();
    final JLabel lblDuracion = new JLabel("Tiempo de trayecto (Duración): -");
    final JLabel lblLlegada = new JLabel("Hora de llegada: -");
    final MapaPanel mapa = new MapaPanel();

    public MetrorreyGUI() {
        super("Metrorrey · Planificador de rutas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Desplegables agrupados por línea
        for (int linea = 1; linea <= 3; linea++) {
            for (int id = 0; id < NOMBRES.length; id++) {
                if ((int) base.datos.get(id)[0] == linea) {
                    cbIni.addItem(new Estacion(id, NOMBRES[id], linea));
                    cbFin.addItem(new Estacion(id, NOMBRES[id], linea));
                }
            }
        }
        cbFin.setSelectedIndex(cbFin.getItemCount() - 1);

        // Hora de salida (HH:mm), por defecto 12:00
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 12);
        c.set(Calendar.MINUTE, 0);
        spHora.setValue(c.getTime());
        spHora.setEditor(new JSpinner.DateEditor(spHora, "HH:mm"));

        // Barra superior
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        top.add(campo("Estación inicio", cbIni));
        top.add(campo("Estación final", cbFin));
        top.add(campo("Hora de salida", spHora));
        top.add(chkLluvia);

        // Panel de resultados (derecha)
        txtRuta.setEditable(false);
        txtRuta.setLineWrap(true);
        txtRuta.setWrapStyleWord(true);
        txtRuta.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        txtRuta.setText("Elige las estaciones y pulsa «Calcular».");
        lblDuracion.setFont(lblDuracion.getFont().deriveFont(Font.BOLD, 15f));
        lblLlegada.setFont(lblLlegada.getFont().deriveFont(Font.BOLD, 15f));

        JPanel resultados = new JPanel(new BorderLayout(0, 8));
        resultados.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        resultados.add(new JLabel("Ruta:"), BorderLayout.NORTH);
        resultados.add(new JScrollPane(txtRuta), BorderLayout.CENTER);
        JPanel tiempos = new JPanel(new GridLayout(2, 1, 0, 4));
        tiempos.add(lblDuracion);
        tiempos.add(lblLlegada);
        resultados.add(tiempos, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new GridLayout(1, 2, 0, 0));
        centro.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        centro.add(mapa);
        centro.add(resultados);

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        abajo.add(btnCalcular);

        add(top, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);

        btnCalcular.addActionListener(e -> calcular());
        setSize(1000, 600);
        setLocationRelativeTo(null);
    }

    static JPanel campo(String titulo, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        JLabel l = new JLabel(titulo);
        l.setFont(l.getFont().deriveFont(11f));
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    LocalTime leerHora() {
        Date d = (Date) spHora.getValue();
        return LocalTime.ofInstant(d.toInstant(), ZoneId.systemDefault()).withSecond(0).withNano(0);
    }

    void calcular() {
        Estacion a = (Estacion) cbIni.getSelectedItem();
        Estacion b = (Estacion) cbFin.getSelectedItem();
        if (a.id() == b.id()) {
            JOptionPane.showMessageDialog(this, "La estación de inicio y la final son la misma.");
            return;
        }
        LocalTime hora = leerHora();
        boolean lluvia = chkLluvia.isSelected();
        btnCalcular.setEnabled(false);

        // A_estrella() hace sleep() en cada iteración: se ejecuta fuera del hilo de la interfaz
        new SwingWorker<Resultado, Void>() {
            @Override protected Resultado doInBackground() throws Exception {
                Metrorrey m = new Metrorrey(a.id(), b.id(), hora, lluvia);
                ArrayList<Integer> camino = m.A_estrella();      // algoritmo de Metrorrey.java
                double coste = 0;
                for (int i = 1; i < camino.size(); i++) {
                    coste += m.peso(camino.get(i - 1), camino.get(i)); // peso() de Metrorrey.java
                }
                return new Resultado(m, camino, coste / 100);
            }

            @Override protected void done() {
                try {
                    mostrar(get(), hora);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(MetrorreyGUI.this, "Error: " + ex.getMessage());
                } finally {
                    btnCalcular.setEnabled(true);
                }
            }
        }.execute();
    }

    void mostrar(Resultado r, LocalTime hora) {
        Metrorrey m = r.m();
        StringBuilder sb = new StringBuilder();
        int n = 1, previa = -1;
        for (int i = 0; i < r.camino().size(); i++) {
            int id = r.camino().get(i);
            int linea = (int) m.datos.get(id)[0];
            if (i > 0 && linea != previa) {
                double w = m.hora(linea, hora);
                String espera = (w == Math.floor(w)) ? String.valueOf((int) w) : String.valueOf(w);
                sb.append("      » Transbordo a Línea ").append(linea)
                  .append(" (espera ~").append(espera).append(" min)\n");
            } else {
                sb.append(n++).append(". ").append(NOMBRES[id]).append("  (L").append(linea).append(")\n");
            }
            previa = linea;
        }
        if (hora.isAfter(LocalTime.MIDNIGHT) && hora.isBefore(LocalTime.of(5, 0))) {
            sb.append("\n⚠ A esa hora el metro está cerrado (05:00-00:00); el tiempo es orientativo.");
        }
        long min = Math.round(r.minutos());
        txtRuta.setText(sb.toString());
        txtRuta.setCaretPosition(0);
        lblDuracion.setText("Tiempo de trayecto (Duración): " + min + " min");
        lblLlegada.setText("Hora de llegada: " + hora.plusMinutes(min).format(HHMM)
                + "   (salida " + hora.format(HHMM) + ")");
        mapa.setRuta(r.camino());
    }

    /** Dibuja la red con las coordenadas de Metrorrey.datos y resalta la ruta. */
    class MapaPanel extends JPanel {
        List<Integer> ruta = List.of();

        MapaPanel() {
            setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2, true));
            setBackground(Color.WHITE);
        }

        void setRuta(List<Integer> r) { ruta = r; repaint(); }

        @Override protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int N = NOMBRES.length;

            double minLo = 1e9, maxLo = -1e9, minLa = 1e9, maxLa = -1e9;
            for (int i = 0; i < N; i++) {
                double la = base.datos.get(i)[2], lo = base.datos.get(i)[3];
                minLo = Math.min(minLo, lo); maxLo = Math.max(maxLo, lo);
                minLa = Math.min(minLa, la); maxLa = Math.max(maxLa, la);
            }
            double k = Math.cos(Math.toRadians(25.72));
            double w = getWidth() - 100, h = getHeight() - 60;
            double s = Math.min(w / ((maxLo - minLo) * k), h / (maxLa - minLa));
            Point2D.Double[] p = new Point2D.Double[N];
            for (int i = 0; i < N; i++) {
                p[i] = new Point2D.Double(
                    30 + (base.datos.get(i)[3] - minLo) * k * s,
                    30 + (maxLa - base.datos.get(i)[2]) * s);
            }

            Set<String> enRuta = new HashSet<>();
            for (int i = 1; i < ruta.size(); i++) {
                int a = ruta.get(i - 1), b = ruta.get(i);
                enRuta.add(Math.min(a, b) + "-" + Math.max(a, b));
            }

            for (int a = 0; a < N; a++) {
                for (int b = a + 1; b < N; b++) {
                    if (Metrorrey.tabla_tiempos[a][b] <= 0) continue;
                    int la = (int) base.datos.get(a)[0], lb = (int) base.datos.get(b)[0];
                    Color col = (la == lb) ? COLOR_LINEA[la] : Color.GRAY;
                    boolean on = enRuta.contains(a + "-" + b);
                    if (on) {
                        g.setColor(new Color(0, 0, 0, 70));
                        g.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        g.drawLine((int) p[a].x, (int) p[a].y, (int) p[b].x, (int) p[b].y);
                    }
                    if (!ruta.isEmpty() && !on) col = new Color(col.getRed(), col.getGreen(), col.getBlue(), 90);
                    g.setColor(col);
                    g.setStroke(new BasicStroke(on ? 5 : 3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawLine((int) p[a].x, (int) p[a].y, (int) p[b].x, (int) p[b].y);
                }
            }

            Set<Integer> enRutaNodos = new HashSet<>(ruta);
            g.setStroke(new BasicStroke(2.5f));
            for (int i = 0; i < N; i++) {
                int r = enRutaNodos.contains(i) ? 6 : 4;
                g.setColor(Color.WHITE);
                g.fillOval((int) p[i].x - r, (int) p[i].y - r, 2 * r, 2 * r);
                g.setColor(COLOR_LINEA[(int) base.datos.get(i)[0]]);
                g.drawOval((int) p[i].x - r, (int) p[i].y - r, 2 * r, 2 * r);
            }

            g.setFont(g.getFont().deriveFont(11f));
            g.setColor(Color.BLACK);
            for (int n = 0; n < ruta.size(); n++) {
                int i = ruta.get(n);
                if (n > 0 && NOMBRES[i].equals(NOMBRES[ruta.get(n - 1)])) continue;
                boolean derecha = p[i].x < getWidth() * 0.6;
                int ancho = g.getFontMetrics().stringWidth(NOMBRES[i]);
                g.drawString(NOMBRES[i], (int) (derecha ? p[i].x + 10 : p[i].x - 10 - ancho), (int) p[i].y + 4);
            }
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new MetrorreyGUI().setVisible(true));
    }
}