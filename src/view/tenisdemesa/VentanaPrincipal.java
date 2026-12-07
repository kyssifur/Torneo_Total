package view.tenisdemesa;

import view.comun.Estilo;
import controller.ArchivoTorneoController;
import controller.TenisDeMesaController;
import model.tenisdemesa.PartidoTT;
import model.tenisdemesa.SetTT;
import model.tenisdemesa.TorneoTenisDeMesa;
import persistencia.PersistenciaException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

/** Ventana principal del organizador de torneos de tenis de mesa. Ejecuta esta clase para iniciar el programa. */
public class VentanaPrincipal extends JFrame {
    public static final int PESTANA_JUGADORES = 0;
    public static final int PESTANA_GRUPOS = 1;
    public static final int PESTANA_LLAVES = 2;
    public static final int PESTANA_RANKING = 3;

    private static final String NOMBRE_POR_DEFECTO = "Torneo de Tenis de Mesa";

    private final TenisDeMesaController controlador;
    private final ArchivoTorneoController archivo;
    private final Runnable alVolverAlInicio;
    private final Runnable alCerrar;   // null = programa independiente (cierra todo con System.exit)

    private final JTabbedPane pestanas = new JTabbedPane();
    private final JLabel lblTorneo = new JLabel(" ");
    private final PanelJugadores panelJugadores;
    private final PanelGrupos panelGrupos;
    private final PanelLlaves panelLlaves;
    private final PanelRanking panelRanking;

    /**
     * @param controlador      ya debe tener un torneo (nuevo o abierto desde la pantalla de inicio)
     * @param alVolverAlInicio se ejecuta al pulsar «Inicio», una vez resuelto el torneo actual
     */
    public VentanaPrincipal(TenisDeMesaController controlador, ArchivoTorneoController archivo,
                            Runnable alVolverAlInicio) {
        this(controlador, archivo, alVolverAlInicio, null);
    }

    /**
     * @param alCerrar se ejecuta al cerrar la ventana cuando el módulo está dentro del menú principal;
     *                 null si el módulo se ejecuta por separado (entonces se cierra todo el programa)
     */
    public VentanaPrincipal(TenisDeMesaController controlador, ArchivoTorneoController archivo,
                            Runnable alVolverAlInicio, Runnable alCerrar) {
        super("Organizador de Torneos de Tenis de Mesa");
        this.controlador = controlador;
        this.archivo = archivo;
        this.alVolverAlInicio = alVolverAlInicio;
        this.alCerrar = alCerrar;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { salir(); }
        });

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
        Estilo.ajustarTamano(this, 1180, 780);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);
    }

    private JPanel crearCabecera() {
        JPanel cab = new JPanel(new BorderLayout(12, 0));
        cab.setBackground(Estilo.GRANATE);
        cab.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titulo = new JLabel("Organizador de Torneos de Tenis de Mesa");
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Color.WHITE);
        lblTorneo.setFont(Estilo.NORMAL);
        lblTorneo.setForeground(Estilo.TEXTO_CLARO);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(4));
        textos.add(lblTorneo);
        cab.add(textos, BorderLayout.CENTER);

        JButton btnInicio = Estilo.boton("Inicio", Estilo.GRIS);
        btnInicio.addActionListener(e -> volverAlInicio());
        JButton btnNuevo = Estilo.boton("Nuevo torneo", Estilo.GRANATE_HOVER);
        btnNuevo.addActionListener(e -> nuevoTorneo());
        JButton btnAbrir = Estilo.boton("Abrir / Buscar", Estilo.AZUL_UNSA);
        btnAbrir.addActionListener(e -> abrirTorneo());
        JButton btnGuardar = Estilo.boton("Guardar", Estilo.VERDE);
        btnGuardar.addActionListener(e -> guardarTorneo());
        registrarAtajo(KeyEvent.VK_N, this::nuevoTorneo);
        registrarAtajo(KeyEvent.VK_O, this::abrirTorneo);
        registrarAtajo(KeyEvent.VK_S, this::guardarTorneo);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnInicio);
        botones.add(btnGuardar);
        botones.add(btnAbrir);
        botones.add(btnNuevo);
        JPanel derecha = new JPanel(new GridBagLayout());
        derecha.setOpaque(false);
        derecha.add(botones);
        cab.add(derecha, BorderLayout.EAST);
        return cab;
    }

    /** @return el nombre elegido, el nombre por defecto si lo deja vacío, o null si cancela. */
    private String pedirNombre() {
        String s = JOptionPane.showInputDialog(this, "Nombre del torneo:", NOMBRE_POR_DEFECTO);
        if (s == null) return null;
        return s.trim().isEmpty() ? NOMBRE_POR_DEFECTO : s.trim();
    }

    // ------------------------------------------------------------------ acciones compartidas
    public TorneoTenisDeMesa getTorneo() { return controlador.getTorneo(); }

    public TenisDeMesaController getControlador() { return controlador; }

    public void irAPestana(int indice) { pestanas.setSelectedIndex(indice); }

    /** Abre el diálogo de marcador y registra el resultado en el torneo. */
    public void registrarResultado(PartidoTT partido) {
        List<SetTT> sets = DialogoResultado.pedir(this, partido);
        if (sets == null) return;
        boolean hayCampeonNuevo = false;
        try {
            hayCampeonNuevo = controlador.registrarResultado(partido, sets);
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
        String nombre = pedirNombre();
        if (nombre == null || !confirmarDescarte()) return;
        archivo.nuevo(nombre);
        mostrarTorneoNuevo();
    }

    /** Muestra el torneo que tenga el controlador (recién creado o abierto) desde la primera pestaña. */
    public void mostrarTorneoActual() {
        mostrarTorneoNuevo();
    }

    private void volverAlInicio() {
        if (!confirmarDescarte()) return;
        setVisible(false);
        alVolverAlInicio.run();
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

    /**
     * Cierra el módulo. Dentro del menú principal solo cierra las ventanas del módulo y Main vuelve
     * a mostrar el menú; por separado cierra todo el programa.
     */
    private void salir() {
        if (!confirmarDescarte()) return;
        dispose();
        if (alCerrar != null) {
            alCerrar.run();
        } else {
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
        PantallaInicio.iniciar();
    }
}