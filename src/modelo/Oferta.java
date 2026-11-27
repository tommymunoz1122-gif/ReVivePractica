package modelo;

import java.util.ArrayList;
import java.util.List;

public class Oferta {
    public static final String REGISTRADA = "Registrada", EVALUADA = "Evaluada", RECHAZADA = "Rechazada", VENCIDA = "Vencida", PARCIAL = "Asignada parcial", TOTAL = "Asignada total", CERRADA = "Cerrada", CANCELADA = "Cancelada";
    private final Donante donante;
    private final String zona;
    private boolean evaluadaApta;
    private String categoria;
    private String producto;
    private String operador = "Coordinador demo";
    private String unidad = "kg";
    private double cantidad;
    private int limite;
    private int caducidad;
    private final int registrada;
    private int numero;
    private String estado = REGISTRADA;
    private final ArrayList<Asignacion> asignaciones = new ArrayList<>();
    private final ArrayList<String> historial = new ArrayList<>();
    public Oferta(Donante donante, String categoria, double cantidad, int limite, int ahora) {
        this.donante = donante; this.zona = donante.getZona(); this.categoria = categoria; this.cantidad = cantidad; this.limite = limite;
        this.registrada = ahora;
        this.producto = categoria;
    }
    public String getZona() { return zona; }
    public boolean fueEvaluadaApta() { return evaluadaApta; }
    public static java.time.LocalDateTime fecha(int minuto) {
        return java.time.LocalDateTime.of(2026, 10, 15, 0, 0).plusMinutes(minuto);
    }
    public int getNumero() { return numero; }
    public void identificar(int numero) {
        if (this.numero != 0 || numero <= 0) throw new IllegalStateException("Número de oferta inválido");
        this.numero = numero;
    }
    public String getProducto() { return producto; }
    public void nombrarProducto(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El producto es obligatorio");
        producto = nombre.strip();
    }
    public void identificarOperador(String nombre) { operador = nombre; }
    public double recogido() {
        return asignaciones.stream().filter(Asignacion::isRetiroCompleto).mapToDouble(Asignacion::getRecogida).sum();
    }
    public double entregado() {
        return asignaciones.stream().filter(Asignacion::isEntregaRegistrada).mapToDouble(Asignacion::getEntregada).sum();
    }
    public String getUnidad() { return unidad; }
    public int getRegistrada() { return registrada; }
    public int getCaducidad() { return caducidad; }
    public void actualizarDatos(String categoria, String unidad, double cantidad, int limite, int caducidad) {
        this.categoria = categoria;
        this.unidad = unidad;
        this.cantidad = cantidad;
        this.limite = limite;
        this.caducidad = caducidad;
    }
    public Donante getDonante() { return donante; }
    public String getCategoria() { return categoria; }
    public double getCantidad() { return cantidad; }
    public int getLimite() { return limite; }
    public boolean estaActiva() {
        return estado.equals(REGISTRADA) || estado.equals(EVALUADA)
                || estado.equals(PARCIAL) || estado.equals(TOTAL);
    }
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
        cambiarEstado(nuevo, ahora, operador);
    }
    public void cambiarEstado(String nuevo, int ahora, String responsable) {
        if (!estado.equals(nuevo)) {
            registrarEvento(estado + " -> " + nuevo, ahora, responsable);
            estado = nuevo;
            if (nuevo.equals(EVALUADA)) evaluadaApta = true;
        }
    }
    public void registrarEvento(String detalle, int ahora) {
        registrarEvento(detalle, ahora, operador);
    }
    public void registrarEvento(String detalle, int ahora, String responsable) {
        historial.add(fecha(ahora).format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm"))
                + " | " + responsable + " | " + detalle);
    }
}
