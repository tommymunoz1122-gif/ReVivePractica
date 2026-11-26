package modelo;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class Receptor extends Organizacion {
    public record Franja(int inicio, int fin) {}
    private double capacidad;
    private String contacto = "";
    private Set<String> categorias;
    private List<Franja> franjas;
    private boolean activo = true;
    private final Map<Integer, Double> compromisosPorDia = new HashMap<>();
    private final Map<Integer, Double> recibidoPorSemana = new HashMap<>();
    private final java.util.ArrayList<Integer> fechasIncidentes = new java.util.ArrayList<>();

    public Receptor(String nombre, String zona, double capacidad, String categoria, int inicio, int fin) {
        super(nombre, zona);
        this.capacidad = capacidad;
        categorias = Set.of(categoria.toLowerCase(Locale.ROOT));
        franjas = List.of(new Franja(inicio, fin));
    }

    public void actualizar(String nombre, String zona, String contacto, double capacidad,
                           Set<String> categorias, List<Franja> franjas) {
        actualizarDatos(nombre, zona);
        this.contacto = contacto;
        this.capacidad = capacidad;
        this.categorias = Set.copyOf(categorias);
        this.franjas = List.copyOf(franjas);
    }

    public String getContacto() { return contacto; }
    public Set<String> getCategorias() { return categorias; }
    public List<Franja> getFranjas() { return franjas; }
    public double getCapacidad() { return capacidad; }
    public boolean isActivo() { return activo; }
    public void activar(boolean estado) { activo = estado; }
    public double getCapacidadRestante() { return getCapacidadRestante(0); }
    public double getCapacidadRestante(int minuto) {
        return Math.max(0, capacidad - compromisosPorDia.getOrDefault(minuto / 1440, 0.0));
    }
    public boolean acepta(String categoria) { return categorias.contains(categoria.toLowerCase(Locale.ROOT)); }
    public int franjaDisponible(int ahora, int limite) {
        for (int dia = ahora / 1440; dia <= limite / 1440; dia++) {
            for (Franja franja : franjas) {
                int inicio = dia * 1440 + franja.inicio();
                int fin = dia * 1440 + franja.fin();
                if (inicio < limite && fin > ahora) return inicio;
            }
        }
        return -1;
    }
    public int getIncidentes() { return fechasIncidentes.size(); }
    public long incidentesRecientes(int ahora) {
        return fechasIncidentes.stream().filter(t -> t <= ahora && ahora - t <= 30 * 1440).count();
    }
    public void reservar(double kg, int minuto) {
        if (!Double.isFinite(kg) || kg <= 0 || kg > getCapacidadRestante(minuto)) {
            throw new IllegalArgumentException("Capacidad insuficiente");
        }
        compromisosPorDia.merge(minuto / 1440, kg, Double::sum);
    }
    public void liberar(double kg, int minuto) {
        int dia = minuto / 1440;
        double comprometido = compromisosPorDia.getOrDefault(dia, 0.0);
        if (!Double.isFinite(kg) || kg <= 0 || kg - comprometido > 1e-9) {
            throw new IllegalArgumentException("Cantidad comprometida insuficiente");
        }
        compromisosPorDia.put(dia, Math.max(0, comprometido - kg));
    }
    public void registrarEntrega(double kg, int minuto) {
        recibidoPorSemana.merge(minuto / (7 * 1440), kg, Double::sum);
    }
    public double recibidoEstaSemana(int minuto) {
        return recibidoPorSemana.getOrDefault(minuto / (7 * 1440), 0.0);
    }
    public void registrarIncidente(int minuto) { fechasIncidentes.add(minuto); }
    @Override public String getTipoOrganizacion() { return "Receptor"; }
}
