package modelo;

import java.util.ArrayList;
import java.util.List;

public class Oferta {
    public static final String REGISTRADA = "Registrada", EVALUADA = "Evaluada", RECHAZADA = "Rechazada", VENCIDA = "Vencida", PARCIAL = "Asignada parcial", TOTAL = "Asignada total", CERRADA = "Cerrada";
    private final Donante donante;
    private final String categoria;
    private final double cantidad;
    private final int limite;
    private String estado = REGISTRADA;
    private final ArrayList<Asignacion> asignaciones = new ArrayList<>();
    private final ArrayList<String> historial = new ArrayList<>();
    public Oferta(Donante donante, String categoria, double cantidad, int limite, int ahora) {
        this.donante = donante; this.categoria = categoria; this.cantidad = cantidad; this.limite = limite;
        historial.add(ahora + " min | Oferta registrada");
    }
    public Donante getDonante() { return donante; }
    public String getCategoria() { return categoria; }
    public double getCantidad() { return cantidad; }
    public int getLimite() { return limite; }
    public String getEstado() { return estado; }
    public List<Asignacion> getAsignaciones() { return List.copyOf(asignaciones); }
    public List<String> getHistorial() { return List.copyOf(historial); }
    public double calcularComprometido() {
        double suma = 0;
        for (Asignacion a : asignaciones) if (a.reservaAlimentos()) suma += a.getCantidad();
        return suma;
    }
    public double calcularDisponible() { return Math.max(0, cantidad - calcularComprometido()); }
    public void agregarAsignacion(Asignacion a) { asignaciones.add(a); }
    public void cambiarEstado(String nuevo, int ahora) {
        if (!estado.equals(nuevo)) { historial.add(ahora + " min | " + estado + " -> " + nuevo); estado = nuevo; }
    }
    public void registrarEvento(String detalle, int ahora) { historial.add(ahora + " min | " + detalle); }
}
