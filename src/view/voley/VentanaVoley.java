package view.voley;

import controller.VoleyController;
import model.Equipo;
import model.voley.PartidoVoley;
import view.comun.Estilo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

/** Ventana del módulo de vóley. Quien la crea (Main.abrir) la muestra y la oculta. */
public class VentanaVoley extends JFrame {
    private static final long serialVersionUID = 1L;

    private final transient VoleyController controller = new VoleyController();
    private final JTabbedPane pestanas = new JTabbedPane();
    private final JLabel lblEstado = new JLabel("Sistema listo");

    // ---- Equipos
    private final JTextField txtNombre = new JTextField(16);
    private final JTextField txtRanking = new JTextField(16);
    private final JTextField txtFuerza = new JTextField(16);
    private final DefaultTableModel modeloEquipos = Estilo.modelo("#", "Equipo", "Ranking", "Fuerza");
    private final JTable tablaEquipos = Estilo.tabla(modeloEquipos, null, 1);
    private final JScrollPane scrollEquipos = new JScrollPane(tablaEquipos);
    private final JPanel cuerpoEquipos = new JPanel(new BorderLayout());
    private final JLabel lblContadorEquipos = Estilo.subtitulo(" ");

    // ---- Llaves
    private final DefaultTableModel modeloLlaves = Estilo.modelo("#", "Equipo A", "Sets", "Equipo B", "Ganador");
    private final JTable tablaLlaves = Estilo.tabla(modeloLlaves, null, 1, 3, 4);
    private final JLabel lblInfoLlaves = new JLabel(" ");

    // ---- Partidos
    private final DefaultTableModel modeloPartidos = Estilo.modelo("#", "Equipo A", "Sets", "Equipo B", "Ganador");
    private final JTable tablaPartidos = Estilo.tabla(modeloPartidos, null, 1, 3, 4);
    private final JLabel lblTituloDetalle = Estilo.subtitulo("Selecciona un partido");
    private final JLabel lblA = new JLabel("Equipo A");
    private final JLabel lblB = new JLabel("Equipo B");
    private final JSpinner spA = crearSpinner();
    private final JSpinner spB = crearSpinner();
    private final JLabel lblDetalle = new JLabel(" ");
    private final JButton btnManual = Estilo.boton("Registrar manual", Estilo.VERDE);
    private final JButton btnSimular = Estilo.boton("Simular partido", Estilo.GRANATE);
    private final JButton btnSimularTodos = Estilo.boton("Simular todos", Estilo.AZUL_UNSA);

    public VentanaVoley() {
        super("Torneo de Vóley - UNSA");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);   // se puede cambiar desde fuera
        getContentPane().setBackground(Estilo.FONDO);
        setLayout(new BorderLayout());

        add(crearCabecera(), BorderLayout.NORTH);
        pestanas.setFont(new Font("SansSerif", Font.BOLD, 14));
        pestanas.addTab("1. Equipos", crearPanelEquipos());
        pestanas.addTab("2. Llaves", crearPanelLlaves());
        pestanas.addTab("3. Partidos", crearPanelPartidos());
        pestanas.addChangeListener(e -> refrescarTodo());
        add(pestanas, BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);

        refrescarTodo();
        Estilo.ajustarTamano(this, 1000, 650);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------ estructura
    private JComponent crearCabecera() {
        JPanel cab = new JPanel();
        cab.setBackground(Estilo.GRANATE);
        cab.setLayout(new BoxLayout(cab, BoxLayout.Y_AXIS));
        cab.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titulo = new JLabel("Torneo de Vóley");
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Color.WHITE);
        JLabel sub = new JLabel(controller.getNombreTorneo());
        sub.setFont(Estilo.NORMAL);
        sub.setForeground(Estilo.TEXTO_CLARO);
        cab.add(titulo);
        cab.add(Box.createVerticalStrut(4));
        cab.add(sub);

