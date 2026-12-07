package view.futbol;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import view.comun.Estilo;
import controller.FutbolController;
import model.Equipo;
import model.futbol.EquipoFutbol;
import model.futbol.EventoPartido;
import model.futbol.JugadorFutbol;
import model.futbol.PartidoFutbol;

/** Pestaña 2: fixture, resultados y eventos (goles y tarjetas) de cada partido. */
class PanelPartidos extends JPanel {

    /** Elemento del combo de jugadores: muestra equipo + jugador. */
    private static class ItemJugador {
        final JugadorFutbol jugador;
        final String equipo;

        ItemJugador(JugadorFutbol jugador, String equipo) {
            this.jugador = jugador;
            this.equipo = equipo;
        }

        @Override
        public String toString() {
            return equipo + " - " + jugador.getNombre() + " (#" + jugador.getNumeroCamiseta() + ")";
        }
    }

    private final FutbolController controller;

    private final JButton btnFixture = Estilo.boton("Generar fixture", Estilo.GRANATE);
    private final DefaultTableModel modeloPartidos = Estilo.modelo(
            "#", "Equipo A", "Goles A", "Goles B", "Equipo B", "Estado");
    private final JTable tabla = Estilo.tabla(modeloPartidos, null, 1, 4);

    // Resultado
    private final JLabel lblEquipoA = new JLabel("Equipo A");
    private final JLabel lblEquipoB = new JLabel("Equipo B");
    private final JSpinner spGolesA = UiUtil.spinner(0, 0, 99);
    private final JSpinner spGolesB = UiUtil.spinner(0, 0, 99);
    private final JButton btnResultado = Estilo.boton("Guardar resultado", Estilo.GRANATE);

    // Penales: los componentes existen pero NO se muestran (formato liga: el empate vale 1 punto).
    // Si se agregan eliminatorias, basta con volver a ponerlos en crearPanelResultado().
    private final JLabel lblPenalesA = new JLabel("Penales equipo A");
    private final JLabel lblPenalesB = new JLabel("Penales equipo B");
    private final JSpinner spPenalesA = UiUtil.spinner(0, 0, 30);
    private final JSpinner spPenalesB = UiUtil.spinner(0, 0, 30);
    private final JButton btnPenales = Estilo.boton("Guardar penales", Estilo.GRANATE);

    // Eventos
    private final JComboBox<EventoPartido.Tipo> cboTipo = new JComboBox<>(EventoPartido.Tipo.values());
    private final DefaultComboBoxModel<ItemJugador> modeloJugadores = new DefaultComboBoxModel<>();
    private final JComboBox<ItemJugador> cboJugador = new JComboBox<>(modeloJugadores);
    private final JSpinner spMinuto = UiUtil.spinner(1, 0, 130);
    private final JButton btnEvento = Estilo.boton("Agregar evento", Estilo.GRANATE);
    private final JButton btnQuitarEvento = Estilo.boton("Quitar evento seleccionado", Estilo.ROJO);    
    private final DefaultListModel<EventoPartido> modeloEventos = new DefaultListModel<>();
    private final JList<EventoPartido> listaEventos = new JList<>(modeloEventos);

