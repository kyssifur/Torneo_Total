package app;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GraphicsEnvironment;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.function.Supplier;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import controller.BasquetController;
import model.basquet.TorneoBasquet;
import view.basquet.Interfaz;
import view.futbol.PanelFutbol;
import view.tenisdemesa.PantallaInicio;
import view.voley.VentanaVoley;

/**
 * Punto de entrada de la aplicación: menú principal con una tarjeta por deporte.
 * Cada deporte se abre en su propia ventana; al cerrarla se vuelve a este menú.
 */
public class Main extends JFrame {
    private static final long serialVersionUID = 1L;

    // ---- Cambia estos textos por los de tu equipo
    private static final String NOMBRE_APP = "TORNEO TOTAL";
    private static final String NOMBRE_EQUIPO = "LosSinTokens";

    // ---- Paleta institucional UNSA
    private static final Color GRANATE = new Color(0x5E151D);          // cabecera, pie y títulos
    private static final Color GRANATE_HOVER = new Color(0x7D2A33);    // hover y bordes activos
    private static final Color AZUL_UNSA = new Color(0x141E42);        // acento secundario
    private static final Color FONDO = new Color(0xFAF7F5);            // fondo de la ventana
    private static final Color FONDO_HOVER = new Color(0xF4EBE8);      // tarjeta con el mouse encima
    private static final Color BORDE = new Color(0xC8C8C8);            // plomo #999999 aclarado (solo líneas)
    private static final Color TEXTO_SUAVE = new Color(0x5C514E);      // descripciones (oscuro, buen contraste)
    private static final Color TEXTO_CLARO = new Color(0xEBDCD9);      // texto secundario sobre granate

    // ---- Color de cada deporte (solo una franja pequeña)
    private static final Color C_BASQUET = new Color(0xF58220);
    private static final Color C_FUTBOL = new Color(0x2E9E6B);
    private static final Color C_VOLEY = new Color(0x8A1538);
    private static final Color C_TENIS = new Color(0x3A6EA5);

    public Main() {
        super(NOMBRE_APP + " - Menú principal");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout());

        add(crearCabecera(), BorderLayout.NORTH);
        add(crearTarjetas(), BorderLayout.CENTER);
        add(crearPie(), BorderLayout.SOUTH);
        registrarAtajos();

