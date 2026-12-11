package algoritmos;

import modelo.Evidencia;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * RA2 - Búsqueda binaria por ID sobre una lista ORDENADA por ID. Complejidad O(log n).
 * (Compara con la búsqueda lineal O(n) de GestorEvidencias.buscarPorId.)
 */
public class BuscadorEvidencias {
    private int comparaciones;
    private List<Evidencia> ultimaOrdenada = new ArrayList<>();
    private final List<int[]> pasos = new ArrayList<>(); // cada paso: {izq, der, medio}

    public Evidencia buscarPorId(List<Evidencia> evidencias, String id, boolean traza) {
        List<Evidencia> ordenada = new ArrayList<>(evidencias);
        ordenada.sort(Comparator.comparing(Evidencia::getId, String.CASE_INSENSITIVE_ORDER));

        comparaciones = 0;
        pasos.clear();
        ultimaOrdenada = ordenada;
        int izq = 0;
        int der = ordenada.size() - 1;
        if (traza) System.out.println("--- TRAZA Búsqueda binaria de '" + id + "' en " + ordenada.size() + " evidencias ---");

        while (izq <= der) {
            int medio = izq + (der - izq) / 2;
            comparaciones++;
            pasos.add(new int[]{izq, der, medio});
            Evidencia candidata = ordenada.get(medio);
            int c = candidata.getId().compareToIgnoreCase(id);
            if (traza) System.out.printf("  izq=%d der=%d medio=%d -> %s%n", izq, der, medio, candidata.getId());
            if (c == 0) {
                if (traza) System.out.println("  ENCONTRADA en " + comparaciones + " comparaciones");
                return candidata;
            } else if (c < 0) {
                izq = medio + 1;
            } else {
                der = medio - 1;
            }
        }
        if (traza) System.out.println("  NO ENCONTRADA tras " + comparaciones + " comparaciones");
        return null;
    }

    public int getComparaciones() { return comparaciones; }
    public List<int[]> getPasos() { return new ArrayList<>(pasos); }
    public List<Evidencia> getOrdenada() { return new ArrayList<>(ultimaOrdenada); }
}
