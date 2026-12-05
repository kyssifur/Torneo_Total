package view.voley;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import controller.VoleyController;

public class VentanaVoley extends JFrame {
    private static final int ANCHO = 820;
    private static final int ALTO = 520;
    private VoleyController controller;

    private JButton btnNavInicio;
    private JButton btnNavEquipos;
    private JButton btnNavLlaves;
    private JButton btnNavPartidos;

    private JPanel panelCentro;
    private JPanel panelInicio;
    private JPanel panelEquipos;
    private JPanel panelLlaves;
    private JPanel panelPartidos;

    private JTextField txtNombre;
    private JTextField txtRanking;
    private JTextField txtFuerza;
    private JButton btnRegistrar;
    private JButton btnBuscar;
    private JTextArea areaEquipos;

    private JButton btnGenerarLlaves;
    private JButton btnGuardar;
    private JTextArea areaLlaves;

    private JTextField txtNumPartido;
    private JTextField txtSetsA;
    private JTextField txtSetsB;
    private JButton btnRegistrarMarcador;
    private JTextArea areaPartidos;

    private JLabel lblEstado;

    public VentanaVoley() {
        this.controller = new VoleyController();
        setTitle("Torneo de Vóley");
        setSize(ANCHO, ALTO);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        createContents();
        areaEquipos.setText(controller.verEquipos());
        setVisible(true);
    }

    private void createContents() {
        JPanel panelEncabezado = new JPanel(new BorderLayout());

        JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTitulo.setBackground(Color.WHITE);
        JLabel lblTitulo = new JLabel("TORNEO DE VÓLEY （￣︶￣）↗");
        lblTitulo.setForeground(Color.BLUE);
        panelTitulo.add(lblTitulo);

        JPanel panelMenu = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelMenu.setBackground(Color.LIGHT_GRAY);
        btnNavInicio = new JButton("Inicio");
        btnNavEquipos = new JButton("Equipos");
        btnNavLlaves = new JButton("Llaves");
        btnNavPartidos = new JButton("Partidos");
        panelMenu.add(btnNavInicio);
        panelMenu.add(btnNavEquipos);
        panelMenu.add(btnNavLlaves);
        panelMenu.add(btnNavPartidos);

        panelEncabezado.add(panelTitulo, BorderLayout.NORTH);
        panelEncabezado.add(panelMenu, BorderLayout.SOUTH);
        add(panelEncabezado, BorderLayout.NORTH);

        crearPanelInicio();
        crearPanelEquipos();
        crearPanelLlaves();
        crearPanelPartidos();

        panelCentro = new JPanel(new BorderLayout());
        panelCentro.add(panelEquipos, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBackground(Color.LIGHT_GRAY);
        lblEstado = new JLabel("Sistema listo");
        JLabel lblArchivo = new JLabel("Datos guardados en " + controller.getRutaArchivo());
        panelInferior.add(lblEstado, BorderLayout.WEST);
        panelInferior.add(lblArchivo, BorderLayout.EAST);
        add(panelInferior, BorderLayout.SOUTH);

        Listener oyente = new Listener();
        btnNavInicio.addActionListener(oyente);
        btnNavEquipos.addActionListener(oyente);
        btnNavLlaves.addActionListener(oyente);
        btnNavPartidos.addActionListener(oyente);
        btnRegistrar.addActionListener(oyente);
        btnBuscar.addActionListener(oyente);
        btnGenerarLlaves.addActionListener(oyente);
        btnGuardar.addActionListener(oyente);
        btnRegistrarMarcador.addActionListener(oyente);
    }

    private void crearPanelInicio() {
        panelInicio = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelInicio.add(new JLabel("Bienvenido al sistema de gestión del Torneo de Vóley UNSA"));
    }

    private void crearPanelEquipos() {
        panelEquipos = new JPanel(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 8));
        panelForm.add(new JLabel("Nombre del equipo:"));
        txtNombre = new JTextField();
        panelForm.add(txtNombre);

        panelForm.add(new JLabel("Ranking:"));
        txtRanking = new JTextField();
        panelForm.add(txtRanking);

        panelForm.add(new JLabel("Nivel de fuerza:"));
        txtFuerza = new JTextField();
        panelForm.add(txtFuerza);

        btnRegistrar = new JButton("Registrar equipo");
        btnBuscar = new JButton("Buscar equipo");
        panelForm.add(btnRegistrar);
        panelForm.add(btnBuscar);

        JPanel panelRegistros = new JPanel(new BorderLayout());
        panelRegistros.add(new JLabel("Registros:"), BorderLayout.NORTH);
        areaEquipos = new JTextArea();
        areaEquipos.setEditable(false);
        panelRegistros.add(areaEquipos, BorderLayout.CENTER);

        panelEquipos.add(panelForm, BorderLayout.NORTH);
        panelEquipos.add(panelRegistros, BorderLayout.CENTER);
    }

