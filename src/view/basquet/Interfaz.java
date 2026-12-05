package view.basquet;

import controller.BasquetController;
import model.Equipo;
import model.basquet.PartidoBasquet;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class Interfaz extends JFrame {
    private BasquetController controller;
    
    private JTextField txtNombreEquipo, txtRankingEquipo, txtFuerzaEquipo;
    private JTextField txtNombreJugador, txtRankingJugador, txtFuerzaJugador;
    private JTextField txtNombreBolsa;
    private JTextArea areaResultados;

    private DefaultTableModel modeloPartidos;
    private DefaultTableModel modeloGanadores;
    private JTable tablaPartidos;
    private JTable tablaGanadores;

    public Interfaz() {
        controller = new BasquetController("Torneo de Básquet Interfacultades");

        setTitle("Gestión de Torneo de Básquet");
        setSize(800, 720);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelNorte = new JPanel(new GridLayout(3, 1, 5, 5));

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

        JPanel panelBolsa = new JPanel(new GridLayout(2, 2, 5, 5));
        panelBolsa.setBorder(BorderFactory.createTitledBorder("3. Formar Equipo desde la Bolsa de Jugadores"));
        panelBolsa.add(new JLabel("Nombre del Nuevo Equipo:"));
        txtNombreBolsa = new JTextField();
        panelBolsa.add(txtNombreBolsa);
        JButton btnCrearDesdeBolsa = new JButton("Generar Equipo con la Bolsa");
        panelBolsa.add(btnCrearDesdeBolsa);
        panelNorte.add(panelBolsa);

        add(panelNorte, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Pestaña 1: Tablas en vivo del torneo
        JPanel panelTablas = new JPanel(new GridLayout(1, 2, 10, 10));
        panelTablas.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] colPartidos = {"Equipo 1", "Pts 1", "Equipo 2", "Pts 2", "Estado"};
        modeloPartidos = new DefaultTableModel(colPartidos, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaPartidos = new JTable(modeloPartidos);
        JScrollPane scrollPartidos = new JScrollPane(tablaPartidos);
        scrollPartidos.setBorder(BorderFactory.createTitledBorder("Partidos de la Ronda Actual"));

        String[] colGanadores = {"#", "Equipo Clasificado", "Estado"};
        modeloGanadores = new DefaultTableModel(colGanadores, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaGanadores = new JTable(modeloGanadores);
        JScrollPane scrollGanadores = new JScrollPane(tablaGanadores);
        scrollGanadores.setBorder(BorderFactory.createTitledBorder("Ganadores (Esperando Siguiente Ronda)"));

        panelTablas.add(scrollPartidos);
        panelTablas.add(scrollGanadores);

        tabbedPane.addTab("Cuadro de Partidos y Clasificados", panelTablas);

        areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        JScrollPane scrollConsola = new JScrollPane(areaResultados);
        scrollConsola.setBorder(BorderFactory.createTitledBorder("Historial y Mensajes del Sistema"));
        tabbedPane.addTab("Registro de Actividad", scrollConsola);

        add(tabbedPane, BorderLayout.CENTER);

        // Panel Inferior: Acciones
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
                    JOptionPane.showMessageDialog(this, "El nombre del equipo no puede estar vacío.");
                    return;
                }

                controller.handleAgregarEquipo(nombre, ranking, fuerza);
                areaResultados.append("✔ Equipo '" + nombre + "' registrado con éxito.\n");
                txtNombreEquipo.setText("");
                txtRankingEquipo.setText("");
                txtFuerzaEquipo.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingresa números válidos en Ranking y Fuerza.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRegistrarJugador.addActionListener(e -> {
            try {
                String nombre = txtNombreJugador.getText().trim();
                int ranking = Integer.parseInt(txtRankingJugador.getText().trim());
                int fuerza = Integer.parseInt(txtFuerzaJugador.getText().trim());

                if (nombre.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "El nombre del jugador no puede estar vacío.");
                    return;
                }

                controller.agregarJugadorABolsa(nombre, ranking, fuerza);
                areaResultados.append("👤 Jugador '" + nombre + "' agregado a la bolsa correctamente.\n");
                txtNombreJugador.setText("");
                txtRankingJugador.setText("");
                txtFuerzaJugador.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Ingresa números válidos para el jugador.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCrearDesdeBolsa.addActionListener(e -> {
            String nombreEquipo = txtNombreBolsa.getText().trim();
            if (nombreEquipo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingresa un nombre para el equipo de la bolsa.");
                return;
            }
            String mensaje = controller.handleFormarEquipoConJugadores(nombreEquipo);
            areaResultados.append(mensaje + "\n");
            txtNombreBolsa.setText("");
        });

        btnVerEquipos.addActionListener(e -> {
            String listado = controller.obtenerEquiposTexto();
            areaResultados.append(listado);
            tabbedPane.setSelectedIndex(1);
        });

        btnGenerarPartidos.addActionListener(e -> {
            try {
                String resultadoPartidos = controller.handleCrearLlaves();
                areaResultados.append(resultadoPartidos);
                actualizarTablasTorneo();
                tabbedPane.setSelectedIndex(0);
            } catch (Exception ex) {
                areaResultados.append("\n❌ Ocurrió un error al generar los enfrentamientos.\n");
            }
        });

        btnIniciarPartido.addActionListener(e -> {
            if (controller.getTorneo().getLlaves().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Primero debes generar los enfrentamientos.");
                return;
            }

            PartidoBasquet siguientePartido = controller.obtenerSiguientePartidoPendiente();

            if (siguientePartido != null) {
                abrirVentanaPartidoConActualizacion(siguientePartido);
            } else {
                String resultadoSiguienteRonda = controller.handleGenerarSiguienteRonda();
                
                // Verificamos si el torneo ya terminó (el texto devuelto contiene "TORNEO FINALIZADO")
                if (resultadoSiguienteRonda.contains("TORNEO FINALIZADO")) {
                    actualizarTablasTorneo();
                    
                    List<PartidoBasquet> todasLasLlaves = controller.getTorneo().getLlaves();
                    StringBuilder sb = new StringBuilder();
                    sb.append("🏆 ").append(resultadoSiguienteRonda).append(" 🏆\n\n");
                    sb.append("--- RECUENTO TOTAL DE PARTIDOS ---\n");
                    
                    for (PartidoBasquet p : todasLasLlaves) {
                        String eqB = (p.getEquipoB() != null) ? p.getEquipoB().getNombre() : "LIBRE";
                        String ganador = (p.getGanador() != null) ? p.getGanador().getNombre() : "Pendiente";
                        sb.append("• ").append(p.getEquipoA().getNombre()).append(" (")
                          .append(p.getPuntosA()).append(") vs ").append(eqB).append(" (")
                          .append(p.getPuntosB()).append(") ➔ Ganador: ").append(ganador).append("\n");
                    }
                    
                    areaResultados.append("\n" + sb.toString() + "\n");
                    JOptionPane.showMessageDialog(this, sb.toString(), "¡Cuadro de Honor Final!", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    // Si se generó una nueva ronda con partidos pendientes
                    PartidoBasquet nuevoPartidoRonda = controller.obtenerSiguientePartidoPendiente();
                    if (nuevoPartidoRonda != null) {
                        areaResultados.append(resultadoSiguienteRonda + "\n");
                        actualizarTablasTorneo();
                        JOptionPane.showMessageDialog(this, resultadoSiguienteRonda, "Fase del Torneo", JOptionPane.INFORMATION_MESSAGE);
                        abrirVentanaPartidoConActualizacion(nuevoPartidoRonda);
                    }
                }
            }
        });
    }

    private void abrirVentanaPartidoConActualizacion(PartidoBasquet partido) {
        VentanaPartido ventanaPartido = new VentanaPartido(partido);
        ventanaPartido.addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) {
                actualizarTablasTorneo();
            }

            public void windowClosing(WindowEvent e) {
                actualizarTablasTorneo();
            }
        });
        ventanaPartido.setVisible(true);
    }

    public void actualizarTablasTorneo() {
        modeloPartidos.setRowCount(0);
        modeloGanadores.setRowCount(0);

        List<PartidoBasquet> llavesActuales = controller.getTorneo().getLlaves();
        int contadorClasificados = 1;

        for (PartidoBasquet p : llavesActuales) {
            String eq1 = (p.getEquipoA() != null) ? p.getEquipoA().getNombre() : "Por definir";
            String eq2 = (p.getEquipoB() != null) ? p.getEquipoB().getNombre() : "PASE LIBRE: Avanza a siguiente ronda por falta de rival.";            
            int pts1 = p.getPuntosA();
            int pts2 = p.getPuntosB();

            boolean finalizado = (p.getGanador() != null);
            String estadoPartido = finalizado ? "Finalizado" : "Pendiente";

            modeloPartidos.addRow(new Object[]{
                eq1,
                finalizado ? pts1 : "-",
                eq2,
                finalizado ? pts2 : "-",
                estadoPartido
            });

            if (finalizado) {
                modeloGanadores.addRow(new Object[]{
                    contadorClasificados++,
                    p.getGanador().getNombre(),
                    "Esperando sig. ronda"
                });
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Interfaz().setVisible(true));
    }
}