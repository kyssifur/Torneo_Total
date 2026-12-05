package view.voley;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import controller.VoleyController;

public class VentanaVoley extends JFrame {
    private static final int ANCHO = 900;
    private static final int ALTO = 580;
    private VoleyController controller;

    private Color guindaOscuro = new Color(88, 12, 31);
    private Color guindaMedio = new Color(122, 22, 47);
    private Color guindaBoton = new Color(138, 21, 56);
    private Color naranjaActivo = new Color(245, 130, 32);
    private Color doradoTexto = new Color(245, 176, 65);
    private Color fondoCrema = new Color(252, 245, 238);
    private Color verdeAccion = new Color(0, 158, 73);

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
    private JButton btnSimularPartido;
    private JButton btnSimularTodos;
    private JTextArea areaPartidos;

    private JLabel lblEstado;

    public VentanaVoley() {
        this.controller = new VoleyController();
        setTitle("Torneo de Vóley - UNSA");
        setSize(ANCHO, ALTO);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        createContents();
        areaEquipos.setText(controller.verEquipos());
        areaLlaves.setText(controller.verLlaves());
        areaPartidos.setText(controller.verLlaves());
        marcarBotonActivo(btnNavEquipos);
        setVisible(true);
    }

    private void createContents() {
        JPanel panelEncabezado = new JPanel(new BorderLayout());

        JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        panelTitulo.setBackground(guindaOscuro);
        JLabel lblTitulo = new JLabel("TORNEO DE VÓLEY");
        lblTitulo.setForeground(Color.WHITE);
        JLabel lblSubtitulo = new JLabel("|  Gestión de campeonato");
        lblSubtitulo.setForeground(doradoTexto);
        panelTitulo.add(lblTitulo);
        panelTitulo.add(lblSubtitulo);

        JPanel panelMenu = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        panelMenu.setBackground(guindaMedio);
        btnNavInicio = new JButton("Inicio");
        btnNavEquipos = new JButton("Equipos");
        btnNavLlaves = new JButton("Llaves");
        btnNavPartidos = new JButton("Partidos");
        btnNavInicio.setForeground(Color.WHITE);
        btnNavEquipos.setForeground(Color.WHITE);
        btnNavLlaves.setForeground(Color.WHITE);
        btnNavPartidos.setForeground(Color.WHITE);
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

        JPanel contenedorPrincipal = new JPanel(new BorderLayout());
        contenedorPrincipal.setBackground(fondoCrema);

        JPanel margenNorte = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        margenNorte.setBackground(fondoCrema);
        JPanel margenSur = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        margenSur.setBackground(fondoCrema);
        JPanel margenOeste = new JPanel(new FlowLayout(FlowLayout.CENTER, 35, 0));
        margenOeste.setBackground(fondoCrema);
        JPanel margenEste = new JPanel(new FlowLayout(FlowLayout.CENTER, 35, 0));
        margenEste.setBackground(fondoCrema);

        panelCentro = new JPanel(new BorderLayout());
        panelCentro.setBackground(fondoCrema);
        panelCentro.add(panelEquipos, BorderLayout.CENTER);

        contenedorPrincipal.add(margenNorte, BorderLayout.NORTH);
        contenedorPrincipal.add(margenSur, BorderLayout.SOUTH);
        contenedorPrincipal.add(margenOeste, BorderLayout.WEST);
        contenedorPrincipal.add(margenEste, BorderLayout.EAST);
        contenedorPrincipal.add(panelCentro, BorderLayout.CENTER);
        add(contenedorPrincipal, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBackground(guindaOscuro);

        JPanel panelEstadoIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 6));
        panelEstadoIzq.setBackground(guindaOscuro);
        lblEstado = new JLabel("Sistema listo");
        lblEstado.setForeground(Color.WHITE);
        panelEstadoIzq.add(lblEstado);

