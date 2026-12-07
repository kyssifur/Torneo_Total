package view.futbol;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import controller.FutbolController;
import view.comun.Estilo;

/**
 * Panel principal del modulo de futbol.
 * Es un JPanel, no una ventana: asi el Main general lo puede meter en su propio
 * JFrame o en una pestaña junto a basquet, voley y tenis de mesa.
 */
public class PanelFutbol extends JPanel {

    private final FutbolController controller;
    private final JLabel lblTorneo = new JLabel();
    private final JButton btnGuardarComo = Estilo.botonCompacto("Guardar como…", Estilo.VERDE);
    private final JButton btnAbrir = Estilo.botonCompacto("Abrir…", Estilo.AZUL_UNSA);
    private final JButton btnNuevo = Estilo.botonCompacto("Nuevo torneo", Estilo.GRANATE);
    private final JButton btnEjemplo = Estilo.botonCompacto("Cargar datos de ejemplo", Estilo.GRIS);
    private final PanelEquipos panelEquipos;
    private final PanelPartidos panelPartidos;
    private final PanelTabla panelTabla;
    private final PanelGoleadores panelGoleadores;
    private final JTabbedPane pestanas = new JTabbedPane();

    public PanelFutbol() {
        this(new FutbolController());
    }

    public PanelFutbol(FutbolController controller) {
        this.controller = controller;
        this.panelEquipos = new PanelEquipos(controller);
        this.panelPartidos = new PanelPartidos(controller);
        this.panelTabla = new PanelTabla(controller);
        this.panelGoleadores = new PanelGoleadores(controller);

        setLayout(new BorderLayout());
        setBackground(Estilo.FONDO);
        setPreferredSize(new Dimension(1000, 640));
        add(crearBarraSuperior(), BorderLayout.NORTH);

        pestanas.setFont(new Font("SansSerif", Font.BOLD, 14));
        pestanas.addTab("Equipos y jugadores", panelEquipos);
        pestanas.addTab("Partidos y resultados", panelPartidos);
        pestanas.addTab("Tabla de posiciones", panelTabla);
        pestanas.addTab("Goleadores", panelGoleadores);
        pestanas.addChangeListener(e -> refrescarSeleccionada());
        add(pestanas, BorderLayout.CENTER);

        refrescarTodo();
        if (controller.getErrorCarga() != null) {
            UiUtil.aviso(this, new IllegalStateException(controller.getErrorCarga()));
        }
    }

    private JPanel crearBarraSuperior() {
        lblTorneo.setFont(Estilo.TITULO);
        lblTorneo.setForeground(Color.WHITE);

        btnGuardarComo.addActionListener(e -> guardarComo());
        btnAbrir.addActionListener(e -> abrirGuardado());
        btnNuevo.addActionListener(e -> nuevoTorneo());
        btnEjemplo.addActionListener(e -> cargarEjemplo());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        botones.setOpaque(false);
        botones.add(btnGuardarComo);
        botones.add(btnAbrir);
        botones.add(btnEjemplo);
        botones.add(btnNuevo);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Estilo.GRANATE);
        barra.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        barra.add(lblTorneo, BorderLayout.WEST);
        barra.add(botones, BorderLayout.EAST);

        JPanel franja = new JPanel();
        franja.setBackground(Estilo.AZUL_UNSA);
        franja.setPreferredSize(new Dimension(1, 4));

        JPanel conFranja = new JPanel(new BorderLayout());
        conFranja.add(barra, BorderLayout.CENTER);
        conFranja.add(franja, BorderLayout.SOUTH);
        return conFranja;
    }

    private void nuevoTorneo() {
        String nombre = JOptionPane.showInputDialog(this,
                "Nombre del nuevo torneo (se perderán los datos actuales\n"
                + "si no los guardaste antes con «Guardar como…»):",
                "Nuevo torneo", JOptionPane.QUESTION_MESSAGE);
        if (nombre == null) {
            return; // cancelado
        }
        try {
            controller.nuevoTorneo(nombre);
            refrescarTodo();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiUtil.aviso(this, ex);
        }
    }

    private void cargarEjemplo() {
        try {
            controller.cargarDatosEjemplo();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiUtil.aviso(this, ex);
        }
        refrescarTodo();
    }

    private void guardarComo() {
        String nombre = (String) JOptionPane.showInputDialog(this,
                "Nombre con el que se guardará este torneo:", "Guardar como",
                JOptionPane.QUESTION_MESSAGE, null, null, controller.getNombreTorneo());
        if (nombre == null) {
            return; // cancelado
        }
        try {
            if (controller.existeGuardado(nombre)) {
                int op = JOptionPane.showConfirmDialog(this,
                        "Ya existe un torneo guardado con ese nombre.\n¿Quieres sobrescribirlo?",
                        "Sobrescribir", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (op != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            controller.guardarComo(nombre);
            JOptionPane.showMessageDialog(this, "Torneo guardado como \"" + nombre.trim() + "\".",
                    "Guardar como", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiUtil.aviso(this, ex);
        }
    }

    private void abrirGuardado() {
        try {
            List<String> guardados = controller.listarGuardados();
            if (guardados.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Todavía no hay torneos guardados.\n"
                        + "Usa «Guardar como…» para crear el primero.",
                        "Abrir torneo", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JComboBox<String> combo = new JComboBox<>(guardados.toArray(new String[0]));
            int op = JOptionPane.showConfirmDialog(this, combo,
                    "Elige el torneo a abrir (el torneo actual se reemplaza)",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (op != JOptionPane.OK_OPTION) {
                return;
            }
            controller.abrirGuardado((String) combo.getSelectedItem());
            refrescarTodo();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiUtil.aviso(this, ex);
        }
    }

    /** Recarga todas las pestañas desde el controlador. */
    public void refrescarTodo() {
        lblTorneo.setText(controller.getNombreTorneo());
        // El ejemplo solo tiene sentido en un torneo vacio (evita el error de nombres repetidos).
        boolean vacio = controller.getEquipos().isEmpty();
        btnEjemplo.setEnabled(vacio);
        btnEjemplo.setToolTipText(vacio ? null : "Solo se puede cargar en un torneo sin equipos");
        panelEquipos.refrescar();
        panelPartidos.refrescar();
        panelTabla.refrescar();
        panelGoleadores.refrescar();
    }

    /** Al cambiar de pestaña se recarga solo la que se va a mostrar. */
    private void refrescarSeleccionada() {
        switch (pestanas.getSelectedIndex()) {
            case 0:
                panelEquipos.refrescar();
                break;
            case 1:
                panelPartidos.refrescar();
                break;
            case 2:
                panelTabla.refrescar();
                break;
            default:
                panelGoleadores.refrescar();
                break;
        }
    }
}