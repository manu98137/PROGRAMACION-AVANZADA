package modelo;

public class Evidencia {
    private final String id;
    private String nombre;
    private String categoria;
    private int tiempoMin;
    private int valorProbatorio;

    public Evidencia(String id, String nombre, String categoria, int tiempoMin, int valorProbatorio) {
        this.id = id;
        this.nombre = nombre;
        this.categoria = categoria;
        this.tiempoMin = tiempoMin;
        this.valorProbatorio = valorProbatorio;
    }

    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public int getTiempoMin() { return tiempoMin; }
    public int getValorProbatorio() { return valorProbatorio; }

    public void setTiempoMin(int tiempoMin) { this.tiempoMin = tiempoMin; }
    public void setValorProbatorio(int valorProbatorio) { this.valorProbatorio = valorProbatorio; }

    // Heurística h(e): densidad de valor probatorio por minuto invertido
    public double getRatioHeuristico() {
        return tiempoMin > 0 ? (double) valorProbatorio / tiempoMin : 0.0;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-28s | Cat: %-10s | Tiempo: %3d min | Valor: %3d | Ratio: %.2f",
                id, nombre, categoria, tiempoMin, valorProbatorio, getRatioHeuristico());
    }
}
