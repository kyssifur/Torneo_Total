package model.voley;
import model.Equipo;

public class PartidoVoley {
    private Equipo equipoA;
    private Equipo equipoB;
    private int setsGanadosA;
    private int setsGanadosB;
    private Equipo ganador;
    private String detalleSets;

    public PartidoVoley(Equipo equipoA, Equipo equipoB) {
        this.equipoA = equipoA;
        this.equipoB = equipoB;
        this.setsGanadosA = 0;
        this.setsGanadosB = 0;
        this.detalleSets = "-";
    }

    public void registrarPunto(Equipo eq) {
    }

    public void registrarMarcador(int setsA, int setsB) {
        this.setsGanadosA = setsA;
        this.setsGanadosB = setsB;
        this.ganador = null;
        if (this.setsGanadosA >= 3) {
            this.ganador = equipoA;
        } else if (this.setsGanadosB >= 3) {
            this.ganador = equipoB;
        }
        if (setsA > 0 || setsB > 0) {
            this.detalleSets = "Manual";
        }
    }

    public void simularPartido() {
        this.setsGanadosA = 0;
        this.setsGanadosB = 0;
        this.ganador = null;
        this.detalleSets = "";

        int fuerzaTotal = equipoA.getFuerza() + equipoB.getFuerza();
        double probA = 0.5;
        if (fuerzaTotal > 0) {
            probA = (double) equipoA.getFuerza() / fuerzaTotal;
        }

        while (setsGanadosA < 3 && setsGanadosB < 3) {
            int limite = 25;
            if (setsGanadosA == 2 && setsGanadosB == 2) {
                limite = 15;
            }
            int ptsA = 0;
            int ptsB = 0;
            while (!((ptsA >= limite || ptsB >= limite) && Math.abs(ptsA - ptsB) >= 2)) {
                if (Math.random() < probA) {
                    ptsA++;
                } else {
                    ptsB++;
                }
            }
            if (ptsA > ptsB) {
                setsGanadosA++;
            } else {
                setsGanadosB++;
            }
            if (!detalleSets.equals("")) {
                detalleSets += " | ";
            }
            detalleSets += ptsA + "-" + ptsB;
        }

        if (setsGanadosA >= 3) {
            this.ganador = equipoA;
        } else {
            this.ganador = equipoB;
        }
    }

    public Equipo getEquipoA() {
        return equipoA;
    }

    public Equipo getEquipoB() {
        return equipoB;
    }

    public int getSetsGanadosA() {
        return setsGanadosA;
    }

    public int getSetsGanadosB() {
        return setsGanadosB;
    }

    public Equipo getGanador() {
        return ganador;
    }

    public String getDetalleSets() {
        return detalleSets;
    }

    public void setDetalleSets(String detalleSets) {
        this.detalleSets = detalleSets;
    }
}