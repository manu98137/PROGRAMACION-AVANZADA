package app;

import algoritmos.BuscadorEvidencias;
import algoritmos.TriajeBacktracking;
import algoritmos.TriajeGreedy;
import estructuras.GestorEvidencias;
import modelo.Evidencia;
import modelo.ResultadoTriaje;

import java.util.List;
import java.util.Scanner;

/** ForensicTriage - Menú interactivo + comparador de métricas (RA2 exacto vs RA3 heurística). */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final GestorEvidencias gestor = new GestorEvidencias();
    private static final TriajeBacktracking backtracking = new TriajeBacktracking();
    private static final TriajeGreedy greedy = new TriajeGreedy();
    private static final BuscadorEvidencias buscador = new BuscadorEvidencias();
    private static int limiteMin = 50;

    public static void main(String[] args) {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Opción: ");
            System.out.println();
            switch (opcion) {
                case 1 -> cargarCSV();
                case 2 -> gestor.imprimirTodas();
                case 3 -> gestor.imprimirPorCategoria();
                case 4 -> anadirEvidencia();
                case 5 -> modificarEvidencia();
                case 6 -> eliminarEvidencia();
                case 7 -> cambiarLimite();
                case 8 -> ejecutarBacktracking();
                case 9 -> ejecutarGreedy();
                case 10 -> comparar(gestor.getEvidencias(), limiteMin, false);
                case 11 -> buscarBinaria();
                case 12 -> gestor.imprimirCustodia();
                case 13 -> deshacer();
                case 14 -> demoAutomatica();
                case 0 -> System.out.println("Hasta pronto.");
                default -> System.out.println("Opción no válida.");
            }
        } while (opcion != 0);
    }

    private static void mostrarMenu() {
        System.out.println("\n========== FORENSIC TRIAGE ==========");
        System.out.println("Evidencias cargadas: " + gestor.tamanio() + " | Límite de tiempo: " + limiteMin + " min");
        System.out.println(" 1. Cargar evidencias desde CSV");
        System.out.println(" 2. Listar evidencias");
        System.out.println(" 3. Ver evidencias por categoría (HashMap)");
        System.out.println(" 4. Añadir evidencia");
        System.out.println(" 5. Modificar tiempo/valor de una evidencia");
        System.out.println(" 6. Eliminar evidencia");
        System.out.println(" 7. Cambiar límite de tiempo");
        System.out.println(" 8. Ejecutar Backtracking (exacto) con traza");
        System.out.println(" 9. Ejecutar Greedy (heurística) con traza");
        System.out.println("10. COMPARAR Backtracking vs Greedy");
        System.out.println("11. Buscar evidencia por ID (búsqueda binaria)");
        System.out.println("12. Ver cadena de custodia (pila)");
        System.out.println("13. Deshacer última acción de la pila");
        System.out.println("14. Ejecutar DEMO automática de casos de prueba");
        System.out.println(" 0. Salir");
    }

    // ---------------- Opciones del menú ----------------

    private static void cargarCSV() {
        System.out.print("Ruta del CSV [datos/caso_pequeno.csv]: ");
        String ruta = sc.nextLine().trim();
        if (ruta.isEmpty()) ruta = "datos/caso_pequeno.csv";
        int n = gestor.cargarCSV(ruta);
        System.out.println("  Evidencias cargadas: " + n);
    }

    private static void anadirEvidencia() {
        System.out.print("ID: ");
        String id = sc.nextLine().trim();
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        System.out.print("Categoría: ");
        String cat = sc.nextLine().trim();
        int t = leerEntero("Tiempo de análisis (min): ");
        int v = leerEntero("Valor probatorio: ");
        if (id.isEmpty() || t <= 0 || v < 0) {
            System.out.println("  Datos no válidos (ID vacío, tiempo <= 0 o valor < 0).");
            return;
        }
        if (gestor.anadir(new Evidencia(id, nombre, cat, t, v))) {
            gestor.registrarAccion("AÑADIR " + id);
            System.out.println("  Evidencia añadida.");
        } else {
            System.out.println("  Ya existe una evidencia con ese ID.");
        }
    }

    private static void modificarEvidencia() {
        System.out.print("ID a modificar: ");
        Evidencia e = gestor.buscarPorId(sc.nextLine().trim());
        if (e == null) {
            System.out.println("  Evidencia inexistente.");
            return;
        }
        int t = leerEntero("Nuevo tiempo (min) [actual " + e.getTiempoMin() + "]: ");
        int v = leerEntero("Nuevo valor probatorio [actual " + e.getValorProbatorio() + "]: ");
        if (t <= 0 || v < 0) {
            System.out.println("  Datos no válidos. No se modifica nada.");
            return;
        }
        e.setTiempoMin(t);
        e.setValorProbatorio(v);
        gestor.registrarAccion("MODIFICAR " + e.getId() + " -> " + t + " min, valor " + v);
        System.out.println("  Modificada: " + e);
    }

    private static void eliminarEvidencia() {
        System.out.print("ID a eliminar: ");
        System.out.println(gestor.eliminar(sc.nextLine().trim()) ? "  Eliminada." : "  Evidencia inexistente.");
    }

    private static void cambiarLimite() {
        int l = leerEntero("Nuevo límite (min): ");
        if (l < 0) {
            System.out.println("  El límite no puede ser negativo.");
            return;
        }
        limiteMin = l;
        gestor.registrarAccion("LÍMITE -> " + l + " min");
        System.out.println("  Límite actualizado a " + limiteMin + " min.");
    }

    private static void ejecutarBacktracking() {
        if (!hayDatos()) return;
        if (gestor.tamanio() > 12) {
            System.out.println("  (Hay muchas evidencias: la traza se recorta a 200 líneas.)");
        }
        backtracking.resolver(gestor.getEvidencias(), limiteMin, true).imprimir();
    }

    private static void ejecutarGreedy() {
        if (!hayDatos()) return;
        greedy.resolver(gestor.getEvidencias(), limiteMin, true).imprimir();
    }

    private static void buscarBinaria() {
        if (!hayDatos()) return;
        System.out.print("ID a buscar: ");
        String id = sc.nextLine().trim();
        Evidencia e = buscador.buscarPorId(gestor.getEvidencias(), id, true);
        System.out.println(e != null ? "  -> " + e : "  -> No existe la evidencia " + id);
    }

    private static void deshacer() {
        String a = gestor.deshacerUltimaAccion();
        System.out.println(a == null ? "  La pila está vacía: nada que deshacer." : "  Acción retirada de la pila: " + a);
    }

    private static boolean hayDatos() {
        if (gestor.estaVacio()) {
            System.out.println("  No hay evidencias. Carga un CSV (opción 1) o añade alguna (opción 4).");
            return false;
        }
        return true;
    }

    // ---------------- Comparador de métricas ----------------

    private static void comparar(List<Evidencia> datos, int limite, boolean conTraza) {
        if (datos.isEmpty()) {
            System.out.println("  No hay evidencias que comparar.");
            return;
        }
        ResultadoTriaje bt = backtracking.resolver(datos, limite, conTraza);
        ResultadoTriaje gr = greedy.resolver(datos, limite, conTraza);
        bt.imprimir();
        System.out.println();
        gr.imprimir();

        System.out.println("\n--- COMPARATIVA (n = " + datos.size() + ", límite = " + limite + " min) ---");
        System.out.printf("%-28s | %-12s | %-12s%n", "Métrica", "Backtracking", "Greedy");
        System.out.printf("%-28s | %-12d | %-12d%n", "Valor probatorio total", bt.getValorTotal(), gr.getValorTotal());
        System.out.printf("%-28s | %-12d | %-12d%n", "Tiempo usado (min)", bt.getTiempoTotal(), gr.getTiempoTotal());
        System.out.printf("%-28s | %-12d | %-12d%n", "Operaciones", bt.getOperaciones(), gr.getOperaciones());
        System.out.printf("%-28s | %-12.4f | %-12.4f%n", "Tiempo de ejecución (ms)", bt.getTiempoEjecucionMs(), gr.getTiempoEjecucionMs());
        int perdida = bt.getValorTotal() - gr.getValorTotal();
        if (perdida == 0) {
            System.out.println("Conclusión: en este caso Greedy ha encontrado también el óptimo.");
        } else {
            double pct = bt.getValorTotal() > 0 ? 100.0 * perdida / bt.getValorTotal() : 0;
            System.out.printf("Conclusión: Greedy pierde %d de valor (%.1f%% menos que el óptimo).%n", perdida, pct);
        }
    }

    // ---------------- Demo automática (casos de prueba y casos límite) ----------------

    private static void demoAutomatica() {
        System.out.println("##### DEMO AUTOMÁTICA #####\n");

        System.out.println(">>> CASO 1: caso_pequeno.csv, límite 50 min (con traza paso a paso)");
        GestorEvidencias g = new GestorEvidencias();
        if (g.cargarCSV("datos/caso_pequeno.csv") == 0) {
            System.out.println("  No se pudo cargar datos/caso_pequeno.csv. Ejecuta desde la carpeta raíz del proyecto.");
            return;
        }
        g.imprimirTodas();
        System.out.println();
        comparar(g.getEvidencias(), 50, true);

        System.out.println("\n>>> CASO 2: caso_grande.csv, límite 145 min (sin traza, diferencia de tiempos)");
        GestorEvidencias grande = new GestorEvidencias();
        if (grande.cargarCSV("datos/caso_grande.csv") > 0) {
            comparar(grande.getEvidencias(), 145, false);
        }

        System.out.println("\n>>> CASO LÍMITE 3: límite 0 min (nada cabe)");
        comparar(g.getEvidencias(), 0, false);

        System.out.println("\n>>> CASO LÍMITE 4: límite enorme (todo cabe)");
        comparar(g.getEvidencias(), 10_000, false);

        System.out.println("\n>>> CASO LÍMITE 5: lista de evidencias vacía");
        comparar(new GestorEvidencias().getEvidencias(), 50, false);

        System.out.println("\n>>> CASO LÍMITE 6: fichero inexistente");
        new GestorEvidencias().cargarCSV("datos/no_existe.csv");

        System.out.println("\n>>> BÚSQUEDA BINARIA: EV-03 (existe) y EV-99 (no existe)");
        for (String id : new String[]{"EV-03", "EV-99"}) {
            Evidencia e = buscador.buscarPorId(g.getEvidencias(), id, true);
            System.out.println("  -> " + (e != null ? e : "No existe " + id));
        }

        System.out.println("\n>>> PILA: cadena de custodia y pila vacía");
        g.imprimirCustodia();
        while (g.deshacerUltimaAccion() != null) { /* vaciamos la pila */ }
        System.out.println("  Pila vaciada. Nuevo pop -> " + g.deshacerUltimaAccion() + " (null = pila vacía, sin error)");

        System.out.println("\n##### FIN DE LA DEMO #####");
    }

    // ---------------- Utilidades de entrada ----------------

    private static int leerEntero(String mensaje) {
        System.out.print(mensaje);
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException ex) {
            System.out.println("  Introduce un número entero válido.");
            return -1;
        }
    }
}