    private void crearPanelLlaves() {
        panelLlaves = new JPanel(new BorderLayout(10, 10));

        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 10, 8));
        btnGenerarLlaves = new JButton("Generar llaves (Aleatorio)");
        btnGuardar = new JButton("Guardar datos en archivo");
        panelBotones.add(btnGenerarLlaves);
        panelBotones.add(btnGuardar);

        JPanel panelRegistros = new JPanel(new BorderLayout());
        panelRegistros.add(new JLabel("Llaves generadas:"), BorderLayout.NORTH);
        areaLlaves = new JTextArea();
        areaLlaves.setEditable(false);
        panelRegistros.add(areaLlaves, BorderLayout.CENTER);

        panelLlaves.add(panelBotones, BorderLayout.NORTH);
        panelLlaves.add(panelRegistros, BorderLayout.CENTER);
    }

    private void crearPanelPartidos() {
        panelPartidos = new JPanel(new BorderLayout(10, 10));

        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 8));
        panelForm.add(new JLabel("N° de partido (ver Llaves):"));
        txtNumPartido = new JTextField();
        panelForm.add(txtNumPartido);

        panelForm.add(new JLabel("Sets Equipo A (0 - 3):"));
        txtSetsA = new JTextField();
        panelForm.add(txtSetsA);

        panelForm.add(new JLabel("Sets Equipo B (0 - 3):"));
        txtSetsB = new JTextField();
        panelForm.add(txtSetsB);

        btnRegistrarMarcador = new JButton("Registrar marcador");
        panelForm.add(btnRegistrarMarcador);
        panelForm.add(new JLabel(""));

        JPanel panelRegistros = new JPanel(new BorderLayout());
        panelRegistros.add(new JLabel("Resultados de partidos:"), BorderLayout.NORTH);
        areaPartidos = new JTextArea();
        areaPartidos.setEditable(false);
        panelRegistros.add(areaPartidos, BorderLayout.CENTER);

        panelPartidos.add(panelForm, BorderLayout.NORTH);
        panelPartidos.add(panelRegistros, BorderLayout.CENTER);
    }

    private void cambiarPanel(JPanel nuevoPanel) {
        panelCentro.removeAll();
        panelCentro.add(nuevoPanel, BorderLayout.CENTER);
        panelCentro.revalidate();
        panelCentro.repaint();
    }

    private class Listener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == btnNavInicio) {
                cambiarPanel(panelInicio);
            } else if (e.getSource() == btnNavEquipos) {
                areaEquipos.setText(controller.verEquipos());
                cambiarPanel(panelEquipos);
            } else if (e.getSource() == btnNavLlaves) {
                areaLlaves.setText(controller.verLlaves());
                cambiarPanel(panelLlaves);
            } else if (e.getSource() == btnNavPartidos) {
                areaPartidos.setText(controller.verLlaves());
                cambiarPanel(panelPartidos);
            } else if (e.getSource() == btnRegistrar) {
                String res = controller.registrarEquipo(
                    txtNombre.getText(),
                    txtRanking.getText(),
                    txtFuerza.getText()
                );
                if (res.equals("OK")) {
                    txtNombre.setText("");
                    txtRanking.setText("");
                    txtFuerza.setText("");
                    areaEquipos.setText(controller.verEquipos());
                    lblEstado.setText("Equipo registrado y guardado en archivo");
                    JOptionPane.showMessageDialog(null, "Equipo registrado con éxito");
                } else {
                    JOptionPane.showMessageDialog(null, res);
                }
            } else if (e.getSource() == btnBuscar) {
                String res = controller.buscarEquipo(txtNombre.getText());
                JOptionPane.showMessageDialog(null, res);
            } else if (e.getSource() == btnGenerarLlaves) {
                String res = controller.generarLlaves();
                if (res.equals("OK")) {
                    areaLlaves.setText(controller.verLlaves());
                    areaPartidos.setText(controller.verLlaves());
                    lblEstado.setText("Llaves generadas correctamente");
                } else {
                    JOptionPane.showMessageDialog(null, res);
                }
            } else if (e.getSource() == btnGuardar) {
                controller.guardarDatos();
                lblEstado.setText("Datos guardados en " + controller.getRutaArchivo());
                JOptionPane.showMessageDialog(null, "Datos guardados correctamente.");
            } else if (e.getSource() == btnRegistrarMarcador) {
                String res = controller.registrarMarcador(
                    txtNumPartido.getText(),
                    txtSetsA.getText(),
                    txtSetsB.getText()
                );
                if (res.equals("OK")) {
                    txtNumPartido.setText("");
                    txtSetsA.setText("");
                    txtSetsB.setText("");
                    areaLlaves.setText(controller.verLlaves());
                    areaPartidos.setText(controller.verLlaves());
                    lblEstado.setText("Marcador actualizado");
                    JOptionPane.showMessageDialog(null, "Marcador registrado con éxito");
                } else {
                    JOptionPane.showMessageDialog(null, res);
                }
            }
        }
    }

    public static void main(String[] args) {
        new VentanaVoley();
    }
}