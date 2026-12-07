package view.basquet;

import model.basquet.PartidoBasquet;
import model.Equipo;
import view.comun.Estilo;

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
        if (minutosLeidos <= 0) {
            minutosLeidos = 10;
        }

        this.duracionMinutos = minutosLeidos;
        this.segundosRestantes = this.duracionMinutos * 60;

        setTitle("En Vivo: " + partido.getEquipoA().getNombre() + " vs " + partido.getEquipoB().getNombre());
        setSize(750, 520);
        setLocationRelativeTo(null);
        // Al cerrar se libera la ventana (y abajo se detiene el cronómetro)
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Estilo.FONDO);
        setLayout(new BorderLayout());

        JPanel panelSuperior = new JPanel(new GridLayout(2, 1));
        panelSuperior.setOpaque(false);
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));

        lblPeriodo = new JLabel("Período / Cuarto: " + periodoActual, JLabel.CENTER);
        lblPeriodo.setFont(new Font("Arial", Font.BOLD, 16));
        lblPeriodo.setForeground(Estilo.GRANATE);
        panelSuperior.add(lblPeriodo);

        lblCronometro = new JLabel(formatearTiempo(segundosRestantes), JLabel.CENTER);
        lblCronometro.setFont(new Font("Arial", Font.BOLD, 24));
        lblCronometro.setForeground(Estilo.GRANATE);
        panelSuperior.add(lblCronometro);

        add(panelSuperior, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout());
        panelCentro.setOpaque(false);
        lblMarcador = new JLabel(actualizarTextoMarcador(), JLabel.CENTER);
        lblMarcador.setFont(new Font("Arial", Font.PLAIN, 16));
        lblMarcador.setForeground(Estilo.GRANATE);
        panelCentro.add(lblMarcador, BorderLayout.CENTER);
        add(panelCentro, BorderLayout.CENTER);

        JPanel panelSurTotal = new JPanel(new BorderLayout());
        panelSurTotal.setOpaque(false);
        panelSurTotal.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));

        JPanel panelControlTiempo = new JPanel(new FlowLayout());
        panelControlTiempo.setOpaque(false);
        JButton btnPausa = Estilo.boton("Pausar / Reanudar", Estilo.AZUL_UNSA);
        JButton btnReiniciar = Estilo.boton("Reiniciar Reloj", Estilo.GRIS);
        JButton btnOvertime = Estilo.boton("+ Tiempo Extra (Manual)", Estilo.GRANATE);

        panelControlTiempo.add(btnPausa);
        panelControlTiempo.add(btnReiniciar);
        panelControlTiempo.add(btnOvertime);
        panelSurTotal.add(panelControlTiempo, BorderLayout.NORTH);

        JPanel panelPuntos = new JPanel(new GridLayout(1, 2, 10, 10));
        panelPuntos.setOpaque(false);

        JButton btnA1 = Estilo.boton("+1 (Tiro Libre)", Estilo.AZUL_UNSA);
        JButton btnA2 = Estilo.boton("+2 (Canasta)", Estilo.AZUL_UNSA);
        JButton btnA3 = Estilo.boton("+3 (Triple)", Estilo.AZUL_UNSA);
        JButton btnB1 = Estilo.boton("+1 (Tiro Libre)", Estilo.AZUL_UNSA);
        JButton btnB2 = Estilo.boton("+2 (Canasta)", Estilo.AZUL_UNSA);
        JButton btnB3 = Estilo.boton("+3 (Triple)", Estilo.AZUL_UNSA);

        panelPuntos.add(tarjetaEquipo(partido.getEquipoA().getNombre(), btnA1, btnA2, btnA3));
        panelPuntos.add(tarjetaEquipo(partido.getEquipoB().getNombre(), btnB1, btnB2, btnB3));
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

        // Si se cierra la ventana, el cronómetro debe detenerse (evita diálogos fantasma)
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                timer.stop();
            }
        });
    }

    /** Tarjeta blanca con el nombre del equipo y sus tres botones de puntos. */
    private JPanel tarjetaEquipo(String nombre, JButton b1, JButton b2, JButton b3) {
        JPanel botones = new JPanel(new GridLayout(3, 1, 5, 5));
        botones.setOpaque(false);
        botones.add(b1);
        botones.add(b2);
        botones.add(b3);
        JPanel t = Estilo.tarjeta(new BorderLayout(0, 8));
        t.add(Estilo.subtitulo(nombre), BorderLayout.NORTH);
        t.add(botones, BorderLayout.CENTER);
        return t;
    }

    private void manejarFinDePeriodo() {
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

        } else if (partido.getPuntosA() != partido.getPuntosB()) {
            // Fin del partido: recién ahora se define el ganador
            partido.finalizar();
            Equipo ganador = partido.getGanador();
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
            // El período lo incrementa el botón de tiempo extra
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