package app.pruebas;

import controller.ArchivoTorneoController;
import controller.TenisDeMesaController;
import model.tenisdemesa.*;
import persistencia.PersistenciaException;
import persistencia.tenisdemesa.MapeadorTorneoTT;
import persistencia.tenisdemesa.RepositorioTorneoTTCsv;
import view.tenisdemesa.EstrellasFuerza;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Pruebas automáticas del módulo de Tenis de Mesa (sin librerías externas).
 * Ejecutar: java -cp out app.pruebas.PruebasTenisDeMesa   (termina con código 1 si algo falla).
 */
public class PruebasTenisDeMesa {
    private static int pasadas = 0;
    private static final List<String> fallos = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        reglasDeUnSet();
        reglasDePartido();
        torneoCompletoYPersistencia();
        archivosAntiguosYDanados();
        controladorSinTorneo();
        estrellas();

        System.out.println(pasadas + " comprobaciones correctas, " + fallos.size() + " fallidas.");
        fallos.forEach(f -> System.out.println("  FALLO: " + f));
        if (!fallos.isEmpty()) System.exit(1);
    }

    // ------------------------------------------------------------------ pruebas
    static void reglasDeUnSet() {
        int[][] validos = {{11, 0}, {11, 9}, {9, 11}, {12, 10}, {10, 12}, {13, 11}, {30, 28}, {0, 11}};
        for (int[] s : validos) verdad(SetTT.esValido(s[0], s[1]), "set válido " + s[0] + "-" + s[1]);

        int[][] invalidos = {{0, 0}, {10, 8}, {11, 10}, {10, 11}, {10, 10}, {12, 11}, {12, 9}, {13, 10},
                             {15, 11}, {11, 11}, {-1, 11}, {5, 3}};
        for (int[] s : invalidos) verdad(!SetTT.esValido(s[0], s[1]), "set inválido " + s[0] + "-" + s[1]);

        igual("11-7;9-11", SetTT.aTexto(SetTT.desdeTexto("11-7;9-11")), "texto de sets");
        falla(() -> SetTT.desdeTexto("11-10"), "texto con set inválido");
        falla(() -> SetTT.desdeTexto("abc"), "texto con formato inválido");
    }

    static void reglasDePartido() {
        JugadorTT a = new JugadorTT("Ana", "A", 5), b = new JugadorTT("Beto", "B", 5);

        PartidoTT p = new PartidoTT(a, b);
        p.registrarSets(sets(11, 5, 11, 7, 11, 9));
        igual(3, p.getSetsA(), "sets de A automáticos");
        igual(0, p.getSetsB(), "sets de B automáticos");
        verdad(p.getGanador() == a, "ganador A");
        igual(33, p.getPuntosA(), "puntos de A");
        igual(21, p.getPuntosB(), "puntos de B");
        falla(() -> p.registrarSets(sets(11, 5, 11, 7, 11, 9)), "registrar dos veces");

        PartidoTT q = new PartidoTT(a, b);
        q.registrarSets(sets(11, 9, 8, 11, 12, 10, 10, 12, 11, 7));   // 3-2 con sets largos
        igual(3, q.getSetsA(), "3-2: sets de A");
        igual(2, q.getSetsB(), "3-2: sets de B");

        PartidoTT r = new PartidoTT(a, b);
        r.registrarSets(sets(5, 11, 11, 13, 7, 11));                   // 0-3 para B
        verdad(r.getGanador() == b, "ganador B");

        PartidoTT corto = new PartidoTT(a, b);
        falla(() -> corto.registrarSets(sets(11, 5, 11, 7)), "partido sin terminar (2-0)");
        falla(() -> corto.registrarSets(new ArrayList<>()), "partido sin sets");
        PartidoTT sobra = new PartidoTT(a, b);
        falla(() -> sobra.registrarSets(sets(11, 5, 11, 7, 11, 9, 11, 2)), "set sobrante tras 3-0");
        verdad(!corto.estaJugado() && !sobra.estaJugado(), "un registro fallido no deja resultado");

        // puntos de ranking: 3 al ganador, 1 al perdedor, una sola vez
        p.registrarPuntos();
        p.registrarPuntos();
        igual(3, a.getRanking(), "ranking del ganador");
        igual(1, b.getRanking(), "ranking del perdedor");
        falla(() -> new PartidoTT(a, a), "jugador contra sí mismo");
    }

    static void torneoCompletoYPersistencia() throws IOException {
        Path carpeta = Files.createTempDirectory("tt_prueba");
        RepositorioTorneoTTCsv repo = new RepositorioTorneoTTCsv(carpeta);
        TenisDeMesaController ctl = new TenisDeMesaController(new Random(7));
        ArchivoTorneoController archivo = new ArchivoTorneoController(ctl, repo);

        archivo.nuevo("Copa de prueba");
        TorneoTenisDeMesa t = ctl.getTorneo();
        for (int i = 1; i <= 8; i++) t.registrarJugador(new JugadorTT("Jugador " + i, "J" + i, i + 2));
        t.crearGrupo();
        igual(2, t.getGrupos().size(), "dos grupos");

        // partido ajeno
        PartidoTT ajeno = new PartidoTT(new JugadorTT("X", "X", 1), new JugadorTT("Y", "Y", 1));
        falla(() -> ctl.registrarResultado(ajeno, sets(11, 0, 11, 0, 11, 0)), "partido de otro torneo");

        // 3-2 con sets disputados, el resto 3-0 para el de más fuerza
        List<PartidoTT> grupos = t.getPartidosGrupo();
        for (int i = 0; i < grupos.size(); i++) {
            PartidoTT p = grupos.get(i);
            List<SetTT> sets = (i == 0)
                ? sets(11, 9, 8, 11, 12, 10, 10, 12, 11, 7)     // 3-2 para A
                : (p.getJugadorA().getNivelFuerza() > p.getJugadorB().getNivelFuerza()
                    ? sets(11, 4, 11, 6, 11, 8) : sets(4, 11, 6, 11, 8, 11));
            ctl.registrarResultado(p, sets);
        }
        verdad(archivo.hayCambiosSinGuardar(), "hay cambios sin guardar");
        ctl.realizarSorteo();
        int guardado = archivo.guardar();
        verdad(!archivo.hayCambiosSinGuardar(), "sin cambios tras guardar");

        // jugar las llaves guardando a mitad de camino
        boolean campeon = false;
        while (!t.partidosPendientesLlaves().isEmpty()) {
            PartidoTT p = t.partidosPendientesLlaves().get(0);
            campeon = ctl.registrarResultado(p, sets(11, 6, 9, 11, 11, 7, 11, 5));
            if (!campeon) archivo.guardar();
        }
        verdad(campeon, "se definió campeón");
        archivo.guardar();
        String huella = MapeadorTorneoTT.huella(ctl.getContenedor());

        // recargar desde disco en un controlador distinto
        TenisDeMesaController ctl2 = new TenisDeMesaController();
        ArchivoTorneoController archivo2 = new ArchivoTorneoController(ctl2, new RepositorioTorneoTTCsv(carpeta));
        archivo2.abrir(guardado);
        igual(huella, MapeadorTorneoTT.huella(ctl2.getContenedor()), "huella tras recargar");
        igual(t.getCampeon().getId(), ctl2.getTorneo().getCampeon().getId(), "campeón tras recargar");
        PartidoTT primero = ctl2.getTorneo().getPartidosGrupo().get(0);
        igual("11-9, 8-11, 12-10, 10-12, 11-7", primero.detalleSets(), "detalle de puntos tras recargar");
        igual(3, primero.getSetsA(), "sets recalculados tras recargar");
        verdad(!archivo2.hayCambiosSinGuardar(), "sin cambios tras abrir");
        // el ranking no se duplica al recargar
        for (JugadorTT j : t.getJugadores()) {
            JugadorTT otro = ctl2.getTorneo().getJugadores().stream()
                .filter(x -> x.equals(j)).findFirst().get();
            igual(j.getRanking(), otro.getRanking(), "ranking de " + j.getId());
        }
        igual(1, repo.listar().size(), "un torneo listado");
    }

    static void archivosAntiguosYDanados() throws IOException {
        Path carpeta = Files.createTempDirectory("tt_antiguo");
        RepositorioTorneoTTCsv repo = new RepositorioTorneoTTCsv(carpeta);
        TenisDeMesaController ctl = new TenisDeMesaController(new Random(3));
        ArchivoTorneoController archivo = new ArchivoTorneoController(ctl, repo);
        archivo.nuevo("Antiguo");
        TorneoTenisDeMesa t = ctl.getTorneo();
        for (int i = 1; i <= 4; i++) t.registrarJugador(new JugadorTT("P" + i, "P" + i, i));
        t.crearGrupo();
        ctl.registrarResultado(t.getPartidosGrupo().get(0), sets(11, 3, 11, 3, 11, 3));
        int id = archivo.guardar();

        // convertir a formato versión 1: sin detalle_sets
        Path torneoCsv = carpeta.resolve("torneo_" + id).resolve("torneo.csv");
        Path partidosCsv = carpeta.resolve("torneo_" + id).resolve("partidos.csv");
        reescribir(torneoCsv, l -> l.startsWith("2,") ? "1," + l.substring(2) : l);
        reescribir(partidosCsv, l -> l.substring(0, l.lastIndexOf(',')));
        TenisDeMesaController viejo = new TenisDeMesaController();
        new ArchivoTorneoController(viejo, repo).abrir(id);
        PartidoTT p = viejo.getTorneo().getPartidosGrupo().get(0);
        verdad(p.estaJugado() && p.getSetsA() + p.getSetsB() == 3, "archivo v1: sets cargados");
        verdad(!p.tieneDetallePuntos(), "archivo v1: sin detalle de puntos");
        igual(0, viejo.getTorneo().diferenciaPuntos(p.getJugadorA()), "archivo v1: dif. puntos 0");

        // detalle dañado: set inválido
        reescribir(torneoCsv, l -> l.startsWith("1,") ? "2," + l.substring(2) : l);
        reescribir(partidosCsv, l -> l + ",11-10;11-3;11-3");
        falla(() -> new ArchivoTorneoController(new TenisDeMesaController(), repo).abrir(id),
            "detalle con set inválido", PersistenciaException.class);

        // detalle que no coincide con los sets guardados
        reescribir(partidosCsv, l -> l.substring(0, l.lastIndexOf(',')) + ",11-3;3-11;11-3;3-11;11-3");
        falla(() -> new ArchivoTorneoController(new TenisDeMesaController(), repo).abrir(id),
            "detalle que no coincide con los sets", PersistenciaException.class);
    }

    static void controladorSinTorneo() throws IOException {
        Path carpeta = Files.createTempDirectory("tt_vacio");
        RepositorioTorneoTTCsv repo = new RepositorioTorneoTTCsv(carpeta);
        ArchivoTorneoController archivo = new ArchivoTorneoController(new TenisDeMesaController(), repo);
        verdad(!archivo.hayCambiosSinGuardar(), "sin torneo no hay cambios");
        igual(0, archivo.buscar(persistencia.tenisdemesa.CriterioBusqueda.NOMBRE, "").size(), "lista vacía");
        falla(() -> archivo.eliminar(99), "eliminar inexistente", PersistenciaException.class);
    }

    static void estrellas() {
        igual("0,5 estrellas (1/10)", EstrellasFuerza.texto(1), "1 punto");
        igual("1 estrella (2/10)", EstrellasFuerza.texto(2), "2 puntos");
        igual("3,5 estrellas (7/10)", EstrellasFuerza.texto(7), "7 puntos");
        igual("5 estrellas (10/10)", EstrellasFuerza.texto(10), "10 puntos");
        falla(() -> new JugadorTT("X", "X", 0), "fuerza 0");
        falla(() -> new JugadorTT("X", "X", 11), "fuerza 11");
        JugadorTT j = new JugadorTT("X", "X", 5);
        falla(() -> j.setNivelFuerza(12), "setNivelFuerza fuera de rango");
    }

    // ------------------------------------------------------------------ utilidades
    static List<SetTT> sets(int... puntos) {
        List<SetTT> lista = new ArrayList<>();
        for (int i = 0; i < puntos.length; i += 2) lista.add(new SetTT(puntos[i], puntos[i + 1]));
        return lista;
    }

    interface Accion { void ejecutar() throws Exception; }

    static void reescribir(Path archivo, java.util.function.UnaryOperator<String> f) throws IOException {
        List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
        List<String> nuevas = new ArrayList<>();
        for (int i = 0; i < lineas.size(); i++) {
            nuevas.add(i == 0 ? lineas.get(i) : f.apply(lineas.get(i)));   // el encabezado no se toca
        }
        Files.write(archivo, nuevas, StandardCharsets.UTF_8);
    }

    static void falla(Accion a, String que) { falla(a, que, IllegalArgumentException.class, IllegalStateException.class); }

    @SafeVarargs
    static void falla(Accion a, String que, Class<? extends RuntimeException>... esperadas) {
        try {
            a.ejecutar();
            fallos.add(que + ": debía lanzar excepción");
        } catch (RuntimeException e) {
            for (Class<? extends RuntimeException> c : esperadas) {
                if (c.isInstance(e)) { pasadas++; return; }
            }
            fallos.add(que + ": excepción inesperada " + e);
        } catch (Exception e) {
            fallos.add(que + ": excepción inesperada " + e);
        }
    }

    static void verdad(boolean cond, String que) {
        if (cond) pasadas++; else fallos.add(que);
    }

    static void igual(Object esperado, Object real, String que) {
        if (Objects.equals(esperado, real)) pasadas++;
        else fallos.add(que + ": esperado <" + esperado + "> pero fue <" + real + ">");
    }
}