    PanelPartidos(FutbolController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblFormato = new JLabel("Formato liga: todos contra todos, una sola vuelta. "
                + "Cada equipo necesita " + model.futbol.TorneoFutbol.MIN_TITULARES + " titulares.");
        lblFormato.setFont(Estilo.NORMAL);
        lblFormato.setForeground(Estilo.GRIS);
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barra.setOpaque(false);
        barra.add(btnFixture);
        barra.add(lblFormato);
        add(barra, BorderLayout.NORTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        JPanel tarjetaTabla = Estilo.tarjeta(new BorderLayout(0, 8));
        tarjetaTabla.add(Estilo.subtitulo("Fixture"), BorderLayout.NORTH);
        tarjetaTabla.add(scrollTabla, BorderLayout.CENTER);

        listaEventos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel inferior = new JPanel(new GridLayout(1, 2, 10, 0));
        inferior.setOpaque(false);
        inferior.add(crearPanelResultado());
        inferior.add(crearPanelEventos());

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tarjetaTabla, inferior);
        split.setResizeWeight(0.5);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarDetalle();
            }
        });
        listaEventos.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                btnQuitarEvento.setEnabled(listaEventos.getSelectedValue() != null);
            }
        });
        btnFixture.addActionListener(e -> generarFixture());
        btnResultado.addActionListener(e -> guardarResultado());
        btnPenales.addActionListener(e -> guardarPenales());
        btnEvento.addActionListener(e -> agregarEvento());
        btnQuitarEvento.addActionListener(e -> quitarEvento());
        actualizarDetalle();
    }

    private JPanel crearPanelResultado() {
        JPanel form = UiUtil.formulario();
        UiUtil.fila(form, 0, lblEquipoA, spGolesA);
        UiUtil.fila(form, 1, lblEquipoB, spGolesB);
        UiUtil.filaBoton(form, 2, btnResultado);
        // Penales ocultos: en liga un empate vale 1 punto y los penales no cuentan.

        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(form, BorderLayout.NORTH);

        JPanel tarjeta = Estilo.tarjeta(new BorderLayout(0, 8));
        tarjeta.add(Estilo.subtitulo("Resultado del partido seleccionado"), BorderLayout.NORTH);
        tarjeta.add(centro, BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel crearPanelEventos() {
        JPanel form = UiUtil.formulario();
        UiUtil.fila(form, 0, "Tipo", cboTipo);
        UiUtil.fila(form, 1, "Jugador", cboJugador);
        UiUtil.fila(form, 2, "Minuto", spMinuto);
        UiUtil.filaBoton(form, 3, btnEvento);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.setOpaque(false);
        pie.add(btnQuitarEvento);

        JScrollPane scroll = new JScrollPane(listaEventos);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));

        JPanel centro = new JPanel(new BorderLayout(0, 6));
        centro.setOpaque(false);
        centro.add(form, BorderLayout.NORTH);
        centro.add(scroll, BorderLayout.CENTER);
        centro.add(pie, BorderLayout.SOUTH);

        JPanel tarjeta = Estilo.tarjeta(new BorderLayout(0, 8));
        tarjeta.add(Estilo.subtitulo("Eventos del partido (goles y tarjetas)"), BorderLayout.NORTH);
        tarjeta.add(centro, BorderLayout.CENTER);
        return tarjeta;
    }

    // ---------- Acciones ----------

    /** Fila seleccionada de la tabla; si no hay ninguna avisa con un mensaje claro. */
    private int partidoSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Selecciona un partido de la tabla");
        }
        return fila;
    }

    private void generarFixture() {
        try {
            controller.generarFixture();
            refrescar();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiUtil.aviso(this, ex);
        }
    }

    private void guardarResultado() {
        try {
            controller.registrarResultado(partidoSeleccionado(), UiUtil.valor(spGolesA), UiUtil.valor(spGolesB));
            refrescar();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiUtil.aviso(this, ex);
        }
    }

    private void guardarPenales() {
        try {
            controller.registrarPenales(partidoSeleccionado(), UiUtil.valor(spPenalesA), UiUtil.valor(spPenalesB));
            refrescar();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiUtil.aviso(this, ex);
        }
    }

    private void agregarEvento() {
        try {
            ItemJugador item = (ItemJugador) cboJugador.getSelectedItem();
            if (item == null) {
                throw new IllegalArgumentException("No hay jugadores en este partido");
            }
            controller.agregarEvento(partidoSeleccionado(), (EventoPartido.Tipo) cboTipo.getSelectedItem(),
                    item.jugador, UiUtil.valor(spMinuto));
            actualizarDetalle();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiUtil.aviso(this, ex);
        }
    }

    private void quitarEvento() {
        try {
            controller.quitarEvento(partidoSeleccionado(), listaEventos.getSelectedValue());
            actualizarDetalle();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiUtil.aviso(this, ex);
        }
    }

    // ---------- Refresco de la vista ----------

    /** Vuelve a cargar los partidos desde el controlador, conservando la fila seleccionada. */
    void refrescar() {
        int seleccionada = tabla.getSelectedRow();
        modeloPartidos.setRowCount(0);
        ArrayList<PartidoFutbol> partidos = controller.getPartidos();
        for (int i = 0; i < partidos.size(); i++) {
            PartidoFutbol p = partidos.get(i);
            boolean jugado = p.isJugado();
            String estado = !jugado ? "Pendiente"
                    : (p.isHuboPenales() ? "Jugado (pen. " + p.getPenalesA() + "-" + p.getPenalesB() + ")" : "Jugado");
            modeloPartidos.addRow(new Object[]{
                i + 1, p.getEquipoA().getNombre(),
                jugado ? String.valueOf(p.getGolesA()) : "-",
                jugado ? String.valueOf(p.getGolesB()) : "-",
                p.getEquipoB().getNombre(), estado});
        }
        btnFixture.setEnabled(!controller.fixtureGenerado() && controller.getEquipos().size() >= 2);
        if (seleccionada >= 0 && seleccionada < partidos.size()) {
            tabla.setRowSelectionInterval(seleccionada, seleccionada);
        } else {
            actualizarDetalle();
        }
    }

    /** Actualiza los paneles de resultado y eventos segun el partido seleccionado. */
    private void actualizarDetalle() {
        int fila = tabla.getSelectedRow();
        modeloEventos.clear();
        modeloJugadores.removeAllElements();
        btnQuitarEvento.setEnabled(false);

        ArrayList<PartidoFutbol> partidos = controller.getPartidos();
        if (fila < 0 || fila >= partidos.size()) {
            lblEquipoA.setText("Equipo A");
            lblEquipoB.setText("Equipo B");
            lblPenalesA.setText("Penales equipo A");
            lblPenalesB.setText("Penales equipo B");
            spGolesA.setEnabled(false);
            spGolesB.setEnabled(false);
            btnResultado.setEnabled(false);
            spPenalesA.setEnabled(false);
            spPenalesB.setEnabled(false);
            btnPenales.setEnabled(false);
            btnEvento.setEnabled(false);
            return;
        }

        PartidoFutbol p = partidos.get(fila);
        lblEquipoA.setText(p.getEquipoA().getNombre());
        lblEquipoB.setText(p.getEquipoB().getNombre());
        spGolesA.setValue(p.isJugado() ? p.getGolesA() : 0);
        spGolesB.setValue(p.isJugado() ? p.getGolesB() : 0);
        spGolesA.setEnabled(!p.isJugado());
        spGolesB.setEnabled(!p.isJugado());
        btnResultado.setEnabled(!p.isJugado());

        // Penales: componentes ocultos, se mantienen coherentes por si se vuelven a mostrar
        boolean puedePenales = p.isJugado() && p.getGolesA() == p.getGolesB() && !p.isHuboPenales();
        lblPenalesA.setText("Penales " + p.getEquipoA().getNombre());
        lblPenalesB.setText("Penales " + p.getEquipoB().getNombre());
        spPenalesA.setValue(p.isHuboPenales() ? p.getPenalesA() : 0);
        spPenalesB.setValue(p.isHuboPenales() ? p.getPenalesB() : 0);
        spPenalesA.setEnabled(puedePenales);
        spPenalesB.setEnabled(puedePenales);
        btnPenales.setEnabled(puedePenales);

        for (Equipo equipo : new Equipo[]{p.getEquipoA(), p.getEquipoB()}) {
            if (equipo instanceof EquipoFutbol) {
                for (JugadorFutbol j : ((EquipoFutbol) equipo).getPlantel()) {
                    modeloJugadores.addElement(new ItemJugador(j, equipo.getNombre()));
                }
            }
        }
        btnEvento.setEnabled(modeloJugadores.getSize() > 0 && p.isJugado());
        btnEvento.setToolTipText(p.isJugado() ? null : "Registra primero el resultado del partido");
        for (EventoPartido ev : p.getEventos()) {
            modeloEventos.addElement(ev);
        }
    }
}