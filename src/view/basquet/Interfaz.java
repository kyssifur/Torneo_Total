package view.basquet;

import controller.BasquetController;
import model.basquet.PartidoBasquet;

import javax.swing.*;
import java.awt.*;

public class Interfaz extends JFrame {
    private BasquetController controller;
    
    private JTextField txtNombreEquipo, txtRankingEquipo, txtFuerzaEquipo;
    private JTextField txtNombreJugador, txtRankingJugador, txtFuerzaJugador;
    private JTextField txtNombreBolsa;
    private JTextArea areaResultados;

    public Interfaz() {
        controller = new BasquetController("Torneo de Básquet Interfacultades");

        setTitle("Gestión de Torneo de Básquet");
        setSize(750, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelNorte = new JPanel(new GridLayout(3, 1, 5, 5));

        // 1. Panel Registro Directo
        JPanel panelRegistro = new JPanel(new GridLayout(4, 2, 5, 5));
        panelRegistro.setBorder(BorderFactory.createTitledBorder("1. Registrar Equipo Directo"));
        panelRegistro.add(new JLabel("Nombre del Equipo:"));
        txtNombreEquipo = new JTextField();
        panelRegistro.add(txtNombreEquipo);
        panelRegistro.add(new JLabel("Ranking:"));
        txtRankingEquipo = new JTextField();
        panelRegistro.add(txtRankingEquipo);
        panelRegistro.add(new JLabel("Nivel de Fuerza:"));
        txtFuerzaEquipo = new JTextField();
        panelRegistro.add(txtFuerzaEquipo);
        JButton btnRegistrarEquipo = new JButton("Registrar Equipo");
        panelRegistro.add(btnRegistrarEquipo);
        panelNorte.add(panelRegistro);

        // 2. Panel Registro Jugador para Bolsa
        JPanel panelRegJugador = new JPanel(new GridLayout(4, 2, 5, 5));
        panelRegJugador.setBorder(BorderFactory.createTitledBorder("2. Registrar Jugador (para la Bolsa)"));
        panelRegJugador.add(new JLabel("Nombre del Jugador:"));
        txtNombreJugador = new JTextField();
        panelRegJugador.add(txtNombreJugador);
        panelRegJugador.add(new JLabel("Ranking del Jugador:"));
        txtRankingJugador = new JTextField();
        panelRegJugador.add(txtRankingJugador);
        panelRegJugador.add(new JLabel("Fuerza del Jugador:"));
        txtFuerzaJugador = new JTextField();
        panelRegJugador.add(txtFuerzaJugador);
        JButton btnRegistrarJugador = new JButton("Agregar Jugador a Bolsa");
        panelRegJugador.add(btnRegistrarJugador);
        panelNorte.add(panelRegJugador);

        // 3. Panel Formar Equipo desde Bolsa
        JPanel panelBolsa = new JPanel(new GridLayout(2, 2, 5, 5));
        panelBolsa.setBorder(BorderFactory.createTitledBorder("3. Formar Equipo desde la Bolsa de Jugadores"));
        panelBolsa.add(new JLabel("Nombre del Nuevo Equipo:"));
        txtNombreBolsa = new JTextField();
        panelBolsa.add(txtNombreBolsa);
        JButton btnCrearDesdeBolsa = new JButton("Generar Equipo con la Bolsa");
        panelBolsa.add(btnCrearDesdeBolsa);
        panelNorte.add(panelBolsa);

        add(panelNorte, BorderLayout.NORTH);

        // Área Central
        areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(areaResultados);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Estado del Torneo y Partidos"));
        add(scrollPane, BorderLayout.CENTER);

        // Panel Inferior: Acciones y Local Storage
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        
        JButton btnVerEquipos = new JButton("Ver Equipos");
        JButton btnGenerarPartidos = new JButton("Generar Llaves");
        JButton btnIniciarPartido = new JButton("Siguiente Partido / Jugar");
        JButton btnGuardar = new JButton("Guardar Local");
        JButton btnCargar = new JButton("Cargar Local");
        
        panelAcciones.add(btnVerEquipos);
        panelAcciones.add(btnGenerarPartidos);
        panelAcciones.add(btnIniciarPartido);
        panelAcciones.add(btnGuardar);
        panelAcciones.add(btnCargar);
        
        add(panelAcciones, BorderLayout.SOUTH);

        // --- ACCIONES ---

        btnRegistrarEquipo.addActionListener(e -> {
            try {
                String nombre = txtNombreEquipo.getText().trim();
                int ranking = Integer.parseInt(txtRankingEquipo.getText().trim());
                int fuerza = Integer.parseInt(txtFuerzaEquipo.getText().trim());

                if (nombre.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "El nombre del equipo no puede estar vacío.");
                    return;
                }

                controller.handleAgregarEquipo(nombre, ranking, fuerza);
                areaResultados.append("✔ Equipo '" + nombre + "' registrado con éxito.\n");
                txtNombreEquipo.setText("");
                txtRankingEquipo.setText("");
                txtFuerzaEquipo.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Por favor, ingresa números válidos en Ranking y Fuerza.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRegistrarJugador.addActionListener(e -> {
            try {
                String nombre = txtNombreJugador.getText().trim();
                int ranking = Integer.parseInt(txtRankingJugador.getText().trim());
                int fuerza = Integer.parseInt(txtFuerzaJugador.getText().trim());

                if (nombre.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "El nombre del jugador no puede estar vacío.");
                    return;
                }

                controller.agregarJugadorABolsa(nombre, ranking, fuerza);
                areaResultados.append("👤 Jugador '" + nombre + "' agregado a la bolsa correctamente.\n");
                txtNombreJugador.setText("");
                txtRankingJugador.setText("");
                txtFuerzaJugador.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Ingresa números válidos para el ranking y la fuerza del jugador.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCrearDesdeBolsa.addActionListener(e -> {
            String nombreEquipo = txtNombreBolsa.getText().trim();
            if (nombreEquipo.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Ingresa un nombre para el equipo de la bolsa.");
                return;
            }
            String mensaje = controller.handleFormarEquipoConJugadores(nombreEquipo);
            areaResultados.append(mensaje + "\n");
            txtNombreBolsa.setText("");
        });

        btnVerEquipos.addActionListener(e -> {
            String listado = controller.obtenerEquiposTexto();
            areaResultados.append(listado);
        });

        btnGenerarPartidos.addActionListener(e -> {
            try {
                String resultadoPartidos = controller.handleCrearLlaves();
                areaResultados.append(resultadoPartidos);
            } catch (Exception ex) {
                areaResultados.append("\n❌ Ocurrió un error al generar los enfrentamientos.\n");
            }
        });

        btnIniciarPartido.addActionListener(e -> {
            if (controller.getTorneo().getLlaves().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Primero debes generar los enfrentamientos.");
                return;
            }

            PartidoBasquet siguientePartido = controller.obtenerSiguientePartidoPendiente();

            if (siguientePartido != null) {
                VentanaPartido ventanaPartido = new VentanaPartido(siguientePartido);
                ventanaPartido.setVisible(true);
            } else {
                String resultadoSiguienteRonda = controller.handleGenerarSiguienteRonda();
                areaResultados.append(resultadoSiguienteRonda + "\n");
                JOptionPane.showMessageDialog(this, resultadoSiguienteRonda, "Fase del Torneo", JOptionPane.INFORMATION_MESSAGE);

                PartidoBasquet partidoFinal = controller.obtenerSiguientePartidoPendiente();
                if (partidoFinal != null) {
                    VentanaPartido ventanaPartido = new VentanaPartido(partidoFinal);
                    ventanaPartido.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, "¡El torneo ha finalizado por completo o ya no quedan partidos pendientes!", "Torneo Finalizado", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });

        btnGuardar.addActionListener(e -> {
            String resultado = controller.guardarDatosLocales("torneo_basquet.dat");
            areaResultados.append(resultado + "\n");
            JOptionPane.showMessageDialog(null, resultado);
        });

        btnCargar.addActionListener(e -> {
            String resultado = controller.cargarDatosLocales("torneo_basquet.dat");
            areaResultados.append("\n" + resultado + "\n");
            areaResultados.append(controller.obtenerEquiposTexto());
            areaResultados.append(controller.obtenerLlavesActualesTexto());
            JOptionPane.showMessageDialog(null, resultado);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Interfaz().setVisible(true));
    }
}