package view.tenisdemesa;

import view.comun.Estilo;
import model.tenisdemesa.JugadorTT;
import model.tenisdemesa.PartidoTT;
import model.tenisdemesa.SetTT;

import javax.swing.*;
import javax.swing.text.DefaultFormatter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Registro del marcador por puntos: se anotan los puntos de cada set y los sets ganados, el ganador
 * y los puntos de ranking se calculan solos. Cada set se gana con 11 puntos y 2 de diferencia.
 */
public class DialogoResultado extends JDialog {
    private static final long serialVersionUID = 1L;
    private static final int N = PartidoTT.SETS_PARA_GANAR;
    private static final int FILAS = PartidoTT.MAX_SETS;
    private static final int MAX_PUNTOS = 99;

    private final transient PartidoTT partido;
    private final JSpinner[] spA = new JSpinner[FILAS];
    private final JSpinner[] spB = new JSpinner[FILAS];
    private final JLabel[] lblFila = new JLabel[FILAS];
    private final JLabel lblSetsA = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblSetsB = new JLabel("0", SwingConstants.CENTER);
    private final JLabel lblEstado = new JLabel(" ", SwingConstants.CENTER);
    private final JButton btnGuardar = Estilo.boton("Guardar resultado", Estilo.VERDE);

    private final transient List<SetTT> sets = new ArrayList<>();
    private transient List<SetTT> resultado;
    private boolean actualizando = false;

    private DialogoResultado(Window padre, PartidoTT partido) {
        super(padre, "Registrar resultado", ModalityType.APPLICATION_MODAL);
        this.partido = partido;

        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Color.WHITE);
        raiz.setBorder(BorderFactory.createEmptyBorder(18, 22, 14, 22));

        JLabel info = new JLabel("<html><div style='text-align:center'>Partido #" + partido.getIdPartido()
            + "  ·  Mejor de " + FILAS + " sets (gana quien llegue a " + N + ")<br>"
            + "Cada set se gana con " + SetTT.PUNTOS_PARA_GANAR + " puntos y " + SetTT.DIFERENCIA_MINIMA
            + " de diferencia (10-10 se juega a 12, y así hasta sacar la ventaja).</div></html>",
            SwingConstants.CENTER);
        info.setFont(Estilo.NORMAL);
        info.setForeground(Estilo.GRIS);
        raiz.add(info, BorderLayout.NORTH);
        raiz.add(crearTablero(), BorderLayout.CENTER);

        JPanel sur = new JPanel(new BorderLayout(0, 8));
        sur.setOpaque(false);
        lblEstado.setFont(Estilo.NORMAL);
        sur.add(lblEstado, BorderLayout.NORTH);

