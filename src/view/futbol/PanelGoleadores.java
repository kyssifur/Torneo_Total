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
import view.comun.Estilo;

/** Pestaña 4: tabla de goleadores (solo lectura). */
class PanelGoleadores extends JPanel {

    private final FutbolController controller;
    private final DefaultTableModel modelo = Estilo.modelo(
            "Pos", "Jugador", "Equipo", "Goles", "Amarillas", "Rojas");
    private final JTable tabla = Estilo.tabla(modelo, null, 1, 2);
    private final JLabel lblNota = new JLabel();

    PanelGoleadores(FutbolController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        lblNota.setFont(Estilo.NORMAL);
        lblNota.setForeground(Estilo.GRIS);

        JPanel tarjeta = Estilo.tarjeta(new BorderLayout(0, 8));
        tarjeta.add(Estilo.subtitulo("Goleadores"), BorderLayout.NORTH);
        tarjeta.add(scroll, BorderLayout.CENTER);
        tarjeta.add(lblNota, BorderLayout.SOUTH);
        add(tarjeta, BorderLayout.CENTER);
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