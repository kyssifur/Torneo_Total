package view.tenisdemesa;

import view.comun.Estilo;
import controller.ArchivoTorneoController;
import controller.TenisDeMesaController;
import persistencia.PersistenciaException;
import persistencia.tenisdemesa.RepositorioTorneoTTCsv;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla con la que arranca el módulo: Crear un torneo nuevo, Abrir uno guardado o Salir.
 * La ventana de trabajo se crea al elegir el primer torneo y se reutiliza después.
 */
public class PantallaInicio extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String NOMBRE_POR_DEFECTO = "Torneo de Tenis de Mesa";

    private final transient TenisDeMesaController controlador = new TenisDeMesaController();
    private final transient ArchivoTorneoController archivo;
    private VentanaPrincipal ventana;

    public PantallaInicio() {
        super("Torneo de Tenis de Mesa");
        this.archivo = new ArchivoTorneoController(controlador, new RepositorioTorneoTTCsv());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel fondo = new JPanel(new GridBagLayout());
        fondo.setBackground(Estilo.FONDO);

        JPanel tarjeta = Estilo.tarjeta(new BorderLayout(0, 22));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Estilo.BORDE),
            BorderFactory.createEmptyBorder(32, 48, 32, 48)));

        JLabel titulo = new JLabel("Torneo de Tenis de Mesa", SwingConstants.CENTER);
        titulo.setFont(Estilo.TITULO.deriveFont(28f));
        titulo.setForeground(Estilo.GRANATE);
        JLabel subtitulo = new JLabel("Organiza grupos, llaves y marcadores", SwingConstants.CENTER);
        subtitulo.setFont(Estilo.NORMAL);
        subtitulo.setForeground(Estilo.GRIS);
        JPanel cabecera = new JPanel(new BorderLayout(0, 6));
        cabecera.setOpaque(false);
        cabecera.add(titulo, BorderLayout.CENTER);
        cabecera.add(subtitulo, BorderLayout.SOUTH);
        tarjeta.add(cabecera, BorderLayout.NORTH);

        JButton btnCrear = Estilo.boton("Crear torneo", Estilo.GRANATE);
        JButton btnAbrir = Estilo.boton("Abrir torneo", Estilo.AZUL_UNSA);
        JButton btnSalir = Estilo.boton("Salir", Estilo.GRIS);
        for (JButton b : new JButton[]{btnCrear, btnAbrir, btnSalir}) {
            b.setFont(Estilo.SUBTITULO);
            b.setPreferredSize(new Dimension(280, 48));
        }
        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 12));
        botones.setOpaque(false);
        botones.add(btnCrear);
        botones.add(btnAbrir);
        botones.add(btnSalir);
        tarjeta.add(botones, BorderLayout.CENTER);

        btnCrear.addActionListener(e -> crear());
        btnAbrir.addActionListener(e -> abrir());
        btnSalir.addActionListener(e -> System.exit(0));

        fondo.add(tarjeta);
        setContentPane(fondo);
        getRootPane().setDefaultButton(btnCrear);
        setSize(560, 460);
        setMinimumSize(new Dimension(480, 420));
        setLocationRelativeTo(null);
    }

    /** Crear: pide el nombre y abre un torneo vacío. */
    private void crear() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre del torneo:", NOMBRE_POR_DEFECTO);
        if (nombre == null) return;   // canceló
        archivo.nuevo(nombre.trim().isEmpty() ? NOMBRE_POR_DEFECTO : nombre.trim());
        abrirVentana();
    }

    /** Abrir: busca entre los torneos guardados y carga el elegido. */
    private void abrir() {
        try {
            new DialogoTorneos(this, archivo, this::cargar, () -> { }).setVisible(true);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo consultar",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean cargar(int id) {
        try {
            archivo.abrir(id);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo abrir el torneo",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        abrirVentana();
        return true;
    }

    private void abrirVentana() {
        if (ventana == null) {
            ventana = new VentanaPrincipal(controlador, archivo, () -> setVisible(true));
        }
        ventana.mostrarTorneoActual();
        ventana.setVisible(true);
        setVisible(false);
    }

    /** Arranca el programa. Es el único lugar donde se elige el aspecto visual (Look and Feel). */
    public static void iniciar() {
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
            new PantallaInicio().setVisible(true);
        });
    }

    public static void main(String[] args) {
        iniciar();
    }
}
