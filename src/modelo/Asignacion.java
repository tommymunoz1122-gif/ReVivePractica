package modelo;

public class Asignacion {
    private final Receptor receptor;
    private final double cantidad;
    private final int creada;
    private int confirmadaEn;
    private String estado = "Propuesta";
    private double recogida, entregada;
    private int horaRetiro = -1;
    private boolean retiroCompleto, entregaRegistrada;
    private String responsableRetiro, estadoEntrega;
    private int entregadaEn;
    private final java.util.List<Incidente> incidentes = new java.util.ArrayList<>();
    public Asignacion(Receptor receptor, double cantidad, int creada) { this.receptor = receptor; this.cantidad = cantidad; this.creada = creada; }
    public Receptor getReceptor() { return receptor; }
    public double getCantidad() { return cantidad; }
    public int getCreada() { return creada; }
    public String getEstado() { return estado; }
    public double getRecogida() { return recogida; }
    public double getEntregada() { return entregada; }
    public int getHoraRetiro() { return horaRetiro; }
    public boolean isRetiroCompleto() { return retiroCompleto; }
    public boolean isEntregaRegistrada() { return entregaRegistrada; }
    public boolean isIncidenteAbierto() { return incidentes.stream().anyMatch(Incidente::abierto); }
    public java.util.List<Incidente> getIncidentes() { return java.util.List.copyOf(incidentes); }
    public String getResponsableRetiro() { return responsableRetiro; }
    public String getEstadoEntrega() { return estadoEntrega; }
    public int getEntregadaEn() { return entregadaEn; }
    public boolean reservaAlimentos() { return !estado.equals("Expirada") && !estado.equals("Cancelada") && !estado.equals("Rechazada"); }
    public int getConfirmadaEn() { return confirmadaEn; }
    public void confirmar(int ahora) {
        confirmadaEn = ahora;
        cambiarEstado("Confirmada");
    }
    public void cambiarEstado(String estado) { this.estado = estado; }
    public void programar(int hora, String responsable) {
        horaRetiro = hora;
        responsableRetiro = responsable;
    }
    public void recoger(double kg) { recogida = kg; retiroCompleto = true; }
    public void entregar(double kg, String estado, int ahora) {
        entregada = kg;
        estadoEntrega = estado;
        entregadaEn = ahora;
        entregaRegistrada = true;
    }
    public void abrirIncidente(Incidente.Tipo tipo, String descripcion, int ahora) {
        incidentes.add(new Incidente(tipo, descripcion, ahora));
        receptor.registrarIncidente(ahora);
    }
}
