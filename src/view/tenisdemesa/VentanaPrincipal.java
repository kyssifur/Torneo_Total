package view.tenisdemesa;

import controller.TenisDeMesaController;
import model.tenisdemesa.PartidoTT;
import model.tenisdemesa.TorneoTenisDeMesa;

import javax.swing.*;
import java.awt.*;

/** Ventana principal del organizador de torneos de tenis de mesa. Ejecuta esta clase para iniciar el programa. */
public class VentanaPrincipal extends JFrame {
    public static final int PESTANA_JUGADORES = 0;
    public static final int PESTANA_GRUPOS = 1;
    public static final int PESTANA_LLAVES = 2;
    public static final int PESTANA_RANKING = 3;

    private static final String NOMBRE_POR_DEFECTO = "Torneo de Tenis de Mesa";

    private final TenisDeMesaController controller = new TenisDeMesaController();

    private final JTabbedPane pestanas = new JTabbedPane();
    private final JLabel lblTorneo = new JLabel(" ");
    private final PanelJugadores panelJugadores;
    private final PanelGrupos panelGrupos;
    private final PanelLlaves panelLlaves;
    private final PanelRanking panelRanking;

    public VentanaPrincipal() {
        super("Organizador de Torneos de Tenis de Mesa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        controller.nuevoTorneo(pedirNombre());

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
        JPanel derecha = new JPanel(new GridBagLayout());
        derecha.setOpaque(false);
        derecha.add(btnNuevo);
        cab.add(derecha, BorderLayout.EAST);
        return cab;
    }

    private String pedirNombre() {
        String s = JOptionPane.showInputDialog(this, "Nombre del torneo:", NOMBRE_POR_DEFECTO);
        return (s == null || s.trim().isEmpty()) ? NOMBRE_POR_DEFECTO : s.trim();
    }

    // ------------------------------------------------------------------ acciones compartidas
    public TenisDeMesaController getController() { return controller; }

    public TorneoTenisDeMesa getTorneo() { return controller.getTorneo(); }

    public void irAPestana(int indice) { pestanas.setSelectedIndex(indice); }

    /** Abre el diálogo de marcador y registra el resultado a través del controlador. */
    public void registrarResultado(PartidoTT partido) {
        int[] r = DialogoResultado.pedir(this, partido);
        if (r == null) return;
        boolean campeonNuevo = false;
        try {
            campeonNuevo = controller.registrarResultado(partido, r[0], r[1]);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar el resultado",
                JOptionPane.ERROR_MESSAGE);
        }
        refrescarTodo();
        if (campeonNuevo) {
            JOptionPane.showMessageDialog(this,
                "El campeón del torneo es\n" + getTorneo().getCampeon().getNombre() + "!",
                "Torneo finalizado", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void nuevoTorneo() {
        int op = JOptionPane.showConfirmDialog(this,
            "Se perderán los jugadores y resultados del torneo actual.\n¿Crear un nuevo torneo?",
            "Nuevo torneo", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (op != JOptionPane.YES_OPTION) return;
        controller.nuevoTorneo(pedirNombre());
        panelJugadores.reiniciarFormulario();
        refrescarTodo();
        irAPestana(PESTANA_JUGADORES);
    }

    public void refrescarTodo() {
        panelJugadores.refrescar();
        panelGrupos.refrescar();
        panelLlaves.refrescar();
        panelRanking.refrescar();
        lblTorneo.setText(getTorneo().getNombre()
            + "   |   Fase: " + controller.getFase().getEtiqueta()
            + "   |   " + controller.getContenedor());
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