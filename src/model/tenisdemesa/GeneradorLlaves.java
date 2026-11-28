package model.tenisdemesa;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public final class GeneradorLlaves {
    private static final int INTENTOS_EMPAREJAMIENTO = 200;

    private GeneradorLlaves() {}

    public static CuadroEliminatorio generar(List<Clasificado> clasificados, Random azar) {
        int total = clasificados.size();
        if (total < 2) {
            throw new IllegalArgumentException("Se necesitan al menos 2 clasificados.");
        }
        int tamano = potenciaDeDosSiguiente(total);
        int cantidadByes = tamano - total;

        List<Clasificado> porPrioridad = new ArrayList<>(clasificados);
        porPrioridad.sort(Comparator
            .comparingInt(Clasificado::getPosicion)
            .thenComparingInt(Clasificado::getIndiceGrupo));

        List<Clasificado> conBye = porPrioridad.subList(0, cantidadByes);
        List<Clasificado> aJugar = porPrioridad.subList(cantidadByes, total);

        List<Clasificado[]> enfrentamientos = emparejar(aJugar, azar);
        List<Cruce> primeraRonda = ubicar(conBye, enfrentamientos, tamano / 2, azar);
        return new CuadroEliminatorio(primeraRonda, clasificados);
    }

    private static int potenciaDeDosSiguiente(int n) {
        int potencia = 1;
        while (potencia < n) potencia <<= 1;
        return potencia;
    }

    private static List<Clasificado[]> emparejar(List<Clasificado> jugadores, Random azar) {
        List<Clasificado[]> mejor = null;
        int menorConflicto = Integer.MAX_VALUE;
        for (int i = 0; i < INTENTOS_EMPAREJAMIENTO && menorConflicto > 0; i++) {
            List<Clasificado[]> candidato = emparejarAlAzar(jugadores, azar);
            int conflictos = contarMismoGrupo(candidato);
            if (conflictos < menorConflicto) {
                mejor = candidato;
                menorConflicto = conflictos;
            }
        }
        return mejor;
    }

    /** Cada primero se cruza con un segundo; los segundos que sobran se cruzan entre sí. */
    private static List<Clasificado[]> emparejarAlAzar(List<Clasificado> jugadores, Random azar) {
        List<Clasificado> primeros = new ArrayList<>();
        List<Clasificado> otros = new ArrayList<>();
        for (Clasificado c : jugadores) {
            (c.esPrimero() ? primeros : otros).add(c);
        }
        if (otros.size() < primeros.size()) {
            throw new IllegalStateException("No hay suficientes segundos lugares para evitar cruces de primeros.");
        }
        Collections.shuffle(primeros, azar);
        Collections.shuffle(otros, azar);

        List<Clasificado[]> pares = new ArrayList<>();
        for (int i = 0; i < primeros.size(); i++) {
            pares.add(new Clasificado[]{primeros.get(i), otros.get(i)});
        }
        for (int i = primeros.size(); i + 1 < otros.size(); i += 2) {
            pares.add(new Clasificado[]{otros.get(i), otros.get(i + 1)});
        }
        return pares;
    }

    private static int contarMismoGrupo(List<Clasificado[]> pares) {
        int conflictos = 0;
        for (Clasificado[] par : pares) {
            if (par[0].getIndiceGrupo() == par[1].getIndiceGrupo()) conflictos++;
        }
        return conflictos;
    }

    private static List<Cruce> ubicar(List<Clasificado> conBye, List<Clasificado[]> enfrentamientos,
                                      int cantidadCruces, Random azar) {
        Cruce[] ronda = new Cruce[cantidadCruces];

        // El orden de siembra alterna mitades y cuartos; la máscara XOR sortea el lado sin romper ese balance.
        int[] orden = ordenSiembra(cantidadCruces);
        int mascara = azar.nextInt(cantidadCruces);
        for (int k = 0; k < conBye.size(); k++) {
            ronda[orden[k] ^ mascara] = Cruce.conBye(conBye.get(k).getJugador());
        }

        List<Clasificado[]> sorteados = new ArrayList<>(enfrentamientos);
        Collections.shuffle(sorteados, azar);
        int siguiente = 0;
        for (int i = 0; i < cantidadCruces; i++) {
            if (ronda[i] != null) continue;
            Clasificado[] par = sorteados.get(siguiente++);
            boolean invertir = azar.nextBoolean();
            ronda[i] = Cruce.enfrentamiento(
                par[invertir ? 1 : 0].getJugador(),
                par[invertir ? 0 : 1].getJugador());
        }
        return new ArrayList<>(Arrays.asList(ronda));
    }

    /** Permutación por inversión de bits: para 4 casillas devuelve 0, 2, 1, 3. */
    private static int[] ordenSiembra(int n) {
        int bits = Integer.numberOfTrailingZeros(n);
        int[] orden = new int[n];
        for (int i = 0; i < n; i++) {
            orden[i] = bits == 0 ? 0 : Integer.reverse(i) >>> (32 - bits);
        }
        return orden;
    }
}   
