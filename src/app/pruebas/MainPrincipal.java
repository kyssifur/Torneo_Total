package app.pruebas;

import com.formdev.flatlaf.FlatLightLaf;
import view.basquet.Interfaz;
import view.futbol.PanelFutbol;
import view.tenisdemesa.VentanaPrincipal;
import view.voley.VentanaVoley;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainPrincipal extends JFrame {

    public MainPrincipal() {
        setTitle("Torneo Total - Menú Principal");
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JLabel lblTitulo = new JLabel("Seleccione el Deporte", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelBtn = new JPanel();
        panelBtn.setLayout(new GridLayout(5, 1, 10, 10));
        panelBtn.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));

        JButton btnBasquet = new JButton("🏀 Básquet");
        JButton btnFutbol = new JButton("⚽ Fútbol");
        JButton btnVoley = new JButton("🏐 Vóley");
        JButton btnTenisMesa = new JButton("🏓 Tenis de Mesa");
        JButton btnSalir = new JButton("Salir del Programa");

        btnBasquet.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                Interfaz ventanaBasquet = new Interfaz();
                ventanaBasquet.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                ventanaBasquet.addWindowListener(new WindowAdapter() {
                     public void windowClosed(WindowEvent windowEvent) {
                        new MainPrincipal().setVisible(true);
                    }
                });
                ventanaBasquet.setVisible(true);
            }
        });

        btnFutbol.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                JFrame ventanaFutbol = new JFrame("Torneo - Fútbol");
                ventanaFutbol.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                ventanaFutbol.setSize(800, 600);
                ventanaFutbol.setLocationRelativeTo(null);
                ventanaFutbol.add(new PanelFutbol());
                ventanaFutbol.addWindowListener(new WindowAdapter() {
                     public void windowClosed(WindowEvent windowEvent) {
                        new MainPrincipal().setVisible(true);
                    }
                });
                ventanaFutbol.setVisible(true);
            }
        });

        btnVoley.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                VentanaVoley ventanaVoley = new VentanaVoley();
                ventanaVoley.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                ventanaVoley.addWindowListener(new WindowAdapter() {
                     public void windowClosed(WindowEvent windowEvent) {
                        new MainPrincipal().setVisible(true);
                    }
                });
                ventanaVoley.setVisible(true);
            }
        });

        btnTenisMesa.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                VentanaPrincipal ventanaTenis = new VentanaPrincipal();
                ventanaTenis.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                ventanaTenis.addWindowListener(new WindowAdapter() {
                     public void windowClosed(WindowEvent windowEvent) {
                        new MainPrincipal().setVisible(true);
                    }
                });
                ventanaTenis.setVisible(true);
            }
        });

        btnSalir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        panelBtn.add(btnBasquet);
        panelBtn.add(btnFutbol);
        panelBtn.add(btnVoley);
        panelBtn.add(btnTenisMesa);
        panelBtn.add(btnSalir);

        add(panelBtn, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("No se pudo cargar, intente mas tarde.");
        }

        SwingUtilities.invokeLater(() -> {
            new MainPrincipal().setVisible(true);
        });
    }
}