        JPanel panelEstadoDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 6));
        panelEstadoDer.setBackground(guindaOscuro);
        JLabel lblArchivo = new JLabel("Datos guardados en " + controller.getRutaArchivo());
        lblArchivo.setForeground(fondoCrema);
        panelEstadoDer.add(lblArchivo);

        panelInferior.add(panelEstadoIzq, BorderLayout.WEST);
        panelInferior.add(panelEstadoDer, BorderLayout.EAST);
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
        btnSimularPartido.addActionListener(oyente);
        btnSimularTodos.addActionListener(oyente);
    }

    private void crearPanelInicio() {
        panelInicio = new JPanel(new GridLayout(3, 1, 0, 10));
        panelInicio.setBackground(fondoCrema);
        JLabel lbl1 = new JLabel("Bienvenido al sistema de gestión del Torneo de Vóley UNSA 2026.");
        lbl1.setForeground(guindaOscuro);
        JLabel lbl2 = new JLabel("1. Registra tus equipos en la pestaña Equipos (se guardan en voley.csv).");
        lbl2.setForeground(guindaMedio);
        JLabel lbl3 = new JLabel("2. Sortea cruces en Llaves y simula o registra resultados en Partidos.");
        lbl3.setForeground(guindaMedio);
        panelInicio.add(lbl1);
        panelInicio.add(lbl2);
        panelInicio.add(lbl3);
    }

    private void crearPanelEquipos() {
        panelEquipos = new JPanel(new BorderLayout(0, 16));
        panelEquipos.setBackground(fondoCrema);

        JPanel panelForm = new JPanel(new GridLayout(4, 2, 16, 12));
        panelForm.setBackground(fondoCrema);

        JLabel lblNombre = new JLabel("Nombre del equipo:");
        lblNombre.setForeground(guindaOscuro);
        panelForm.add(lblNombre);
        txtNombre = new JTextField();
        txtNombre.setBackground(Color.WHITE);
        panelForm.add(txtNombre);

        JLabel lblRanking = new JLabel("Ranking:");
        lblRanking.setForeground(guindaOscuro);
        panelForm.add(lblRanking);
        txtRanking = new JTextField();
        txtRanking.setBackground(Color.WHITE);
        panelForm.add(txtRanking);

        JLabel lblFuerza = new JLabel("Nivel de fuerza:");
        lblFuerza.setForeground(guindaOscuro);
        panelForm.add(lblFuerza);
        txtFuerza = new JTextField();
        txtFuerza.setBackground(Color.WHITE);
        panelForm.add(txtFuerza);

        btnRegistrar = new JButton("Registrar equipo");
        btnRegistrar.setBackground(verdeAccion);
        btnRegistrar.setForeground(Color.WHITE);
        btnBuscar = new JButton("Buscar equipo");
        btnBuscar.setBackground(guindaBoton);
        btnBuscar.setForeground(Color.WHITE);
        panelForm.add(btnRegistrar);
        panelForm.add(btnBuscar);

        JPanel panelRegistros = new JPanel(new BorderLayout(0, 6));
        panelRegistros.setBackground(fondoCrema);
        JLabel lblReg = new JLabel("Registros:");
        lblReg.setForeground(guindaOscuro);
        panelRegistros.add(lblReg, BorderLayout.NORTH);
        areaEquipos = new JTextArea();
        areaEquipos.setEditable(false);
        areaEquipos.setBackground(Color.WHITE);
        panelRegistros.add(areaEquipos, BorderLayout.CENTER);

        panelEquipos.add(panelForm, BorderLayout.NORTH);
        panelEquipos.add(panelRegistros, BorderLayout.CENTER);
    }

    private void crearPanelLlaves() {
        panelLlaves = new JPanel(new BorderLayout(0, 16));
        panelLlaves.setBackground(fondoCrema);

        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 16, 10));
        panelBotones.setBackground(fondoCrema);
        btnGenerarLlaves = new JButton("Generar llaves (Aleatorio)");
        btnGenerarLlaves.setBackground(verdeAccion);
        btnGenerarLlaves.setForeground(Color.WHITE);
        btnGuardar = new JButton("Guardar datos en archivo");
        btnGuardar.setBackground(guindaBoton);
        btnGuardar.setForeground(Color.WHITE);
        panelBotones.add(btnGenerarLlaves);
        panelBotones.add(btnGuardar);

        JPanel panelRegistros = new JPanel(new BorderLayout(0, 6));
        panelRegistros.setBackground(fondoCrema);
        JLabel lblReg = new JLabel("Llaves generadas:");
        lblReg.setForeground(guindaOscuro);
        panelRegistros.add(lblReg, BorderLayout.NORTH);
        areaLlaves = new JTextArea();
        areaLlaves.setEditable(false);
        areaLlaves.setBackground(Color.WHITE);
        panelRegistros.add(areaLlaves, BorderLayout.CENTER);

        panelLlaves.add(panelBotones, BorderLayout.NORTH);
        panelLlaves.add(panelRegistros, BorderLayout.CENTER);
    }

    private void crearPanelPartidos() {
        panelPartidos = new JPanel(new BorderLayout(0, 16));
        panelPartidos.setBackground(fondoCrema);

        JPanel panelSuperior = new JPanel(new BorderLayout(0, 10));
        panelSuperior.setBackground(fondoCrema);

        JPanel panelForm = new JPanel(new GridLayout(3, 2, 16, 10));
        panelForm.setBackground(fondoCrema);

        JLabel lblNum = new JLabel("N° de partido (ver Llaves):");
        lblNum.setForeground(guindaOscuro);
        panelForm.add(lblNum);
        txtNumPartido = new JTextField();
        txtNumPartido.setBackground(Color.WHITE);
        panelForm.add(txtNumPartido);

        JLabel lblSetsA = new JLabel("Sets Equipo A (0 - 3, solo manual):");
        lblSetsA.setForeground(guindaOscuro);
        panelForm.add(lblSetsA);
        txtSetsA = new JTextField();
        txtSetsA.setBackground(Color.WHITE);
        panelForm.add(txtSetsA);

        JLabel lblSetsB = new JLabel("Sets Equipo B (0 - 3, solo manual):");
        lblSetsB.setForeground(guindaOscuro);
        panelForm.add(lblSetsB);
        txtSetsB = new JTextField();
        txtSetsB.setBackground(Color.WHITE);
        panelForm.add(txtSetsB);

        JPanel panelBotones = new JPanel(new GridLayout(1, 3, 12, 8));
        panelBotones.setBackground(fondoCrema);
        btnSimularPartido = new JButton("Simular partido");
        btnSimularPartido.setBackground(naranjaActivo);
        btnSimularPartido.setForeground(Color.WHITE);
        btnSimularTodos = new JButton("Simular todos");
        btnSimularTodos.setBackground(guindaBoton);
        btnSimularTodos.setForeground(Color.WHITE);
        btnRegistrarMarcador = new JButton("Registrar manual");
        btnRegistrarMarcador.setBackground(verdeAccion);
        btnRegistrarMarcador.setForeground(Color.WHITE);
        panelBotones.add(btnSimularPartido);
        panelBotones.add(btnSimularTodos);
        panelBotones.add(btnRegistrarMarcador);

        panelSuperior.add(panelForm, BorderLayout.NORTH);
        panelSuperior.add(panelBotones, BorderLayout.SOUTH);

        JPanel panelRegistros = new JPanel(new BorderLayout(0, 6));
        panelRegistros.setBackground(fondoCrema);
        JLabel lblReg = new JLabel("Resultados de partidos:");
        lblReg.setForeground(guindaOscuro);
        panelRegistros.add(lblReg, BorderLayout.NORTH);
        areaPartidos = new JTextArea();
        areaPartidos.setEditable(false);
        areaPartidos.setBackground(Color.WHITE);
        panelRegistros.add(areaPartidos, BorderLayout.CENTER);

        panelPartidos.add(panelSuperior, BorderLayout.NORTH);
        panelPartidos.add(panelRegistros, BorderLayout.CENTER);
    }

    private void marcarBotonActivo(JButton activo) {
        btnNavInicio.setBackground(guindaMedio);
        btnNavEquipos.setBackground(guindaMedio);
        btnNavLlaves.setBackground(guindaMedio);
        btnNavPartidos.setBackground(guindaMedio);
        activo.setBackground(naranjaActivo);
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
                marcarBotonActivo(btnNavInicio);
                cambiarPanel(panelInicio);
            } else if (e.getSource() == btnNavEquipos) {
                marcarBotonActivo(btnNavEquipos);
                areaEquipos.setText(controller.verEquipos());
                cambiarPanel(panelEquipos);
            } else if (e.getSource() == btnNavLlaves) {
                marcarBotonActivo(btnNavLlaves);
                areaLlaves.setText(controller.verLlaves());
                cambiarPanel(panelLlaves);
            } else if (e.getSource() == btnNavPartidos) {
                marcarBotonActivo(btnNavPartidos);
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
            } else if (e.getSource() == btnSimularPartido) {
                String res = controller.simularPartido(txtNumPartido.getText());
                if (res.equals("OK")) {
                    txtNumPartido.setText("");
                    areaLlaves.setText(controller.verLlaves());
                    areaPartidos.setText(controller.verLlaves());
                    lblEstado.setText("Partido simulado y guardado");
                    JOptionPane.showMessageDialog(null, "Partido simulado con éxito.");
                } else {
                    JOptionPane.showMessageDialog(null, res);
                }
            } else if (e.getSource() == btnSimularTodos) {
                String res = controller.simularTodos();
                if (res.equals("OK")) {
                    areaLlaves.setText(controller.verLlaves());
                    areaPartidos.setText(controller.verLlaves());
                    lblEstado.setText("Todos los partidos simulados y guardados");
                    JOptionPane.showMessageDialog(null, "Simulación completada.");
                } else {
                    JOptionPane.showMessageDialog(null, res);
                }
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
                    lblEstado.setText("Marcador actualizado y guardado");
                    JOptionPane.showMessageDialog(null, "Marcador registrado con éxito.");
                } else {
                    JOptionPane.showMessageDialog(null, res);
                }
            }
        }
    }
}