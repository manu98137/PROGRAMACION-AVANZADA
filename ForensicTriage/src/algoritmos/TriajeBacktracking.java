package algoritmos;

import modelo.Evidencia;
import modelo.ResultadoTriaje;

import java.util.ArrayList;
import java.util.List;

/**
 * RA2 - Algoritmo EXACTO: Backtracking para el problema de la mochila 0/1.
 * Para cada evidencia se prueban dos ramas: INCLUIRLA o DESCARTARLA.
 * Garantiza el óptimo global, pero crece como O(2^n) en el peor caso.
 *
 * Podas (cortan ramas que no pueden mejorar la solución):
 *  1) Capacidad: si incluir la evidencia supera el límite, esa rama no se explora.
 *  2) Cota de valor: si valorActual + valor de TODAS las restantes <= mejor valor, se corta.
 */
public class TriajeBacktracking {
    private List<Evidencia> datos;
    private int limite;
    private boolean traza;
    private int[] valorRestante; // valorRestante[i] = suma de valores de i..n-1

    private boolean[] actual;
    private boolean[] mejorSeleccion;
    private int mejorValor;
    private long operaciones;   // nº de llamadas recursivas (nodos del árbol explorados)
    private long podas;
    private int lineasTraza;
    private static final int MAX_LINEAS_TRAZA = 200;

    public ResultadoTriaje resolver(List<Evidencia> evidencias, int limiteMin, boolean mostrarTraza) {
        this.datos = new ArrayList<>(evidencias);
        this.limite = limiteMin;
        this.traza = mostrarTraza;
        int n = datos.size();

        valorRestante = new int[n + 1];
        for (int i = n - 1; i >= 0; i--) valorRestante[i] = valorRestante[i + 1] + datos.get(i).getValorProbatorio();

        actual = new boolean[n];
        mejorSeleccion = new boolean[n];
        mejorValor = 0;
        operaciones = 0;
        podas = 0;
        lineasTraza = 0;

        if (traza) System.out.println("--- TRAZA Backtracking (límite " + limite + " min) ---");
        long inicio = System.nanoTime();
        explorar(0, 0, 0);
        long fin = System.nanoTime();
        if (traza) System.out.println("--- Fin traza | podas realizadas: " + podas + " ---");

        List<Evidencia> seleccion = new ArrayList<>();
        int tiempo = 0;
        for (int i = 0; i < n; i++) {
            if (mejorSeleccion[i]) {
                seleccion.add(datos.get(i));
                tiempo += datos.get(i).getTiempoMin();
            }
        }
        return new ResultadoTriaje("BACKTRACKING (exacto, RA2)", seleccion, mejorValor, tiempo, operaciones, fin - inicio);
    }

    private void explorar(int i, int tiempo, int valor) {
        operaciones++;

        // Caso base: ya se decidió sobre todas las evidencias
        if (i == datos.size()) {
            if (valor > mejorValor) {
                mejorValor = valor;
                System.arraycopy(actual, 0, mejorSeleccion, 0, actual.length);
                if (traza) log(i, "NUEVO MEJOR: valor=" + valor + " tiempo=" + tiempo);
            }
            return;
        }

        // Poda por cota: aunque cogiéramos todo lo que queda no superaríamos el mejor
        if (valor + valorRestante[i] <= mejorValor) {
            podas++;
            if (traza) log(i, "PODA por cota (" + valor + " + " + valorRestante[i] + " <= mejor " + mejorValor + ")");
            return;
        }

        Evidencia e = datos.get(i);

        // Rama 1: INCLUIR (solo si cabe en el tiempo restante)
        if (tiempo + e.getTiempoMin() <= limite) {
            if (traza) log(i, "INCLUIR " + e.getId() + " (t=" + (tiempo + e.getTiempoMin()) + ", v=" + (valor + e.getValorProbatorio()) + ")");
            actual[i] = true;
            explorar(i + 1, tiempo + e.getTiempoMin(), valor + e.getValorProbatorio());
            actual[i] = false; // BACKTRACK: deshacer la decisión
        } else {
            podas++;
            if (traza) log(i, "PODA capacidad: " + e.getId() + " no cabe (" + (tiempo + e.getTiempoMin()) + " > " + limite + ")");
        }

        // Rama 2: DESCARTAR
        if (traza) log(i, "DESCARTAR " + e.getId());
        explorar(i + 1, tiempo, valor);
    }

    private void log(int nivel, String msg) {
        if (!traza) return;
        if (lineasTraza == MAX_LINEAS_TRAZA) {
            System.out.println("  ... (traza recortada a " + MAX_LINEAS_TRAZA + " líneas; usa el caso pequeño para verla entera)");
        }
        if (lineasTraza++ >= MAX_LINEAS_TRAZA) return;
        System.out.println("  " + "  ".repeat(nivel) + "N" + nivel + ": " + msg);
    }
}
