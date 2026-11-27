package view.basquet;

import model.basquet.PartidoBasquet;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class VentanaPartido extends JFrame {
    private PartidoBasquet partido;
    private JLabel lblMarcador, lblCronometro, lblPeriodo;
    private int segundosRestantes;
    private int duracionMinutos; // Guardamos los minutos como atributo de la clase
    private Timer timer;
    private boolean estaPausado = false;
    private int periodoActual = 1;

    public VentanaPartido(PartidoBasquet partido) {
        this.partido = partido;

        // Pedir la duración del período en minutos al abrir la ventana
        String inputTiempo = JOptionPane.showInputDialog(this, 
                "Ingresa la duración del período en minutos (ej: 10 o 12):", 
                "Configurar Tiempo de Juego", 
                JOptionPane.QUESTION_MESSAGE);
        
        int minutosLeidos = 10; // Valor por defecto
        try {
            if (inputTiempo != null && !inputTiempo.trim().isEmpty()) {
                minutosLeidos = Integer.parseInt(inputTiempo.trim());
            }
        } catch (NumberFormatException e) {
            minutosLeidos = 10;
        }
        
        this.duracionMinutos = minutosLeidos;
        this.segundosRestantes = this.duracionMinutos * 60;

        setTitle("En Vivo: " + partido.getEquipoA().getNombre() + " vs " + partido.getEquipoB().getNombre());
        setSize(700, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- PANEL NORTE: Cronómetro y Período ---
        JPanel panelSuperior = new JPanel(new GridLayout(2, 1));
        
        lblPeriodo = new JLabel("Período / Cuarto: " + periodoActual, JLabel.CENTER);
        lblPeriodo.setFont(new Font("Arial", Font.BOLD, 15));
        panelSuperior.add(lblPeriodo);

        lblCronometro = new JLabel(formatearTiempo(segundosRestantes), JLabel.CENTER);
        lblCronometro.setFont(new Font("Arial", Font.BOLD, 22));
        panelSuperior.add(lblCronometro);

        add(panelSuperior, BorderLayout.NORTH);

        // --- PANEL CENTRO: Marcador ---
        JPanel panelCentro = new JPanel(new BorderLayout());
        lblMarcador = new JLabel(actualizarTextoMarcador(), JLabel.CENTER);
        lblMarcador.setFont(new Font("Arial", Font.PLAIN, 16));
        panelCentro.add(lblMarcador, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);

        // --- PANEL SUR: Controles de Tiempo y Anotaciones (+1, +2, +3) ---
        JPanel panelSurTotal = new JPanel(new BorderLayout());

        // Controles de tiempo (Pausa, Reiniciar, Overtime)
        JPanel panelControlTiempo = new JPanel(new FlowLayout());
        JButton btnPausa = new JButton("Pausar / Reanudar Reloj");
        JButton btnReiniciar = new JButton("Reiniciar Reloj");
        JButton btnOvertime = new JButton("+ Tiempo Extra (5 min)");
        
        panelControlTiempo.add(btnPausa);
        panelControlTiempo.add(btnReiniciar);
        panelControlTiempo.add(btnOvertime);
        panelSurTotal.add(panelControlTiempo, BorderLayout.NORTH);

        // Botones de Puntos por Equipo
        JPanel panelPuntos = new JPanel(new GridLayout(1, 2, 10, 10));

        // Equipo A
        JPanel panelEquipoA = new JPanel(new GridLayout(3, 1, 5, 5));
        panelEquipoA.setBorder(BorderFactory.createTitledBorder(partido.getEquipoA().getNombre()));
        JButton btnA1 = new JButton("+1 (Tiro Libre)");
        JButton btnA2 = new JButton("+2 (Canasta)");
        JButton btnA3 = new JButton("+3 (Triple)");
        panelEquipoA.add(btnA1);
        panelEquipoA.add(btnA2);
        panelEquipoA.add(btnA3);

        // Equipo B
        JPanel panelEquipoB = new JPanel(new GridLayout(3, 1, 5, 5));
        panelEquipoB.setBorder(BorderFactory.createTitledBorder(partido.getEquipoB().getNombre()));
        JButton btnB1 = new JButton("+1 (Tiro Libre)");
        JButton btnB2 = new JButton("+2 (Canasta)");
        JButton btnB3 = new JButton("+3 (Triple)");
        panelEquipoB.add(btnB1);
        panelEquipoB.add(btnB2);
        panelEquipoB.add(btnB3);

        panelPuntos.add(panelEquipoA);
        panelPuntos.add(panelEquipoB);
        panelSurTotal.add(panelPuntos, BorderLayout.CENTER);

        add(panelSurTotal, BorderLayout.SOUTH);

        // --- EVENTOS DE PUNTUACIÓN ---
        btnA1.addActionListener(e -> sumarPuntosA(1));
        btnA2.addActionListener(e -> sumarPuntosA(2));
        btnA3.addActionListener(e -> sumarPuntosA(3));

        btnB1.addActionListener(e -> sumarPuntosB(1));
        btnB2.addActionListener(e -> sumarPuntosB(2));
        btnB3.addActionListener(e -> sumarPuntosB(3));

        // --- EVENTOS DE TIEMPO ---
        btnPausa.addActionListener(e -> {
            if (estaPausado) {
                timer.start();
                estaPausado = false;
            } else {
                timer.stop();
                estaPausado = true;
            }
        });

        btnReiniciar.addActionListener(e -> {
            segundosRestantes = duracionMinutos * 60;
            lblCronometro.setText(formatearTiempo(segundosRestantes));
        });

        btnOvertime.addActionListener(e -> {
            periodoActual++;
            lblPeriodo.setText("¡TIEMPO EXTRA / OVERTIME! (Período " + periodoActual + ")");
            segundosRestantes = 300; // 5 minutos extra en básquet real
            lblCronometro.setText(formatearTiempo(segundosRestantes));
            timer.start();
            estaPausado = false;
        });

        // Configuración del Temporizador (Cuenta Regresiva hacia atrás)
        timer = new Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (segundosRestantes > 0) {
                    segundosRestantes--;
                    lblCronometro.setText(formatearTiempo(segundosRestantes));
                } else {
                    timer.stop();
                    JOptionPane.showMessageDialog(null, "¡Terminó el tiempo del período " + periodoActual + "!");
                }
            }
        });
        timer.start();
    }

    private void sumarPuntosA(int puntos) {
        int nuevos = partido.getPuntosA() + puntos;
        partido.registrarMarcador(nuevos, partido.getPuntosB());
        lblMarcador.setText(actualizarTextoMarcador());
    }

    private void sumarPuntosB(int puntos) {
        int nuevos = partido.getPuntosB() + puntos;
        partido.registrarMarcador(partido.getPuntosA(), nuevos);
        lblMarcador.setText(actualizarTextoMarcador());
    }

    private String formatearTiempo(int totalSegundos) {
        int m = totalSegundos / 60;
        int s = totalSegundos % 60;
        return String.format("Tiempo Restante: %02d:%02d", m, s);
    }

    private String actualizarTextoMarcador() {
        return "<html><center><h2><b>" + partido.getEquipoA().getNombre() + "</b>: " + partido.getPuntosA() + 
               " &nbsp;&nbsp; VS &nbsp;&nbsp; <b>" + partido.getEquipoB().getNombre() + "</b>: " + partido.getPuntosB() + "</h2></center></html>";
    }
}