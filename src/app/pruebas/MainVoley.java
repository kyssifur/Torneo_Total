package app.pruebas;
import view.voley.VentanaVoley;

public class MainVoley {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            VentanaVoley v = new VentanaVoley();
            v.setDefaultCloseOperation(javax.swing.JFrame.EXIT_ON_CLOSE);
            v.setVisible(true);
        });
    }
}