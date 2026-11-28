package view.voley;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import controller.VoleyController;

public class VentanaVoley extends JFrame {
    private static final int ANCHO = 900;
    private static final int ALTO = 580;
    private VoleyController controller;

    private JTextField txtNombre;
    private JTextField txtRanking;
    private JTextField txtFuerza;
    private JButton btnRegistrar;
    private JButton btnBuscar;
    private DefaultTableModel modeloEquipos;
    private JTable tablaEquipos;

    private JButton btnGenerarLlaves;
    private JButton btnGuardar;
    private DefaultTableModel modeloLlaves;
    private JTable tablaLlaves;

    private JTextField txtNumPartido;
    private JTextField txtSetsA;
    private JTextField txtSetsB;
    private JButton btnRegistrarMarcador;
    private DefaultTableModel modeloPartidos;
    private JTable tablaPartidos;

    private JLabel lblEstado;

    public VentanaVoley() {
        this.controller = new VoleyController();
        setTitle("Torneo de Vóley - Java Swing / POO");
        setSize(ANCHO, ALTO);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        createContents();
        actualizarTablaEquipos();
        setVisible(true);
    }

    private void createContents() {
        JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        panelTitulo.setBackground(Color.WHITE);
        JLabel lblTitulo = new JLabel("TORNEO DE VÓLEY  |  Gestión de campeonato");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(20, 45, 90));
        panelTitulo.add(lblTitulo);
        add(panelTitulo, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Inicio", crearPanelInicio());
        pestanas.addTab("Equipos", crearPanelEquipos());
        pestanas.addTab("Llaves", crearPanelLlaves());
        pestanas.addTab("Partidos", crearPanelPartidos());
        pestanas.setSelectedIndex(1);
        add(pestanas, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBorder(new EmptyBorder(6, 12, 6, 12));
        lblEstado = new JLabel("Sistema listo");
        JLabel lblArchivo = new JLabel("Los datos se guardan localmente en " + controller.getRutaArchivo());
        lblArchivo.setForeground(Color.GRAY);
        panelInferior.add(lblEstado, BorderLayout.WEST);
        panelInferior.add(lblArchivo, BorderLayout.EAST);
        add(panelInferior, BorderLayout.SOUTH);

        Listener oyente = new Listener();
        btnRegistrar.addActionListener(oyente);
        btnBuscar.addActionListener(oyente);
        btnGenerarLlaves.addActionListener(oyente);
        btnGuardar.addActionListener(oyente);
        btnRegistrarMarcador.addActionListener(oyente);
    }

    private JPanel crearPanelInicio() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));
        JLabel lblInfo = new JLabel("Bienvenido al sistema de gestión del Torneo de Vóley UNSA 2026.");
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 15));
        panel.add(lblInfo, BorderLayout.NORTH);
        return panel;
    }

    private JPanel crearPanelEquipos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 8));
        panelForm.add(new JLabel("Nombre del equipo"));
        txtNombre = new JTextField();
        panelForm.add(txtNombre);

        panelForm.add(new JLabel("Ranking"));
        txtRanking = new JTextField();
        panelForm.add(txtRanking);

        panelForm.add(new JLabel("Nivel de fuerza"));
        txtFuerza = new JTextField();
        panelForm.add(txtFuerza);

        btnRegistrar = new JButton("Registrar equipo");
        btnBuscar = new JButton("Buscar equipo");
        panelForm.add(btnRegistrar);
        panelForm.add(btnBuscar);

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBorder(new TitledBorder("Registros"));
        String[] columnas = {"Nombre", "Ranking", "Fuerza"};
        modeloEquipos = new DefaultTableModel(columnas, 0);
        tablaEquipos = new JTable(modeloEquipos);
        panelTabla.add(new JScrollPane(tablaEquipos), BorderLayout.CENTER);

        panel.add(panelForm, BorderLayout.NORTH);
        panel.add(panelTabla, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelLlaves() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 10, 8));
        btnGenerarLlaves = new JButton("Generar llaves (Aleatorio)");
        btnGuardar = new JButton("Guardar datos en archivo");
        panelBotones.add(btnGenerarLlaves);
        panelBotones.add(btnGuardar);

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBorder(new TitledBorder("Llaves generadas"));
        String[] columnas = {"N°", "Equipo A", "Equipo B", "Sets", "Ganador"};
        modeloLlaves = new DefaultTableModel(columnas, 0);
        tablaLlaves = new JTable(modeloLlaves);
        panelTabla.add(new JScrollPane(tablaLlaves), BorderLayout.CENTER);

        panel.add(panelBotones, BorderLayout.NORTH);
        panel.add(panelTabla, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelPartidos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelForm = new JPanel(new GridLayout(4, 2, 10, 8));
        panelForm.add(new JLabel("N° de partido (ver pestaña Llaves)"));
        txtNumPartido = new JTextField();
        panelForm.add(txtNumPartido);

        panelForm.add(new JLabel("Sets Equipo A (0 - 3)"));
        txtSetsA = new JTextField();
        panelForm.add(txtSetsA);

        panelForm.add(new JLabel("Sets Equipo B (0 - 3)"));
        txtSetsB = new JTextField();
        panelForm.add(txtSetsB);

        btnRegistrarMarcador = new JButton("Registrar marcador");
        panelForm.add(btnRegistrarMarcador);
        panelForm.add(new JLabel(""));

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBorder(new TitledBorder("Resultados de partidos"));
        String[] columnas = {"N°", "Equipo A", "Equipo B", "Sets", "Ganador"};
        modeloPartidos = new DefaultTableModel(columnas, 0);
        tablaPartidos = new JTable(modeloPartidos);
        panelTabla.add(new JScrollPane(tablaPartidos), BorderLayout.CENTER);

        panel.add(panelForm, BorderLayout.NORTH);
        panel.add(panelTabla, BorderLayout.CENTER);
        return panel;
    }

    private void actualizarTablaEquipos() {
        modeloEquipos.setRowCount(0);
        ArrayList<String[]> filas = controller.obtenerFilasEquipos();
        for (int i = 0; i < filas.size(); i++) {
            modeloEquipos.addRow(filas.get(i));
        }
    }

    private void actualizarTablasLlaves() {
        modeloLlaves.setRowCount(0);
        modeloPartidos.setRowCount(0);
        ArrayList<String[]> filas = controller.obtenerFilasLlaves();
        for (int i = 0; i < filas.size(); i++) {
            modeloLlaves.addRow(filas.get(i));
            modeloPartidos.addRow(filas.get(i));
        }
    }

    private class Listener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            if (e.getSource() == btnRegistrar) {
                String res = controller.registrarEquipo(
                    txtNombre.getText(),
                    txtRanking.getText(),
                    txtFuerza.getText()
                );
                if (res.equals("OK")) {
                    txtNombre.setText("");
                    txtRanking.setText("");
                    txtFuerza.setText("");
                    actualizarTablaEquipos();
                    lblEstado.setText("Equipo registrado y guardado en archivo");
                    JOptionPane.showMessageDialog(null, "Equipo registrado con éxito.");
                } else {
                    JOptionPane.showMessageDialog(null, res);
                }
            } else if (e.getSource() == btnBuscar) {
                String res = controller.buscarEquipo(txtNombre.getText());
                JOptionPane.showMessageDialog(null, res);
            } else if (e.getSource() == btnGenerarLlaves) {
                String res = controller.generarLlaves();
                if (res.equals("OK")) {
                    actualizarTablasLlaves();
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
                    actualizarTablasLlaves();
                    lblEstado.setText("Marcador actualizado");
                    JOptionPane.showMessageDialog(null, "Marcador registrado con éxito.");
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