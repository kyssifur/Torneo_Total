package view.tenisdemesa;

import model.tenisdemesa.Clasificado;
import model.tenisdemesa.CuadroEliminatorio;
import model.tenisdemesa.Cruce;
import model.tenisdemesa.JugadorTT;
import model.tenisdemesa.PartidoTT;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Dibuja el cuadro de eliminación directa como un árbol: cada casilla de una ronda
 * queda centrada entre las dos casillas que la alimentan.
 */
public class LlavesDibujo extends JPanel {
    private static final int W = 220, H = 56, G = 60, M = 24, TOP = 56, ESPACIO = 30;
    private static final Color COLOR_BYE = new Color(0xEAF1FA);
    private static final Color FONDO_CAMPEON = new Color(0xFFF3C4);
    private static final Color BORDE_CAMPEON = new Color(0xD9A400);
    private static final Font FUENTE_ETIQUETA = Estilo.NORMAL.deriveFont(10f);

    private final List<List<Rectangle>> cajas = new ArrayList<>();
    private CuadroEliminatorio cuadro;
    private Rectangle cajaCampeon;
    private Consumer<PartidoTT> alSeleccionar;

    public LlavesDibujo() {
        setBackground(Color.WHITE);
        setToolTipText("");
        MouseAdapter raton = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                setCursor(Cursor.getPredefinedCursor(
                    partidoPendienteEn(e.getPoint()) != null ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
            @Override public void mouseClicked(MouseEvent e) {
                PartidoTT p = partidoPendienteEn(e.getPoint());
                if (p != null && alSeleccionar != null) alSeleccionar.accept(p);
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    public void setAlSeleccionar(Consumer<PartidoTT> accion) { this.alSeleccionar = accion; }

    // ------------------------------------------------------------------ posiciones
    public void mostrar(CuadroEliminatorio nuevo) {
        cuadro = nuevo;
        cajas.clear();
        cajaCampeon = null;
        if (cuadro == null) {
            setPreferredSize(new Dimension(400, 200));
        } else {
            calcularPosiciones();
        }
        revalidate();
        repaint();
    }

    private void calcularPosiciones() {
        List<List<Cruce>> rondas = cuadro.getRondas();
        int alturaArea = rondas.get(0).size() * (H + ESPACIO);
        for (int r = 0; r < rondas.size(); r++) {
            int x = M + r * (W + G);
            int cantidad = rondas.get(r).size();
            double hueco = alturaArea / (double) cantidad;
            List<Rectangle> fila = new ArrayList<>();
            for (int i = 0; i < cantidad; i++) {
                int centro = (int) (TOP + hueco * (i + 0.5));
                fila.add(new Rectangle(x, centro - H / 2, W, H));
            }
            cajas.add(fila);
        }
        int xCampeon = M + rondas.size() * (W + G);
        cajaCampeon = new Rectangle(xCampeon, TOP + alturaArea / 2 - 36, W, 72);
        setPreferredSize(new Dimension(xCampeon + W + M, TOP + alturaArea + M));
    }

    private Cruce cruceEn(Point punto) {
        if (cuadro == null) return null;
        List<List<Cruce>> rondas = cuadro.getRondas();
        for (int r = 0; r < rondas.size(); r++) {
            for (int i = 0; i < rondas.get(r).size(); i++) {
                if (cajas.get(r).get(i).contains(punto)) return rondas.get(r).get(i);
            }
        }
        return null;
    }

    private PartidoTT partidoPendienteEn(Point punto) {
        Cruce c = cruceEn(punto);
        return c != null && c.estaPendiente() ? c.getPartido() : null;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Cruce c = cruceEn(e.getPoint());
        if (c == null) return null;
        if (c.esBye()) return c.getJugadorA().getNombre() + " pasa directo a la siguiente ronda (BYE)";
        PartidoTT p = c.getPartido();
        if (p == null) return "Esperando a los ganadores de la ronda anterior";
        return c.estaPendiente()
            ? "Partido #" + p.getIdPartido() + ": clic para registrar el resultado"
            : "Partido #" + p.getIdPartido();
    }

    // ------------------------------------------------------------------ dibujo
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (cuadro == null) {
            g.setFont(Estilo.NORMAL);
            g.setColor(Estilo.GRIS);
            String s = "El cuadro de llaves aparecerá aquí cuando se realice el sorteo.";
            g.drawString(s, (getWidth() - g.getFontMetrics().stringWidth(s)) / 2, getHeight() / 2);
            g.dispose();
            return;
        }

        dibujarTitulos(g);
        g.setStroke(new BasicStroke(2f));
        dibujarConexiones(g, false);
        dibujarConexiones(g, true);
        g.setStroke(new BasicStroke(1f));

        List<List<Cruce>> rondas = cuadro.getRondas();
        for (int r = 0; r < rondas.size(); r++) {
            for (int i = 0; i < rondas.get(r).size(); i++) {
                dibujarCruce(g, cajas.get(r).get(i), rondas.get(r).get(i));
            }
        }
        dibujarCampeon(g);
        g.dispose();
    }

    private void dibujarTitulos(Graphics2D g) {
        g.setFont(Estilo.SUBTITULO);
        g.setColor(Estilo.AZUL);
        for (int r = 0; r < cajas.size(); r++) {
            centrado(g, cuadro.nombreRonda(r), cajas.get(r).get(0).x, W, TOP - 22);
        }
        centrado(g, "Campeón", cajaCampeon.x, W, TOP - 22);
    }

    /** Se dibuja en dos pasadas para que los tramos ya resueltos queden por encima de los pendientes. */
    private void dibujarConexiones(Graphics2D g, boolean resueltas) {
        List<List<Cruce>> rondas = cuadro.getRondas();
        int ultima = rondas.size() - 1;
        for (int r = 0; r <= ultima; r++) {
            for (int i = 0; i < rondas.get(r).size(); i++) {
                boolean resuelto = rondas.get(r).get(i).getGanador() != null;
                if (resuelto != resueltas) continue;
                Rectangle destino = r < ultima ? cajas.get(r + 1).get(i / 2) : cajaCampeon;
                conectar(g, cajas.get(r).get(i), destino, resueltas);
            }
        }
    }

    private void conectar(Graphics2D g, Rectangle origen, Rectangle destino, boolean resuelto) {
        int x1 = origen.x + origen.width, y1 = origen.y + origen.height / 2;
        int x2 = destino.x, y2 = destino.y + destino.height / 2;
        int xm = x1 + G / 2;
        g.setColor(resuelto ? Estilo.AZUL_CLARO : Estilo.BORDE);
        g.drawLine(x1, y1, xm, y1);
        g.drawLine(xm, y1, xm, y2);
        g.drawLine(xm, y2, x2, y2);
    }

    private void dibujarCruce(Graphics2D g, Rectangle r, Cruce cruce) {
        RoundRectangle2D forma = new RoundRectangle2D.Float(r.x, r.y, r.width, r.height, 10, 10);
        g.setColor(cruce.esBye() ? COLOR_BYE : Color.WHITE);
        g.fill(forma);

        Shape clipPrevio = g.getClip();
        g.clip(forma);
        int mitad = r.height / 2;
        Rectangle filaA = new Rectangle(r.x, r.y, r.width, mitad);
        Rectangle filaB = new Rectangle(r.x, r.y + mitad, r.width, r.height - mitad);
        dibujarFila(g, filaA, cruce, cruce.getJugadorA(), true);
        if (cruce.esBye()) dibujarEtiquetaBye(g, filaB);
        else dibujarFila(g, filaB, cruce, cruce.getJugadorB(), false);
        g.setColor(Estilo.BORDE);
        g.drawLine(r.x, r.y + mitad, r.x + r.width, r.y + mitad);
        g.setClip(clipPrevio);

        boolean pendiente = cruce.estaPendiente();
        g.setStroke(new BasicStroke(pendiente ? 2.5f : 1.2f));
        g.setColor(colorBorde(cruce, pendiente));
        g.draw(forma);
        g.setStroke(new BasicStroke(1f));
    }

    private Color colorBorde(Cruce cruce, boolean pendiente) {
        if (pendiente) return Estilo.NARANJA;
        if (cruce.esBye()) return Estilo.AZUL_CLARO;
        return cruce.getPartido() == null ? Estilo.BORDE : Estilo.GRIS;
    }

    private void dibujarFila(Graphics2D g, Rectangle fila, Cruce cruce, JugadorTT jugador, boolean esA) {
        if (jugador == null) {
            g.setFont(Estilo.NORMAL.deriveFont(Font.ITALIC));
            g.setColor(Estilo.GRIS);
            g.drawString("Por definir", fila.x + 10, lineaBase(g, fila));
            return;
        }
        PartidoTT partido = cruce.getPartido();
        boolean jugado = partido != null && partido.estaJugado();
        boolean gano = jugado && partido.getGanador().equals(jugador);
        if (gano) {
            g.setColor(Estilo.VERDE_SUAVE);
            g.fill(fila);
        }
        g.setFont(gano ? Estilo.NEGRITA : Estilo.NORMAL);
        g.setColor(jugado && !gano ? Estilo.GRIS : Color.BLACK);
        FontMetrics fm = g.getFontMetrics();
        int base = lineaBase(g, fila);

        String marcador = marcador(cruce, esA);
        int anchoMarcador = fm.stringWidth(marcador);
        g.drawString(marcador, fila.x + fila.width - 10 - anchoMarcador, base);

        String etiqueta = etiquetaOrigen(jugador);
        int anchoEtiqueta = etiqueta.isEmpty() ? 0 : g.getFontMetrics(FUENTE_ETIQUETA).stringWidth(etiqueta) + 6;
        String nombre = recortar(jugador.getNombre(), fm, fila.width - anchoMarcador - anchoEtiqueta - 28);
        g.drawString(nombre, fila.x + 10, base);
        if (!etiqueta.isEmpty()) {
            g.setFont(FUENTE_ETIQUETA);
            g.setColor(Estilo.GRIS);
            g.drawString(etiqueta, fila.x + 10 + fm.stringWidth(nombre) + 6, base);
        }
    }

    private String marcador(Cruce cruce, boolean esA) {
        if (cruce.esBye()) return "";
        PartidoTT p = cruce.getPartido();
        if (p == null || !p.estaJugado()) return "-";
        return String.valueOf(esA ? p.getSetsA() : p.getSetsB());
    }

    private String etiquetaOrigen(JugadorTT jugador) {
        Clasificado c = cuadro.getOrigen(jugador);
        return c == null ? "" : c.getEtiqueta();
    }

    private void dibujarEtiquetaBye(Graphics2D g, Rectangle fila) {
        g.setFont(Estilo.NORMAL.deriveFont(Font.ITALIC));
        g.setColor(Estilo.AZUL_CLARO);
        g.drawString("BYE · pasa directo", fila.x + 10, lineaBase(g, fila));
    }

    private void dibujarCampeon(Graphics2D g) {
        Rectangle r = cajaCampeon;
        JugadorTT campeon = cuadro.getCampeon();
        RoundRectangle2D forma = new RoundRectangle2D.Float(r.x, r.y, r.width, r.height, 14, 14);
        g.setColor(campeon != null ? FONDO_CAMPEON : Color.WHITE);
        g.fill(forma);
        g.setStroke(new BasicStroke(campeon != null ? 3f : 1.2f));
        g.setColor(campeon != null ? BORDE_CAMPEON : Estilo.BORDE);
        g.draw(forma);
        g.setStroke(new BasicStroke(1f));

        if (campeon != null) {
            g.setFont(new Font("SansSerif", Font.BOLD, 17));
            g.setColor(Estilo.AZUL);
            textoCentrado(g, recortar(campeon.getNombre(), g.getFontMetrics(), r.width - 20), r);
        } else {
            g.setFont(Estilo.NORMAL.deriveFont(Font.ITALIC));
            g.setColor(Estilo.GRIS);
            textoCentrado(g, "Por definir", r);
        }
    }

    // ------------------------------------------------------------------ texto
    private int lineaBase(Graphics2D g, Rectangle fila) {
        FontMetrics fm = g.getFontMetrics();
        return fila.y + (fila.height - fm.getHeight()) / 2 + fm.getAscent();
    }

    private void centrado(Graphics2D g, String s, int x, int ancho, int y) {
        g.drawString(s, x + (ancho - g.getFontMetrics().stringWidth(s)) / 2, y);
    }

    private void textoCentrado(Graphics2D g, String s, Rectangle caja) {
        g.drawString(s, caja.x + (caja.width - g.getFontMetrics().stringWidth(s)) / 2, lineaBase(g, caja));
    }

    private String recortar(String s, FontMetrics fm, int maximo) {
        if (fm.stringWidth(s) <= maximo) return s;
        String puntos = "...";
        while (s.length() > 1 && fm.stringWidth(s + puntos) > maximo) s = s.substring(0, s.length() - 1);
        return s + puntos;
    }
}