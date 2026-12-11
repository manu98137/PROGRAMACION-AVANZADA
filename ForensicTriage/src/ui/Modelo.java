package ui;

import algoritmos.BuscadorEvidencias;
import algoritmos.TriajeBacktracking;
import algoritmos.TriajeGreedy;
import estructuras.GestorEvidencias;
import modelo.Evidencia;
import modelo.ResultadoTriaje;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * "Cerebro" de la interfaz: guarda los datos y los resultados, y llama a los algoritmos.
 * Las vistas (pantallas) solo muestran lo que hay aquí y avisan cuando el usuario pulsa algo.
 * Cada vez que algo cambia se llama a "avisar()" y todas las vistas se redibujan.
 */
public class Modelo {
    /** Resultado de una búsqueda binaria, con los pasos para poder dibujarlos. */
    public static class Busqueda {
        public String id;
        public List<Evidencia> ordenada;
        public List<int[]> pasos;
        public Evidencia encontrada;
        public int comparaciones;
        public int total;
    }

    private GestorEvidencias gestor = new GestorEvidencias();
    private final TriajeBacktracking backtracking = new TriajeBacktracking();
    private final TriajeGreedy greedy = new TriajeGreedy();
    private final BuscadorEvidencias buscador = new BuscadorEvidencias();

    private int limite = 50;
    private ResultadoTriaje resBT, resGR;
    private final Set<String> idsBT = new HashSet<>();
    private final Set<String> idsGR = new HashSet<>();
    private String trazaTitulo = "";
    private String trazaTexto = "";
    private Busqueda ultimaBusqueda;

    private final List<Runnable> oyentes = new ArrayList<>();
    private Consumer<String> navegador = v -> { };

    // ---------- Suscripción ----------
    public void alCambiar(Runnable r) { oyentes.add(r); }
    public void setNavegador(Consumer<String> n) { navegador = n; }
    private void avisar() { new ArrayList<>(oyentes).forEach(Runnable::run); }

    // ---------- Lectura ----------
    public List<Evidencia> evidencias() { return gestor.getEvidencias(); }
    public int tamanio() { return gestor.tamanio(); }
    public int limite() { return limite; }
    public ResultadoTriaje resBT() { return resBT; }
    public ResultadoTriaje resGR() { return resGR; }
    public boolean enBT(String id) { return idsBT.contains(id); }
    public boolean enGR(String id) { return idsGR.contains(id); }
    public String trazaTitulo() { return trazaTitulo; }
    public String trazaTexto() { return trazaTexto; }
    public Busqueda ultimaBusqueda() { return ultimaBusqueda; }
    public List<String> custodia() { return gestor.getCustodia(); }

    public int sumaTiempos() { return evidencias().stream().mapToInt(Evidencia::getTiempoMin).sum(); }
    public int sumaValores() { return evidencias().stream().mapToInt(Evidencia::getValorProbatorio).sum(); }

    public Evidencia mejorRatio() {
        return evidencias().stream().max(Comparator.comparingDouble(Evidencia::getRatioHeuristico)).orElse(null);
    }

    // ---------- Datos ----------
    /** Carga un CSV. Devuelve null si fue bien, o un mensaje de error. */
    public String cargar(String ruta) {
        GestorEvidencias nuevo = new GestorEvidencias();
        int n = nuevo.cargarCSV(ruta);
        if (n == 0) {
            return "No se ha cargado ninguna evidencia de «" + ruta + "».\nComprueba que existe y que tiene este formato (separado por «;»):\nid;nombre;categoria;tiempoMin;valorProbatorio";
        }
        gestor = nuevo;
        ultimaBusqueda = null;
        invalidar();
        return null;
    }

    public void setLimite(int nuevo) {
        if (nuevo == limite) return;
        limite = nuevo;
        invalidar();
    }

    public boolean anadir(Evidencia e) {
        if (!gestor.anadir(e)) return false;
        gestor.registrarAccion("AÑADIR " + e.getId());
        invalidar();
        return true;
    }