        setSize(820, 600);
        setMinimumSize(new Dimension(700, 520));
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------ estructura
    private JPanel crearCabecera() {
        JPanel cab = new JPanel();
        cab.setBackground(GRANATE);
        cab.setLayout(new BoxLayout(cab, BoxLayout.Y_AXIS));
        cab.setBorder(BorderFactory.createEmptyBorder(26, 30, 22, 30));

        JLabel titulo = new JLabel(NOMBRE_APP);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 34));
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(0.5f);

        JLabel sub = new JLabel("Gestión de torneos deportivos  |  Selecciona un deporte");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 14));
        sub.setForeground(TEXTO_CLARO);
        sub.setAlignmentX(0.5f);

        cab.add(titulo);
        cab.add(Box_vertical(6));
        cab.add(sub);

        JPanel conFranja = new JPanel(new BorderLayout());
        conFranja.add(cab, BorderLayout.CENTER);
        conFranja.add(franja(), BorderLayout.SOUTH);
        return conFranja;
    }

    /** Línea fina de acento azul UNSA que separa cabecera/pie del contenido. */
    private static JComponent franja() {
        JPanel f = new JPanel();
        f.setBackground(AZUL_UNSA);
        f.setPreferredSize(new Dimension(1, 4));
        return f;
    }

    private static JComponent Box_vertical(int alto) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setPreferredSize(new Dimension(1, alto));
        p.setMaximumSize(new Dimension(1, alto));
        return p;
    }

    private JPanel crearTarjetas() {
        JPanel rejilla = new JPanel(new GridLayout(2, 2, 22, 22));
        rejilla.setBackground(FONDO);
        rejilla.setBorder(BorderFactory.createEmptyBorder(28, 40, 20, 40));

        rejilla.add(new Tarjeta("Básquet", "Equipos, llaves y marcador en vivo",
                "\uD83C\uDFC0", "B", C_BASQUET, () -> abrir(this::crearBasquet)));
        rejilla.add(new Tarjeta("Fútbol", "Liga, resultados, tabla y goleadores",
                "\u26BD", "F", C_FUTBOL, () -> abrir(this::crearFutbol)));
        rejilla.add(new Tarjeta("Vóley", "Llaves, simulación y sets",
                "\uD83C\uDFD0", "V", C_VOLEY, () -> abrir(this::crearVoley)));
        rejilla.add(new Tarjeta("Tenis de mesa", "Grupos, sorteo de llaves y ranking",
                "\uD83C\uDFD3", "T", C_TENIS, () -> abrir(this::crearTenis)));
        return rejilla;
    }

    private JPanel crearPie() {
        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(GRANATE);
        pie.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));

        JLabel izq = new JLabel("Equipo: " + NOMBRE_EQUIPO + "   |   UNSA - EPIS 2026");
        izq.setForeground(Color.WHITE);
        izq.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JLabel der = new JLabel("Atajos: teclas 1 a 4   |   Esc para salir");
        der.setForeground(TEXTO_CLARO);
        der.setFont(new Font("SansSerif", Font.PLAIN, 12));
        der.setHorizontalAlignment(SwingConstants.RIGHT);
        pie.add(izq, BorderLayout.WEST);
        pie.add(der, BorderLayout.EAST);

        JPanel conFranja = new JPanel(new BorderLayout());
        conFranja.add(franja(), BorderLayout.NORTH);
        conFranja.add(pie, BorderLayout.CENTER);
        return conFranja;
    }

    private void registrarAtajos() {
        atajo(KeyEvent.VK_1, () -> abrir(this::crearBasquet));
        atajo(KeyEvent.VK_2, () -> abrir(this::crearFutbol));
        atajo(KeyEvent.VK_3, () -> abrir(this::crearVoley));
        atajo(KeyEvent.VK_4, () -> abrir(this::crearTenis));
        atajo(KeyEvent.VK_ESCAPE, () -> {
            int op = JOptionPane.showConfirmDialog(this, "¿Salir de la aplicación?",
                    "Salir", JOptionPane.YES_NO_OPTION);
            if (op == JOptionPane.YES_OPTION) System.exit(0);
        });
    }

    private void atajo(int tecla, Runnable accion) {
        String nombre = "atajo" + tecla;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(tecla, 0), nombre);
        getRootPane().getActionMap().put(nombre, new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent e) { accion.run(); }
        });
    }

    // ------------------------------------------------------------------ abrir módulos
    /** Oculta el menú, muestra el módulo y vuelve al menú cuando el módulo se cierra. */
    private void abrir(Supplier<Window> fabrica) {
        Window modulo;
        try {
            modulo = fabrica.get();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo abrir el módulo:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        modulo.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) { setVisible(true); }
        });
        setVisible(false);
        modulo.setVisible(true);
    }

    private Window crearBasquet() {
        BasquetController basquetController = new BasquetController("Torneo de Básquet UNSA");
        Interfaz v = new Interfaz(basquetController);
        v.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        return v;
    }

    private Window crearFutbol() {
        JFrame v = new JFrame("Torneo de Fútbol");
        v.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        v.setContentPane(new PanelFutbol());
        v.pack();
        v.setLocationRelativeTo(null);
        return v;
    }

    private Window crearVoley() {
        VentanaVoley v = new VentanaVoley();   // se muestra sola al construirse
        v.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        return v;
    }

    private Window crearTenis() {
        PantallaInicio v = new PantallaInicio();
        v.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        return v;
    }

    // ------------------------------------------------------------------ tarjeta
    /** Tarjeta clicable con franja de color, icono, título y descripción. */
    private static class Tarjeta extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int ARCO = 22;

        private final Color color;
        private boolean encima = false;
        private final JLabel lblTitulo;

        Tarjeta(String titulo, String detalle, String emoji, String inicial, Color color, Runnable accion) {
            this.color = color;
            setOpaque(false);
            setLayout(new BorderLayout(14, 0));
            setBorder(BorderFactory.createEmptyBorder(18, 30, 18, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFocusable(false);

            lblTitulo = new JLabel(titulo);
            lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
            lblTitulo.setForeground(GRANATE);
            JLabel lblDetalle = new JLabel("<html>" + detalle + "</html>");
            lblDetalle.setFont(new Font("SansSerif", Font.PLAIN, 13));
            lblDetalle.setForeground(TEXTO_SUAVE);

            JPanel textos = new JPanel();
            textos.setOpaque(false);
            textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
            textos.add(lblTitulo);
            textos.add(Box_vertical(6));
            textos.add(lblDetalle);

            add(new Icono(emoji, inicial, color), BorderLayout.WEST);
            add(textos, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { cambiar(true); }
                @Override public void mouseExited(MouseEvent e) { cambiar(contains(e.getPoint())); }
                @Override public void mouseClicked(MouseEvent e) { accion.run(); }
            });
        }

        private void cambiar(boolean valor) {
            if (encima == valor) return;
            encima = valor;
            lblTitulo.setForeground(valor ? GRANATE_HOVER : GRANATE);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 3, h = getHeight() - 3;
            Shape forma = new RoundRectangle2D.Float(1, 1, w, h, ARCO, ARCO);

            g.setColor(encima ? FONDO_HOVER : Color.WHITE);
            g.fill(forma);

            Shape previo = g.getClip();
            g.clip(forma);
            g.setColor(color);
            g.fillRect(0, 0, 10, getHeight());
            g.setClip(previo);

            g.setStroke(new BasicStroke(encima ? 3f : 1.4f));
            g.setColor(encima ? GRANATE_HOVER : BORDE);
            g.draw(forma);
            g.dispose();
            super.paintComponent(g0);
        }
    }

    /** Círculo de color con el emoji del deporte (o su inicial si el sistema no tiene fuente de emojis). */
    private static class Icono extends JComponent {
        private static final long serialVersionUID = 1L;
        private static final String FUENTE_EMOJI = buscarFuenteEmoji();

        private final String emoji;
        private final String inicial;
        private final Color color;

        Icono(String emoji, String inicial, Color color) {
            this.emoji = emoji;
            this.inicial = inicial;
            this.color = color;
            setPreferredSize(new Dimension(74, 74));
        }

        private static String buscarFuenteEmoji() {
            String[] candidatas = {"Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji"};
            java.util.List<String> instaladas = Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
            for (String c : candidatas) if (instaladas.contains(c)) return c;
            return null;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int d = Math.min(getWidth(), getHeight()) - 4;
            int x = (getWidth() - d) / 2, y = (getHeight() - d) / 2;
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 38));
            g.fillOval(x, y, d, d);
            g.setColor(color);
            g.setStroke(new BasicStroke(2f));
            g.drawOval(x, y, d, d);

            boolean usaEmoji = FUENTE_EMOJI != null;
            g.setFont(usaEmoji ? new Font(FUENTE_EMOJI, Font.PLAIN, 34)
                            : new Font("SansSerif", Font.BOLD, 32));
            String texto = usaEmoji ? emoji : inicial;
            FontMetrics fm = g.getFontMetrics();
            g.setColor(usaEmoji ? Color.BLACK : color);
            g.drawString(texto, x + (d - fm.stringWidth(texto)) / 2,
                    y + (d - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }

    // ------------------------------------------------------------------ main
    public static void main(String[] args) {
        instalarLookAndFeel();
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }

    /** Usa FlatLaf si está en lib/; si no, deja el aspecto por defecto sin dar error. */
    private static void instalarLookAndFeel() {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception ex) {
            // FlatLaf no está disponible: se queda con el aspecto por defecto
        }
    }
}