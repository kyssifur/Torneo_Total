package app.pruebas;

import view.basquet.Interfaz;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class MainBasquet {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("com.formdev.flatlaf.FlatLightLaf");
        } catch (Exception ex) {
            // FlatLaf no está en lib/: se usa el aspecto por defecto
        }
        SwingUtilities.invokeLater(() -> new Interfaz().setVisible(true));
    }
}