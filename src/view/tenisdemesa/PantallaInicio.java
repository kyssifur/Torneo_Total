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
 *
 * Si se abre desde el menú principal (Main) NO cierra el programa: solo se cierra a sí misma
 * y Main vuelve a mostrar el menú. Solo cuando se ejecuta el módulo por separado cierra todo.
 */
public class PantallaInicio extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String NOMBRE_POR_DEFECTO = "Torneo de Tenis de Mesa";

    private final transient TenisDeMesaController controlador = new TenisDeMesaController();
    private final transient ArchivoTorneoController archivo;
    private final boolean independiente;
    private VentanaPrincipal ventana;

    /** Uso desde el menú principal (Main): al salir solo se cierra esta ventana. */
    public PantallaInicio() {
        this(false);
    }

    /** @param independiente true solo si el módulo se ejecuta por separado (cierra todo el programa al salir) */
    public PantallaInicio(boolean independiente) {
        super("Torneo de Tenis de Mesa");
        this.independiente = independiente;
        this.archivo = new ArchivoTorneoController(controlador, new RepositorioTorneoTTCsv());
        setDefaultCloseOperation(independiente ? EXIT_ON_CLOSE : DISPOSE_ON_CLOSE);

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
        JButton btnSalir = Estilo.boton(independiente ? "Salir" : "Volver al menú", Estilo.GRIS);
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
        btnSalir.addActionListener(e -> salir());

        fondo.add(tarjeta);
        setContentPane(fondo);
        getRootPane().setDefaultButton(btnCrear);
        setSize(560, 460);
        setMinimumSize(new Dimension(480, 420));
        setLocationRelativeTo(null);
    }

    private void salir() {
        if (independiente) {
            System.exit(0);
        } else {
            dispose();   // Main detecta windowClosed y vuelve al menú
        }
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
            // Embebido: al cerrar la ventana de trabajo también se cierra esta pantalla y Main vuelve al menú.
            ventana = new VentanaPrincipal(controlador, archivo, () -> setVisible(true),
                independiente ? null : this::dispose);
        }
        ventana.mostrarTorneoActual();
        ventana.setVisible(true);
        setVisible(false);
    }

    /** Arranca el programa por separado. Es el único lugar donde se elige el aspecto visual (Look and Feel). */
    public static void iniciar() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
            } catch (Exception sinFlatLaf) {
                try {
                    for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                        if ("Nimbus".equals(info.getName())) {
                            UIManager.setLookAndFeel(info.getClassName());
                            break;
                        }
                    }
                } catch (Exception ignorada) {
                    // se usa el aspecto por defecto
                }
            }
            new PantallaInicio(true).setVisible(true);
        });
    }

    public static void main(String[] args) {
        iniciar();
    }
}