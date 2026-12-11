package modelo;

import java.util.List;

public class ResultadoTriaje {
    private final String nombreAlgoritmo;
    private final List<Evidencia> seleccionadas;
    private final int valorTotal;
    private final int tiempoTotal;
    private final long operaciones;
    private final long tiempoEjecucionNs;

    public ResultadoTriaje(String nombreAlgoritmo, List<Evidencia> seleccionadas,
                           int valorTotal, int tiempoTotal, long operaciones, long tiempoEjecucionNs) {
        this.nombreAlgoritmo = nombreAlgoritmo;
        this.seleccionadas = seleccionadas;
        this.valorTotal = valorTotal;
        this.tiempoTotal = tiempoTotal;
        this.operaciones = operaciones;
        this.tiempoEjecucionNs = tiempoEjecucionNs;
    }

    public String getNombreAlgoritmo() { return nombreAlgoritmo; }
    public List<Evidencia> getSeleccionadas() { return seleccionadas; }
    public int getValorTotal() { return valorTotal; }
    public int getTiempoTotal() { return tiempoTotal; }
    public long getOperaciones() { return operaciones; }
    public long getTiempoEjecucionNs() { return tiempoEjecucionNs; }
    public double getTiempoEjecucionMs() { return tiempoEjecucionNs / 1_000_000.0; }

    public void imprimir() {
        System.out.println("=== " + nombreAlgoritmo + " ===");
        if (seleccionadas.isEmpty()) {
            System.out.println("  (ninguna evidencia seleccionada)");
        }
        for (Evidencia e : seleccionadas) {
            System.out.println("  " + e);
        }
        System.out.printf("  Valor total: %d | Tiempo usado: %d min | Operaciones: %d | Ejecución: %.4f ms%n",
                valorTotal, tiempoTotal, operaciones, getTiempoEjecucionMs());
    }
}
