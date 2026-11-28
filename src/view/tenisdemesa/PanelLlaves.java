package view.tenisdemesa;

import model.tenisdemesa.Clasificado;
import model.tenisdemesa.CuadroEliminatorio;
import model.tenisdemesa.JugadorTT;
import model.tenisdemesa.PartidoTT;
import model.tenisdemesa.TorneoTenisDeMesa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/** Pestaña 3: sorteo de llaves, cuadro de eliminación directa y registro de resultados. */
public class PanelLlaves extends JPanel {
    private final VentanaPrincipal app;
    private final LlavesDibujo dibujo = new LlavesDibujo();
    private final JLabel lblEstado = new JLabel(" ");
    private final JPanel barraEstado = Estilo.tarjeta(new BorderLayout(12, 0));
    private final JButton btnSorteo = Estilo.boton("Realizar sorteo", Estilo.NARANJA);

    private final DefaultListModel<PartidoTT> modeloPendientes = new DefaultListModel<>();
    private final JList<PartidoTT> listaPendientes = new JList<>(modeloPendientes);
    private final JLabel lblPendientes = Estilo.subtitulo("Partidos pendientes");
    private final JButton btnRegistrar = Estilo.boton("Registrar resultado", Estilo.VERDE);

    public PanelLlaves(VentanaPrincipal app) {
        this.app = app;
        setLayout(new BorderLayout(14, 12));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        lblEstado.setFont(Estilo.NEGRITA);
        barraEstado.add(lblEstado, BorderLayout.CENTER);
        barraEstado.add(btnSorteo, BorderLayout.EAST);
        add(barraEstado, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(dibujo);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getHorizontalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        JPanel derecha = Estilo.tarjeta(new BorderLayout(0, 10));
        derecha.setPreferredSize(new Dimension(280, 0));
        derecha.add(lblPendientes, BorderLayout.NORTH);
        listaPendientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaPendientes.setFixedCellHeight(34);
        listaPendientes.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foco) {
                JLabel c = (JLabel) super.getListCellRendererComponent(l, v, i, sel, foco);
                PartidoTT p = (PartidoTT) v;
                c.setText(p.getJugadorA().getNombre() + "  vs  " + p.getJugadorB().getNombre());
                c.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
        derecha.add(new JScrollPane(listaPendientes), BorderLayout.CENTER);

        JLabel ayuda = new JLabel("<html>También puedes hacer clic en un partido del cuadro (borde naranja).</html>");
        ayuda.setFont(Estilo.NORMAL);
        ayuda.setForeground(Estilo.GRIS);
        JPanel sur = new JPanel(new BorderLayout(0, 8));
        sur.setOpaque(false);
        sur.add(ayuda, BorderLayout.NORTH);
        sur.add(btnRegistrar, BorderLayout.SOUTH);
        derecha.add(sur, BorderLayout.SOUTH);
        add(derecha, BorderLayout.EAST);

        dibujo.setAlSeleccionar(app::registrarResultado);
        btnRegistrar.addActionListener(e -> registrarSeleccionado());
        btnSorteo.addActionListener(e -> realizarSorteo());
        listaPendientes.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) registrarSeleccionado();
            }
        });
    }

    private void registrarSeleccionado() {
        PartidoTT p = listaPendientes.getSelectedValue();
        if (p == null && !modeloPendientes.isEmpty()) p = modeloPendientes.get(0);
        if (p != null) app.registrarResultado(p);
    }

    private void realizarSorteo() {
        CuadroEliminatorio cuadro;
        try {
            cuadro = app.getController().realizarSorteo();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se puede hacer el sorteo",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        app.refrescarTodo();
        JOptionPane.showMessageDialog(this, resumenSorteo(cuadro), "Sorteo de llaves",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private String resumenSorteo(CuadroEliminatorio cuadro) {
        List<JugadorTT> byes = cuadro.getByes();
        int partidosIniciales = cuadro.getTamano() / 2 - byes.size();
        StringBuilder sb = new StringBuilder();
        sb.append("Sorteo realizado.\n")
          .append("Clasificaron ").append(cuadro.getTotalClasificados()).append(" jugadores.\n")
          .append("Cuadro de ").append(cuadro.getTamano()).append(" posiciones.\n")
          .append("Partidos de la primera ronda: ").append(partidosIniciales).append(".");
        if (!byes.isEmpty()) {
            sb.append("\n\nPasan directo (BYE):");
            for (JugadorTT j : byes) {
                Clasificado origen = cuadro.getOrigen(j);
                sb.append("\n  • ").append(j.getNombre()).append(" (").append(origen.getEtiqueta()).append(")");
            }
        }
        return sb.toString();
    }

    public void refrescar() {
        TorneoTenisDeMesa t = app.getTorneo();
        boolean hayGrupos = !t.getGrupos().isEmpty();
        boolean hayLlaves = t.hayLlaves();
        int pendientesGrupo = t.partidosPendientesGrupo().size();

        dibujo.mostrar(t.getCuadro());
        modeloPendientes.clear();
        for (PartidoTT p : t.partidosPendientesLlaves()) modeloPendientes.addElement(p);
        if (!modeloPendientes.isEmpty()) listaPendientes.setSelectedIndex(0);
        lblPendientes.setText("Partidos pendientes (" + modeloPendientes.size() + ")");

        btnSorteo.setEnabled(hayGrupos && !hayLlaves && pendientesGrupo == 0);
        btnRegistrar.setEnabled(!modeloPendientes.isEmpty());

        barraEstado.setBackground(Color.WHITE);
        lblEstado.setForeground(Color.BLACK);
        if (t.getCampeon() != null) {
            barraEstado.setBackground(new Color(0xFFF3C4));
            lblEstado.setText("Campeón del torneo: " + t.getCampeon().getNombre());
        } else if (!hayGrupos) {
            lblEstado.setText("Primero crea los grupos en la pestaña Jugadores.");
        } else if (!hayLlaves && pendientesGrupo > 0) {
            lblEstado.setText("Faltan " + pendientesGrupo + " partido(s) de grupo por jugar antes de hacer el sorteo.");
        } else if (!hayLlaves) {
            lblEstado.setText("Fase de grupos terminada. Pulsa «Realizar sorteo» para armar las llaves.");
        } else {
            lblEstado.setText("Eliminatorias en curso: " + modeloPendientes.size() + " partido(s) listo(s) para jugar.");
        }
    }
}