    public void modificar(Evidencia e, int tiempo, int valor) {
        e.setTiempoMin(tiempo);
        e.setValorProbatorio(valor);
        gestor.registrarAccion("MODIFICAR " + e.getId() + " -> " + tiempo + " min, valor " + valor);
        invalidar();
    }

    public void eliminar(String id) {
        gestor.eliminar(id);
        invalidar();
    }

    public boolean retirarUltimaAccion() {
        boolean habia = gestor.deshacerUltimaAccion() != null;
        avisar();
        return habia;
    }

    /** Si cambian los datos o el límite, los resultados anteriores ya no valen. */
    private void invalidar() {
        resBT = null;
        resGR = null;
        idsBT.clear();
        idsGR.clear();
        avisar();
    }

    // ---------- Algoritmos ----------
    public void ejecutar(boolean exacto) {
        List<Evidencia> datos = gestor.getEvidencias();
        int lim = limite;
        ResultadoTriaje r;
        String traza;
        if (exacto) {
            r = mejorDe(() -> backtracking.resolver(datos, lim, false)); // medición limpia (sin traza)
            traza = capturar(() -> backtracking.resolver(datos, lim, true)); // 2.ª pasada solo para enseñar la traza
            resBT = r;
            trazaTitulo = "Backtracking (exacto) · límite " + lim + " min";
        } else {
            r = mejorDe(() -> greedy.resolver(datos, lim, false));
            traza = capturar(() -> greedy.resolver(datos, lim, true));
            resGR = r;
            trazaTitulo = "Greedy (heurística) · límite " + lim + " min";
        }
        final ResultadoTriaje resultado = r;
        trazaTexto = traza + "\n" + capturar(resultado::imprimir);
        marcarElegidas();
        avisar();
        navegador.accept("traza");
    }

    public void comparar() {
        List<Evidencia> datos = gestor.getEvidencias();
        int lim = limite;
        resBT = mejorDe(() -> backtracking.resolver(datos, lim, false));
        resGR = mejorDe(() -> greedy.resolver(datos, lim, false));
        marcarElegidas();
        avisar();
        navegador.accept("comparativa");
    }

    private void marcarElegidas() {
        idsBT.clear();
        idsGR.clear();
        if (resBT != null) resBT.getSeleccionadas().forEach(e -> idsBT.add(e.getId()));
        if (resGR != null) resGR.getSeleccionadas().forEach(e -> idsGR.add(e.getId()));
    }

    /**
     * Repite el algoritmo (hasta 5 veces si es rápido) y se queda con la ejecución más veloz.
     * Así el tiempo medido no incluye el "calentamiento" inicial de Java (carga de clases, JIT).
     */
    private ResultadoTriaje mejorDe(Supplier<ResultadoTriaje> algoritmo) {
        ResultadoTriaje mejor = algoritmo.get();
        int repeticiones = mejor.getTiempoEjecucionMs() < 200 ? 5 : 0;
        for (int i = 0; i < repeticiones; i++) {
            ResultadoTriaje r = algoritmo.get();
            if (r.getTiempoEjecucionNs() < mejor.getTiempoEjecucionNs()) mejor = r;
        }
        return mejor;
    }

    public void buscar(String id) {
        List<Evidencia> datos = gestor.getEvidencias();
        Busqueda b = new Busqueda();
        b.id = id;
        b.encontrada = buscador.buscarPorId(datos, id, false);
        b.ordenada = buscador.getOrdenada();
        b.pasos = buscador.getPasos();
        b.comparaciones = buscador.getComparaciones();
        b.total = datos.size();
        ultimaBusqueda = b;
        avisar();
    }

    /** Ejecuta código que escribe por consola y devuelve ese texto (así reutilizamos las trazas de los algoritmos). */
    private String capturar(Runnable r) {
        PrintStream original = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buf, true, StandardCharsets.UTF_8));
            r.run();
        } finally {
            System.setOut(original);
        }
        return buf.toString(StandardCharsets.UTF_8);
    }
}
