package app.pruebas;
import com.formdev.flatlaf.FlatLightLaf;
import view.basquet.Interfaz;
import javax.swing.*;

public class MainBasquet {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Error: Por favor espere un momento y vuelva a intentar.");
        }

        SwingUtilities.invokeLater(() -> {
            Interfaz ventana = new Interfaz();
            ventana.setVisible(true);
        });
    }
}