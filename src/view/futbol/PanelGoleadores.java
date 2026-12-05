package view.futbol;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import controller.FutbolController;
import model.futbol.FilaGoleadorFutbol;

/** Pestaña 4: tabla de goleadores (solo lectura). */
class PanelGoleadores extends JPanel {

    private final FutbolController controller;
    private final DefaultTableModel modelo = UiUtil.modeloTabla(
            "Pos", "Jugador", "Equipo", "Goles", "Amarillas", "Rojas");
    private final JTable tabla = new JTable(modelo);
    private final JLabel lblNota = new JLabel();

    PanelGoleadores(FutbolController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabla.setRowHeight(26);
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        UiUtil.centrar(tabla, 0, 3, 4, 5);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(lblNota, BorderLayout.SOUTH);
    }

    void refrescar() {
        modelo.setRowCount(0);
        int pos = 1;
        for (FilaGoleadorFutbol f : controller.getGoleadores()) {
            modelo.addRow(new Object[]{
                pos++, f.getJugador().getNombre(), f.getEquipo(), f.getGoles(),
                f.getJugador().getTarjetasAmarillas(), f.getJugador().getTarjetasRojas()});
        }
        lblNota.setText(modelo.getRowCount() == 0
                ? "Aún no hay goles registrados. Agrégalos como eventos en «Partidos y resultados»."
                : "Se cuentan los goles registrados como eventos de cada partido.");
    }
}