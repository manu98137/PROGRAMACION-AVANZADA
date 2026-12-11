package estructuras;

import modelo.Evidencia;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * Gestiona las evidencias con tres estructuras de datos:
 *  - ArrayList: lista principal (acceso por posición, recorrido ordenado).
 *  - HashMap<String, List<Evidencia>>: agrupa por categoría (búsqueda O(1) por clave).
 *  - ArrayDeque usada como PILA (push/pop): cadena de custodia / historial de acciones (LIFO).
 */
public class GestorEvidencias {
    private final List<Evidencia> evidencias = new ArrayList<>();
    private final Map<String, List<Evidencia>> porCategoria = new HashMap<>();
    private final Deque<String> cadenaCustodia = new ArrayDeque<>();

    /** Carga un CSV con cabecera y separador ';'. Devuelve cuántas evidencias se cargaron. */
    public int cargarCSV(String ruta) {
        int cargadas = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea = br.readLine(); // cabecera
            int numLinea = 1;
            while ((linea = br.readLine()) != null) {
                numLinea++;
                if (linea.isBlank()) continue;
                String[] c = linea.split(";");
                if (c.length < 5) {
                    System.out.println("  Línea " + numLinea + " ignorada (formato incorrecto): " + linea);
                    continue;
                }
                try {
                    Evidencia e = new Evidencia(c[0].trim(), c[1].trim(), c[2].trim(),
                            Integer.parseInt(c[3].trim()), Integer.parseInt(c[4].trim()));
                    if (anadir(e)) cargadas++;
                } catch (NumberFormatException ex) {
                    System.out.println("  Línea " + numLinea + " ignorada (números no válidos): " + linea);
                }
            }
        } catch (IOException ex) {
            System.out.println("  No se pudo leer el fichero '" + ruta + "': " + ex.getMessage());
            return 0;
        }
        registrarAccion("CARGAR CSV " + ruta + " (" + cargadas + " evidencias)");
        return cargadas;
    }

    /** Añade una evidencia. Devuelve false si el ID ya existe. */
    public boolean anadir(Evidencia e) {
        if (buscarPorId(e.getId()) != null) return false;
        evidencias.add(e);
        porCategoria.computeIfAbsent(e.getCategoria(), k -> new ArrayList<>()).add(e);
        return true;
    }

    public Evidencia buscarPorId(String id) {
        for (Evidencia e : evidencias) {
            if (e.getId().equalsIgnoreCase(id)) return e;
        }
        return null;
    }

    public boolean eliminar(String id) {
        Evidencia e = buscarPorId(id);
        if (e == null) return false;
        evidencias.remove(e);
        List<Evidencia> grupo = porCategoria.get(e.getCategoria());
        if (grupo != null) {
            grupo.remove(e);
            if (grupo.isEmpty()) porCategoria.remove(e.getCategoria());
        }
        registrarAccion("ELIMINAR " + id);
        return true;
    }

    public void vaciar() {
        evidencias.clear();
        porCategoria.clear();
    }

    public List<Evidencia> getEvidencias() { return new ArrayList<>(evidencias); }
    public Map<String, List<Evidencia>> getPorCategoria() { return porCategoria; }
    public int tamanio() { return evidencias.size(); }
    public boolean estaVacio() { return evidencias.isEmpty(); }

    // ---------- Cadena de custodia (PILA: último en entrar, primero en salir) ----------
    public void registrarAccion(String accion) {
        cadenaCustodia.push(accion);
    }

    /** Devuelve y quita la última acción; null si la pila está vacía (caso límite). */
    public String deshacerUltimaAccion() {
        return cadenaCustodia.isEmpty() ? null : cadenaCustodia.pop();
    }

    /** Copia de la pila, empezando por la cima (la última acción). */
    public List<String> getCustodia() { return new ArrayList<>(cadenaCustodia); }

    public void imprimirCustodia() {
        if (cadenaCustodia.isEmpty()) {
            System.out.println("  Cadena de custodia vacía.");
            return;
        }
        int n = cadenaCustodia.size();
        for (String a : cadenaCustodia) { // el iterador recorre desde la cima
            System.out.println("  " + n-- + ". " + a);
        }
    }

    public void imprimirTodas() {
        if (evidencias.isEmpty()) {
            System.out.println("  No hay evidencias cargadas.");
            return;
        }
        for (Evidencia e : evidencias) System.out.println("  " + e);
    }

    public void imprimirPorCategoria() {
        if (porCategoria.isEmpty()) {
            System.out.println("  No hay evidencias cargadas.");
            return;
        }
        for (Map.Entry<String, List<Evidencia>> entrada : new TreeMap<>(porCategoria).entrySet()) {
            System.out.println("  " + entrada.getKey() + " (" + entrada.getValue().size() + ")");
            for (Evidencia e : entrada.getValue()) System.out.println("     " + e.getId() + " - " + e.getNombre());
        }
    }
}
