package view.tenisdemesa;

import view.comun.Estilo;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

/**
 * Nivel de fuerza en 5 estrellas. El nivel sigue yendo de 1 a 10: una estrella entera vale 2 puntos y
 * una media estrella vale 1. Se elige con el mouse (mitad izquierda = media estrella, mitad derecha =
 * estrella completa) o con las flechas del teclado. En modo de solo lectura sirve para tablas.
 */
public class EstrellasFuerza extends JComponent {
    private static final long serialVersionUID = 1L;

    public static final int ESTRELLAS = 5;
    public static final int PUNTOS_POR_ESTRELLA = 2;

    private static final Color ORO = new Color(0xF2B01E);
    private static final Color ORO_BORDE = new Color(0xC98F00);
    private static final Color VACIA = new Color(0xEEF1F5);
    private static final Color VACIA_BORDE = new Color(0xB4BDC9);

    private final int tamano;
    private final int separacion;
    private final boolean editable;
    private int valor;
    private int valorVista = -1;   // vista previa al pasar el mouse

    public EstrellasFuerza(int valorInicial) {
        this(valorInicial, 30, true);
    }

    /** @param editable false para mostrar el nivel sin permitir cambiarlo (tablas) */
    public EstrellasFuerza(int valorInicial, int tamano, boolean editable) {
        this.tamano = tamano;
        this.separacion = Math.max(2, tamano / 6);
        this.editable = editable;
        this.valor = limitar(valorInicial);
        setOpaque(false);
        if (editable) {
            setFocusable(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            instalarEntrada();
        }
        actualizarAyuda();
    }

    // ------------------------------------------------------------------ valor
    public int getValor() { return valor; }

    public void setValor(int nuevo) {
        nuevo = limitar(nuevo);
        if (nuevo == valor) return;
        valor = nuevo;
        actualizarAyuda();
        repaint();
        for (ChangeListener l : listenerList.getListeners(ChangeListener.class)) {
            l.stateChanged(new ChangeEvent(this));
        }
    }

    public void addChangeListener(ChangeListener l) { listenerList.add(ChangeListener.class, l); }

    private static int limitar(int v) {
        return Math.max(model.tenisdemesa.JugadorTT.NIVEL_MIN, Math.min(model.tenisdemesa.JugadorTT.NIVEL_MAX, v));
    }

    /** Ejemplos: 7 -> "3,5 estrellas (7/10)", 8 -> "4 estrellas (8/10)". */
    public static String texto(int valor) {
        int v = limitar(valor);
        String estrellas = v % PUNTOS_POR_ESTRELLA == 0
            ? String.valueOf(v / PUNTOS_POR_ESTRELLA)
            : (v / PUNTOS_POR_ESTRELLA) + ",5";
        return estrellas + (v == PUNTOS_POR_ESTRELLA ? " estrella" : " estrellas")
            + " (" + v + "/" + model.tenisdemesa.JugadorTT.NIVEL_MAX + ")";
    }

    private void actualizarAyuda() {
        setToolTipText("Nivel de fuerza: " + texto(valor));
    }

    // ------------------------------------------------------------------ entrada
    private void instalarEntrada() {
        MouseAdapter raton = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int v = valorEn(e.getX());
                if (v != valorVista) { valorVista = v; repaint(); }
            }
            @Override public void mouseExited(MouseEvent e) { valorVista = -1; repaint(); }
            @Override public void mouseClicked(MouseEvent e) {
                if (!isEnabled()) return;
                requestFocusInWindow();
                int v = valorEn(e.getX());
                if (v > 0) setValor(v);
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { repaint(); }
        });
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (!isEnabled()) return;
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT: case KeyEvent.VK_DOWN: setValor(valor - 1); break;
                    case KeyEvent.VK_RIGHT: case KeyEvent.VK_UP: setValor(valor + 1); break;
                    case KeyEvent.VK_HOME: setValor(model.tenisdemesa.JugadorTT.NIVEL_MIN); break;
                    case KeyEvent.VK_END: setValor(model.tenisdemesa.JugadorTT.NIVEL_MAX); break;
                    default: break;
                }
            }
        });
    }

    /** Valor (1 a 10) que corresponde a una posición horizontal; 0 si cae fuera de las estrellas. */
    private int valorEn(int x) {
        int paso = tamano + separacion;
        int i = (x - margen()) / paso;
        if (x < margen() || i < 0 || i >= ESTRELLAS) return 0;
        int dentro = (x - margen()) - i * paso;
        if (dentro > tamano) return 0;                    // en el hueco entre estrellas
        return i * PUNTOS_POR_ESTRELLA + (dentro < tamano / 2.0 ? 1 : 2);
    }

    private int margen() { return 2; }

    // ------------------------------------------------------------------ dibujo
    @Override
    public Dimension getPreferredSize() {
        return new Dimension(2 * margen() + ESTRELLAS * tamano + (ESTRELLAS - 1) * separacion, tamano + 6);
    }

    @Override
    public Dimension getMinimumSize() { return getPreferredSize(); }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (isOpaque()) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
        }
        int mostrado = (editable && valorVista > 0 && isEnabled()) ? valorVista : valor;
        float opacidad = isEnabled() ? 1f : 0.45f;
        g.setComposite(AlphaComposite.SrcOver.derive(opacidad));

        int y = (getHeight() - tamano) / 2;
        int inicio = editable ? 0 : Math.max(0, (getWidth() - getPreferredSize().width) / 2);   // centradas en tablas
        for (int i = 0; i < ESTRELLAS; i++) {
            int x = inicio + margen() + i * (tamano + separacion);
            Path2D estrella = forma(x, y, tamano);
            g.setColor(VACIA);
            g.fill(estrella);

            int puntosAqui = mostrado - i * PUNTOS_POR_ESTRELLA;   // <=0 vacía, 1 media, >=2 llena
            if (puntosAqui > 0) {
                Shape clip = g.getClip();
                double ancho = puntosAqui >= PUNTOS_POR_ESTRELLA ? tamano : tamano / 2.0;
                g.clip(new Rectangle2D.Double(x, y, ancho, tamano));
                g.setColor(ORO);
                g.fill(estrella);
                g.setClip(clip);
            }
            g.setStroke(new BasicStroke(1.3f));
            g.setColor(puntosAqui > 0 ? ORO_BORDE : VACIA_BORDE);
            g.draw(estrella);
        }
        if (editable && isFocusOwner()) {
            g.setComposite(AlphaComposite.SrcOver);
            g.setColor(Estilo.AZUL_CLARO);
            g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{2f, 2f}, 0f));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
        }
        g.dispose();
    }

    /** Estrella de cinco puntas inscrita en un cuadrado de lado 'lado'. */
    private static Path2D forma(double x, double y, double lado) {
        double cx = x + lado / 2, cy = y + lado / 2 + lado * 0.04;
        double radioExterior = lado / 2, radioInterior = radioExterior * 0.42;
        Path2D p = new Path2D.Double();
        for (int k = 0; k < 10; k++) {
            double ang = -Math.PI / 2 + k * Math.PI / 5;
            double r = (k % 2 == 0) ? radioExterior : radioInterior;
            double px = cx + r * Math.cos(ang), py = cy + r * Math.sin(ang);
            if (k == 0) p.moveTo(px, py); else p.lineTo(px, py);
        }
        p.closePath();
        return p;
    }

    // ------------------------------------------------------------------ tablas
    /** Celda de tabla que muestra el nivel (un Integer de 1 a 10) como estrellas. */
    public static TableCellRenderer celda() {
        EstrellasFuerza vista = new EstrellasFuerza(1, 14, false);
        return (tabla, valor, seleccionada, foco, fila, col) -> {
            int v = valor instanceof Number ? ((Number) valor).intValue() : 1;
            vista.valor = limitar(v);
            vista.setToolTipText("Nivel de fuerza: " + texto(vista.valor));
            vista.setOpaque(true);
            vista.setBackground(seleccionada ? tabla.getSelectionBackground()
                : (fila % 2 == 0 ? Color.WHITE : new Color(0xF7F9FB)));
            return vista;
        };
    }
}
