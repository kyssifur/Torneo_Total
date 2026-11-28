package model.tenisdemesa;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CuadroEliminatorio {
    private final List<List<Cruce>> rondas = new ArrayList<>();
    private final Map<JugadorTT, Clasificado> origen = new HashMap<>();

    CuadroEliminatorio(List<Cruce> primeraRonda, List<Clasificado> clasificados) {
        rondas.add(primeraRonda);
        for (int cruces = primeraRonda.size() / 2; cruces >= 1; cruces /= 2) {
            List<Cruce> ronda = new ArrayList<>();
            for (int i = 0; i < cruces; i++) ronda.add(Cruce.porDefinir());
            rondas.add(ronda);
        }
        for (Clasificado c : clasificados) origen.put(c.getJugador(), c);
        actualizar();
    }

    private CuadroEliminatorio() {}

    /** Reconstruye un cuadro guardado respetando el sorteo original. */
    public static CuadroEliminatorio restaurar(List<List<Cruce>> rondasGuardadas, List<Clasificado> clasificados) {
        if (rondasGuardadas.isEmpty()) {
            throw new IllegalArgumentException("El cuadro no tiene rondas.");
        }
        for (int r = 0; r < rondasGuardadas.size(); r++) {
            if (rondasGuardadas.get(r).size() != 1 << (rondasGuardadas.size() - 1 - r)) {
                throw new IllegalArgumentException("El cuadro está incompleto en la ronda " + (r + 1) + ".");
            }
        }
        for (int r = 1; r < rondasGuardadas.size(); r++) {
            List<Cruce> previa = rondasGuardadas.get(r - 1);
            for (int i = 0; i < rondasGuardadas.get(r).size(); i++) {
                Cruce cruce = rondasGuardadas.get(r).get(i);
                if (!Objects.equals(cruce.getJugadorA(), previa.get(2 * i).getGanador())
                        || !Objects.equals(cruce.getJugadorB(), previa.get(2 * i + 1).getGanador())) {
                    throw new IllegalArgumentException("Los ganadores no coinciden con la ronda siguiente.");
                }
            }
        }
        CuadroEliminatorio cuadro = new CuadroEliminatorio();
        for (List<Cruce> ronda : rondasGuardadas) cuadro.rondas.add(new ArrayList<>(ronda));
        for (Clasificado c : clasificados) cuadro.origen.put(c.getJugador(), c);
        return cuadro;
    }

    public List<Clasificado> getClasificados() { return new ArrayList<>(origen.values()); }

    /** Pasa los ganadores de cada ronda a la siguiente y crea los partidos que ya tienen a sus dos jugadores. */
    public void actualizar() {
        for (int r = 1; r < rondas.size(); r++) {
            List<Cruce> previa = rondas.get(r - 1);
            List<Cruce> actual = rondas.get(r);
            for (int i = 0; i < actual.size(); i++) {
                actual.get(i).asignar(previa.get(2 * i).getGanador(), previa.get(2 * i + 1).getGanador());
            }
        }
    }

    public List<List<Cruce>> getRondas() { return Collections.unmodifiableList(rondas); }

    public int getTamano() { return rondas.get(0).size() * 2; }

    public int getTotalClasificados() { return origen.size(); }

    public Clasificado getOrigen(JugadorTT jugador) { return origen.get(jugador); }

    public JugadorTT getCampeon() {
        List<Cruce> ultima = rondas.get(rondas.size() - 1);
        return ultima.get(0).getGanador();
    }

    public List<JugadorTT> getByes() {
        List<JugadorTT> byes = new ArrayList<>();
        for (Cruce c : rondas.get(0)) {
            if (c.esBye()) byes.add(c.getJugadorA());
        }
        return byes;
    }

    public List<PartidoTT> partidos() {
        List<PartidoTT> lista = new ArrayList<>();
        for (List<Cruce> ronda : rondas) {
            for (Cruce c : ronda) {
                if (c.getPartido() != null) lista.add(c.getPartido());
            }
        }
        return lista;
    }

    public List<PartidoTT> partidosPendientes() {
        List<PartidoTT> lista = new ArrayList<>();
        for (List<Cruce> ronda : rondas) {
            for (Cruce c : ronda) {
                if (c.estaPendiente()) lista.add(c.getPartido());
            }
        }
        return lista;
    }

    public String nombreRonda(int indice) {
        int desdeFinal = rondas.size() - 1 - indice;
        switch (desdeFinal) {
            case 0: return "Final";
            case 1: return "Semifinales";
            case 2: return "Cuartos de final";
            case 3: return "Octavos de final";
            default: return "Ronda de " + (1 << (desdeFinal + 1));
        }
    }
}
