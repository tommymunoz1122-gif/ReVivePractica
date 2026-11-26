package modelo;

public class Receptor extends Organizacion {
    private final double capacidad;
    private final String categoria;
    private final int inicio;
    private final int fin;
    private double comprometido;
    private int incidentes;
    public Receptor(String nombre, String zona, double capacidad, String categoria, int inicio, int fin) {
        super(nombre, zona);
        this.capacidad = capacidad;
        this.categoria = categoria;
        this.inicio = inicio;
        this.fin = fin;
    }
    public double getCapacidadRestante() { return capacidad - comprometido; }
    public String getCategoria() { return categoria; }
    public int getInicio() { return inicio; }
    public int getFin() { return fin; }
    public int getIncidentes() { return incidentes; }
    public void reservar(double kg) {
        if (!Double.isFinite(kg) || kg <= 0 || kg > getCapacidadRestante()) throw new IllegalArgumentException("Capacidad insuficiente");
        comprometido += kg;
    }
    public void registrarIncidente() { incidentes++; }
    @Override public String getTipoOrganizacion() { return "Receptor"; }
}
