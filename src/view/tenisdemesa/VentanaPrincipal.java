package view.tenisdemesa;

import controller.ArchivoTorneoController;
import controller.TenisDeMesaController;
import model.tenisdemesa.PartidoTT;
import model.tenisdemesa.TorneoTenisDeMesa;
import persistencia.PersistenciaException;
import persistencia.tenisdemesa.RepositorioTorneoTTCsv;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Ventana principal del organizador de torneos de tenis de mesa. Ejecuta esta clase para iniciar el programa. */
public class VentanaPrincipal extends JFrame {
    public static final int PESTANA_JUGADORES = 0;
    public static final int PESTANA_GRUPOS = 1;
    public static final int PESTANA_LLAVES = 2;
    public static final int PESTANA_RANKING = 3;

    private static final String NOMBRE_POR_DEFECTO = "Torneo de Tenis de Mesa";

    private final TenisDeMesaController controlador = new TenisDeMesaController();
    private final ArchivoTorneoController archivo =
        new ArchivoTorneoController(controlador, new RepositorioTorneoTTCsv());

    private final JTabbedPane pestanas = new JTabbedPane();
    private final JLabel lblTorneo = new JLabel(" ");
    private final PanelJugadores panelJugadores;
    private final PanelGrupos panelGrupos;
    private final PanelLlaves panelLlaves;
    private final PanelRanking panelRanking;

    public VentanaPrincipal() {
        super("Organizador de Torneos de Tenis de Mesa");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { salir(); }
        });

        archivo.nuevo(pedirNombre());

        panelJugadores = new PanelJugadores(this);
        panelGrupos = new PanelGrupos(this);
        panelLlaves = new PanelLlaves(this);
        panelRanking = new PanelRanking(this);

        pestanas.setFont(new Font("SansSerif", Font.BOLD, 14));
        pestanas.addTab("1. Jugadores", panelJugadores);
        pestanas.addTab("2. Grupos", panelGrupos);
        pestanas.addTab("3. Llaves y sorteo", panelLlaves);
        pestanas.addTab("4. Ranking", panelRanking);

        getContentPane().setBackground(Estilo.FONDO);
        setLayout(new BorderLayout());
        add(crearCabecera(), BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);

        refrescarTodo();
        setSize(1180, 780);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
    }

    private JPanel crearCabecera() {
        JPanel cab = new JPanel(new BorderLayout(12, 0));
        cab.setBackground(Estilo.AZUL);
        cab.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titulo = new JLabel("Organizador de Torneos de Tenis de Mesa");
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Color.WHITE);
        lblTorneo.setFont(Estilo.NORMAL);
        lblTorneo.setForeground(new Color(0xC9D6E6));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(4));
        textos.add(lblTorneo);
        cab.add(textos, BorderLayout.CENTER);

        JButton btnNuevo = Estilo.boton("Nuevo torneo", Estilo.NARANJA);
        btnNuevo.addActionListener(e -> nuevoTorneo());
        JButton btnAbrir = Estilo.boton("Abrir / Buscar", Estilo.AZUL_CLARO);
        btnAbrir.addActionListener(e -> abrirTorneo());
        JButton btnGuardar = Estilo.boton("Guardar", Estilo.VERDE);
        btnGuardar.addActionListener(e -> guardarTorneo());
        registrarAtajo(KeyEvent.VK_N, this::nuevoTorneo);
        registrarAtajo(KeyEvent.VK_O, this::abrirTorneo);
        registrarAtajo(KeyEvent.VK_S, this::guardarTorneo);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnGuardar);
        botones.add(btnAbrir);
        botones.add(btnNuevo);
        JPanel derecha = new JPanel(new GridBagLayout());
        derecha.setOpaque(false);
        derecha.add(botones);
        cab.add(derecha, BorderLayout.EAST);
        return cab;
    }

    private String pedirNombre() {
        String s = JOptionPane.showInputDialog(this, "Nombre del torneo:", NOMBRE_POR_DEFECTO);
        return (s == null || s.trim().isEmpty()) ? NOMBRE_POR_DEFECTO : s.trim();
    }

    // ------------------------------------------------------------------ acciones compartidas
    public TorneoTenisDeMesa getTorneo() { return controlador.getTorneo(); }

    public TenisDeMesaController getControlador() { return controlador; }

    public void irAPestana(int indice) { pestanas.setSelectedIndex(indice); }

    /** Abre el diálogo de marcador y registra el resultado en el torneo. */
    public void registrarResultado(PartidoTT partido) {
        int[] r = DialogoResultado.pedir(this, partido);
        if (r == null) return;
        boolean hayCampeonNuevo = false;
        try {
            hayCampeonNuevo = controlador.registrarResultado(partido, r[0], r[1]);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar el resultado",
                JOptionPane.ERROR_MESSAGE);
        }
        refrescarTodo();
        if (hayCampeonNuevo) {
            JOptionPane.showMessageDialog(this,
                "El campeón del torneo es\n" + getTorneo().getCampeon().getNombre() + "!",
                "Torneo finalizado", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ archivo
    private boolean guardarTorneo() {
        try {
            int id = archivo.guardar();
            refrescarTodo();
            JOptionPane.showMessageDialog(this, "Torneo #" + id + " guardado.",
                "Guardar torneo", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo guardar",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void abrirTorneo() {
        new DialogoTorneos(this, archivo, this::cargarTorneo, this::refrescarTodo).setVisible(true);
    }

    private boolean cargarTorneo(int id) {
        if (!confirmarDescarte()) return false;
        try {
            archivo.abrir(id);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo abrir el torneo",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        mostrarTorneoNuevo();
        return true;
    }

    private void nuevoTorneo() {
        if (!confirmarDescarte()) return;
        archivo.nuevo(pedirNombre());
        mostrarTorneoNuevo();
    }

    private void mostrarTorneoNuevo() {
        panelJugadores.reiniciarFormulario();
        refrescarTodo();
        irAPestana(PESTANA_JUGADORES);
    }

    /** @return false si el usuario cancela o si falla el guardado. */
    private boolean confirmarDescarte() {
        if (!archivo.hayCambiosSinGuardar()) return true;
        int op = JOptionPane.showConfirmDialog(this,
            "El torneo actual tiene cambios sin guardar.\n¿Quieres guardarlos?",
            "Cambios sin guardar", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (op == JOptionPane.YES_OPTION) return guardarTorneo();
        return op == JOptionPane.NO_OPTION;
    }

    private void salir() {
        if (confirmarDescarte()) {
            dispose();
            System.exit(0);
        }
    }

    private void registrarAtajo(int tecla, Runnable accion) {
        String nombre = "atajo" + tecla;
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(tecla, KeyEvent.CTRL_DOWN_MASK), nombre);
        getRootPane().getActionMap().put(nombre, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { accion.run(); }
        });
    }

    public void refrescarTodo() {
        panelJugadores.refrescar();
        panelGrupos.refrescar();
        panelLlaves.refrescar();
        panelRanking.refrescar();

        lblTorneo.setText(getTorneo().getNombre() + "   |   Fase: " + controlador.getFase().getEtiqueta()
            + "   |   " + controlador.getContenedor());
    }

    // ------------------------------------------------------------------ main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignorada) {
                // si Nimbus no está disponible se usa el aspecto por defecto
            }
            new VentanaPrincipal().setVisible(true);
        });
    }
}
