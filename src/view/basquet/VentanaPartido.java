package view.basquet;

import model.basquet.PartidoBasquet;
import model.Equipo;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class VentanaPartido extends JFrame {
    private PartidoBasquet partido;
    private JLabel lblMarcador, lblCronometro, lblPeriodo;
    private int segundosRestantes;
    private int duracionMinutos;
    private Timer timer;
    private boolean estaPausado = false;
    private int periodoActual = 1;
    private final int MAX_PERIODOS_REGULARES = 4;

    public VentanaPartido(PartidoBasquet partido) {
        this.partido = partido;

        String inputTiempo = JOptionPane.showInputDialog(this, 
                "Ingresa la duración del período en minutos (ej: 10 o 12):", 
                "Configurar Tiempo de Juego", 
                JOptionPane.QUESTION_MESSAGE);
        
        int minutosLeidos = 10;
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
        setSize(750, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel panelSuperior = new JPanel(new GridLayout(2, 1));
        
        lblPeriodo = new JLabel("Período / Cuarto: " + periodoActual, JLabel.CENTER);
        lblPeriodo.setFont(new Font("Arial", Font.BOLD, 16));
        panelSuperior.add(lblPeriodo);

        lblCronometro = new JLabel(formatearTiempo(segundosRestantes), JLabel.CENTER);
        lblCronometro.setFont(new Font("Arial", Font.BOLD, 24));
        panelSuperior.add(lblCronometro);

        add(panelSuperior, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout());
        lblMarcador = new JLabel(actualizarTextoMarcador(), JLabel.CENTER);
        lblMarcador.setFont(new Font("Arial", Font.PLAIN, 16));
        panelCentro.add(lblMarcador, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);

        JPanel panelSurTotal = new JPanel(new BorderLayout());

        JPanel panelControlTiempo = new JPanel(new FlowLayout());
        JButton btnPausa = new JButton("Pausar / Reanudar");
        JButton btnReiniciar = new JButton("Reiniciar Reloj");
        JButton btnOvertime = new JButton("+ Tiempo Extra (Manual)");
        
        panelControlTiempo.add(btnPausa);
        panelControlTiempo.add(btnReiniciar);
        panelControlTiempo.add(btnOvertime);
        panelSurTotal.add(panelControlTiempo, BorderLayout.NORTH);

        JPanel panelPuntos = new JPanel(new GridLayout(1, 2, 10, 10));

        JPanel panelEquipoA = new JPanel(new GridLayout(3, 1, 5, 5));
        panelEquipoA.setBorder(BorderFactory.createTitledBorder(partido.getEquipoA().getNombre()));
        JButton btnA1 = new JButton("+1 (Tiro Libre)");
        JButton btnA2 = new JButton("+2 (Canasta)");
        JButton btnA3 = new JButton("+3 (Triple)");
        panelEquipoA.add(btnA1);
        panelEquipoA.add(btnA2);
        panelEquipoA.add(btnA3);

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

        btnA1.addActionListener(e -> sumarPuntosA(1));
        btnA2.addActionListener(e -> sumarPuntosA(2));
        btnA3.addActionListener(e -> sumarPuntosA(3));

        btnB1.addActionListener(e -> sumarPuntosB(1));
        btnB2.addActionListener(e -> sumarPuntosB(2));
        btnB3.addActionListener(e -> sumarPuntosB(3));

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
            lblPeriodo.setText("⚡ TIEMPO EXTRA (Período " + periodoActual + ")");
            segundosRestantes = 300;
            lblCronometro.setText(formatearTiempo(segundosRestantes));
            timer.start();
            estaPausado = false;
        });

        timer = new Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (segundosRestantes > 0) {
                    segundosRestantes--;
                    lblCronometro.setText(formatearTiempo(segundosRestantes));
                } else {
                    timer.stop();
                    manejarFinDePeriodo();
                }
            }
        });
        timer.start();
    }

    private void manejarFinDePeriodo() {
        partido.registrarMarcador(partido.getPuntosA(), partido.getPuntosB());

        if (periodoActual < MAX_PERIODOS_REGULARES) {
            JOptionPane.showMessageDialog(this, 
                "¡Terminó el Período " + periodoActual + "!\nMarcador parcial:\n" + 
                partido.getEquipoA().getNombre() + " (" + partido.getPuntosA() + ") - " + 
                partido.getEquipoB().getNombre() + " (" + partido.getPuntosB() + ")\n\nPresiona Aceptar para iniciar el siguiente período.", 
                "Fin de Período", JOptionPane.INFORMATION_MESSAGE);

            periodoActual++;
            lblPeriodo.setText("Período / Cuarto: " + periodoActual);
            segundosRestantes = duracionMinutos * 60;
            lblCronometro.setText(formatearTiempo(segundosRestantes));
            timer.start();
            estaPausado = false;

        } else {
            Equipo ganador = partido.getGanador();

            if (ganador != null) {
                JOptionPane.showMessageDialog(this, 
                    " ¡PARTIDO TERMINADO! \n\nEl ganador es: " + ganador.getNombre() + 
                    "\nMarcador Final:\n" + partido.getEquipoA().getNombre() + " (" + partido.getPuntosA() + ") vs " + 
                    partido.getEquipoB().getNombre() + " (" + partido.getPuntosB() + ")", 
                    "Resultado Final", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, 
                    " ¡EMPATE AL FINAL DEL TIEMPO REGULAR! \n\nMarcador: " + partido.getPuntosA() + " - " + partido.getPuntosB() + 
                    "\n\nEl partido está empatado. Usa el botón '+ Tiempo Extra (Manual)' para jugar 5 minutos más.", 
                    "Empate", JOptionPane.WARNING_MESSAGE);
                
                periodoActual++;
                lblPeriodo.setText("⚡ TIEMPO EXTRA (Período " + periodoActual + ")");
            }
        }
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
        String estadoGanador = "";
        if (partido.getPuntosA() > partido.getPuntosB()) {
            estadoGanador = "<br><font color='green'><b>(Va ganando: " + partido.getEquipoA().getNombre() + ")</b></font>";
        } else if (partido.getPuntosB() > partido.getPuntosA()) {
            estadoGanador = "<br><font color='green'><b>(Va ganando: " + partido.getEquipoB().getNombre() + ")</b></font>";
        } else {
            estadoGanador = "<br><font color='orange'><b>(EMPATE)</b></font>";
        }

        return "<html><center><h2><b>" + partido.getEquipoA().getNombre() + "</b>: " + partido.getPuntosA() + 
               " &nbsp;&nbsp; VS &nbsp;&nbsp; <b>" + partido.getEquipoB().getNombre() + "</b>: " + partido.getPuntosB() + 
               "</h2>" + estadoGanador + "</center></html>";
    }
}