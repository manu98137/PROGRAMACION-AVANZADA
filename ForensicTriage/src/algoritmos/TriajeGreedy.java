package algoritmos;

import modelo.Evidencia;
import modelo.ResultadoTriaje;

import java.util.ArrayList;
import java.util.List;

/**
 * RA3 - HEURÍSTICA voraz (Greedy).
 * Ordena las evidencias por ratio valor/tiempo (de mayor a menor) y va cogiendo
 * cada una si cabe en el tiempo restante. Decisión local e irrevocable:
 * muy rápido (O(n log n)) pero NO garantiza el óptimo global.
 */
public class TriajeGreedy {

    public ResultadoTriaje resolver(List<Evidencia> evidencias, int limiteMin, boolean traza) {
        long[] operaciones = {0};

        long inicio = System.nanoTime();

        List<Evidencia> ordenadas = new ArrayList<>(evidencias);
        // Ratio descendente; en empate, menor tiempo primero y luego ID (resultado determinista)
        ordenadas.sort((a, b) -> {
            operaciones[0]++; // contamos cada comparación del ordenamiento
            int c = Double.compare(b.getRatioHeuristico(), a.getRatioHeuristico());
            if (c != 0) return c;
            c = Integer.compare(a.getTiempoMin(), b.getTiempoMin());
            return c != 0 ? c : a.getId().compareTo(b.getId());
        });

        if (traza) {
            System.out.println("--- TRAZA Greedy (límite " + limiteMin + " min) ---");
            System.out.println("  Orden por ratio valor/tiempo:");
            for (Evidencia e : ordenadas) System.out.printf("    %s ratio=%.2f%n", e.getId(), e.getRatioHeuristico());
        }

        List<Evidencia> seleccion = new ArrayList<>();
        int tiempo = 0;
        int valor = 0;
        for (Evidencia e : ordenadas) {
            operaciones[0]++; // cada evidencia evaluada
            if (tiempo + e.getTiempoMin() <= limiteMin) {
                tiempo += e.getTiempoMin();
                valor += e.getValorProbatorio();
                seleccion.add(e);
                if (traza) System.out.printf("  COGER  %s -> tiempo=%d/%d valor=%d%n", e.getId(), tiempo, limiteMin, valor);
            } else if (traza) {
                System.out.printf("  SALTAR %s (no cabe: %d + %d > %d)%n", e.getId(), tiempo, e.getTiempoMin(), limiteMin);
            }
        }

        long fin = System.nanoTime();
        if (traza) System.out.println("--- Fin traza ---");
        return new ResultadoTriaje("GREEDY (heurística, RA3)", seleccion, valor, tiempo, operaciones[0], fin - inicio);
    }
}
