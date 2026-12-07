package view.basquet;

import controller.BasquetController;
import model.Equipo;
import model.basquet.PartidoBasquet;
import view.comun.Estilo;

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
        Estilo.ajustarTamano(this, 900, 860);
        setMinimumSize(new Dimension(780, 560));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Estilo.FONDO);
        setLayout(new BorderLayout());

        JPanel panelNorte = new JPanel(new GridLayout(3, 1, 8, 8));
        panelNorte.setOpaque(false);
        panelNorte.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));

        JPanel panelRegistro = new JPanel(new GridLayout(4, 2, 5, 5));
        panelRegistro.setOpaque(false);
        panelRegistro.add(new JLabel("Nombre del Equipo:"));
        txtNombreEquipo = new JTextField();
        panelRegistro.add(txtNombreEquipo);
        panelRegistro.add(new JLabel("Ranking:"));
        txtRankingEquipo = new JTextField();
        panelRegistro.add(txtRankingEquipo);
        panelRegistro.add(new JLabel("Nivel de Fuerza:"));
        txtFuerzaEquipo = new JTextField();
        panelRegistro.add(txtFuerzaEquipo);
        JButton btnRegistrarEquipo = Estilo.boton("Registrar Equipo", Estilo.GRANATE);
        panelRegistro.add(btnRegistrarEquipo);
        panelNorte.add(conTitulo("1. Registrar Equipo Directo", panelRegistro));

        JPanel panelRegJugador = new JPanel(new GridLayout(4, 2, 5, 5));
        panelRegJugador.setOpaque(false);
        panelRegJugador.add(new JLabel("Nombre del Jugador:"));
        txtNombreJugador = new JTextField();
        panelRegJugador.add(txtNombreJugador);
        panelRegJugador.add(new JLabel("Ranking del Jugador:"));
        txtRankingJugador = new JTextField();
        panelRegJugador.add(txtRankingJugador);
        panelRegJugador.add(new JLabel("Fuerza del Jugador:"));
        txtFuerzaJugador = new JTextField();
        panelRegJugador.add(txtFuerzaJugador);
        JButton btnRegistrarJugador = Estilo.boton("Agregar Jugador a Bolsa", Estilo.GRANATE);
        panelRegJugador.add(btnRegistrarJugador);
        panelNorte.add(conTitulo("2. Registrar Jugador (para la Bolsa)", panelRegJugador));

        JPanel panelBolsa = new JPanel(new GridLayout(2, 2, 5, 5));
        panelBolsa.setOpaque(false);
        panelBolsa.add(new JLabel("Nombre del Nuevo Equipo:"));
        txtNombreBolsa = new JTextField();
        panelBolsa.add(txtNombreBolsa);
        JButton btnCrearDesdeBolsa = Estilo.boton("Generar Equipo con la Bolsa", Estilo.AZUL_UNSA);
        panelBolsa.add(btnCrearDesdeBolsa);
        panelNorte.add(conTitulo("3. Formar Equipo desde la Bolsa de Jugadores", panelBolsa));

        JPanel norte = new JPanel(new BorderLayout());
        norte.setOpaque(false);
        norte.add(crearCabecera(), BorderLayout.NORTH);
        norte.add(panelNorte, BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));

        // Pestaña 1: Tablas en vivo del torneo
        JPanel panelTablas = new JPanel(new GridLayout(1, 2, 10, 10));
        panelTablas.setBackground(Estilo.FONDO);
        panelTablas.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] colPartidos = {"Equipo 1", "Pts 1", "Equipo 2", "Pts 2", "Estado"};
        modeloPartidos = Estilo.modelo(colPartidos);
        tablaPartidos = Estilo.tabla(modeloPartidos, null, 0, 2);
        panelTablas.add(conTitulo("Partidos de la Ronda Actual", conBorde(new JScrollPane(tablaPartidos))));

        String[] colGanadores = {"#", "Equipo Clasificado", "Estado"};
        modeloGanadores = Estilo.modelo(colGanadores);
        tablaGanadores = Estilo.tabla(modeloGanadores, null, 1);
        panelTablas.add(conTitulo("Ganadores (Esperando Siguiente Ronda)", conBorde(new JScrollPane(tablaGanadores))));

        tabbedPane.addTab("Cuadro de Partidos y Clasificados", panelTablas);

        areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        JPanel panelConsola = new JPanel(new BorderLayout());
        panelConsola.setBackground(Estilo.FONDO);
        panelConsola.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panelConsola.add(conTitulo("Historial y Mensajes del Sistema", conBorde(new JScrollPane(areaResultados))),
                BorderLayout.CENTER);
        tabbedPane.addTab("Registro de Actividad", panelConsola);

        add(tabbedPane, BorderLayout.CENTER);

        // Panel Inferior: Acciones
        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        panelAcciones.setBackground(Estilo.FONDO);

        JButton btnVerEquipos = Estilo.boton("Ver Equipos", Estilo.AZUL_UNSA);
        JButton btnGenerarPartidos = Estilo.boton("Generar Llaves", Estilo.GRANATE);
        JButton btnIniciarPartido = Estilo.boton("Siguiente Partido / Jugar", Estilo.GRANATE);
        JButton btnGuardar = Estilo.boton("Guardar Local", Estilo.VERDE);
        JButton btnCargar = Estilo.boton("Cargar Local", Estilo.GRIS);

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

        // Guardar y cargar (antes estos botones no tenían ninguna acción)
        btnGuardar.addActionListener(e -> {
            String msg = controller.guardarDatosLocales();
            areaResultados.append(msg + "\n");
            JOptionPane.showMessageDialog(this, msg, "Guardar", JOptionPane.INFORMATION_MESSAGE);
        });

        btnCargar.addActionListener(e -> {
            String msg = controller.cargarDatosLocales();
            areaResultados.append(msg + "\n");
            actualizarTablasTorneo();
            JOptionPane.showMessageDialog(this, msg, "Cargar", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    // ------------------------------------------------------------------ estilo
    private JComponent crearCabecera() {
        JPanel cab = new JPanel();
        cab.setBackground(Estilo.GRANATE);
        cab.setLayout(new BoxLayout(cab, BoxLayout.Y_AXIS));
        cab.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titulo = new JLabel("Torneo de Básquet");
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Equipos, llaves y marcador en vivo");
        sub.setFont(Estilo.NORMAL);
        sub.setForeground(Estilo.TEXTO_CLARO);
        cab.add(titulo);
        cab.add(Box.createVerticalStrut(4));
        cab.add(sub);

        JPanel franja = new JPanel();
        franja.setBackground(Estilo.AZUL_UNSA);
        franja.setPreferredSize(new Dimension(1, 4));

        JPanel conFranja = new JPanel(new BorderLayout());
        conFranja.add(cab, BorderLayout.CENTER);
        conFranja.add(franja, BorderLayout.SOUTH);
        return conFranja;
    }

    /** Tarjeta blanca con título (reemplaza al TitledBorder). */
    private static JPanel conTitulo(String titulo, JComponent contenido) {
        JPanel t = Estilo.tarjeta(new BorderLayout(0, 8));
        t.add(Estilo.subtitulo(titulo), BorderLayout.NORTH);
        t.add(contenido, BorderLayout.CENTER);
        return t;
    }

    private static JScrollPane conBorde(JScrollPane s) {
        s.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        return s;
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