        JButton btnCancelar = Estilo.boton("Cancelar", Estilo.GRIS);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        botones.setOpaque(false);
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        sur.add(botones, BorderLayout.SOUTH);
        raiz.add(sur, BorderLayout.SOUTH);

        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> {
            resultado = new ArrayList<>(sets);
            dispose();
        });

        setContentPane(raiz);
        getRootPane().setDefaultButton(btnGuardar);
        getRootPane().registerKeyboardAction(e -> dispose(),
            KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setResizable(false);
        actualizar();
        pack();
        setMinimumSize(new Dimension(520, 0));
        setLocationRelativeTo(padre);
    }

    private JPanel crearTablero() {
        JPanel t = new JPanel(new GridBagLayout());
        t.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridy = 0;
        c.gridx = 1; c.weightx = 0; t.add(nombre(partido.getJugadorA()), c);
        c.gridx = 2; t.add(nombre(partido.getJugadorB()), c);

        for (int i = 0; i < FILAS; i++) {
            spA[i] = crearSpinner();
            spB[i] = crearSpinner();
            lblFila[i] = new JLabel(" ");
            lblFila[i].setFont(Estilo.NORMAL);
            JLabel set = new JLabel("Set " + (i + 1));
            set.setFont(Estilo.NEGRITA);
            c.gridy = i + 1;
            c.gridx = 0; t.add(set, c);
            c.gridx = 1; t.add(spA[i], c);
            c.gridx = 2; t.add(spB[i], c);
            c.gridx = 3; c.weightx = 1; t.add(lblFila[i], c); c.weightx = 0;
        }

        JSeparator sep = new JSeparator();
        c.gridy = FILAS + 1; c.gridx = 0; c.gridwidth = 4; t.add(sep, c);
        c.gridwidth = 1;

        JLabel etiquetaSets = new JLabel("Sets ganados");
        etiquetaSets.setFont(Estilo.NEGRITA);
        for (JLabel l : new JLabel[]{lblSetsA, lblSetsB}) {
            l.setFont(new Font("SansSerif", Font.BOLD, 26));
            l.setForeground(Estilo.GRANATE);
        }
        c.gridy = FILAS + 2;
        c.gridx = 0; t.add(etiquetaSets, c);
        c.gridx = 1; t.add(lblSetsA, c);
        c.gridx = 2; t.add(lblSetsB, c);
        return t;
    }

    private JLabel nombre(JugadorTT j) {
        JLabel l = new JLabel("<html><div style='text-align:center'>" + Estilo.esc(j.getNombre()) + "</div></html>",
            SwingConstants.CENTER);
        l.setFont(Estilo.SUBTITULO);
        l.setForeground(Estilo.GRANATE);
        l.setPreferredSize(new Dimension(130, 36));
        return l;
    }

    private JSpinner crearSpinner() {
        JSpinner s = new JSpinner(new SpinnerNumberModel(0, 0, MAX_PUNTOS, 1));
        JFormattedTextField campo = ((JSpinner.DefaultEditor) s.getEditor()).getTextField();
        campo.setFont(new Font("SansSerif", Font.BOLD, 18));
        campo.setColumns(3);
        campo.setHorizontalAlignment(SwingConstants.CENTER);
        if (campo.getFormatter() instanceof DefaultFormatter) {
            ((DefaultFormatter) campo.getFormatter()).setCommitsOnValidEdit(true);   // validar mientras se escribe
        }
        s.addChangeListener(e -> { if (!actualizando) actualizar(); });
        return s;
    }

    private static int valor(JSpinner s) { return (Integer) s.getValue(); }

    /**
     * Recalcula todo desde los puntos: un set se habilita solo si los anteriores son válidos y el partido
     * sigue abierto; los sets ganados salen de contar los sets terminados.
     */
    private void actualizar() {
        actualizando = true;
        sets.clear();
        int a = 0, b = 0;
        boolean abierto = true;
        String guia = null;

        for (int i = 0; i < FILAS; i++) {
            boolean decidido = a == N || b == N;
            if (decidido) {                              // sobran sets: se limpian
                spA[i].setValue(0);
                spB[i].setValue(0);
            }
            boolean activo = abierto && !decidido;
            spA[i].setEnabled(activo);
            spB[i].setEnabled(activo);
            lblFila[i].setText(" ");
            if (!activo) continue;

            int pa = valor(spA[i]), pb = valor(spB[i]);
            if (pa == 0 && pb == 0) {
                guia = "Anota los puntos del set " + (i + 1) + ".";
                abierto = false;
                continue;
            }
            String error = SetTT.validar(pa, pb);
            if (error != null) {
                lblFila[i].setForeground(Estilo.ROJO);
                lblFila[i].setText("✗ en juego");
                guia = error;
                abierto = false;
                continue;
            }
            SetTT set = new SetTT(pa, pb);
            sets.add(set);
            if (set.ganaA()) a++; else b++;
            JugadorTT ganaSet = set.ganaA() ? partido.getJugadorA() : partido.getJugadorB();
            lblFila[i].setForeground(Estilo.VERDE);
            lblFila[i].setText("<html>✓ set para <b>" + Estilo.esc(ganaSet.getNombre()) + "</b></html>");
        }

        lblSetsA.setText(String.valueOf(a));
        lblSetsB.setText(String.valueOf(b));
        boolean completo = a == N || b == N;
        btnGuardar.setEnabled(completo);

        if (completo) {
            JugadorTT ganador = a > b ? partido.getJugadorA() : partido.getJugadorB();
            JugadorTT perdedor = a > b ? partido.getJugadorB() : partido.getJugadorA();
            lblEstado.setForeground(Estilo.VERDE);
            lblEstado.setText("<html><div style='text-align:center'>Gana <b>" + Estilo.esc(ganador.getNombre())
                + "</b> por " + Math.max(a, b) + " - " + Math.min(a, b) + "<br>Puntos de ranking: "
                + Estilo.esc(ganador.getNombre()) + " +" + PartidoTT.PUNTOS_VICTORIA + "  ·  "
                + Estilo.esc(perdedor.getNombre()) + " +" + PartidoTT.PUNTOS_DERROTA + "</div></html>");
        } else {
            lblEstado.setForeground(Estilo.GRIS);
            lblEstado.setText("<html><div style='text-align:center'>"
                + Estilo.esc(guia == null ? "Faltan sets por jugar." : guia) + "</div></html>");
        }
        actualizando = false;
        pack();
    }

    /** @return los sets con sus puntos, o null si se canceló. */
    public static List<SetTT> pedir(Component padre, PartidoTT partido) {
        DialogoResultado d = new DialogoResultado(SwingUtilities.getWindowAncestor(padre), partido);
        d.setVisible(true);
        return d.resultado;
    }
}
