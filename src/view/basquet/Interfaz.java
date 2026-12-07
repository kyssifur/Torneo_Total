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

    // Colores base propios
    private final Color FONDO = new Color(245, 247, 250);
    private final Color GRANATE = new Color(128, 0, 32);
    private final Color AZUL_UNSA = new Color(0, 51, 102);

    public Interfaz() {
        this(new BasquetController("Torneo de Básquet Interfacultades"));
    }

    public Interfaz(BasquetController controller) {
        this.controller = controller;

        setTitle("TorneoTotal - Módulo de Básquet [UNSA]");
        setSize(1100, 800);
        setResizable(true);
        setMinimumSize(new Dimension(780, 500));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout());

        JPanel panelNorte = new JPanel(new BorderLayout(8, 8));
        panelNorte.setOpaque(false);
        panelNorte.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));

        JPanel filaSuperior = new JPanel(new GridLayout(1, 2, 10, 0));
        filaSuperior.setOpaque(false);

        // 1. Registro equipo
        JPanel panelRegistro = new JPanel(new GridBagLayout());
        panelRegistro.setOpaque(false);
        GridBagConstraints gbc1 = new GridBagConstraints();
        gbc1.insets = new Insets(4, 4, 4, 4);
        gbc1.anchor = GridBagConstraints.WEST;
        gbc1.fill = GridBagConstraints.HORIZONTAL;
        gbc1.weightx = 1.0;

        txtNombreEquipo = new JTextField(15);
        txtRankingEquipo = new JTextField(15);
        txtFuerzaEquipo = new JTextField(15);
        JButton btnRegistrarEquipo = crearBoton("Registrar Equipo", GRANATE);

        gbc1.gridx = 0; gbc1.gridy = 0; gbc1.weightx = 0.3; panelRegistro.add(new JLabel("Nombre del Equipo:"), gbc1);
        gbc1.gridx = 1; gbc1.gridy = 0; gbc1.weightx = 0.7; panelRegistro.add(txtNombreEquipo, gbc1);
        gbc1.gridx = 0; gbc1.gridy = 1; gbc1.weightx = 0.3; panelRegistro.add(new JLabel("Ranking:"), gbc1);
        gbc1.gridx = 1; gbc1.gridy = 1; gbc1.weightx = 0.7; panelRegistro.add(txtRankingEquipo, gbc1);
        gbc1.gridx = 0; gbc1.gridy = 2; gbc1.weightx = 0.3; panelRegistro.add(new JLabel("Nivel de Fuerza:"), gbc1);
        gbc1.gridx = 1; gbc1.gridy = 2; gbc1.weightx = 0.7; panelRegistro.add(txtFuerzaEquipo, gbc1);
        gbc1.gridx = 0; gbc1.gridy = 3; gbc1.gridwidth = 2; panelRegistro.add(btnRegistrarEquipo, gbc1);

        filaSuperior.add(crearTarjeta("1. Registrar Equipo Directo", panelRegistro));

        // 2. Registro jugador
        JPanel panelRegJugador = new JPanel(new GridBagLayout());
        panelRegJugador.setOpaque(false);
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(4, 4, 4, 4);
        gbc2.anchor = GridBagConstraints.WEST;
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        txtNombreJugador = new JTextField(15);
        txtRankingJugador = new JTextField(15);
        txtFuerzaJugador = new JTextField(15);
        JButton btnRegistrarJugador = crearBoton("Agregar Jugador a Bolsa", GRANATE);

        gbc2.gridx = 0; gbc2.gridy = 0; gbc2.weightx = 0.3; panelRegJugador.add(new JLabel("Nombre del Jugador:"), gbc2);
        gbc2.gridx = 1; gbc2.gridy = 0; gbc2.weightx = 0.7; panelRegJugador.add(txtNombreJugador, gbc2);
        gbc2.gridx = 0; gbc2.gridy = 1; gbc2.weightx = 0.3; panelRegJugador.add(new JLabel("Ranking del Jugador:"), gbc2);
        gbc2.gridx = 1; gbc2.gridy = 1; gbc2.weightx = 0.7; panelRegJugador.add(txtRankingJugador, gbc2);
        gbc2.gridx = 0; gbc2.gridy = 2; gbc2.weightx = 0.3; panelRegJugador.add(new JLabel("Fuerza del Jugador:"), gbc2);
        gbc2.gridx = 1; gbc2.gridy = 2; gbc2.weightx = 0.7; panelRegJugador.add(txtFuerzaJugador, gbc2);
        gbc2.gridx = 0; gbc2.gridy = 3; gbc2.gridwidth = 2; panelRegJugador.add(btnRegistrarJugador, gbc2);

        filaSuperior.add(crearTarjeta("2. Registrar Jugador (para la Bolsa)", panelRegJugador));
        panelNorte.add(filaSuperior, BorderLayout.CENTER);

        // 3. Bolsa
        JPanel panelBolsa = new JPanel(new GridBagLayout());
        panelBolsa.setOpaque(false);
        GridBagConstraints gbc3 = new GridBagConstraints();
        gbc3.insets = new Insets(2, 6, 2, 6);
        gbc3.anchor = GridBagConstraints.WEST;
        gbc3.fill = GridBagConstraints.HORIZONTAL;

        txtNombreBolsa = new JTextField(22);
        JButton btnCrearDesdeBolsa = crearBoton("Generar Equipo con la Bolsa", AZUL_UNSA);

        gbc3.gridx = 0; gbc3.gridy = 0; gbc3.weightx = 0.0; panelBolsa.add(new JLabel("Nombre del Nuevo Equipo:"), gbc3);
        gbc3.gridx = 1; gbc3.gridy = 0; gbc3.weightx = 1.0; panelBolsa.add(txtNombreBolsa, gbc3);
        gbc3.gridx = 2; gbc3.gridy = 0; gbc3.weightx = 0.0; panelBolsa.add(btnCrearDesdeBolsa, gbc3);

        panelNorte.add(crearTarjeta("3. Formar Equipo desde la Bolsa de Jugadores", panelBolsa), BorderLayout.SOUTH);

        JPanel norte = new JPanel(new BorderLayout());
        norte.setOpaque(false);
        norte.add(crearCabecera(), BorderLayout.NORTH);
        norte.add(panelNorte, BorderLayout.CENTER);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));

        JPanel panelTablas = new JPanel(new GridLayout(1, 2, 10, 10));
        panelTablas.setBackground(FONDO);
        panelTablas.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] colPartidos = {"Equipo 1", "Pts 1", "Equipo 2", "Pts 2", "Estado"};
        modeloPartidos = crearModelo(colPartidos);
        tablaPartidos = new JTable(modeloPartidos);
        panelTablas.add(crearTarjeta("Partidos de la Ronda Actual", new JScrollPane(tablaPartidos)));

        String[] colGanadores = {"#", "Equipo Clasificado", "Estado"};
        modeloGanadores = crearModelo(colGanadores);
        tablaGanadores = new JTable(modeloGanadores);
        panelTablas.add(crearTarjeta("Ganadores (Esperando Siguiente Ronda)", new JScrollPane(tablaGanadores)));

        tabbedPane.addTab("Cuadro de Partidos y Clasificados", panelTablas);

        areaResultados = new JTextArea();
        areaResultados.setEditable(false);
        JPanel panelConsola = new JPanel(new BorderLayout());
        panelConsola.setBackground(FONDO);
        panelConsola.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panelConsola.add(crearTarjeta("Historial y Mensajes del Sistema", new JScrollPane(areaResultados)), BorderLayout.CENTER);
        tabbedPane.addTab("Registro de Actividad", panelConsola);

        JPanel contenedorPrincipal = new JPanel();
        contenedorPrincipal.setLayout(new BoxLayout(contenedorPrincipal, BoxLayout.Y_AXIS));
        contenedorPrincipal.setBackground(FONDO);
        contenedorPrincipal.add(norte);
        contenedorPrincipal.add(tabbedPane);

        JScrollPane scrollGeneral = new JScrollPane(contenedorPrincipal);
        scrollGeneral.setBorder(null);
        scrollGeneral.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollGeneral, BorderLayout.CENTER);

        JPanel panelAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        panelAcciones.setBackground(FONDO);

        JButton btnVerEquipos = crearBoton("Ver Equipos", AZUL_UNSA);
        JButton btnGenerarPartidos = crearBoton("Generar Llaves", GRANATE);
        JButton btnIniciarPartido = crearBoton("Siguiente Partido / Jugar", GRANATE);
        JButton btnGuardar = crearBoton("Guardar Local", new Color(40, 167, 69));
        JButton btnCargar = crearBoton("Cargar Local", new Color(108, 117, 125));

        panelAcciones.add(btnVerEquipos);
        panelAcciones.add(btnGenerarPartidos);
        panelAcciones.add(btnIniciarPartido);
        panelAcciones.add(btnGuardar);
        panelAcciones.add(btnCargar);

        add(panelAcciones, BorderLayout.SOUTH);

        // Listeners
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
                txtNombreEquipo.setText(""); txtRankingEquipo.setText(""); txtFuerzaEquipo.setText("");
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
                txtNombreJugador.setText(""); txtRankingJugador.setText(""); txtFuerzaJugador.setText("");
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
                if (resultadoSiguienteRonda.contains("TORNEO FINALIZADO")) {
                    actualizarTablasTorneo();
                    List<PartidoBasquet> todasLasLlaves = controller.getTorneo().getLlaves();
                    List<Equipo> todosEquipos = controller.getTorneo().getEquipos();
                    StringBuilder sb = new StringBuilder();
                    sb.append("🏆 ").append(resultadoSiguienteRonda).append(" 🏆\n\n");
                    
                    sb.append("----- 🏅 CUADRO DE HONOR Y PUESTOS (RANKING) -----\n");
                    int puesto = 1;
                    for (Equipo eq : todosEquipos) {
                        sb.append("  ").append(puesto).append("º Equipo: ").append(eq.getNombre())
                          .append(" (Ranking: ").append(eq.getRanking())
                          .append(", Fuerza: ").append(eq.getFuerza()).append(")\n");
                        puesto++;
                    }
                    sb.append("--------------------------------------------------\n\n");
                    sb.append("--- RECUENTO TOTAL DE PARTIDOS ---\n");

                    for (PartidoBasquet p : todasLasLlaves) {
                        String eqB = (p.getEquipoB() != null) ? p.getEquipoB().getNombre() : "PASE LIBRE (Impar)";
                        String ganador = (p.getGanador() != null) ? p.getGanador().getNombre() : "Pendiente";
                        sb.append("• ").append(p.getEquipoA().getNombre()).append(" (")
                        .append(p.getPuntosA()).append(") vs ").append(eqB).append(" (")
                        .append(p.getPuntosB()).append(") ➔ Ganador: ").append(ganador).append("\n");
                    }

                    areaResultados.append("\n" + sb.toString() + "\n");
                    JOptionPane.showMessageDialog(this, sb.toString(), "¡Cuadro de Honor Final!", JOptionPane.INFORMATION_MESSAGE);
                } else {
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

    private JComponent crearCabecera() {
        JPanel cab = new JPanel();
        cab.setBackground(GRANATE);
        cab.setLayout(new BoxLayout(cab, BoxLayout.Y_AXIS));
        cab.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titulo = new JLabel("Torneo de Básquet");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Equipos, llaves y marcador en vivo");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(new Color(240, 240, 240));
        cab.add(titulo);
        cab.add(Box.createVerticalStrut(4));
        cab.add(sub);

        JPanel franja = new JPanel();
        franja.setBackground(AZUL_UNSA);
        franja.setPreferredSize(new Dimension(1, 4));

        JPanel conFranja = new JPanel(new BorderLayout());
        conFranja.add(cab, BorderLayout.CENTER);
        conFranja.add(franja, BorderLayout.SOUTH);
        return conFranja;
    }

    private JPanel crearTarjeta(String titulo, JComponent contenido) {
        JPanel t = new JPanel(new BorderLayout(0, 8));
        t.setBackground(Color.WHITE);
        t.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 224, 230)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel lblSub = new JLabel(titulo);
        lblSub.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblSub.setForeground(AZUL_UNSA);
        
        t.add(lblSub, BorderLayout.NORTH);
        t.add(contenido, BorderLayout.CENTER);
        return t;
    }

    private JButton crearBoton(String texto, Color colorFondo) {
        JButton btn = new JButton(texto);
        btn.setBackground(colorFondo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        return btn;
    }

    private DefaultTableModel crearModelo(String[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void abrirVentanaPartidoConActualizacion(PartidoBasquet partido) {
        VentanaPartido ventanaPartido = new VentanaPartido(partido);
        ventanaPartido.addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) { actualizarTablasTorneo(); }
            public void windowClosing(WindowEvent e) { actualizarTablasTorneo(); }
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
            String eq2 = (p.getEquipoB() != null) ? p.getEquipoB().getNombre() : "⚡ [PASE DIRECTO / IMPAR] Avanza sin rival";

            int pts1 = p.getPuntosA();
            int pts2 = p.getPuntosB();

            boolean finalizado = (p.getGanador() != null);
            String estadoPartido = finalizado ? "Finalizado" : (p.getEquipoB() == null ? "Pase Directo" : "Pendiente");

            modeloPartidos.addRow(new Object[]{
                eq1,
                finalizado ? pts1 : (p.getEquipoB() == null ? "—" : "-"),
                eq2,
                finalizado ? pts2 : (p.getEquipoB() == null ? "—" : "-"),
                estadoPartido
            });

            if (finalizado) {
                modeloGanadores.addRow(new Object[]{
                    contadorClasificados++,
                    p.getGanador().getNombre(),
                    p.getEquipoB() == null ? "Clasificado Directo (Impar)" : "Esperando sig. ronda"
                });
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Interfaz().setVisible(true));
    }
}