        JPanel conFranja = new JPanel(new BorderLayout());
        conFranja.add(cab, BorderLayout.CENTER);
        conFranja.add(franja(), BorderLayout.SOUTH);
        return conFranja;
    }

    private static JComponent franja() {
        JPanel f = new JPanel();
        f.setBackground(Estilo.AZUL_UNSA);
        f.setPreferredSize(new Dimension(1, 4));
        return f;
    }

    private JComponent crearBarraEstado() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Estilo.GRANATE);
        barra.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        lblEstado.setFont(Estilo.NORMAL);
        lblEstado.setForeground(Color.WHITE);
        JLabel der = new JLabel("Datos en " + controller.getRutaArchivo());
        der.setFont(Estilo.NORMAL);
        der.setForeground(Estilo.TEXTO_CLARO);
        barra.add(lblEstado, BorderLayout.WEST);
        barra.add(der, BorderLayout.EAST);

        JPanel conFranja = new JPanel(new BorderLayout());
        conFranja.add(franja(), BorderLayout.NORTH);
        conFranja.add(barra, BorderLayout.CENTER);
        return conFranja;
    }

    // ------------------------------------------------------------------ pestaña 1: equipos
    private JPanel crearPanelEquipos() {
        JPanel raiz = new JPanel(new BorderLayout(16, 0));
        raiz.setBackground(Estilo.FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel izq = Estilo.tarjeta(new BorderLayout(0, 12));
        izq.setPreferredSize(new Dimension(310, 0));
        izq.add(Estilo.subtitulo("Nuevo equipo"), BorderLayout.NORTH);
        izq.add(crearFormulario(), BorderLayout.CENTER);

        JButton btnRegistrar = Estilo.boton("Registrar equipo", Estilo.GRANATE);
        JButton btnBuscar = Estilo.boton("Buscar equipo", Estilo.AZUL_UNSA);
        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        botones.add(btnRegistrar);
        botones.add(btnBuscar);
        izq.add(botones, BorderLayout.SOUTH);
        raiz.add(izq, BorderLayout.WEST);

        tablaEquipos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Estilo.anchoColumnas(tablaEquipos, 40, 260, 90, 90);
        cuerpoEquipos.setOpaque(false);
        JPanel der = Estilo.tarjeta(new BorderLayout(0, 10));
        der.add(lblContadorEquipos, BorderLayout.NORTH);
        der.add(cuerpoEquipos, BorderLayout.CENTER);
        raiz.add(der, BorderLayout.CENTER);

        btnRegistrar.addActionListener(e -> registrarEquipo());
        btnBuscar.addActionListener(e -> buscarEquipo());
        txtFuerza.addActionListener(e -> registrarEquipo());
        return raiz;
    }

    private JPanel crearFormulario() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        campo(form, 0, "Nombre del equipo", txtNombre);
        campo(form, 1, "Ranking (número entero)", txtRanking);
        campo(form, 2, "Nivel de fuerza (número entero)", txtFuerza);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 6;
        c.weighty = 1;
        form.add(Box.createVerticalGlue(), c);
        return form;
    }

    private static void campo(JPanel form, int n, String texto, JTextField campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        JLabel l = new JLabel(texto);
        l.setFont(Estilo.NEGRITA);
        c.gridy = n * 2;
        c.insets = new Insets(0, 0, 4, 0);
        form.add(l, c);
        c.gridy = n * 2 + 1;
        c.insets = new Insets(0, 0, 12, 0);
        form.add(campo, c);
    }

    private void registrarEquipo() {
        String res = controller.registrarEquipo(txtNombre.getText().trim(),
            txtRanking.getText().trim(), txtFuerza.getText().trim());
        if (res.equals("OK")) {
            String nombre = txtNombre.getText().trim();
            txtNombre.setText("");
            txtRanking.setText("");
            txtFuerza.setText("");
            txtNombre.requestFocusInWindow();
            lblEstado.setText("Equipo \"" + nombre + "\" registrado y guardado en archivo");
            refrescarTodo();
        } else {
            error(res);
        }
    }

    private void buscarEquipo() {
        String res = controller.buscarEquipo(txtNombre.getText().trim());
        if (!res.startsWith("Equipo encontrado")) {
            lblEstado.setText(res);
            return;
        }
        ArrayList<Equipo> equipos = controller.getEquipos();
        for (int i = 0; i < equipos.size(); i++) {
            Equipo e = equipos.get(i);
            if (e.getNombre().equalsIgnoreCase(txtNombre.getText().trim())) {
                tablaEquipos.setRowSelectionInterval(i, i);
                lblEstado.setText("Equipo encontrado: " + e.getNombre()
                    + " (ranking " + e.getRanking() + ", fuerza " + e.getFuerza() + ")");
                return;
            }
        }
    }

    private void refrescarEquipos() {
        ArrayList<Equipo> equipos = controller.getEquipos();
        modeloEquipos.setRowCount(0);
        int n = 1;
        for (Equipo e : equipos) {
            modeloEquipos.addRow(new Object[]{n++, e.getNombre(), e.getRanking(), e.getFuerza()});
        }
        lblContadorEquipos.setText("Equipos registrados: " + equipos.size());
        cuerpoEquipos.removeAll();
        if (equipos.isEmpty()) {
            cuerpoEquipos.add(Estilo.mensajeVacio("Todavía no hay equipos",
                "Registra al menos 2 equipos para generar las llaves."), BorderLayout.CENTER);
        } else {
            cuerpoEquipos.add(scrollEquipos, BorderLayout.CENTER);
        }
        cuerpoEquipos.revalidate();
        cuerpoEquipos.repaint();
    }

    // ------------------------------------------------------------------ pestaña 2: llaves
    private JPanel crearPanelLlaves() {
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Estilo.FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JButton btnGenerar = Estilo.boton("Generar llaves", Estilo.GRANATE);
        JButton btnGuardar = Estilo.boton("Guardar datos", Estilo.VERDE);
        lblInfoLlaves.setFont(Estilo.NEGRITA);
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnGenerar);
        botones.add(btnGuardar);
        JPanel barra = Estilo.tarjeta(new BorderLayout(12, 0));
        barra.add(lblInfoLlaves, BorderLayout.CENTER);
        barra.add(botones, BorderLayout.EAST);
        raiz.add(barra, BorderLayout.NORTH);

        tablaLlaves.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Estilo.anchoColumnas(tablaLlaves, 40, 220, 70, 220, 160);
        JPanel tarjeta = Estilo.tarjeta(new BorderLayout());
        tarjeta.add(new JScrollPane(tablaLlaves), BorderLayout.CENTER);
        raiz.add(tarjeta, BorderLayout.CENTER);

        btnGenerar.addActionListener(e -> generarLlaves());
        btnGuardar.addActionListener(e -> {
            controller.guardarDatos();
            lblEstado.setText("Datos guardados en " + controller.getRutaArchivo());
        });
        return raiz;
    }

    private void generarLlaves() {
        if (!controller.getPartidos().isEmpty()
                && !confirmar("Ya hay llaves generadas.\nGenerar unas nuevas borrará los resultados actuales.\n\n¿Continuar?")) {
            return;
        }
        String res = controller.generarLlaves();
        if (res.equals("OK")) {
            lblEstado.setText("Llaves generadas correctamente");
            refrescarTodo();
        } else {
            error(res);
        }
    }

    private void refrescarLlaves() {
        ArrayList<PartidoVoley> partidos = controller.getPartidos();
        llenarTabla(modeloLlaves, partidos);
        int jugados = 0;
        for (PartidoVoley p : partidos) if (p.getGanador() != null) jugados++;
        String libre = controller.getNombreEquipoLibre();
        lblInfoLlaves.setText(partidos.isEmpty()
            ? "No hay llaves generadas (se necesitan al menos 2 equipos)."
            : "Partidos: " + partidos.size() + "   |   Jugados: " + jugados
                + (libre != null ? "   |   BYE: " + libre + " pasa directo" : ""));
    }

    // ------------------------------------------------------------------ pestaña 3: partidos
    private JPanel crearPanelPartidos() {
        JPanel raiz = new JPanel(new BorderLayout(14, 0));
        raiz.setBackground(Estilo.FONDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        tablaPartidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Estilo.anchoColumnas(tablaPartidos, 40, 200, 70, 200, 150);
        JPanel izq = Estilo.tarjeta(new BorderLayout(0, 10));
        izq.add(Estilo.subtitulo("Partidos"), BorderLayout.NORTH);
        izq.add(new JScrollPane(tablaPartidos), BorderLayout.CENTER);
        raiz.add(izq, BorderLayout.CENTER);
        raiz.add(crearDetalle(), BorderLayout.EAST);

        tablaPartidos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarDetalle();
        });
        btnManual.addActionListener(e -> registrarManual());
        btnSimular.addActionListener(e -> simularSeleccionado());
        btnSimularTodos.addActionListener(e -> simularTodos());
        return raiz;
    }

    private JPanel crearDetalle() {
        JPanel det = Estilo.tarjeta(new BorderLayout(0, 12));
        det.setPreferredSize(new Dimension(340, 0));
        det.add(lblTituloDetalle, BorderLayout.NORTH);

        configurarNombre(lblA);
        configurarNombre(lblB);
        lblDetalle.setFont(Estilo.NORMAL);
        lblDetalle.setForeground(Estilo.GRIS);
        lblDetalle.setVerticalAlignment(SwingConstants.TOP);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = 0;
        c.gridx = 0;
        c.weightx = 1;
        c.insets = new Insets(4, 0, 4, 8);
        centro.add(lblA, c);
        c.gridx = 1;
        c.weightx = 0;
        c.insets = new Insets(4, 0, 4, 0);
        centro.add(spA, c);
        c.gridy = 1;
        c.gridx = 0;
        c.weightx = 1;
        c.insets = new Insets(4, 0, 4, 8);
        centro.add(lblB, c);
        c.gridx = 1;
        c.weightx = 0;
        c.insets = new Insets(4, 0, 4, 0);
        centro.add(spB, c);
        c.gridy = 2;
        c.gridx = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        c.weighty = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(14, 0, 0, 0);
        centro.add(lblDetalle, c);
        det.add(centro, BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        botones.add(btnManual);
        botones.add(btnSimular);
        botones.add(btnSimularTodos);
        det.add(botones, BorderLayout.SOUTH);
        return det;
    }

    private static void configurarNombre(JLabel l) {
        l.setOpaque(true);
        l.setBackground(Color.WHITE);
        l.setFont(Estilo.NEGRITA);
        l.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Estilo.BORDE),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    private static JSpinner crearSpinner() {
        JSpinner s = new JSpinner(new SpinnerNumberModel(0, 0, 3, 1));
        JFormattedTextField campo = ((JSpinner.DefaultEditor) s.getEditor()).getTextField();
        campo.setFont(new Font("SansSerif", Font.BOLD, 18));
        campo.setHorizontalAlignment(SwingConstants.CENTER);
        s.setPreferredSize(new Dimension(70, 36));
        return s;
    }

    private static int valor(JSpinner s) { return (Integer) s.getValue(); }

    private PartidoVoley partidoSeleccionado() {
        int fila = tablaPartidos.getSelectedRow();
        ArrayList<PartidoVoley> partidos = controller.getPartidos();
        return fila < 0 || fila >= partidos.size() ? null : partidos.get(fila);
    }

    private void registrarManual() {
        PartidoVoley p = partidoSeleccionado();
        if (p == null) return;
        if (p.getGanador() != null && !confirmar("Este partido ya tiene resultado.\n¿Reemplazarlo?")) return;
        String res = controller.registrarMarcador(String.valueOf(tablaPartidos.getSelectedRow() + 1),
            String.valueOf(valor(spA)), String.valueOf(valor(spB)));
        resolver(res, "Marcador registrado y guardado");
    }

    private void simularSeleccionado() {
        PartidoVoley p = partidoSeleccionado();
        if (p == null) return;
        if (p.getGanador() != null && !confirmar("Este partido ya tiene resultado.\n¿Simularlo de nuevo?")) return;
        resolver(controller.simularPartido(String.valueOf(tablaPartidos.getSelectedRow() + 1)),
            "Partido simulado y guardado");
    }

    private void simularTodos() {
        int jugados = 0;
        for (PartidoVoley p : controller.getPartidos()) if (p.getGanador() != null) jugados++;
        if (jugados > 0 && !confirmar("Hay " + jugados + " partido(s) con resultado.\nSe volverán a simular todos.\n\n¿Continuar?")) {
            return;
        }
        resolver(controller.simularTodos(), "Todos los partidos simulados y guardados");
    }

    /** "OK" -> mensaje de éxito en la barra; cualquier otro texto es un error del controlador. */
    private void resolver(String res, String exito) {
        if (res.equals("OK")) {
            lblEstado.setText(exito);
            refrescarTodo();
        } else {
            error(res);
        }
    }

    private void refrescarPartidos() {
        int seleccion = tablaPartidos.getSelectedRow();
        ArrayList<PartidoVoley> partidos = controller.getPartidos();
        llenarTabla(modeloPartidos, partidos);
        if (seleccion >= 0 && seleccion < partidos.size()) {
            tablaPartidos.setRowSelectionInterval(seleccion, seleccion);
        }
        actualizarDetalle();
    }

    private void actualizarDetalle() {
        PartidoVoley p = partidoSeleccionado();
        boolean hay = p != null;
        spA.setEnabled(hay);
        spB.setEnabled(hay);
        btnManual.setEnabled(hay);
        btnSimular.setEnabled(hay);
        btnSimularTodos.setEnabled(!controller.getPartidos().isEmpty());

        if (!hay) {
            boolean sinPartidos = controller.getPartidos().isEmpty();
            lblTituloDetalle.setText(sinPartidos ? "No hay partidos" : "Selecciona un partido");
            lblA.setText("Equipo A");
            lblB.setText("Equipo B");
            marcar(lblA, false);
            marcar(lblB, false);
            spA.setValue(0);
            spB.setValue(0);
            lblDetalle.setText("<html>" + (sinPartidos ? "Genera las llaves en la pestaña 2."
                : "Elige un partido de la tabla.") + "</html>");
            return;
        }
        boolean jugado = p.getGanador() != null;
        lblTituloDetalle.setText("Partido #" + (tablaPartidos.getSelectedRow() + 1));
        lblA.setText(p.getEquipoA().getNombre());
        lblB.setText(p.getEquipoB().getNombre());
        spA.setValue(p.getSetsGanadosA());
        spB.setValue(p.getSetsGanadosB());
        marcar(lblA, jugado && p.getGanador() == p.getEquipoA());
        marcar(lblB, jugado && p.getGanador() == p.getEquipoB());
        lblDetalle.setText(textoDetalle(p, jugado));
    }

    private static void marcar(JLabel l, boolean gana) {
        l.setBackground(gana ? Estilo.VERDE_SUAVE : Color.WHITE);
    }

    private static String textoDetalle(PartidoVoley p, boolean jugado) {
        if (!jugado) return "<html>Partido pendiente.<br>Registra los sets o simula el partido.</html>";
        StringBuilder sb = new StringBuilder("<html><b>Ganador: ")
            .append(Estilo.esc(p.getGanador().getNombre())).append("</b><br><br>");
        String d = p.getDetalleSets();
        if (d == null || d.isEmpty() || d.equals("-") || d.equals("Manual")) {
            sb.append("Resultado manual: sin detalle de puntos.");
        } else {
            sb.append("<b>Puntos por set</b>");
            String[] sets = d.split("\\|");
            for (int i = 0; i < sets.length; i++) {
                sb.append("<br>Set ").append(i + 1).append(":  ").append(Estilo.esc(sets[i].trim()));
            }
        }
        return sb.append("</html>").toString();
    }

    // ------------------------------------------------------------------ utilidades
    private static void llenarTabla(DefaultTableModel modelo, ArrayList<PartidoVoley> partidos) {
        modelo.setRowCount(0);
        for (int i = 0; i < partidos.size(); i++) {
            PartidoVoley p = partidos.get(i);
            boolean jugado = p.getGanador() != null;
            modelo.addRow(new Object[]{
                i + 1,
                p.getEquipoA().getNombre(),
                jugado ? p.getSetsGanadosA() + " - " + p.getSetsGanadosB() : "-",
                p.getEquipoB().getNombre(),
                jugado ? p.getGanador().getNombre() : "Pendiente"});
        }
    }

    private void refrescarTodo() {
        refrescarEquipos();
        refrescarLlaves();
        refrescarPartidos();
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "No se pudo completar", JOptionPane.WARNING_MESSAGE);
    }

    private boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }
}