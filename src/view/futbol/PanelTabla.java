package view.futbol;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import controller.FutbolController;
import model.futbol.FilaPosicionFutbol;
import view.comun.Estilo;

/** Pestaña 3: tabla de posiciones (solo lectura). */
class PanelTabla extends JPanel {

    private final FutbolController controller;
    private final DefaultTableModel modelo = Estilo.modelo(
            "Pos", "Equipo", "PJ", "G", "E", "P", "GF", "GC", "DG", "Pts");
    private boolean hayLider = false;   // debe declararse antes de la tabla (la usa su lambda)
    private final JTable tabla = Estilo.tabla(modelo,
            fila -> (hayLider && fila == 0) ? Estilo.VERDE_SUAVE : null, 1);

    PanelTabla(FutbolController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabla.getColumnModel().getColumn(0).setMaxWidth(50);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));

        JLabel nota = new JLabel("Orden: puntos, diferencia de goles y goles a favor. "
                + "3 puntos por victoria y 1 por empate.");
        nota.setFont(Estilo.NORMAL);
        nota.setForeground(Estilo.GRIS);

        JPanel tarjeta = Estilo.tarjeta(new BorderLayout(0, 8));
        tarjeta.add(Estilo.subtitulo("Tabla de posiciones"), BorderLayout.NORTH);
        tarjeta.add(scroll, BorderLayout.CENTER);
        tarjeta.add(nota, BorderLayout.SOUTH);
        add(tarjeta, BorderLayout.CENTER);
    }

    void refrescar() {
        modelo.setRowCount(0);
        hayLider = false;
        int pos = 1;
        for (FilaPosicionFutbol f : controller.getTabla()) {
            if (f.getJugados() > 0) hayLider = true;
            modelo.addRow(new Object[]{
                pos++, f.getEquipo().getNombre(), f.getJugados(), f.getGanados(), f.getEmpatados(),
                f.getPerdidos(), f.getGolesFavor(), f.getGolesContra(), f.getDiferenciaGoles(), f.getPuntos()});
        }
    }
}